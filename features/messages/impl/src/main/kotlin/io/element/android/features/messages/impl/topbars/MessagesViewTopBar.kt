/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.messages.impl.topbars

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.features.messages.impl.SharedHistoryIcon
import io.element.android.features.messages.impl.glass.AetherChatGlassChip
import io.element.android.features.messages.impl.glass.ChatGlassChipHeight
import io.element.android.features.roomcall.api.RoomCallState
import io.element.android.features.roomcall.api.aStandByCallState
import io.element.android.features.roomcall.api.anOngoingCallState
import io.element.android.libraries.designsystem.components.avatar.Avatar
import io.element.android.libraries.designsystem.components.avatar.AvatarData
import io.element.android.libraries.designsystem.components.avatar.AvatarSize
import io.element.android.libraries.designsystem.components.avatar.AvatarType
import io.element.android.libraries.designsystem.components.avatar.anAvatarData
import io.element.android.libraries.designsystem.components.button.BackButton
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.PreviewsDayNight
import io.element.android.libraries.designsystem.preview.ROOM_NAME
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.IconButton
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.matrix.api.encryption.identity.IdentityState
import io.element.android.libraries.matrix.api.user.DisplayedStatus
import io.element.android.libraries.matrix.ui.components.DisplayNameWithStatus
import io.element.android.libraries.matrix.ui.components.aMatrixUserList
import io.element.android.libraries.matrix.ui.model.getAvatarData
import io.element.android.libraries.ui.strings.CommonStrings
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * Chat top chrome: always-on glass chips (Back, room name, call icons), matching the home nav bar.
 */
@Composable
internal fun MessagesViewTopBar(
    roomName: String?,
    roomAvatar: AvatarData,
    isTombstoned: Boolean,
    heroes: ImmutableList<AvatarData>,
    dmUserIdentityState: IdentityState?,
    sharedHistoryIcon: SharedHistoryIcon,
    dmUserStatus: DisplayedStatus?,
    roomCallState: RoomCallState,
    displayThreads: Boolean,
    liquidGlass: Boolean,
    onRoomDetailsClick: () -> Unit,
    onBackClick: () -> Unit,
    onJoinCallClick: (isAudioCall: Boolean) -> Unit,
    onThreadsListClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** When false, all chips except Back animate out. */
    chromeVisible: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues())
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AetherChatGlassChip(liquid = liquidGlass) {
            BackButton(onClick = onBackClick)
        }
        AnimatedVisibility(
            visible = chromeVisible,
            modifier = Modifier.weight(1f),
            enter = fadeIn(tween(240)) + slideInHorizontally(tween(260)) { -it / 4 },
            exit = fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 4 },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AetherChatGlassChip(
                    liquid = liquidGlass,
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = ChatGlassChipHeight)
                            .clickable(onClick = onRoomDetailsClick)
                            .padding(start = 4.dp, end = 12.dp)
                            .semantics { heading() },
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RoomAvatarAndNameRow(
                            roomName = roomName,
                            roomAvatar = roomAvatar,
                            isTombstoned = isTombstoned,
                            heroes = heroes,
                            dmUserStatus = dmUserStatus,
                            modifier = Modifier.weight(1f),
                        )
                        val iconModifier = Modifier.size(16.dp)
                        when (dmUserIdentityState) {
                            IdentityState.Verified -> {
                                Icon(
                                    modifier = iconModifier,
                                    imageVector = CompoundIcons.Verified(),
                                    tint = ElementTheme.colors.iconSuccessPrimary,
                                    contentDescription = null,
                                )
                            }
                            IdentityState.VerificationViolation -> {
                                Icon(
                                    modifier = iconModifier,
                                    imageVector = CompoundIcons.ErrorSolid(),
                                    tint = ElementTheme.colors.iconCriticalPrimary,
                                    contentDescription = null,
                                )
                            }
                            else -> Unit
                        }
                        when (sharedHistoryIcon) {
                            SharedHistoryIcon.NONE -> Unit
                            SharedHistoryIcon.SHARED -> Icon(
                                modifier = iconModifier,
                                imageVector = CompoundIcons.History(),
                                tint = ElementTheme.colors.iconInfoPrimary,
                                contentDescription = stringResource(CommonStrings.common_shared_history),
                            )
                            SharedHistoryIcon.WORLD_READABLE -> Icon(
                                modifier = iconModifier,
                                imageVector = CompoundIcons.UserProfileSolid(),
                                tint = ElementTheme.colors.iconInfoPrimary,
                                contentDescription = stringResource(CommonStrings.common_world_readable_history),
                            )
                        }
                    }
                }
                if (displayThreads) {
                    AetherChatGlassChip(liquid = liquidGlass) {
                        IconButton(onClick = onThreadsListClick) {
                            Icon(
                                imageVector = CompoundIcons.ThreadsSolid(),
                                contentDescription = stringResource(CommonStrings.common_threads),
                            )
                        }
                    }
                }
                CallGlassActions(
                    roomCallState = roomCallState,
                    liquidGlass = liquidGlass,
                    onJoinCallClick = onJoinCallClick,
                )
            }
        }
    }
}

@Composable
private fun CallGlassActions(
    roomCallState: RoomCallState,
    liquidGlass: Boolean,
    onJoinCallClick: (isAudioCall: Boolean) -> Unit,
) {
    when (roomCallState) {
        RoomCallState.Unavailable -> Unit
        is RoomCallState.StandBy -> {
            AetherChatGlassChip(liquid = liquidGlass) {
                IconButton(
                    onClick = { onJoinCallClick(true) },
                    enabled = roomCallState.canStartCall,
                ) {
                    Icon(
                        imageVector = CompoundIcons.VoiceCallSolid(),
                        contentDescription = stringResource(CommonStrings.a11y_start_voice_call),
                    )
                }
            }
            AetherChatGlassChip(liquid = liquidGlass) {
                IconButton(
                    onClick = { onJoinCallClick(false) },
                    enabled = roomCallState.canStartCall,
                ) {
                    Icon(
                        imageVector = CompoundIcons.VideoCallSolid(),
                        contentDescription = stringResource(CommonStrings.a11y_start_call),
                    )
                }
            }
        }
        is RoomCallState.OnGoing -> {
            if (!roomCallState.isUserLocallyInTheCall) {
                AetherChatGlassChip(liquid = liquidGlass) {
                    Button(
                        onClick = { onJoinCallClick(roomCallState.isAudioCall) },
                        colors = ButtonDefaults.buttonColors(
                            contentColor = ElementTheme.colors.bgCanvasDefault,
                            containerColor = ElementTheme.colors.iconAccentTertiary,
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.heightIn(min = 36.dp),
                        enabled = roomCallState.canJoinCall,
                    ) {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            imageVector = if (roomCallState.isAudioCall) {
                                CompoundIcons.VoiceCallSolid()
                            } else {
                                CompoundIcons.VideoCallSolid()
                            },
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(CommonStrings.action_join),
                            style = ElementTheme.typography.fontBodyMdMedium,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomAvatarAndNameRow(
    roomName: String?,
    roomAvatar: AvatarData,
    heroes: ImmutableList<AvatarData>,
    isTombstoned: Boolean,
    dmUserStatus: DisplayedStatus?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(
            avatarData = roomAvatar,
            avatarType = AvatarType.Room(
                heroes = heroes,
                isTombstoned = isTombstoned,
            ),
        )
        DisplayNameWithStatus(
            name = roomName ?: stringResource(CommonStrings.common_no_room_name),
            status = dmUserStatus,
            modifier = Modifier
                .padding(start = 8.dp)
                .weight(1f),
            style = ElementTheme.typography.fontBodyLgMedium,
            nameColor = ElementTheme.colors.textPrimary,
            nameFontStyle = FontStyle.Italic.takeIf { roomName == null },
        )
    }
}

@PreviewsDayNight
@Composable
internal fun MessagesViewTopBarPreview() = ElementPreview {
    @Composable
    fun AMessagesViewTopBar(
        roomName: String? = ROOM_NAME,
        roomAvatar: AvatarData = anAvatarData(
            name = ROOM_NAME,
            size = AvatarSize.TimelineRoom,
        ),
        isTombstoned: Boolean = false,
        heroes: ImmutableList<AvatarData> = persistentListOf(),
        roomCallState: RoomCallState = aStandByCallState(),
        dmUserIdentityState: IdentityState? = null,
        sharedHistoryIcon: SharedHistoryIcon = SharedHistoryIcon.NONE,
        dmUserStatus: DisplayedStatus? = null,
        displayThreads: Boolean = false,
    ) = MessagesViewTopBar(
        roomName = roomName,
        roomAvatar = roomAvatar,
        isTombstoned = isTombstoned,
        heroes = heroes,
        dmUserIdentityState = dmUserIdentityState,
        sharedHistoryIcon = sharedHistoryIcon,
        dmUserStatus = dmUserStatus,
        roomCallState = roomCallState,
        displayThreads = displayThreads,
        liquidGlass = false,
        onRoomDetailsClick = {},
        onBackClick = {},
        onJoinCallClick = {},
        onThreadsListClick = {},
    )

    Box {
        AMessagesViewTopBar()
        AMessagesViewTopBar(roomCallState = aStandByCallState(canStartCall = false))
        AMessagesViewTopBar(roomCallState = anOngoingCallState())
        AMessagesViewTopBar(
            roomName = "A very long room name that should ellipsize gracefully",
            heroes = aMatrixUserList().map { it.getAvatarData(AvatarSize.TimelineRoom) }.toImmutableList(),
        )
        AMessagesViewTopBar(roomName = null)
    }
}
