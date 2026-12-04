/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.designsystem.chatdesign

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Text / icon colours for content drawn inside a custom outgoing bubble.
 * Null = use Element theme defaults (no custom chat design).
 */
@Immutable
data class ChatBubbleContentColors(
    val primary: Color,
    val secondary: Color,
)

val LocalChatBubbleContentColors = staticCompositionLocalOf<ChatBubbleContentColors?> { null }

/** Light text on dark fills, dark text on light fills. */
fun contrastingContentColors(background: Color): ChatBubbleContentColors {
    val light = background.luminance() > 0.45f
    return if (light) {
        ChatBubbleContentColors(
            primary = Color(0xFF111111),
            secondary = Color(0xFF111111).copy(alpha = 0.62f),
        )
    } else {
        ChatBubbleContentColors(
            primary = Color.White,
            secondary = Color.White.copy(alpha = 0.72f),
        )
    }
}
