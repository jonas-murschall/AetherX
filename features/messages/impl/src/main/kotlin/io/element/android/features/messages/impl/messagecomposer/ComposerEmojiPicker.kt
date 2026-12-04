/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.messages.impl.messagecomposer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.element.android.compound.theme.ElementTheme
import io.element.android.features.messages.impl.chatdesign.AetherSheetDragHandle
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.PreviewsDayNight
import io.element.android.libraries.designsystem.theme.components.CircularProgressIndicator
import io.element.android.libraries.emoji.api.picker.EmojiPickerRenderer
import io.element.android.libraries.emoji.api.picker.NoOpEmojiPickerRenderer
import kotlinx.collections.immutable.persistentSetOf

/** Side inset for the floating X-style sheet. */
private val EmojiSheetSideInset = 12.dp

/** Corner radius matching the X account-switcher floating card. */
private val EmojiSheetShape = RoundedCornerShape(28.dp)

/** Gap above the system nav / composer area. */
private val EmojiSheetBottomInset = 10.dp

/**
 * Floating solid emoji sheet (X-style): side margins, large rounded corners, opaque surface,
 * ~half screen height. Shown as an in-window overlay above the chat — not a glass/blur panel.
 */
@Composable
internal fun ComposerEmojiPicker(
    state: MessageComposerState,
    emojiPickerRenderer: EmojiPickerRenderer,
    modifier: Modifier = Modifier,
    /** Kept for call-site compatibility; the sheet sizes itself to ~half the screen. */
    height: Dp = 0.dp,
) {
    val sheetState = state.emojiPickerState
    var visible by remember { mutableStateOf(false) }
    if (sheetState != ComposerEmojiPickerState.Hidden) visible = true
    if (!visible) return

    val isOpen = sheetState != ComposerEmojiPickerState.Hidden
    BackHandler(enabled = isOpen) {
        state.eventSink(MessageComposerEvent.DismissEmojiPicker)
    }

    val progress = remember { Animatable(0f) }
    var dragDownPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 100.dp.toPx() }

    LaunchedEffect(isOpen) {
        if (isOpen) {
            dragDownPx = 0f
            progress.animateTo(1f, animationSpec = tween(260, easing = FastOutSlowInEasing))
        } else {
            progress.animateTo(0f, animationSpec = tween(180, easing = FastOutSlowInEasing))
            visible = false
        }
    }

    val scrim = Color.Black.copy(alpha = if (ElementTheme.isLightTheme) 0.28f else 0.45f)
    val sheetColor = if (ElementTheme.isLightTheme) {
        Color.White
    } else {
        ElementTheme.colors.bgCanvasDefault
    }

    fun dismiss() {
        state.eventSink(MessageComposerEvent.DismissEmojiPicker)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .zIndex(18f),
    ) {
        val sheetHeight = maxHeight * 0.48f
        // Scrim
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                .background(scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = isOpen,
                    onClick = { dismiss() },
                ),
        )
        // Floating solid card
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = EmojiSheetSideInset, end = EmojiSheetSideInset, bottom = EmojiSheetBottomInset)
                .fillMaxWidth()
                .height(sheetHeight)
                .graphicsLayer {
                    val p = progress.value
                    // Full slide up from below the sheet (not a short fade/nudge).
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * size.height + dragDownPx.coerceAtLeast(0f)
                }
                .shadow(
                    elevation = 16.dp,
                    shape = EmojiSheetShape,
                    ambientColor = Color.Black.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.25f),
                )
                .clip(EmojiSheetShape)
                .background(sheetColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            AetherSheetDragHandle(
                onDrag = { amount ->
                    if (amount > 0) {
                        dragDownPx = (dragDownPx + amount).coerceAtLeast(0f)
                    } else {
                        dragDownPx = (dragDownPx + amount).coerceAtLeast(0f)
                    }
                },
                onDragEnd = {
                    if (dragDownPx > dismissThresholdPx) {
                        dismiss()
                    } else {
                        dragDownPx = 0f
                    }
                },
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when (sheetState) {
                    is ComposerEmojiPickerState.Shown -> emojiPickerRenderer.Render(
                        state = sheetState.state,
                        onSelectEmoji = { emoji -> state.eventSink(MessageComposerEvent.InsertEmoji(emoji.unicode)) },
                        selectedEmojis = persistentSetOf(),
                        // Keep search/categories inset inside the clipped rounded sheet.
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 4.dp),
                        onBackspace = { state.eventSink(MessageComposerEvent.DeleteBackward) },
                    )
                    ComposerEmojiPickerState.Loading -> CircularProgressIndicator()
                    ComposerEmojiPickerState.Hidden -> Unit
                }
            }
        }
    }
}

/**
 * Height helper kept for MessagesView sheet math. Overlay emoji sheet no longer claims sheet space.
 */
@Composable
internal fun rememberComposerEmojiPickerHeightPx(isShown: Boolean, availableHeightPx: Int): Int = 0

@PreviewsDayNight
@Composable
internal fun ComposerEmojiPickerPreview() = ElementPreview {
    ComposerEmojiPicker(
        state = aMessageComposerState(emojiPickerState = ComposerEmojiPickerState.Loading),
        emojiPickerRenderer = NoOpEmojiPickerRenderer,
    )
}

/**
 * The `composerEmojiPicker` slot of the messages screens, shared by the room and thread timelines.
 */
internal fun composerEmojiPickerContent(
    state: MessageComposerState,
    emojiPickerRenderer: EmojiPickerRenderer,
): @Composable (height: Dp) -> Unit = { height ->
    ComposerEmojiPicker(
        state = state,
        emojiPickerRenderer = emojiPickerRenderer,
        height = height,
    )
}
