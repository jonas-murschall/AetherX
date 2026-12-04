/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.roomdetails.impl

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled
import io.element.android.libraries.aetherglass.backdrop.backdrops.CaptureGlassMenuSnapshot
import io.element.android.libraries.aetherglass.backdrop.backdrops.layerBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.rememberLayerBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.rememberSnapshotBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.snapshotBackdropSource
import io.element.android.libraries.aetherglass.glass.AetherGlassNavChip
import io.element.android.libraries.aetherglass.glass.AetherGlassPopupMenu
import io.element.android.libraries.aetherglass.glass.AetherGlassPopupMenuItem
import io.element.android.libraries.aetherglass.glass.AetherTopEdgeBlur
import io.element.android.libraries.aetherglass.glass.GlassNavChipHeight
import io.element.android.libraries.aetherglass.glass.LocalAppBackdrop
import io.element.android.libraries.aetherglass.glass.LocalGlassMenuBackdrop
import io.element.android.libraries.aetherglass.glass.isGlassSupported
import io.element.android.libraries.designsystem.chatdesign.ChatDesignPicker
import io.element.android.libraries.designsystem.chatdesign.LocalChatCustomBackgroundUri
import im.vector.app.features.analytics.plan.Interaction
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.features.roomcall.api.hasPermissionToJoin
import io.element.android.features.userprofile.api.UserProfileState
import io.element.android.features.userprofile.api.UserProfileVerificationState
import io.element.android.features.userprofile.shared.blockuser.BlockUserDialogs
import io.element.android.features.userprofile.shared.blockuser.BlockUserSection
import io.element.android.libraries.architecture.coverage.ExcludeFromCoverage
import io.element.android.libraries.designsystem.atomic.atoms.MatrixBadgeAtom
import io.element.android.libraries.designsystem.atomic.molecules.MatrixBadgeRowMolecule
import io.element.android.libraries.designsystem.components.ClickableLinkText
import io.element.android.libraries.designsystem.components.avatar.Avatar
import io.element.android.libraries.designsystem.components.avatar.AvatarData
import io.element.android.libraries.designsystem.components.avatar.AvatarSize
import io.element.android.libraries.designsystem.components.avatar.AvatarType
import io.element.android.libraries.designsystem.components.button.BackButton
import io.element.android.libraries.designsystem.components.button.MainActionButton
import io.element.android.libraries.designsystem.components.list.ListItemContent
import io.element.android.libraries.designsystem.components.preferences.PreferenceSwitch
import io.element.android.libraries.designsystem.theme.components.ListSectionHeader
import io.element.android.libraries.designsystem.modifiers.niceClickable
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.ElementPreviewDark
import io.element.android.libraries.designsystem.preview.ElementPreviewLight
import io.element.android.libraries.designsystem.preview.PreviewWithExtraLargeHeight
import io.element.android.libraries.designsystem.theme.components.CircularProgressIndicator
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.IconButton
import io.element.android.libraries.designsystem.theme.components.IconSource
import io.element.android.libraries.designsystem.theme.components.ListItem
import io.element.android.libraries.designsystem.theme.components.ListItemStyle
import io.element.android.libraries.designsystem.theme.components.Scaffold
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.designsystem.utils.lazyColumnContentPadding
import io.element.android.libraries.designsystem.utils.snackbar.SnackbarHost
import io.element.android.libraries.designsystem.utils.snackbar.rememberSnackbarHostState
import io.element.android.libraries.matrix.api.core.RoomAlias
import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.matrix.api.core.UserId
import io.element.android.libraries.matrix.api.notification.CallIntent
import io.element.android.libraries.matrix.api.room.RoomMember
import io.element.android.libraries.matrix.api.room.RoomNotificationMode
import io.element.android.libraries.matrix.api.room.getBestName
import io.element.android.libraries.matrix.api.user.MatrixUser
import io.element.android.libraries.matrix.ui.model.getAvatarData
import io.element.android.libraries.matrix.ui.model.toText
import io.element.android.libraries.testtags.TestTags
import io.element.android.libraries.testtags.testTag
import io.element.android.libraries.ui.strings.CommonStrings
import io.element.android.services.analytics.compose.LocalAnalyticsService
import io.element.android.services.analyticsproviders.api.trackers.captureInteraction
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

/**
 * Ref: https://www.figma.com/design/pDlJZGBsri47FNTXMnEdXB/Compound-Android-Templates?node-id=21-120385
 */
@Composable
fun RoomDetailsView(
    state: RoomDetailsState,
    goBack: () -> Unit,
    onActionClick: (RoomDetailsAction) -> Unit,
    onShareRoom: () -> Unit,
    openRoomMemberList: () -> Unit,
    openRoomNotificationSettings: () -> Unit,
    invitePeople: () -> Unit,
    openAvatarPreview: (name: String, url: String) -> Unit,
    openPollHistory: () -> Unit,
    openMediaGallery: () -> Unit,
    openAdminSettings: () -> Unit,
    onJoinCallClick: (CallIntent) -> Unit,
    onPinnedMessagesClick: () -> Unit,
    onKnockRequestsClick: () -> Unit,
    onSecurityAndPrivacyClick: () -> Unit,
    onProfileClick: (UserId) -> Unit,
    onReportRoomClick: () -> Unit,
    onPickCustomChatBackground: () -> Unit = {},
    onClearCustomChatBackground: () -> Unit = {},
    modifier: Modifier = Modifier,
    leaveRoomView: @Composable () -> Unit,
) {
    val snackbarHostState = rememberSnackbarHostState(snackbarMessage = state.snackbarMessage)
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val collapseRangePx = with(density) { 56.dp.toPx() }.coerceAtLeast(1f)
    val chromeProgress by remember {
        derivedStateOf {
            FastOutSlowInEasing.transform(
                (scrollState.value / collapseRangePx).coerceIn(0f, 1f),
            )
        }
    }
    val canvasColor = ElementTheme.colors.bgCanvasDefault
    val paintBackdrop: ContentDrawScope.() -> Unit = remember(canvasColor) {
        {
            drawRect(canvasColor)
            drawContent()
        }
    }
    val appBackdrop = rememberLayerBackdrop(onDraw = paintBackdrop)
    val menuSnapshot = rememberSnapshotBackdrop()
    val recordBackdrop = isGlassSupported()
    val liquid = state.roomProfilesLiquidGlassEnabled
    var showOverflowMenu by remember { mutableStateOf(false) }
    var overflowAnchorInWindow by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    CaptureGlassMenuSnapshot(snapshot = menuSnapshot, active = showOverflowMenu)

    CompositionLocalProvider(
        LocalAppBackdrop provides appBackdrop,
        LocalGlassMenuBackdrop provides menuSnapshot,
        LocalLiquidGlassEnabled provides liquid,
        LocalChatCustomBackgroundUri provides state.chatDesignCustomUri,
    ) {
    // Overlay chrome (like chat): no Scaffold topBar surface — that was drawing a white
    // strip under the two glass cards when containerColor was Transparent.
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {},
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = canvasColor,
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding),
        ) {
        // Viewport-sized record layer so menu glass samples the real on-screen page
        // (not the full scroll content height). Glass chips / overflow stay outside.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (recordBackdrop) Modifier.layerBackdrop(appBackdrop) else Modifier)
                .then(if (recordBackdrop) Modifier.snapshotBackdropSource(menuSnapshot) else Modifier),
        ) {
        // Do NOT use fillMaxSize() with verticalScroll — unbounded maxHeight → crash on open.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(top = GlassNavChipHeight + 12.dp)
                .padding(lazyColumnContentPadding)
        ) {
            leaveRoomView()

            when (state.roomType) {
                RoomDetailsType.Room -> {
                    RoomHeaderSection(
                        avatarUrl = state.roomAvatarUrl,
                        roomId = state.roomId,
                        roomName = state.roomName,
                        roomAlias = state.roomAlias,
                        heroes = state.heroes,
                        isTombstoned = state.isTombstoned,
                        openAvatarPreview = { avatarUrl ->
                            openAvatarPreview(state.roomName, avatarUrl)
                        },
                        onSubtitleClick = { subtitle ->
                            state.eventSink(RoomDetailsEvent.CopyToClipboard(subtitle))
                        }
                    )
                }
                is RoomDetailsType.Dm -> {
                    DmHeaderSection(
                        otherMember = state.roomType.otherMember,
                        roomName = state.roomName,
                        isTombstoned = state.isTombstoned,
                        openAvatarPreview = { name, avatarUrl ->
                            openAvatarPreview(name, avatarUrl)
                        },
                        onSubtitleClick = { subtitle ->
                            state.eventSink(RoomDetailsEvent.CopyToClipboard(subtitle))
                        }
                    )
                }
            }
            BadgeList(
                roomBadge = state.roomBadges,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.height(32.dp))
            MainActionsSection(
                state = state,
                onShareRoom = onShareRoom,
                onInvitePeople = invitePeople,
                onCall = onJoinCallClick,
            )
            Spacer(Modifier.height(12.dp))

            RoomDetailsSection(
                title = stringResource(R.string.aether_room_profile_section_design),
            ) {
                ChatDesignPicker(
                    selectedThemeId = state.chatDesignThemeId,
                    onSelect = { themeId ->
                        state.eventSink(RoomDetailsEvent.SetChatDesign(themeId))
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    onPickCustomImage = onPickCustomChatBackground,
                    onClearCustomImage = onClearCustomChatBackground,
                    customBackgroundUri = state.chatDesignCustomUri,
                )
            }

            if (state.roomTopic !is RoomTopicState.Hidden) {
                TopicSection(
                    roomTopic = state.roomTopic,
                    onActionClick = onActionClick,
                )
            }

            RoomDetailsSection {
                if (state.hasNewContent) {
                    ListItem(
                        content = {
                            Text(
                                text = stringResource(id = R.string.screen_roomlist_mark_as_read),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        },
                        onClick = {
                            state.eventSink(RoomDetailsEvent.MarkAsRead)
                        },
                        leadingContent = ListItemContent.Icon(
                            iconSource = IconSource.Vector(CompoundIcons.MarkAsRead())
                        ),
                        trailingContent = ListItemContent.Custom {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ElementTheme.colors.iconAccentPrimary)
                            )
                        },
                    )
                } else {
                    ListItem(
                        content = {
                            Text(
                                text = stringResource(id = R.string.screen_roomlist_mark_as_unread),
                            )
                        },
                        onClick = {
                            state.eventSink(RoomDetailsEvent.MarkAsUnread)
                        },
                        leadingContent = ListItemContent.Icon(
                            iconSource = IconSource.Vector(CompoundIcons.MarkAsUnread())
                        ),
                    )
                }
            }
            // Room content
            RoomDetailsSection {
                MediaGalleryItem(
                    onClick = openMediaGallery
                )
                PinnedMessagesItem(
                    pinnedMessagesCount = state.pinnedMessagesCount,
                    onPinnedMessagesClick = onPinnedMessagesClick
                )
                PollsItem(
                    openPollHistory = openPollHistory
                )
            }
            when (state.roomType) {
                is RoomDetailsType.Room -> {
                    RoomDetailsSection {
                        MembersItem(
                            memberCount = state.memberCount,
                            hasVerificationViolations = state.hasMemberVerificationViolations,
                            openRoomMemberList = openRoomMemberList,
                        )
                        if (state.canShowKnockRequests) {
                            KnockRequestsItem(
                                knockRequestsCount = state.knockRequestsCount,
                                onKnockRequestsClick = onKnockRequestsClick
                            )
                        }
                        if (state.displayRolesAndPermissionsSettings) {
                            ListItem(
                                content = { Text(stringResource(R.string.screen_room_details_roles_and_permissions)) },
                                leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Admin())),
                                onClick = openAdminSettings,
                            )
                        }
                    }
                }
                is RoomDetailsType.Dm -> {
                    if (state.canInvite) {
                        // Note: for rooms the invite action is a Main action
                        RoomDetailsSection {
                            InviteItem(onClick = invitePeople)
                        }
                    }
                    state.dmOtherMemberDetailsState?.let { dmMemberDetails ->
                        RoomDetailsSection {
                            ProfileItem(
                                verificationState = dmMemberDetails.verificationState,
                                onClick = { onProfileClick(dmMemberDetails.userId) }
                            )
                        }
                    }
                }
            }
            RoomDetailsSection {
                if (state.roomNotificationSettings != null) {
                    NotificationItem(
                        isDefaultMode = state.roomNotificationSettings.isDefault,
                        openRoomNotificationSettings = openRoomNotificationSettings
                    )
                }
                FavoriteItem(
                    isFavorite = state.isFavorite,
                    onFavoriteChanges = {
                        state.eventSink(RoomDetailsEvent.SetFavorite(it))
                    }
                )
                if (state.canShowSecurityAndPrivacy && state.roomType is RoomDetailsType.Room) {
                    SecurityAndPrivacyItem(
                        onClick = onSecurityAndPrivacyClick
                    )
                }
            }
            if (state.isEncrypted) {
                RoomDetailsSection(
                    title = stringResource(R.string.screen_room_details_security_title)
                ) {
                    ListItem(
                        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Lock())),
                        content = {
                            Text(stringResource(id = R.string.screen_room_details_encryption_enabled_title))
                        },
                        supportingContent = {
                            Text(stringResource(id = R.string.screen_room_details_encryption_enabled_subtitle))
                        },
                    )
                }
            }
            OtherActionsSection(
                dmOtherMemberDetailsState = state.dmOtherMemberDetailsState,
                canReportRoom = state.canReportRoom,
                onReportRoomClick = onReportRoomClick,
                onLeaveRoomClick = { state.eventSink(RoomDetailsEvent.LeaveRoom(needsConfirmation = true)) }
            )
            if (state.showDebugInfo) {
                DebugInfoSection(
                    roomId = state.roomId,
                    roomVersion = state.roomVersion,
                    onCopyRoomIdClick = { state.eventSink(RoomDetailsEvent.CopyRoomId) },
                )
            }
        }
        } // viewport record Box
        AetherTopEdgeBlur(
            modifier = Modifier.align(Alignment.TopCenter),
            liquid = liquid,
        )
        RoomDetailsTopBar(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .statusBarsPadding()
                .zIndex(1f),
            goBack = goBack,
            showEdit = state.canEdit,
            liquid = liquid,
            chromeProgress = chromeProgress,
            overflowExpanded = showOverflowMenu,
            onOverflowExpandedChange = { showOverflowMenu = it },
            onOverflowAnchorInWindow = { overflowAnchorInWindow = it },
        )
        // Full-screen overlay; panel anchors below the overflow chip (stays fully on-screen).
        AetherGlassPopupMenu(
            expanded = showOverflowMenu,
            onDismissRequest = { showOverflowMenu = false },
            liquid = liquid,
            anchorBoundsInWindow = overflowAnchorInWindow,
        ) {
            AetherGlassPopupMenuItem(
                text = stringResource(id = CommonStrings.action_edit),
                onClick = {
                    showOverflowMenu = false
                    onActionClick(RoomDetailsAction.Edit)
                },
            )
        }
        }
    }
    } // CompositionLocalProvider
}

@Composable
private fun KnockRequestsItem(knockRequestsCount: Int?, onKnockRequestsClick: () -> Unit) {
    ListItem(
        content = { Text(stringResource(R.string.screen_room_details_requests_to_join_title)) },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.AskToJoin())),
        trailingContent = if (knockRequestsCount == null || knockRequestsCount == 0) {
            null
        } else {
            ListItemContent.Counter(knockRequestsCount)
        },
        onClick = onKnockRequestsClick,
    )
}

@Composable
private fun RoomDetailsTopBar(
    goBack: () -> Unit,
    showEdit: Boolean,
    liquid: Boolean,
    chromeProgress: Float,
    overflowExpanded: Boolean,
    onOverflowExpandedChange: (Boolean) -> Unit,
    onOverflowAnchorInWindow: (androidx.compose.ui.geometry.Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AetherGlassNavChip(
            liquid = liquid,
            chromeProgress = chromeProgress,
        ) {
            BackButton(onClick = goBack)
        }
        Spacer(Modifier.weight(1f))
        if (showEdit) {
            AetherGlassNavChip(
                liquid = liquid,
                chromeProgress = chromeProgress,
                modifier = Modifier.onGloballyPositioned { coords ->
                    val pos = coords.positionInWindow()
                    onOverflowAnchorInWindow(
                        androidx.compose.ui.geometry.Rect(
                            left = pos.x,
                            top = pos.y,
                            right = pos.x + coords.size.width,
                            bottom = pos.y + coords.size.height,
                        ),
                    )
                },
            ) {
                IconButton(onClick = { onOverflowExpandedChange(!overflowExpanded) }) {
                    Icon(CompoundIcons.OverflowVertical(), stringResource(id = CommonStrings.a11y_user_menu))
                }
            }
        }
    }
}

@Composable
private fun MainActionsSection(
    state: RoomDetailsState,
    onShareRoom: () -> Unit,
    onInvitePeople: () -> Unit,
    onCall: (callIntent: CallIntent) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        state.roomNotificationSettings?.let { roomNotificationSettings ->
            if (roomNotificationSettings.mode == RoomNotificationMode.MUTE) {
                MainActionButton(
                    title = stringResource(CommonStrings.common_unmute),
                    imageVector = CompoundIcons.NotificationsOff(),
                    onClick = {
                        state.eventSink(RoomDetailsEvent.UnmuteNotification)
                    },
                )
            } else {
                MainActionButton(
                    title = stringResource(CommonStrings.common_mute),
                    imageVector = CompoundIcons.Notifications(),
                    onClick = {
                        state.eventSink(RoomDetailsEvent.MuteNotification)
                    },
                )
            }
        }
        if (state.roomCallState.hasPermissionToJoin()) {
            // TODO Improve the view depending on all the cases here?
            if (state.roomType is RoomDetailsType.Dm) {
                // As per design, only show voice call in DM
                MainActionButton(
                    title = stringResource(CommonStrings.action_call),
                    imageVector = CompoundIcons.VoiceCall(),
                    onClick = { onCall(CallIntent.AUDIO) },
                )
            }

            MainActionButton(
                title = stringResource(CommonStrings.common_video),
                imageVector = CompoundIcons.VideoCall(),
                onClick = { onCall(CallIntent.VIDEO) },
            )
        }
        if (state.canInvite && state.roomType !is RoomDetailsType.Dm) {
            MainActionButton(
                title = stringResource(CommonStrings.action_invite),
                imageVector = CompoundIcons.UserAdd(),
                onClick = onInvitePeople,
            )
        }
        if (state.roomType is RoomDetailsType.Room) {
            // Share CTA should be hidden for DMs
            MainActionButton(
                title = stringResource(CommonStrings.action_share),
                imageVector = CompoundIcons.ShareAndroid(),
                onClick = onShareRoom
            )
        }
    }
}

@Composable
private fun RoomHeaderSection(
    avatarUrl: String?,
    roomId: RoomId,
    roomName: String,
    roomAlias: RoomAlias?,
    heroes: ImmutableList<MatrixUser>,
    isTombstoned: Boolean,
    openAvatarPreview: (url: String) -> Unit,
    onSubtitleClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(ElementTheme.colors.bgSubtleSecondary)
                .border(
                    1.dp,
                    if (ElementTheme.isLightTheme) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.10f),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Avatar(
                avatarData = AvatarData(roomId.value, roomName, avatarUrl, AvatarSize.RoomDetailsHeader),
                avatarType = AvatarType.Room(
                    heroes = heroes.map { user ->
                        user.getAvatarData(size = AvatarSize.RoomDetailsHeader)
                    }.toImmutableList(),
                    isTombstoned = isTombstoned,
                ),
                contentDescription = stringResource(CommonStrings.a11y_room_avatar),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = null,
                        indication = ripple(focusRingShape = CircleShape),
                        enabled = avatarUrl != null,
                        onClickLabel = stringResource(CommonStrings.action_view),
                    ) {
                        openAvatarPreview(avatarUrl!!)
                    }
                    .testTag(TestTags.roomDetailAvatar)
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = roomName,
            style = ElementTheme.typography.fontHeadingLgBold,
            color = ElementTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )
        if (roomAlias != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                modifier = Modifier.niceClickable { onSubtitleClick(roomAlias.value) },
                text = roomAlias.value,
                style = ElementTheme.typography.fontBodyLgRegular,
                color = ElementTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun DmHeaderSection(
    otherMember: RoomMember,
    roomName: String,
    isTombstoned: Boolean,
    openAvatarPreview: (name: String, url: String) -> Unit,
    onSubtitleClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Avatar(
            avatarData = AvatarData(otherMember.userId.value, roomName, otherMember.avatarUrl, AvatarSize.RoomDetailsHeader),
            avatarType = AvatarType.Room(
                heroes = persistentListOf(
                    otherMember.getAvatarData(size = AvatarSize.RoomDetailsHeader)
                ),
                isTombstoned = isTombstoned,
            ),
            contentDescription = stringResource(CommonStrings.a11y_room_avatar),
            modifier = Modifier
                .clip(CircleShape)
                .clickable(
                    interactionSource = null,
                    indication = ripple(focusRingShape = CircleShape),
                    enabled = otherMember.avatarUrl != null,
                    onClickLabel = stringResource(CommonStrings.action_view),
                ) {
                    openAvatarPreview(otherMember.getBestName(), otherMember.avatarUrl!!)
                }
                .testTag(TestTags.roomDetailAvatar)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = roomName,
            style = ElementTheme.typography.fontHeadingLgBold,
            textAlign = TextAlign.Center,
        )
        val userStatus = otherMember.displayedStatus?.toText()
        if (userStatus != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = userStatus,
                style = ElementTheme.typography.fontBodyLgMedium,
                maxLines = 1,
                color = ElementTheme.colors.textSecondary,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            modifier = Modifier.niceClickable { onSubtitleClick(otherMember.userId.value) },
            text = otherMember.userId.value,
            style = ElementTheme.typography.fontBodyLgRegular,
            color = ElementTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun BadgeList(
    roomBadge: ImmutableList<RoomBadge>,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        if (roomBadge.isNotEmpty()) {
            MatrixBadgeRowMolecule(
                data = roomBadge.map {
                    it.toMatrixBadgeData()
                }.toImmutableList(),
            )
        }
    }
}

@Composable
private fun RoomBadge.toMatrixBadgeData(): MatrixBadgeAtom.MatrixBadgeData {
    return when (this) {
        RoomBadge.ENCRYPTED -> {
            MatrixBadgeAtom.MatrixBadgeData(
                text = stringResource(R.string.screen_room_details_badge_encrypted),
                icon = CompoundIcons.LockSolid(),
                type = MatrixBadgeAtom.Type.Positive,
            )
        }
        RoomBadge.NOT_ENCRYPTED -> {
            MatrixBadgeAtom.MatrixBadgeData(
                text = stringResource(R.string.screen_room_details_badge_not_encrypted),
                icon = CompoundIcons.LockOff(),
                type = MatrixBadgeAtom.Type.Info,
            )
        }
        RoomBadge.PUBLIC -> {
            MatrixBadgeAtom.MatrixBadgeData(
                text = stringResource(R.string.screen_room_details_badge_public),
                icon = CompoundIcons.Public(),
                type = MatrixBadgeAtom.Type.Info,
            )
        }
        RoomBadge.SHARED_HISTORY_HIDDEN -> {
            MatrixBadgeAtom.MatrixBadgeData(
                text = stringResource(R.string.crypto_history_sharing_room_info_hidden_badge_content),
                icon = CompoundIcons.VisibilityOff(),
                type = MatrixBadgeAtom.Type.Info
            )
        }
        RoomBadge.SHARED_HISTORY_SHARED -> {
            MatrixBadgeAtom.MatrixBadgeData(
                text = stringResource(R.string.crypto_history_sharing_room_info_shared_badge_content),
                icon = CompoundIcons.History(),
                type = MatrixBadgeAtom.Type.Info
            )
        }
        RoomBadge.SHARED_HISTORY_WORLD_READABLE -> {
            MatrixBadgeAtom.MatrixBadgeData(
                text = stringResource(R.string.crypto_history_sharing_room_info_world_readable_badge_content),
                icon = CompoundIcons.UserProfileSolid(),
                type = MatrixBadgeAtom.Type.Info
            )
        }
    }
}

/**
 * Floating inset card sections — Settings / glass-adjacent chrome for the room profile.
 * Intentionally not M3 Expressive: Aether X already commits to Yuno liquid-glass capsules;
 * Expressive motion/shapes would fork the visual language. Glass style is extended instead.
 */
@Composable
private fun RoomDetailsSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    @Suppress("UNUSED_PARAMETER") showTopDivider: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val isLight = ElementTheme.isLightTheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(shape)
            .background(ElementTheme.colors.bgSubtleSecondary)
            .border(
                width = 1.dp,
                color = if (isLight) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f),
                shape = shape,
            )
            .padding(vertical = 4.dp),
    ) {
        if (title != null) {
            ListSectionHeader(
                title = title,
                hasDivider = false,
            )
        }
        content()
    }
}

@Composable
private fun TopicSection(
    roomTopic: RoomTopicState,
    onActionClick: (RoomDetailsAction) -> Unit,
) {
    RoomDetailsSection(
        title = stringResource(CommonStrings.common_topic),
        showTopDivider = false,
    ) {
        if (roomTopic is RoomTopicState.CanAddTopic) {
            ListItem(
                leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Plus())),
                content = {
                    Text(stringResource(id = R.string.screen_room_details_add_topic_title))
                },
                onClick = {
                    onActionClick(RoomDetailsAction.AddTopic)
                },
            )
        } else if (roomTopic is RoomTopicState.ExistingTopic) {
            ClickableLinkText(
                text = roomTopic.topic,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                interactionSource = remember { MutableInteractionSource() },
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.tertiary,
                ),
            )
        }
    }
}

@Composable
private fun NotificationItem(
    isDefaultMode: Boolean,
    openRoomNotificationSettings: () -> Unit,
) {
    val subtitle = if (isDefaultMode) {
        stringResource(R.string.screen_room_details_notification_mode_default)
    } else {
        stringResource(R.string.screen_room_details_notification_mode_custom)
    }
    ListItem(
        content = { Text(text = stringResource(R.string.screen_room_details_notification_title)) },
        supportingContent = { Text(text = subtitle) },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Notifications())),
        onClick = openRoomNotificationSettings,
    )
}

@Composable
private fun SecurityAndPrivacyItem(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        content = { Text(stringResource(R.string.screen_room_details_security_and_privacy_title)) },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Lock())),
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun FavoriteItem(
    isFavorite: Boolean,
    onFavoriteChanges: (Boolean) -> Unit,
) {
    val (textResId, icon) = if (isFavorite) {
        CommonStrings.common_favourited to CompoundIcons.FavouriteSolid()
    } else {
        CommonStrings.common_favourite to CompoundIcons.Favourite()
    }
    PreferenceSwitch(
        icon = icon,
        title = stringResource(id = textResId),
        isChecked = isFavorite,
        onCheckedChange = onFavoriteChanges
    )
}

@Composable
private fun ProfileItem(
    verificationState: UserProfileVerificationState,
    onClick: () -> Unit,
) {
    ListItem(
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.UserProfile())),
        content = { Text(stringResource(id = R.string.screen_room_details_profile_row_title)) },
        trailingContent = when (verificationState) {
            UserProfileVerificationState.VERIFIED -> ListItemContent.Icon(
                iconSource = IconSource.Vector(CompoundIcons.Verified()),
                tintColor = ElementTheme.colors.iconSuccessPrimary,
            )
            UserProfileVerificationState.VERIFICATION_VIOLATION -> ListItemContent.Icon(
                iconSource = IconSource.Vector(CompoundIcons.ErrorSolid()),
                tintColor = ElementTheme.colors.iconCriticalPrimary,
            )
            else -> null
        },
        onClick = onClick,
    )
}

@Composable
private fun MembersItem(
    memberCount: Long,
    hasVerificationViolations: Boolean,
    openRoomMemberList: () -> Unit,
) {
    ListItem(
        content = { Text(stringResource(CommonStrings.common_people)) },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.User())),
        trailingContent = if (hasVerificationViolations) {
            ListItemContent.Icon(
                iconSource = IconSource.Vector(CompoundIcons.ErrorSolid()),
                tintColor = ElementTheme.colors.textCriticalPrimary,
            )
        } else {
            ListItemContent.Text(memberCount.toString())
        },
        onClick = openRoomMemberList,
    )
}

@Composable
private fun InviteItem(
    onClick: () -> Unit,
) {
    ListItem(
        content = { Text(stringResource(R.string.screen_room_details_invite_title)) },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.UserAdd())),
        onClick = onClick,
    )
}

@Composable
private fun PinnedMessagesItem(
    pinnedMessagesCount: Int?,
    onPinnedMessagesClick: () -> Unit,
) {
    val analyticsService = LocalAnalyticsService.current
    ListItem(
        content = { Text(stringResource(R.string.screen_room_details_pinned_events_row_title)) },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Pin())),
        trailingContent =
            if (pinnedMessagesCount == null) {
                ListItemContent.Custom {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(24.dp))
                }
            } else {
                ListItemContent.Text(pinnedMessagesCount.toString())
            },
        onClick = {
            analyticsService.captureInteraction(Interaction.Name.PinnedMessageRoomInfoButton)
            onPinnedMessagesClick()
        }
    )
}

@Composable
private fun PollsItem(
    openPollHistory: () -> Unit,
) {
    ListItem(
        content = { Text(stringResource(R.string.screen_polls_history_title)) },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Polls())),
        onClick = openPollHistory,
    )
}

@Composable
private fun MediaGalleryItem(
    onClick: () -> Unit,
) {
    ListItem(
        content = { Text(stringResource(R.string.screen_room_details_media_gallery_title)) },
        leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Image())),
        onClick = onClick,
    )
}

@Composable
private fun OtherActionsSection(
    canReportRoom: Boolean,
    onReportRoomClick: () -> Unit,
    onLeaveRoomClick: () -> Unit,
    dmOtherMemberDetailsState: UserProfileState?,
) {
    RoomDetailsSection {
        if (dmOtherMemberDetailsState != null) {
            BlockUserSection(dmOtherMemberDetailsState)
            BlockUserDialogs(dmOtherMemberDetailsState)
        }
        if (canReportRoom) {
            ListItem(
                content = {
                    Text(stringResource(CommonStrings.action_report_room))
                },
                leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.ChatProblem())),
                style = ListItemStyle.Destructive,
                onClick = onReportRoomClick,
            )
        }
        ListItem(
            content = {
                Text(stringResource(CommonStrings.action_leave_room))
            },
            leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Leave())),
            style = ListItemStyle.Destructive,
            onClick = onLeaveRoomClick,
        )
    }
}

@Composable
private fun DebugInfoSection(
    roomId: RoomId,
    roomVersion: String?,
    onCopyRoomIdClick: () -> Unit,
) {
    RoomDetailsSection {
        ListItem(
            content = {
                Text("Internal room ID")
            },
            supportingContent = {
                Text(
                    text = roomId.value,
                    style = ElementTheme.typography.fontBodySmRegular,
                    color = ElementTheme.colors.textSecondary,
                )
            },
            leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Code())),
            trailingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Copy())),
            onClick = onCopyRoomIdClick,
        )
        ListItem(
            content = {
                Text("Room version")
            },
            supportingContent = {
                Text(
                    text = roomVersion ?: "Unknown",
                    style = ElementTheme.typography.fontBodySmRegular,
                    color = ElementTheme.colors.textSecondary,
                )
            },
            leadingContent = ListItemContent.Icon(IconSource.Vector(CompoundIcons.Info())),
        )
    }
}

@PreviewWithExtraLargeHeight
@Composable
internal fun RoomDetailsPreview(@PreviewParameter(RoomDetailsStatePreviewParam::class) state: RoomDetailsState) =
    ElementPreviewLight { ContentToPreview(state) }

@PreviewWithExtraLargeHeight
@Composable
internal fun RoomDetailsDarkPreview(@PreviewParameter(RoomDetailsStatePreviewParam::class) state: RoomDetailsState) =
    ElementPreviewDark { ContentToPreview(state) }

@PreviewWithExtraLargeHeight
@Composable
internal fun RoomDetailsA11yPreview() = ElementPreview {
    ContentToPreview(
        state = aRoomDetailsState(displayAdminSettings = true)
    )
}

@ExcludeFromCoverage
@Composable
private fun ContentToPreview(state: RoomDetailsState) {
    RoomDetailsView(
        state = state,
        goBack = {},
        onActionClick = {},
        onShareRoom = {},
        openRoomMemberList = {},
        openRoomNotificationSettings = {},
        invitePeople = {},
        openAvatarPreview = { _, _ -> },
        openPollHistory = {},
        openMediaGallery = {},
        openAdminSettings = {},
        onJoinCallClick = {},
        onPinnedMessagesClick = {},
        onKnockRequestsClick = {},
        onSecurityAndPrivacyClick = {},
        onProfileClick = {},
        onReportRoomClick = {},
        leaveRoomView = {},
    )
}
