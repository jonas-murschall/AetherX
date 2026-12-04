/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.messages.impl

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.features.location.api.LiveLocationSharingBanner
import io.element.android.features.messages.api.timeline.voicemessages.composer.VoiceMessageComposerEvent
import io.element.android.features.messages.impl.actionlist.ActionListEvent
import io.element.android.features.messages.impl.actionlist.ActionListView
import io.element.android.features.messages.impl.actionlist.model.TimelineItemAction
import io.element.android.features.messages.impl.crypto.identity.IdentityChangeStateView
import io.element.android.features.messages.impl.link.LinkEvent
import io.element.android.features.messages.impl.link.LinkView
import io.element.android.features.messages.impl.messagecomposer.AetherAttachmentsMenu
import io.element.android.features.messages.impl.messagecomposer.ComposerEmojiPickerState
import io.element.android.libraries.aetherglass.glass.AetherTopEdgeBlur
import io.element.android.libraries.designsystem.chatdesign.ChatDesignBackdrop
import io.element.android.libraries.designsystem.chatdesign.ChatDesignCatalog
import io.element.android.libraries.designsystem.chatdesign.LocalChatComposerColors
import io.element.android.libraries.designsystem.chatdesign.LocalChatCustomBackgroundUri
import io.element.android.libraries.designsystem.chatdesign.LocalChatDesign
import io.element.android.libraries.designsystem.chatdesign.rememberComposerColorsForChat
import kotlin.math.abs
import io.element.android.features.messages.impl.messagecomposer.DisabledComposerView
import io.element.android.features.messages.impl.messagecomposer.MessageComposerEvent
import io.element.android.features.messages.impl.messagecomposer.MessageComposerView
import io.element.android.features.messages.impl.messagecomposer.suggestions.SuggestionsPickerView
import io.element.android.features.messages.impl.pinned.banner.PinnedMessagesBannerState
import io.element.android.features.messages.impl.pinned.banner.PinnedMessagesBannerView
import io.element.android.features.messages.impl.pinned.banner.PinnedMessagesBannerViewDefaults
import io.element.android.features.messages.impl.timeline.FOCUS_ON_PINNED_EVENT_DEBOUNCE_DURATION_IN_MILLIS
import io.element.android.features.messages.impl.timeline.SelectionAction
import io.element.android.features.messages.impl.timeline.SelectionState
import io.element.android.features.messages.impl.timeline.TimelineEvent
import io.element.android.features.messages.impl.timeline.TimelineView
import io.element.android.features.messages.impl.timeline.aGroupedEvents
import io.element.android.features.messages.impl.timeline.aTimelineItemDaySeparator
import io.element.android.features.messages.impl.timeline.aTimelineItemEvent
import io.element.android.features.messages.impl.timeline.aTimelineItemList
import io.element.android.features.messages.impl.timeline.aTimelineState
import io.element.android.features.messages.impl.timeline.canApplyTo
import io.element.android.features.messages.impl.timeline.components.CallMenuItem
import io.element.android.features.messages.impl.timeline.components.customreaction.CustomReactionEvent
import io.element.android.features.messages.impl.timeline.components.reactionsummary.ReactionSummaryEvent
import io.element.android.features.messages.impl.timeline.components.reactionsummary.ReactionSummaryView
import io.element.android.features.messages.impl.timeline.components.receipt.bottomsheet.ReadReceiptBottomSheet
import io.element.android.features.messages.impl.timeline.components.receipt.bottomsheet.ReadReceiptBottomSheetEvent
import io.element.android.features.messages.impl.timeline.isSelectionModeActive
import io.element.android.features.messages.impl.timeline.model.TimelineItem
import io.element.android.features.messages.impl.timeline.model.TimelineItemGroupPosition
import io.element.android.features.messages.impl.timeline.model.event.aTimelineItemStateEventContent
import io.element.android.features.messages.impl.timeline.model.event.aTimelineItemTextContent
import io.element.android.features.messages.impl.timeline.selectedCount
import io.element.android.features.messages.impl.timeline.sendfailure.SendFailureDialogView
import io.element.android.features.messages.impl.topbars.MessagesViewTopBar
import io.element.android.features.messages.impl.topbars.SelectionModeTopBar
import io.element.android.features.messages.impl.topbars.ThreadTopBar
import io.element.android.features.messages.impl.voicemessages.composer.VoiceMessagePermissionRationaleDialog
import io.element.android.features.messages.impl.voicemessages.composer.VoiceMessageSendingFailedDialog
import io.element.android.features.roomcall.api.RoomCallState
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled
import io.element.android.libraries.aetherglass.backdrop.backdrops.CaptureGlassMenuSnapshot
import io.element.android.libraries.aetherglass.backdrop.backdrops.LayerBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.SnapshotBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.layerBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.rememberLayerBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.rememberSnapshotBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.snapshotBackdropSource
import io.element.android.libraries.aetherglass.glass.LocalAppBackdrop
import io.element.android.libraries.aetherglass.glass.LocalGlassMenuBackdrop
import io.element.android.libraries.aetherglass.glass.isGlassSupported
import io.element.android.libraries.androidutils.ui.hideKeyboard
import io.element.android.libraries.designsystem.atomic.molecules.ComposerAlertMolecule
import io.element.android.libraries.designsystem.components.ExpandableBottomSheetLayout
import io.element.android.libraries.designsystem.components.ExpandableBottomSheetLayoutState
import io.element.android.libraries.designsystem.components.dialogs.ConfirmationDialog
import io.element.android.libraries.designsystem.components.dialogs.TextFieldDialog
import io.element.android.libraries.designsystem.components.rememberExpandableBottomSheetLayoutState
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.PreviewsDayNight
import io.element.android.libraries.designsystem.text.toAnnotatedString
import io.element.android.libraries.designsystem.text.toDp
import io.element.android.libraries.designsystem.theme.components.BottomSheetDragHandle
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.Scaffold
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.designsystem.utils.HideKeyboardWhenDisposed
import io.element.android.libraries.designsystem.utils.KeepScreenOn
import io.element.android.libraries.designsystem.utils.OnLifecycleEvent
import io.element.android.libraries.designsystem.utils.scaffoldScrollableContentInsets
import io.element.android.libraries.designsystem.utils.snackbar.SnackbarHost
import io.element.android.libraries.designsystem.utils.snackbar.rememberSnackbarHostState
import io.element.android.libraries.matrix.api.core.EventId
import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.matrix.api.core.UserId
import io.element.android.libraries.matrix.api.encryption.identity.IdentityState
import io.element.android.libraries.matrix.api.room.tombstone.SuccessorRoom
import io.element.android.libraries.matrix.api.timeline.Timeline
import io.element.android.libraries.matrix.api.timeline.item.event.LocalEventSendState
import io.element.android.libraries.matrix.api.user.MatrixUser
import io.element.android.libraries.matrix.ui.media.contentvalidation.ContentValidationValue
import io.element.android.libraries.matrix.ui.media.contentvalidation.LocalEventContentValidationState
import io.element.android.libraries.textcomposer.model.TextEditorState
import io.element.android.libraries.ui.strings.CommonStrings
import io.element.android.wysiwyg.link.Link
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableSet
import timber.log.Timber
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MessagesView(
    state: MessagesState,
    onBackClick: () -> Unit,
    onRoomDetailsClick: () -> Unit,
    onEventContentClick: (isLive: Boolean, event: TimelineItem.Event) -> Boolean,
    onGalleryEventItemClick: (isLive: Boolean, event: TimelineItem.Event, index: Int) -> Boolean,
    onUserDataClick: (UserId) -> Unit,
    onLinkClick: (String, Boolean) -> Unit,
    onSendLocationClick: () -> Unit,
    onCreatePollClick: () -> Unit,
    onJoinCallClick: (isAudioCall: Boolean) -> Unit,
    onViewAllPinnedMessagesClick: () -> Unit,
    onThreadsListClick: () -> Unit,
    knockRequestsBannerView: @Composable () -> Unit,
    composerEmojiPicker: @Composable (height: Dp) -> Unit,
    modifier: Modifier = Modifier,
    forceJumpToBottomVisibility: Boolean = false,
    customReactionBottomSheet: @Composable () -> Unit,
) {
    val eventContentValidationState = LocalEventContentValidationState.current

    OnLifecycleEvent { _, event ->
        state.voiceMessageComposerState.eventSink(VoiceMessageComposerEvent.LifecycleEvent(event))
    }

    KeepScreenOn(state.voiceMessageComposerState.keepScreenOn)

    HideKeyboardWhenDisposed()

    val snackbarHostState = rememberSnackbarHostState(snackbarMessage = state.snackbarMessage)

    var availableHeightPx by remember { mutableIntStateOf(240) }
    // Emoji picker is a floating overlay (X-style); it no longer expands the composer sheet.
    val maxComposerHeightPx = availableHeightPx / 2
    val isEmojiPickerShown = state.composerState.emojiPickerState != ComposerEmojiPickerState.Hidden

    // Timeline is reverseLayout: index 0 = latest (bottom).
    val timelineLazyListState = rememberLazyListState()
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
    val liquid = state.chatsLiquidGlassEnabled
    var plusBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
    CaptureGlassMenuSnapshot(
        snapshot = menuSnapshot,
        active = state.composerState.showAttachmentSourcePicker,
    )

    // This is needed because the composer is inside an AndroidView that can't be affected by the FocusManager in Compose
    val localView = LocalView.current

    fun hidingKeyboard(block: () -> Unit) {
        localView.hideKeyboard()
        block()
    }

    // Entering selection mode collapses the composer, so dismiss the keyboard too. hideKeyboard
    // triggers the IME hide animation, keeping it in sync with the composer collapse.
    LaunchedEffect(state.timelineState.isSelectionModeActive) {
        if (state.timelineState.isSelectionModeActive) {
            localView.hideKeyboard()
        }
    }

    BackHandler(enabled = state.timelineState.isSelectionModeActive) {
        state.timelineState.eventSink(TimelineEvent.ExitSelectionMode)
    }

    fun onContentClick(event: TimelineItem.Event) {
        Timber.v("onMessageClick= ${event.id}")
        val eventId = event.eventId
        if (eventId != null && eventContentValidationState[eventId].getCurrentOverallState() != ContentValidationValue.Valid) return

        val hideKeyboard = onEventContentClick(state.timelineState.isLive, event)
        if (hideKeyboard) {
            localView.hideKeyboard()
        }
    }

    fun onMessageLongClick(event: TimelineItem.Event) {
        Timber.v("OnMessageLongClicked= ${event.id}")
        hidingKeyboard {
            state.actionListState.eventSink(
                ActionListEvent.ComputeForMessage(
                    event = event,
                    userEventPermissions = state.userEventPermissions,
                )
            )
        }
    }

    fun onActionSelected(action: TimelineItemAction, event: TimelineItem.Event) {
        state.eventSink(MessagesEvent.HandleAction(action, event))
    }

    fun onEmojiReactionClick(emoji: String, event: TimelineItem.Event) {
        state.eventSink(MessagesEvent.ToggleReaction(emoji, event.eventOrTransactionId))
    }

    fun onEmojiReactionLongClick(emoji: String, event: TimelineItem.Event) {
        if (event.eventId == null) return
        state.reactionSummaryState.eventSink(ReactionSummaryEvent.ShowReactionSummary(event.eventId, event.reactionsState.reactions, emoji))
    }

    fun onMoreReactionsClick(event: TimelineItem.Event) {
        state.customReactionState.eventSink(CustomReactionEvent.ShowCustomReactionSheet(event))
    }

    val expandableState = rememberExpandableBottomSheetLayoutState()
    val useOverlayChrome = !state.timelineState.isSelectionModeActive &&
        state.timelineState.timelineMode !is Timeline.Mode.Thread
    val chatDesign = remember(state.chatDesignThemeId) {
        ChatDesignCatalog.byId(state.chatDesignThemeId)
    }
    val composerColors = rememberComposerColorsForChat(chatDesign, state.chatDesignCustomUri)

    // Hide glass cards only after a more deliberate scroll away from the live edge; show on stop. Back stays.
    var chromeVisible by remember { mutableStateOf(true) }
    val density = LocalDensity.current
    val leaveBottomPx = with(density) { 128.dp.toPx() }
    val hideThresholdPx = with(density) { 200.dp.toPx() }
    LaunchedEffect(timelineLazyListState) {
        var lastIndex = timelineLazyListState.firstVisibleItemIndex
        var lastOffset = timelineLazyListState.firstVisibleItemScrollOffset
        var distance = 0f
        snapshotFlow {
            Triple(
                timelineLazyListState.isScrollInProgress,
                timelineLazyListState.firstVisibleItemIndex,
                timelineLazyListState.firstVisibleItemScrollOffset,
            )
        }.collect { (inProgress, index, offset) ->
            if (inProgress) {
                // reverseLayout: index 0 = bottom (newest). Stay visible near the live edge.
                val leftBottom = index > 0 || offset > leaveBottomPx
                if (leftBottom) {
                    val delta = if (index == lastIndex) {
                        abs(offset - lastOffset).toFloat()
                    } else {
                        // Item jump: count a modest amount, not the full hide threshold.
                        leaveBottomPx * 0.35f
                    }
                    distance += delta
                    if (distance >= hideThresholdPx) {
                        chromeVisible = false
                    }
                }
            } else {
                distance = 0f
                chromeVisible = true
            }
            lastIndex = index
            lastOffset = offset
        }
    }

    CompositionLocalProvider(
        LocalAppBackdrop provides appBackdrop,
        LocalGlassMenuBackdrop provides menuSnapshot,
        LocalLiquidGlassEnabled provides liquid,
        LocalChatDesign provides chatDesign,
        LocalChatCustomBackgroundUri provides state.chatDesignCustomUri,
        LocalChatComposerColors provides composerColors,
    ) {
    // Canvas under the whole chat so the gesture-nav strip is never a bare white window band.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(canvasColor),
    ) {
    // Same as HomeView: record only the timeline. Glass chips / composer / attachment menu
    // sample LocalAppBackdrop and must stay outside the recorded tree (feedback → crash).
    // Edge-to-edge into the nav/gesture area; composer itself owns navigationBarsPadding.
    ExpandableBottomSheetLayout(
        modifier = Modifier
            .fillMaxSize()
            // While the emoji sheet is open, keep the chat fixed: IME overlays the picker
            // instead of pushing the timeline/composer up.
            .then(if (isEmojiPickerShown) Modifier else Modifier.imePadding())
            .onSizeChanged { size ->
                availableHeightPx = size.height
            },
        sheetOverlaysContent = useOverlayChrome,
        content = {
            Scaffold(
                // Overlay chrome owns status-bar spacing; avoid a solid Scaffold inset strip.
                contentWindowInsets = if (useOverlayChrome) {
                    WindowInsets(0, 0, 0, 0)
                } else {
                    scaffoldScrollableContentInsets
                },
                containerColor = Color.Transparent,
                topBar = {
                    when {
                        state.timelineState.isSelectionModeActive -> {
                            val selection = state.timelineState.selectionState as SelectionState.Active
                            SelectionModeTopBar(
                                selectedCount = state.timelineState.selectedCount,
                                action = selection.action,
                                onCancelClick = {
                                    state.timelineState.eventSink(TimelineEvent.ExitSelectionMode)
                                },
                                onConfirmClick = {
                                    state.eventSink(MessagesEvent.ConfirmSelectionAction)
                                },
                            )
                        }
                        state.timelineState.timelineMode is Timeline.Mode.Thread -> {
                            ThreadTopBar(
                                roomName = state.roomName,
                                roomAvatarData = state.roomAvatar,
                                heroes = state.heroes,
                                isTombstoned = state.isTombstoned,
                                onBackClick = onBackClick,
                            )
                        }
                        else -> {
                            // Overlay chrome is drawn above the timeline so messages scroll under the chips.
                        }
                    }
                },
                content = { padding ->
                    Box(
                        modifier = Modifier
                            .padding(padding)
                            .consumeWindowInsets(padding)
                    ) {
                        MessagesViewContent(
                            state = state,
                            lazyListState = timelineLazyListState,
                            recordBackdrop = recordBackdrop,
                            appBackdrop = appBackdrop,
                            menuSnapshot = menuSnapshot,
                            chromeVisible = chromeVisible,
                            onContentClick = ::onContentClick,
                            onGalleryItemClick = { event, index ->
                                val hideKeyboard = onGalleryEventItemClick(
                                    state.timelineState.isLive,
                                    event,
                                    index,
                                )
                                if (hideKeyboard) {
                                    localView.hideKeyboard()
                                }
                            },
                            onMessageLongClick = ::onMessageLongClick,
                            onUserDataClick = {
                                hidingKeyboard {
                                    state.eventSink(MessagesEvent.OnUserClicked(it))
                                }
                            },
                            onLinkClick = { link, customTab ->
                                if (customTab) {
                                    onLinkClick(link.url, true)
                                    // Do not check those links, they are internal link only
                                } else {
                                    state.linkState.eventSink(LinkEvent.OnLinkClick(link))
                                }
                            },
                            onReactionClick = ::onEmojiReactionClick,
                            onReactionLongClick = ::onEmojiReactionLongClick,
                            onMoreReactionsClick = ::onMoreReactionsClick,
                            onReadReceiptClick = { event ->
                                state.readReceiptBottomSheetState.eventSink(ReadReceiptBottomSheetEvent.EventSelected(event))
                            },
                            onSwipeToReply = { targetEvent ->
                                state.eventSink(MessagesEvent.HandleAction(TimelineItemAction.Reply, targetEvent))
                            },
                            onJoinCallClick = onJoinCallClick,
                            forceJumpToBottomVisibility = forceJumpToBottomVisibility,
                            onViewAllPinnedMessagesClick = onViewAllPinnedMessagesClick,
                            knockRequestsBannerView = knockRequestsBannerView,
                        )

                        if (
                            !state.timelineState.isSelectionModeActive &&
                            state.timelineState.timelineMode !is Timeline.Mode.Thread
                        ) {
                            MessagesViewTopBar(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .zIndex(2f),
                                roomName = state.roomName,
                                roomAvatar = state.roomAvatar,
                                isTombstoned = state.isTombstoned,
                                heroes = state.heroes,
                                dmUserIdentityState = state.dmUserVerificationState,
                                sharedHistoryIcon = state.topBarSharedHistoryIcon,
                                dmUserStatus = state.dmUserStatus,
                                roomCallState = state.roomCallState,
                                displayThreads = state.threads.hasThreads,
                                liquidGlass = liquid,
                                chromeVisible = chromeVisible,
                                onBackClick = { hidingKeyboard { onBackClick() } },
                                onRoomDetailsClick = { hidingKeyboard { onRoomDetailsClick() } },
                                onJoinCallClick = onJoinCallClick,
                                onThreadsListClick = onThreadsListClick,
                            )
                        }

                        // Soft top-edge vignette only — no solid glass bar / hard scrim line.
                        if (useOverlayChrome) {
                            AetherTopEdgeBlur(
                                modifier = Modifier.align(Alignment.TopCenter),
                                liquid = liquid,
                            )
                        }

                        SuggestionsPickerView(
                            modifier = Modifier
                                .shadow(10.dp)
                                .background(ElementTheme.colors.bgCanvasDefault)
                                .align(Alignment.BottomStart)
                                .heightIn(max = 230.dp),
                            roomId = state.roomId,
                            roomName = state.roomName,
                            roomAvatarData = state.roomAvatar,
                            suggestions = state.composerState.suggestions,
                            onSelectSuggestion = {
                                state.composerState.eventSink(MessageComposerEvent.InsertSuggestion(it))
                            }
                        )
                    }
                },
                snackbarHost = {
                    SnackbarHost(
                        snackbarHostState,
                        modifier = Modifier.navigationBarsPadding()
                    )
                },
            )
        },
        bottomSheetContent = {
            AnimatedVisibility(
                visible = chromeVisible,
                enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically(tween(220)) { it / 2 },
            ) {
                MessagesViewComposerBottomSheetContents(
                    state = state,
                    onPlusBoundsInWindow = { plusBoundsInWindow = it },
                    onLinkClick = { url, customTab -> onLinkClick(url, customTab) },
                    onRoomSuccessorClick = { roomId ->
                        state.timelineState.eventSink(TimelineEvent.NavigateToPredecessorOrSuccessorRoom(roomId = roomId))
                    },
                )
            }
        },
        sheetDragHandle = @Composable { toggleAction ->
            if (state.composerState.showTextFormatting) {
                val expandA11yLabel = stringResource(CommonStrings.a11y_expand_message_text_field)
                val collapseA11yLabel = stringResource(CommonStrings.a11y_collapse_message_text_field)
                BottomSheetDragHandle(
                    modifier = Modifier.semantics {
                        role = Role.Button
                        // Accessibility action to toggle the bottom sheet state
                        val label = when (expandableState.position) {
                            ExpandableBottomSheetLayoutState.Position.COLLAPSED, ExpandableBottomSheetLayoutState.Position.DRAGGING -> expandA11yLabel
                            ExpandableBottomSheetLayoutState.Position.EXPANDED -> collapseA11yLabel
                        }
                        onClick(label) {
                            toggleAction()
                            true
                        }
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    // Ensure that the bottom sheet is collapsed
                    if (expandableState.position == ExpandableBottomSheetLayoutState.Position.EXPANDED) {
                        toggleAction()
                    }
                }
            }
        },
        isSwipeGestureEnabled = state.composerState.showTextFormatting,
        state = expandableState,
        sheetShape = if (state.composerState.showTextFormatting || state.composerState.suggestions.isNotEmpty()) {
            MaterialTheme.shapes.large
        } else {
            RectangleShape
        },
        maxBottomSheetContentHeight = maxComposerHeightPx.toDp(),
    )

    AetherAttachmentsMenu(
        state = state.composerState,
        onSendLocationClick = onSendLocationClick,
        onCreatePollClick = onCreatePollClick,
        enableTextFormatting = state.enableTextFormatting,
        plusBoundsInWindow = plusBoundsInWindow,
    )
    // Floating solid emoji sheet (X-style) — overlay, not sheet content.
    composerEmojiPicker(0.dp)
    } // Box (edge-to-edge chat chrome)
    } // CompositionLocalProvider (chat glass backdrop)

    var endPollConfirmingEvent: TimelineItem.Event? by remember { mutableStateOf(null) }

    if (endPollConfirmingEvent != null) {
        ConfirmationDialog(
            content = stringResource(id = CommonStrings.common_poll_end_confirmation),
            onSubmitClick = {
                endPollConfirmingEvent?.let { event ->
                    onActionSelected(TimelineItemAction.EndPoll, event)
                }
                endPollConfirmingEvent = null
            },
            onDismiss = { endPollConfirmingEvent = null },
        )
    }

    ActionListView(
        state = state.actionListState,
        onSelectAction = { action: TimelineItemAction, event: TimelineItem.Event ->
            if (action == TimelineItemAction.EndPoll) {
                endPollConfirmingEvent = event
            } else {
                onActionSelected(action, event)
            }
        },
        onCustomReactionClick = { event ->
            state.customReactionState.eventSink(CustomReactionEvent.ShowCustomReactionSheet(event))
        },
        onEmojiReactionClick = ::onEmojiReactionClick,
        onVerifiedUserSendFailureClick = { event ->
            state.timelineState.eventSink(TimelineEvent.ComputeVerifiedUserSendFailure(event))
        },
    )

    customReactionBottomSheet()

    ReactionSummaryView(state = state.reactionSummaryState)
    ReadReceiptBottomSheet(
        state = state.readReceiptBottomSheetState,
        onUserDataClick = onUserDataClick,
    )
    ReinviteDialog(state = state)
    LinkView(
        onLinkValid = { link ->
            onLinkClick(link.url, false)
        },
        state = state.linkState,
    )

    SendFailureDialogView(
        sendFailureDialogState = state.timelineState.sendFailureDialogState,
        onDismiss = {
            state.timelineState.eventSink(TimelineEvent.HideSendFailureDialog)
        },
        onRetry = { event ->
            state.eventSink(
                MessagesEvent.HandleAction(
                    action = TimelineItemAction.RetrySending,
                    event = event,
                )
            )
            state.timelineState.eventSink(TimelineEvent.HideSendFailureDialog)
        },
        onRemoveMessage = { event ->
            state.eventSink(
                MessagesEvent.HandleAction(
                    action = TimelineItemAction.AbortSending,
                    event = event,
                )
            )
            state.timelineState.eventSink(TimelineEvent.HideSendFailureDialog)
        },
    )

    if (state.redactEventAction is MessagesState.ConfirmingRedaction) {
        TextFieldDialog(
            title = stringResource(R.string.screen_room_confirm_removal_title),
            placeholder = stringResource(R.string.screen_room_confirm_removal_reason_placeholder),
            supportingText = stringResource(R.string.screen_room_confirm_removal_reason_supporting_text),
            value = null,
            submitText = stringResource(CommonStrings.action_remove),
            destructiveSubmit = true,
            onSubmit = { reason -> state.eventSink(MessagesEvent.ConfirmRedact(reason)) },
            onDismissRequest = { state.eventSink(MessagesEvent.CancelRedact) },
        )
    }
}

@Composable
internal fun RowScope.MessagesMenuActions(
    displayThreads: Boolean,
    roomCallState: RoomCallState,
    onJoinCallClick: (isAudioCall: Boolean) -> Unit,
    onThreadsListClick: () -> Unit,
) {
    if (displayThreads) {
        Icon(
            modifier = Modifier.clickable(enabled = true, onClick = onThreadsListClick),
            imageVector = CompoundIcons.ThreadsSolid(),
            contentDescription = stringResource(CommonStrings.common_threads),
        )
        Spacer(Modifier.width(8.dp))
    }
    CallMenuItem(
        roomCallState = roomCallState,
        onJoinCallClick = onJoinCallClick,
    )
    Spacer(Modifier.width(8.dp))
}

@Composable
private fun ReinviteDialog(state: MessagesState) {
    if (state.showReinvitePrompt) {
        ConfirmationDialog(
            title = stringResource(id = R.string.screen_room_invite_again_alert_title),
            content = stringResource(id = R.string.screen_room_invite_again_alert_message),
            cancelText = stringResource(id = CommonStrings.action_cancel),
            submitText = stringResource(id = CommonStrings.action_invite),
            onSubmitClick = { state.eventSink(MessagesEvent.InviteDialogDismissed(InviteDialogAction.Invite)) },
            onDismiss = { state.eventSink(MessagesEvent.InviteDialogDismissed(InviteDialogAction.Cancel)) }
        )
    }
}

@Composable
private fun MessagesViewContent(
    state: MessagesState,
    lazyListState: LazyListState,
    recordBackdrop: Boolean,
    appBackdrop: LayerBackdrop,
    menuSnapshot: SnapshotBackdrop,
    chromeVisible: Boolean,
    onContentClick: (TimelineItem.Event) -> Unit,
    onUserDataClick: (MatrixUser) -> Unit,
    onLinkClick: (Link, Boolean) -> Unit,
    onReactionClick: (key: String, TimelineItem.Event) -> Unit,
    onReactionLongClick: (key: String, TimelineItem.Event) -> Unit,
    onMoreReactionsClick: (TimelineItem.Event) -> Unit,
    onReadReceiptClick: (TimelineItem.Event) -> Unit,
    onMessageLongClick: (TimelineItem.Event) -> Unit,
    onGalleryItemClick: ((TimelineItem.Event, Int) -> Unit),
    onViewAllPinnedMessagesClick: () -> Unit,
    onJoinCallClick: (isAudioCall: Boolean) -> Unit,
    forceJumpToBottomVisibility: Boolean,
    onSwipeToReply: (TimelineItem.Event) -> Unit,
    modifier: Modifier = Modifier,
    knockRequestsBannerView: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        if (state.voiceMessageComposerState.showPermissionRationaleDialog) {
            VoiceMessagePermissionRationaleDialog(
                onContinue = {
                    state.voiceMessageComposerState.eventSink(VoiceMessageComposerEvent.AcceptPermissionRationale)
                },
                onDismiss = {
                    state.voiceMessageComposerState.eventSink(VoiceMessageComposerEvent.DismissPermissionsRationale)
                },
                appName = state.appName
            )
        }
        if (state.voiceMessageComposerState.showSendFailureDialog) {
            VoiceMessageSendingFailedDialog(
                onDismiss = { state.voiceMessageComposerState.eventSink(VoiceMessageComposerEvent.DismissSendFailureDialog) },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (recordBackdrop) Modifier.layerBackdrop(appBackdrop) else Modifier)
                .then(if (recordBackdrop) Modifier.snapshotBackdropSource(menuSnapshot) else Modifier),
        ) {
            // Per-room chat design backdrop stays fixed while the timeline scrolls over it.
            val design = LocalChatDesign.current
            if (design.id != ChatDesignCatalog.DefaultId) {
                ChatDesignBackdrop(
                    backdrop = design.backdrop,
                    modifier = Modifier.fillMaxSize(),
                    customImageUri = state.chatDesignCustomUri,
                )
            }

            val scrollBehavior = PinnedMessagesBannerViewDefaults.rememberScrollBehavior(
                pinnedMessagesCount = (state.pinnedMessagesBannerState as? PinnedMessagesBannerState.Visible)?.pinnedMessagesCount() ?: 0,
            )
            val density = LocalDensity.current
            // Combined height of the banners overlaid above the timeline. Drives the floating
            // date badge offset so the badge sits below whichever banners are currently showing.
            var topBannersHeightDp by remember { mutableStateOf(0.dp) }
            // Sync with glass-card show/hide: when cards tuck away, the date badge slides up into
            // that space; when they return, it drops back under the chips (same timing as chrome).
            val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val chromePad by animateDpAsState(
                targetValue = if (chromeVisible) 56.dp else 8.dp,
                animationSpec = tween(durationMillis = if (chromeVisible) 240 else 220),
                label = "floatingDateChromePad",
            )

            TimelineView(
                state = state.timelineState,
                timelineProtectionState = state.timelineProtectionState,
                onUserDataClick = onUserDataClick,
                onLinkClick = { link -> onLinkClick(link, false) },
                onContentClick = onContentClick,
                onGalleryItemClick = onGalleryItemClick,
                onMessageLongClick = onMessageLongClick,
                onSwipeToReply = onSwipeToReply,
                onReactionClick = onReactionClick,
                onReactionLongClick = onReactionLongClick,
                onMoreReactionsClick = onMoreReactionsClick,
                onReadReceiptClick = onReadReceiptClick,
                onJoinCallClick = onJoinCallClick,
                lazyListState = lazyListState,
                forceJumpToBottomVisibility = forceJumpToBottomVisibility,
                nestedScrollConnection = scrollBehavior.nestedScrollConnection,
                floatingDateTopOffset = statusBarTop + chromePad + topBannersHeightDp,
                chromeVisible = chromeVisible,
            )

            if (state.timelineState.timelineMode !is Timeline.Mode.Thread) {
                Column(
                    modifier = Modifier.onSizeChanged { topBannersHeightDp = with(density) { it.height.toDp() } },
                ) {
                    AnimatedVisibility(
                        visible = state.showPinnedMessagesBanner && scrollBehavior.isVisible,
                        enter = expandVertically(),
                        exit = shrinkVertically(),
                    ) {
                        fun focusOnPinnedEvent(eventId: EventId) {
                            state.timelineState.eventSink(
                                TimelineEvent.FocusOnEvent(eventId = eventId, debounce = FOCUS_ON_PINNED_EVENT_DEBOUNCE_DURATION_IN_MILLIS.milliseconds)
                            )
                        }
                        PinnedMessagesBannerView(
                            state = state.pinnedMessagesBannerState,
                            onClick = ::focusOnPinnedEvent,
                            onViewAllClick = onViewAllPinnedMessagesClick,
                        )
                    }
                    if (state.showLiveLocationShareBanner) {
                        LiveLocationSharingBanner(
                            onClick = { state.eventSink(MessagesEvent.ShowLiveLocationShare) },
                            onStopClick = { state.eventSink(MessagesEvent.StopLiveLocationShare) }
                        )
                    }
                }
            }

            // The knock requests banner is rendered by another module, so its visibility cannot be part of MessagesState.
            if (!state.timelineState.isSelectionModeActive) {
                knockRequestsBannerView()
            }
        }
    }
}

@Composable
private fun MessagesViewComposerBottomSheetContents(
    state: MessagesState,
    onRoomSuccessorClick: (RoomId) -> Unit,
    onLinkClick: (String, Boolean) -> Unit,
    onPlusBoundsInWindow: (Rect) -> Unit,
) {
    val contentPadding = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()
    when {
        state.successorRoom != null -> {
            SuccessorRoomBanner(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(contentPadding),
                roomSuccessor = state.successorRoom,
                onRoomSuccessorClick = onRoomSuccessorClick
            )
        }
        state.userEventPermissions.canSendMessage -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(contentPadding)
            ) {
                // Do not show the identity change if user is composing a Rich message or is seeing suggestion(s).
                if (state.composerState.suggestions.isEmpty() &&
                    state.composerState.textEditorState is TextEditorState.Markdown) {
                    IdentityChangeStateView(
                        state = state.identityChangeState,
                        onLinkClick = onLinkClick,
                    )
                }
                val verificationViolation = state.identityChangeState.roomMemberIdentityStateChanges.firstOrNull {
                    it.identityState == IdentityState.VerificationViolation
                }
                if (verificationViolation != null) {
                    DisabledComposerView(modifier = Modifier.fillMaxWidth())
                } else {
                    MessageComposerView(
                        state = state.composerState,
                        voiceMessageState = state.voiceMessageComposerState,
                        modifier = Modifier.fillMaxWidth(),
                        onPlusBoundsInWindow = onPlusBoundsInWindow,
                    )
                }
            }
        }
        else -> {
            CantSendMessageBanner(
                Modifier
                    .navigationBarsPadding()
                    .padding(contentPadding),
            )
        }
    }
}

@Composable
private fun CantSendMessageBanner(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ElementTheme.colors.bgSubtleSecondary)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(id = R.string.screen_room_timeline_no_permission_to_post),
            color = ElementTheme.colors.textSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            fontStyle = FontStyle.Italic,
        )
    }
}

@Composable
private fun SuccessorRoomBanner(
    roomSuccessor: SuccessorRoom,
    onRoomSuccessorClick: (RoomId) -> Unit,
    modifier: Modifier = Modifier,
) {
    ComposerAlertMolecule(
        avatar = null,
        content = stringResource(R.string.screen_room_timeline_tombstoned_room_message).toAnnotatedString(),
        onSubmitClick = { onRoomSuccessorClick(roomSuccessor.roomId) },
        modifier = modifier,
        submitText = stringResource(R.string.screen_room_timeline_tombstoned_room_action)
    )
}

@PreviewsDayNight
@Composable
internal fun MessagesViewPreview(@PreviewParameter(MessagesStatePreviewParam::class) state: MessagesState) = ElementPreview {
    MessagesView(
        state = state,
        onBackClick = {},
        onRoomDetailsClick = {},
        onEventContentClick = { _, _ -> false },
        onGalleryEventItemClick = { _, _, _ -> false },
        onUserDataClick = {},
        onLinkClick = { _, _ -> },
        onSendLocationClick = {},
        onCreatePollClick = {},
        onJoinCallClick = {},
        onViewAllPinnedMessagesClick = { },
        forceJumpToBottomVisibility = true,
        knockRequestsBannerView = {},
        customReactionBottomSheet = {},
        composerEmojiPicker = {},
        onThreadsListClick = {},
    )
}

@PreviewsDayNight
@Composable
internal fun MessagesViewSelectionModePreview() = ElementPreview {
    val timelineItems = aTimelineItemList(aTimelineItemTextContent())
    val selectedEventIds = timelineItems
        .filterIsInstance<TimelineItem.Event>()
        .filter { SelectionAction.Forward.canApplyTo(it) }
        .take(2)
        .mapNotNull { it.eventId }
        .toImmutableSet()
    MessagesView(
        state = aMessagesState(
            timelineState = aTimelineState(
                timelineItems = timelineItems,
                selectionState = SelectionState.Active(SelectionAction.Forward, selectedEventIds),
            ),
        ),
        onBackClick = {},
        onRoomDetailsClick = {},
        onEventContentClick = { _, _ -> false },
        onGalleryEventItemClick = { _, _, _ -> false },
        onUserDataClick = {},
        onLinkClick = { _, _ -> },
        onSendLocationClick = {},
        onCreatePollClick = {},
        onJoinCallClick = {},
        onViewAllPinnedMessagesClick = { },
        forceJumpToBottomVisibility = true,
        knockRequestsBannerView = {},
        customReactionBottomSheet = {},
        composerEmojiPicker = {},
        onThreadsListClick = {},
    )
}

@Preview
@Composable
internal fun MessagesViewA11yPreview() = ElementPreview {
    val content = aTimelineItemTextContent(
        body = "A message content"
    )
    MessagesView(
        state = aMessagesState(
            roomName = "A DM with a very looong name",
            dmUserVerificationState = IdentityState.VerificationViolation,
            timelineState = aTimelineState(
                timelineItems = persistentListOf(
                    // 1 items with isMine = false
                    aTimelineItemEvent(
                        isMine = false,
                        content = content,
                        groupPosition = TimelineItemGroupPosition.None,
                        sendState = LocalEventSendState.Failed.Unknown("Message failed to send"),
                    ),
                    // A state event on top of it
                    aTimelineItemEvent(
                        isMine = false,
                        content = aTimelineItemStateEventContent(),
                        groupPosition = TimelineItemGroupPosition.None
                    ),
                    // 1 item with isMine = true
                    aTimelineItemEvent(
                        isMine = true,
                        content = content,
                        groupPosition = TimelineItemGroupPosition.None
                    ),
                    // A grouped event on top of it
                    aGroupedEvents(),
                    // A day separator
                    aTimelineItemDaySeparator(),
                ),
                // Render a focused event for an event with sender information displayed
                focusedEventIndex = 2,
            )
        ),
        onBackClick = {},
        onRoomDetailsClick = {},
        onEventContentClick = { _, _ -> false },
        onGalleryEventItemClick = { _, _, _ -> false },
        onUserDataClick = {},
        onLinkClick = { _, _ -> },
        onSendLocationClick = {},
        onCreatePollClick = {},
        onJoinCallClick = {},
        onViewAllPinnedMessagesClick = {},
        onThreadsListClick = {},
        forceJumpToBottomVisibility = true,
        knockRequestsBannerView = {},
        customReactionBottomSheet = {},
        composerEmojiPicker = {},
    )
}
