/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.aetherglass.glass

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import io.element.android.compound.theme.ElementTheme
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled
import io.element.android.libraries.aetherglass.backdrop.backdrops.awaitGlassMenuStill
import io.element.android.libraries.designsystem.theme.components.Text
import kotlin.math.roundToInt

private val MenuShape = RoundedCornerShape(16.dp)
private val MenuGapBelowAnchor = 6.dp
private val MenuScreenMargin = 12.dp

/**
 * Small overflow menu with the same liquid/frost glass recipe as Plus menus.
 *
 * In-window overlay (not Android [androidx.compose.ui.window.Popup]): a Popup is a second
 * window and cannot correctly sample [LocalAppBackdrop] / [LocalGlassMenuBackdrop].
 *
 * Pass [anchorBoundsInWindow] (e.g. the overflow chip) so the panel opens fully on-screen
 * below the anchor instead of sitting in the top-end corner and clipping off the edge.
 */
@Composable
fun AetherGlassPopupMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    liquid: Boolean,
    modifier: Modifier = Modifier,
    anchorBoundsInWindow: Rect? = null,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    if (expanded) visible = true
    if (!visible) return

    val menuBackdrop = LocalGlassMenuBackdrop.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(expanded) {
        if (expanded) {
            if (progress.value == 0f) {
                awaitGlassMenuStill(menuBackdrop)
            }
            progress.animateTo(1f, animationSpec = tween(180, easing = FastOutSlowInEasing))
        } else {
            progress.animateTo(0f, animationSpec = tween(140, easing = FastOutSlowInEasing))
            visible = false
        }
    }

    BackHandler(enabled = expanded, onBack = onDismissRequest)

    CompositionLocalProvider(LocalLiquidGlassEnabled provides liquid) {
        val surface = if (ElementTheme.isLightTheme) Color(0xFFFAFAFA) else Color(0xFF121212)
        val density = LocalDensity.current
        val gapPx = with(density) { MenuGapBelowAnchor.roundToPx() }
        val marginPx = with(density) { MenuScreenMargin.roundToPx() }
        var overlayOrigin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

        Layout(
            modifier = modifier
                .fillMaxSize()
                .zIndex(30f)
                .onGloballyPositioned { overlayOrigin = it.positionInWindow() },
            content = {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = expanded,
                            onClick = onDismissRequest,
                        ),
                )
                Box(
                    Modifier.shadow(
                        elevation = 12.dp,
                        shape = MenuShape,
                        clip = false,
                        ambientColor = Color.Black.copy(alpha = 0.28f),
                        spotColor = Color.Black.copy(alpha = 0.28f),
                    ),
                )
                Box(
                    Modifier
                        .widthIn(min = 168.dp)
                        .clip(MenuShape)
                        .then(
                            when {
                                !isGlassSupported() -> Modifier.background(surface.copy(alpha = 0.96f))
                                liquid -> Modifier.yunoMenuLiquid(MenuShape)
                                else -> Modifier.yunoMenuFrost(MenuShape)
                            },
                        )
                        .padding(vertical = 6.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                ) {
                    content()
                }
            },
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val height = constraints.maxHeight
            val scrim = measurables[0].measure(Constraints.fixed(width, height))
            val panel = measurables[2].measure(
                Constraints(
                    minWidth = 0,
                    maxWidth = (width - marginPx * 2).coerceAtLeast(0),
                    minHeight = 0,
                    maxHeight = (height - marginPx * 2).coerceAtLeast(0),
                ),
            )
            val shadow = measurables[1].measure(Constraints.fixed(panel.width, panel.height))

            val anchor = anchorBoundsInWindow?.translate(-overlayOrigin)
            val maxX = (width - marginPx - panel.width).coerceAtLeast(marginPx)
            val panelX = if (anchor != null) {
                (anchor.right.roundToInt() - panel.width).coerceIn(marginPx, maxX)
            } else {
                maxX
            }
            val belowY = if (anchor != null) {
                anchor.bottom.roundToInt() + gapPx
            } else {
                marginPx
            }
            val maxY = (height - marginPx - panel.height).coerceAtLeast(marginPx)
            // Prefer below the chip; if that would clip, flip above; always clamp on-screen.
            val panelY = when {
                belowY + panel.height <= height - marginPx -> belowY.coerceIn(marginPx, maxY)
                anchor != null -> {
                    (anchor.top.roundToInt() - gapPx - panel.height).coerceIn(marginPx, maxY)
                }
                else -> marginPx
            }

            val growth: androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit = {
                val p = progress.value
                alpha = p.coerceIn(0f, 1f)
                transformOrigin = TransformOrigin(1f, 0f)
                val scale = lerp(0.92f, 1f, p)
                scaleX = scale
                scaleY = scale
                compositingStrategy = CompositingStrategy.Offscreen
            }

            layout(width, height) {
                scrim.place(0, 0)
                shadow.placeWithLayer(panelX, panelY, layerBlock = growth)
                panel.placeWithLayer(panelX, panelY, layerBlock = growth)
            }
        }
    }
}

@Composable
fun AetherGlassPopupMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = ElementTheme.typography.fontBodyLgRegular,
        color = ElementTheme.colors.textPrimary,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    )
}
