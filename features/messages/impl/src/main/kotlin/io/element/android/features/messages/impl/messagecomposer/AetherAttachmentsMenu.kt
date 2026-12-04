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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.features.messages.impl.R
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled
import io.element.android.libraries.aetherglass.backdrop.backdrops.awaitGlassMenuStill
import io.element.android.libraries.aetherglass.glass.LocalGlassMenuBackdrop
import io.element.android.libraries.aetherglass.glass.glassContentColor
import io.element.android.libraries.aetherglass.glass.isGlassSupported
import io.element.android.libraries.aetherglass.glass.yunoMenuFrost
import io.element.android.libraries.aetherglass.glass.yunoMenuLiquid
import io.element.android.libraries.androidutils.ui.hideKeyboard
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.Text
import kotlin.math.roundToInt

private val MenuShape = RoundedCornerShape(30.dp)
private val MenuWidth = 280.dp
private val MenuGapAbovePlus = 10.dp

/**
 * Chat attachment picker as an in-window glass overlay (same pattern as the home Plus menu).
 * Anchored above [plusBoundsInWindow] and grows out of the Plus button.
 * A ModalBottomSheet would be a second window and break LocalAppBackdrop sampling.
 */
@Composable
internal fun AetherAttachmentsMenu(
    state: MessageComposerState,
    onSendLocationClick: () -> Unit,
    onCreatePollClick: () -> Unit,
    enableTextFormatting: Boolean,
    plusBoundsInWindow: Rect?,
    modifier: Modifier = Modifier,
) {
    val localView = LocalView.current
    var isVisible by rememberSaveable { mutableStateOf(state.showAttachmentSourcePicker) }

    BackHandler(enabled = isVisible) {
        isVisible = false
    }

    LaunchedEffect(state.showAttachmentSourcePicker) {
        isVisible = if (state.showAttachmentSourcePicker) {
            localView.hideKeyboard()
            true
        } else {
            false
        }
    }
    LaunchedEffect(isVisible) {
        if (!isVisible) {
            state.eventSink(MessageComposerEvent.DismissAttachmentMenu)
        }
    }

    var visible by remember { mutableStateOf(false) }
    if (isVisible) visible = true
    if (!visible) return

    val liquid = LocalLiquidGlassEnabled.current
    val labelColor = if (liquid) glassContentColor() else ElementTheme.colors.textPrimary
    val pressedFill = if (ElementTheme.isLightTheme) {
        Color.Black.copy(alpha = 0.07f)
    } else {
        Color.White.copy(alpha = 0.10f)
    }
    val rim = if (ElementTheme.isLightTheme) {
        Color.Black.copy(alpha = 0.06f)
    } else {
        Color.White.copy(alpha = 0.10f)
    }
    val scrim = Color.Black.copy(alpha = if (ElementTheme.isLightTheme) 0.14f else 0.30f)

    val menuBackdrop = LocalGlassMenuBackdrop.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(isVisible) {
        if (isVisible) {
            if (progress.value == 0f) {
                awaitGlassMenuStill(menuBackdrop)
            }
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 600f),
            )
        } else {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
            )
            visible = false
        }
    }

    fun dismiss() {
        isVisible = false
    }

    fun runAndDismiss(block: () -> Unit) {
        dismiss()
        block()
    }

    val density = LocalDensity.current
    val gapPx = with(density) { MenuGapAbovePlus.roundToPx() }
    val marginPx = with(density) { 14.dp.roundToPx() }
    var overlayOrigin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

    Layout(
        modifier = modifier
            .fillMaxSize()
            .zIndex(20f)
            .onGloballyPositioned { overlayOrigin = it.positionInWindow() },
        content = {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                    .background(scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = isVisible,
                        onClick = ::dismiss,
                    ),
            )
            Box(
                Modifier.shadow(
                    elevation = 24.dp,
                    shape = MenuShape,
                    ambientColor = Color.Black.copy(alpha = 0.30f),
                    spotColor = Color.Black.copy(alpha = 0.30f),
                ),
            )
            Box(
                Modifier
                    .width(MenuWidth)
                    .then(
                        if (liquid && isGlassSupported()) {
                            Modifier.yunoMenuLiquid(MenuShape)
                        } else {
                            Modifier.yunoMenuFrost(MenuShape)
                        },
                    )
                    .border(0.5.dp, rim, MenuShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(
                    Modifier
                        .padding(vertical = 8.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    AttachmentRow(
                        label = stringResource(R.string.screen_room_attachment_source_camera_photo),
                        icon = CompoundIcons.TakePhoto(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = isVisible,
                        onClick = {
                            runAndDismiss {
                                state.eventSink(MessageComposerEvent.PickAttachmentSource.PhotoFromCamera)
                            }
                        },
                    )
                    MenuSeparator(rim)
                    AttachmentRow(
                        label = stringResource(R.string.screen_room_attachment_source_camera_video),
                        icon = CompoundIcons.VideoCall(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = isVisible,
                        onClick = {
                            runAndDismiss {
                                state.eventSink(MessageComposerEvent.PickAttachmentSource.VideoFromCamera)
                            }
                        },
                    )
                    MenuSeparator(rim)
                    AttachmentRow(
                        label = stringResource(R.string.screen_room_attachment_source_gallery),
                        icon = CompoundIcons.Image(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = isVisible,
                        onClick = {
                            runAndDismiss {
                                state.eventSink(MessageComposerEvent.PickAttachmentSource.FromGallery)
                            }
                        },
                    )
                    MenuSeparator(rim)
                    AttachmentRow(
                        label = stringResource(R.string.screen_room_attachment_source_files),
                        icon = CompoundIcons.Attachment(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = isVisible,
                        onClick = {
                            runAndDismiss {
                                state.eventSink(MessageComposerEvent.PickAttachmentSource.FromFiles)
                            }
                        },
                    )
                    if (state.canShareLocation) {
                        MenuSeparator(rim)
                        AttachmentRow(
                            label = stringResource(R.string.screen_room_attachment_source_location),
                            icon = CompoundIcons.LocationPin(),
                            labelColor = labelColor,
                            pressedFill = pressedFill,
                            enabled = isVisible,
                            onClick = {
                                runAndDismiss {
                                    state.eventSink(MessageComposerEvent.PickAttachmentSource.Location)
                                    onSendLocationClick()
                                }
                            },
                        )
                    }
                    MenuSeparator(rim)
                    AttachmentRow(
                        label = stringResource(R.string.screen_room_attachment_source_poll),
                        icon = CompoundIcons.Polls(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = isVisible,
                        onClick = {
                            runAndDismiss {
                                state.eventSink(MessageComposerEvent.PickAttachmentSource.Poll)
                                onCreatePollClick()
                            }
                        },
                    )
                    if (enableTextFormatting) {
                        MenuSeparator(rim)
                        AttachmentRow(
                            label = stringResource(R.string.screen_room_attachment_text_formatting),
                            icon = CompoundIcons.TextFormatting(),
                            labelColor = labelColor,
                            pressedFill = pressedFill,
                            enabled = isVisible,
                            onClick = {
                                runAndDismiss {
                                    state.eventSink(MessageComposerEvent.ToggleTextFormatting(enabled = true))
                                }
                            },
                        )
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val anchor = plusBoundsInWindow?.translate(-overlayOrigin)
        // Full-screen scrim from the phone edges (composer line can stay visible underneath).
        val scrimPlaceable = measurables[0].measure(Constraints.fixed(width, height))
        val panelWidth = MenuWidth.roundToPx().coerceAtMost(width - marginPx * 2)
        // verticalScroll requires a bounded maxHeight — unbounded measure crashes Compose.
        val maxPanelHeight = ((anchor?.top?.roundToInt() ?: height) - gapPx - marginPx)
            .coerceIn(1, (height * 0.7f).roundToInt().coerceAtLeast(1))
        val panel = measurables[2].measure(
            Constraints(
                minWidth = panelWidth,
                maxWidth = panelWidth,
                maxHeight = maxPanelHeight,
            ),
        )
        val shadowPlate = measurables[1].measure(Constraints.fixed(panel.width, panel.height))

        val maxX = (width - marginPx - panel.width).coerceAtLeast(marginPx)
        // Grow from the Plus (bottom-start of the panel toward the Plus on the left).
        val panelX = if (anchor != null) {
            anchor.left.roundToInt().coerceIn(marginPx, maxX)
        } else {
            marginPx
        }
        val panelY = if (anchor != null) {
            (anchor.top.roundToInt() - gapPx - panel.height).coerceAtLeast(marginPx)
        } else {
            (height - panel.height - marginPx).coerceAtLeast(marginPx)
        }

        val growth: androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit = {
            val p = progress.value
            alpha = (p * 2.5f).coerceIn(0f, 1f)
            transformOrigin = TransformOrigin(0f, 1f)
            val scale = lerp(0.3f, 1f, p)
            scaleX = scale
            scaleY = scale
            compositingStrategy = CompositingStrategy.Offscreen
        }

        layout(width, height) {
            scrimPlaceable.place(0, 0)
            shadowPlate.placeWithLayer(panelX, panelY, layerBlock = growth)
            panel.placeWithLayer(panelX, panelY, layerBlock = growth)
        }
    }
}

@Composable
private fun AttachmentRow(
    label: String,
    icon: ImageVector,
    labelColor: Color,
    pressedFill: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = labelColor,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = labelColor,
            style = ElementTheme.typography.fontBodyLgMedium.copy(fontSize = 16.sp),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MenuSeparator(rim: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(0.5.dp)
            .background(rim),
    )
}
