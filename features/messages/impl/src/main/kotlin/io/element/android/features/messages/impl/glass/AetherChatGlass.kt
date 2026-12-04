/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.messages.impl.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.element.android.libraries.aetherglass.glass.isGlassSupported
import io.element.android.libraries.aetherglass.glass.yunoBlurredBar
import io.element.android.libraries.aetherglass.glass.yunoLiquidBar

/** Same 50% pill as the home nav bar / Settings chrome. */
internal val ChatGlassChipShape = RoundedCornerShape(percent = 50)

internal val ChatGlassChipHeight = 44.dp

/**
 * Content-width glass chip — always drawn (no plain→glass scroll transition in chat).
 * Matches the home nav bar glass recipe.
 */
@Composable
internal fun AetherChatGlassChip(
    liquid: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .wrapContentWidth()
            .height(ChatGlassChipHeight)
            .then(
                when {
                    !isGlassSupported() -> Modifier
                    liquid -> Modifier.yunoLiquidBar(ChatGlassChipShape)
                    else -> Modifier.yunoBlurredBar(ChatGlassChipShape)
                },
            ),
        contentAlignment = Alignment.Center,
        content = content,
    )
}
