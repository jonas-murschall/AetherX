/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.roomdetailsedit.impl

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.element.android.compound.theme.ElementTheme
import io.element.android.libraries.designsystem.R as DesignsystemR
import io.element.android.libraries.designsystem.chatdesign.ChatDesignPicker
import io.element.android.libraries.designsystem.components.async.AsyncActionView
import io.element.android.libraries.designsystem.components.async.AsyncActionViewDefaults
import io.element.android.libraries.designsystem.components.avatar.AvatarData
import io.element.android.libraries.designsystem.components.avatar.AvatarSize
import io.element.android.libraries.designsystem.components.avatar.AvatarType
import io.element.android.libraries.designsystem.modifiers.clearFocusOnTap
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.PreviewsDayNight
import io.element.android.libraries.designsystem.theme.components.Button
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.designsystem.theme.components.TextField
import io.element.android.libraries.matrix.ui.components.AvatarActionBottomSheet
import io.element.android.libraries.matrix.ui.components.AvatarPickerState
import io.element.android.libraries.matrix.ui.components.AvatarPickerView
import io.element.android.libraries.permissions.api.PermissionsView
import io.element.android.libraries.ui.strings.CommonStrings
import kotlinx.coroutines.launch

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

/**
 * Floating edit sheet over the room profile.
 * Title scrolls with content (no sticky header line). Gesture-nav inset stays clear.
 */
@Composable
fun RoomDetailsEditView(
    state: RoomDetailsEditState,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val isAvatarActionsSheetVisible = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun onAvatarClick() {
        focusManager.clearFocus()
        isAvatarActionsSheetVisible.value = true
    }

    val progress = remember { Animatable(0f) }
    var dragDownPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 110.dp.toPx() }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            1f,
            animationSpec = spring(
                dampingRatio = 0.86f,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    fun animateDismiss(after: () -> Unit = onDone) {
        if (closing) return
        closing = true
        scope.launch {
            progress.animateTo(0f, animationSpec = tween(220))
            after()
        }
    }

    BackHandler {
        animateDismiss()
    }

    val scrim = Color.Black.copy(alpha = if (ElementTheme.isLightTheme) 0.30f else 0.48f)
    val sheetColor = if (ElementTheme.isLightTheme) {
        Color(0xFFF7F7F8)
    } else {
        ElementTheme.colors.bgCanvasDefault
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clearFocusOnTap(focusManager)
            .zIndex(20f),
    ) {
        // Scrim stops above the system gesture/nav inset so nothing paints there.
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                .background(scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { animateDismiss() },
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .fillMaxWidth()
                .height(maxHeight * 0.88f)
                .graphicsLayer {
                    val p = progress.value
                    alpha = p.coerceIn(0f, 1f)
                    translationY = (1f - p) * size.height + dragDownPx.coerceAtLeast(0f)
                }
                .shadow(20.dp, SheetShape, clip = false)
                .clip(SheetShape)
                .background(sheetColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Column(Modifier.fillMaxSize()) {
                EditSheetDragHandle(
                    onDrag = { amount ->
                        dragDownPx = (dragDownPx + amount).coerceAtLeast(0f)
                    },
                    onDragEnd = {
                        if (dragDownPx > dismissThresholdPx) {
                            animateDismiss()
                        } else {
                            dragDownPx = 0f
                        }
                    },
                )
                Box(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp),
                    ) {
                        Text(
                            text = stringResource(id = DesignsystemR.string.aether_room_edit_sheet_title),
                            style = ElementTheme.typography.fontHeadingSmMedium,
                            color = ElementTheme.colors.textPrimary,
                            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                        )
                        val avatarPickerState = remember(state.roomAvatarUrl, state.roomRawName) {
                            val size = if (state.isSpace) AvatarSize.EditSpaceDetails else AvatarSize.EditRoomDetails
                            val type = if (state.isSpace) AvatarType.Space() else AvatarType.Room()
                            AvatarPickerState.Selected(
                                avatarData = AvatarData(
                                    id = state.roomId.value,
                                    name = state.roomRawName,
                                    size = size,
                                    url = state.roomAvatarUrl,
                                ),
                                type = type,
                            )
                        }
                        AvatarPickerView(
                            state = avatarPickerState,
                            onClick = ::onAvatarClick,
                            enabled = state.canChangeAvatar,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        TextField(
                            label = stringResource(id = CommonStrings.common_name),
                            value = state.roomRawName,
                            placeholder = stringResource(CommonStrings.common_room_name_placeholder),
                            singleLine = true,
                            readOnly = !state.canChangeName,
                            onValueChange = { state.eventSink(RoomDetailsEditEvent.UpdateRoomName(it)) },
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TextField(
                            label = stringResource(CommonStrings.common_topic),
                            value = state.roomTopic,
                            placeholder = if (state.isSpace) {
                                stringResource(CommonStrings.common_space_topic_placeholder)
                            } else {
                                stringResource(CommonStrings.common_topic_placeholder)
                            },
                            maxLines = 6,
                            readOnly = !state.canChangeTopic,
                            onValueChange = { state.eventSink(RoomDetailsEditEvent.UpdateRoomTopic(it)) },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                            ),
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        ChatDesignPicker(
                            selectedThemeId = state.chatDesignThemeId,
                            onSelect = { state.eventSink(RoomDetailsEditEvent.SetChatDesign(it)) },
                            onPickCustomImage = { state.eventSink(RoomDetailsEditEvent.PickCustomChatBackground) },
                            onClearCustomImage = { state.eventSink(RoomDetailsEditEvent.ClearCustomChatBackground) },
                            customBackgroundUri = state.chatDesignCustomUri,
                        )
                        Spacer(modifier = Modifier.height(96.dp))
                    }

                    Button(
                        text = stringResource(DesignsystemR.string.aether_room_edit_sheet_save),
                        enabled = state.saveButtonEnabled || state.chatDesignDirty,
                        onClick = {
                            focusManager.clearFocus()
                            state.eventSink(RoomDetailsEditEvent.Save)
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .shadow(10.dp, RoundedCornerShape(28.dp), clip = false),
                    )
                }
            }
        }
    }

    AvatarActionBottomSheet(
        actions = state.avatarActions,
        isVisible = isAvatarActionsSheetVisible.value,
        onDismiss = { isAvatarActionsSheetVisible.value = false },
        onSelectAction = { state.eventSink(RoomDetailsEditEvent.HandleAvatarAction(it)) }
    )
    AsyncActionView(
        async = state.saveAction,
        progressDialog = {
            AsyncActionViewDefaults.ProgressDialog(
                progressText = stringResource(R.string.screen_room_details_updating_room),
            )
        },
        confirmationDialog = {},
        onSuccess = { animateDismiss(onDone) },
        errorMessage = { stringResource(R.string.screen_room_details_edition_error) },
        onErrorDismiss = { state.eventSink(RoomDetailsEditEvent.CloseDialog) }
    )

    PermissionsView(
        state = state.cameraPermissionState,
    )
}

@Composable
private fun EditSheetDragHandle(
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
) {
    val handleColor = if (ElementTheme.isLightTheme) {
        Color(0xFF9A9A9E)
    } else {
        Color.White.copy(alpha = 0.48f)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .pointerInputDrag(onDrag, onDragEnd),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .padding(top = 4.dp)
                .height(5.dp)
                .fillMaxWidth(fraction = 0.12f)
                .clip(RoundedCornerShape(50))
                .background(handleColor),
        )
    }
}

private fun Modifier.pointerInputDrag(
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
): Modifier = pointerInput(Unit) {
    detectVerticalDragGestures(
        onVerticalDrag = { _, dragAmount -> onDrag(dragAmount) },
        onDragEnd = onDragEnd,
        onDragCancel = onDragEnd,
    )
}

@PreviewsDayNight
@Composable
internal fun RoomDetailsEditViewPreview(@PreviewParameter(RoomDetailsEditStatePreviewParam::class) state: RoomDetailsEditState) = ElementPreview {
    RoomDetailsEditView(
        state = state,
        onDone = {},
    )
}
