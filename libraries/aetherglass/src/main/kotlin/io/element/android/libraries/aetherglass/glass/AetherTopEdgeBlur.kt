/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.aetherglass.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.element.android.compound.theme.ElementTheme

/**
 * Soft top-edge vignette: a light wash from the status-bar edge and upper corners,
 * fading quickly to transparent. Not a solid frosted bar / hard line over content.
 *
 * [liquid] is ignored — this effect is intentionally gradient-only so it never
 * samples [LocalAppBackdrop] or draws a glass slab.
 */
@Composable
fun AetherTopEdgeBlur(
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") liquid: Boolean = false,
) {
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    // Keep a little fade below the status bar so corners read soft while scrolling.
    val fadeHeight = statusBarHeight + 28.dp
    if (fadeHeight <= 0.dp) return

    val edge = if (ElementTheme.isLightTheme) {
        Color.White.copy(alpha = 0.22f)
    } else {
        Color.Black.copy(alpha = 0.32f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(fadeHeight)
            .zIndex(3f)
            .drawWithCache {
                val h = size.height.coerceAtLeast(1f)
                val w = size.width.coerceAtLeast(1f)
                // Vertical fade from the top edge.
                val vertical = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to edge,
                        0.35f to edge.copy(alpha = edge.alpha * 0.45f),
                        1.0f to Color.Transparent,
                    ),
                )
                // Soft radial washes in the upper corners (no hard line).
                val cornerRadius = (h * 1.35f).coerceAtLeast(1f)
                val leftCorner = Brush.radialGradient(
                    colors = listOf(edge.copy(alpha = edge.alpha * 0.55f), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = cornerRadius,
                )
                val rightCorner = Brush.radialGradient(
                    colors = listOf(edge.copy(alpha = edge.alpha * 0.55f), Color.Transparent),
                    center = Offset(w, 0f),
                    radius = cornerRadius,
                )
                onDrawBehind {
                    drawRect(brush = vertical)
                    drawRect(brush = leftCorner)
                    drawRect(brush = rightCorner)
                }
            },
    )
}
