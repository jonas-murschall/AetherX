/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.designsystem.chatdesign

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import io.element.android.libraries.designsystem.R
import io.element.android.libraries.preferences.api.store.RoomChatDesignStore
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * Per-room chat look. Only Default (system canvas) and Custom photo remain.
 * Prefs may still hold older theme ids — [byId] maps unknowns to Default.
 */
@Immutable
data class ChatDesignTheme(
    val id: String,
    val titleRes: Int,
    /** Outgoing bubble fill. */
    val bubbleColor: Color,
    /** Incoming bubble fill (ignored for [ChatDesignCatalog.DefaultId]). */
    val otherBubbleColor: Color,
    val backdrop: ChatBackdrop,
)

@Immutable
sealed interface ChatBackdrop {
    data class Solid(val color: Color) : ChatBackdrop
    data class VerticalGradient(val top: Color, val bottom: Color) : ChatBackdrop
    data class DiagonalGradient(val start: Color, val end: Color) : ChatBackdrop
    data class PatternDots(val base: Color, val dot: Color) : ChatBackdrop
    /** Marker: real image comes from [RoomChatDesignStore.customBackgroundUriFlow]. */
    data object CustomImage : ChatBackdrop
}

object ChatDesignCatalog {
    val DefaultId = RoomChatDesignStore.DefaultThemeId
    val CustomId = RoomChatDesignStore.CustomThemeId

    private val OtherOnDark = Color(0xFF2A303C)
    private val OtherOnMid = Color(0xFFE8ECF2)

    val themes: ImmutableList<ChatDesignTheme> = persistentListOf(
        ChatDesignTheme(
            id = DefaultId,
            titleRes = R.string.aether_chat_design_default,
            bubbleColor = Color(0xFF0DBD8B),
            otherBubbleColor = OtherOnMid,
            backdrop = ChatBackdrop.Solid(Color.Transparent),
        ),
        ChatDesignTheme(
            id = CustomId,
            titleRes = R.string.aether_chat_design_custom,
            bubbleColor = Color(0xFF1A9E68),
            otherBubbleColor = OtherOnDark,
            backdrop = ChatBackdrop.CustomImage,
        ),
    )

    fun byId(id: String): ChatDesignTheme =
        themes.firstOrNull { it.id == id } ?: themes.first()
}
