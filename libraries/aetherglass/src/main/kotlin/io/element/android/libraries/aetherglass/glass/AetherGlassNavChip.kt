/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.aetherglass.glass

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled

/** Capsule matching Settings / home nav chrome. */
val GlassNavChipShape = RoundedCornerShape(percent = 50)

val GlassNavChipHeight = 44.dp

/**
 * Back (or other) control with the Settings-style glass fade/scale-in.
 *
 * [chromeProgress] 0 = plain icon only, 1 = full glass capsule behind the content
 * (same FastOutSlowIn-driven recipe as [AetherSettingsTopChrome]).
 * [liquid] selects liquid vs frost blur via [LocalLiquidGlassEnabled].
 */
@Composable
fun AetherGlassNavChip(
    liquid: Boolean,
    chromeProgress: Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    CompositionLocalProvider(LocalLiquidGlassEnabled provides liquid) {
        Box(
            modifier = modifier
                .wrapContentWidth()
                .height(GlassNavChipHeight),
            contentAlignment = Alignment.Center,
        ) {
            if (chromeProgress > 0.001f && isGlassSupported()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            alpha = chromeProgress.coerceIn(0f, 1f)
                            val scale = 0.94f + 0.06f * chromeProgress.coerceIn(0f, 1f)
                            scaleX = scale
                            scaleY = scale
                        }
                        .then(
                            if (liquid) {
                                Modifier.yunoLiquidBar(GlassNavChipShape)
                            } else {
                                Modifier.yunoBlurredBar(GlassNavChipShape, elevated = false)
                            },
                        ),
                )
            }
            content()
        }
    }
}
