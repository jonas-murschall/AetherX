/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.home.impl

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled
import io.element.android.libraries.aetherglass.backdrop.backdrops.awaitGlassMenuStill
import io.element.android.libraries.aetherglass.glass.LocalGlassMenuBackdrop
import io.element.android.libraries.aetherglass.glass.glassContentColor
import io.element.android.libraries.aetherglass.glass.isGlassSupported
import io.element.android.libraries.aetherglass.glass.yunoBlurredBar
import io.element.android.libraries.aetherglass.glass.yunoLiquidBar
import io.element.android.libraries.designsystem.theme.LocalBuildMeta
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.ui.strings.CommonStrings
import kotlin.math.roundToInt

/** Yuno `IosMenuShape` — large continuous corner on the floating action menu. */
private val MenuShape = RoundedCornerShape(30.dp)

private val MenuWidth = 256.dp

private val MenuGapAbovePlus = 10.dp

/**
 * Actions that used to live on the full-screen Start Chat screen.
 * Kept as a sealed type so the Plus menu and its callbacks stay in sync.
 */
sealed interface StartChatMenuAction {
    data object NewRoom : StartChatMenuAction
    data object RoomDirectory : StartChatMenuAction
    data object InviteFriends : StartChatMenuAction
    data object JoinByAddress : StartChatMenuAction
}

/**
 * In-window glass menu (not an Android [androidx.compose.ui.window.Popup]).
 *
 * A Popup is a second window, so [LocalAppBackdrop] sampling breaks. This overlay stays in the
 * home composition so Liquid Glass / frost both show the room list behind the panel. The panel is
 * measured at full size and only then scaled (Yuno `IosMenuPopover`), so the animation does not
 * distort the backdrop sample.
 *
 * @param plusBoundsInWindow window bounds of the Plus button; when null the panel sits bottom-end.
 */
@Composable
fun AetherStartChatMenu(
    expanded: Boolean,
    plusBoundsInWindow: Rect?,
    onDismissRequest: () -> Unit,
    onAction: (StartChatMenuAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keep the panel composed while it animates out (Yuno `IosMenuPopover` pattern).
    var visible by remember { mutableStateOf(false) }
    if (expanded) visible = true
    if (!visible) return

    val liquid = LocalLiquidGlassEnabled.current
    val applicationName = LocalBuildMeta.current.applicationName
    val labelColor = if (liquid) glassContentColor() else ElementTheme.colors.textPrimary
    val pressedFill = if (ElementTheme.isLightTheme) {
        Color.Black.copy(alpha = 0.07f)
    } else {
        Color.White.copy(alpha = 0.10f)
    }
    val dark = !ElementTheme.isLightTheme
    val scrim = Color.Black.copy(alpha = if (dark) 0.30f else 0.14f)
    val separatorColor = if (ElementTheme.isLightTheme) {
        Color.Black.copy(alpha = 0.06f)
    } else {
        Color.White.copy(alpha = 0.10f)
    }

    val menuBackdrop = LocalGlassMenuBackdrop.current
    val progress = remember { Animatable(0f) }
    LaunchedEffect(expanded) {
        if (expanded) {
            if (progress.value == 0f) {
                // Still must land before grow-in so blur shows the real page, not empty/warped.
                awaitGlassMenuStill(menuBackdrop)
            }
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = 600f,
                ),
            )
        } else {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 170, easing = FastOutSlowInEasing),
            )
            visible = false
        }
    }

    BackHandler(enabled = expanded, onBack = onDismissRequest)

    val density = LocalDensity.current
    val gapPx = with(density) { MenuGapAbovePlus.roundToPx() }
    val marginPx = with(density) { 14.dp.roundToPx() }
    var overlayOrigin by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

    Layout(
        modifier = modifier
            .fillMaxSize()
            .zIndex(8f)
            .onGloballyPositioned { overlayOrigin = it.positionInWindow() },
        content = {
            // Scrim — dismiss on tap; fades with the panel.
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = progress.value.coerceIn(0f, 1f) }
                    .background(scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = expanded,
                        onClick = onDismissRequest,
                    ),
            )
            // Shadow plate (Yuno frost bar: 12 dp black; liquid: glass carries its own shadow).
            Box(
                Modifier.shadow(
                    elevation = if (liquid && isGlassSupported()) 0.dp else 12.dp,
                    shape = MenuShape,
                    clip = false,
                    ambientColor = Color.Black,
                    spotColor = Color.Black,
                ),
            )
            // Same chrome as tab pill / Plus — yunoLiquidBar / yunoBlurredBar (not yunoMenu*).
            Box(
                Modifier
                    .width(MenuWidth)
                    .then(
                        if (liquid && isGlassSupported()) {
                            Modifier.yunoLiquidBar(MenuShape)
                        } else {
                            Modifier.yunoBlurredBar(MenuShape, elevated = false)
                        },
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Column(Modifier.padding(vertical = 8.dp)) {
                    GlassMenuRow(
                        label = stringResource(R.string.aether_start_chat_menu_new_room),
                        icon = CompoundIcons.Plus(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = expanded,
                        onClick = {
                            onDismissRequest()
                            onAction(StartChatMenuAction.NewRoom)
                        },
                    )
                    MenuSeparator(separatorColor)
                    GlassMenuRow(
                        label = stringResource(R.string.aether_start_chat_menu_room_directory),
                        icon = CompoundIcons.ListBulleted(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = expanded,
                        onClick = {
                            onDismissRequest()
                            onAction(StartChatMenuAction.RoomDirectory)
                        },
                    )
                    MenuSeparator(separatorColor)
                    GlassMenuRow(
                        label = stringResource(CommonStrings.action_invite_friends_to_app, applicationName),
                        icon = CompoundIcons.ShareAndroid(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = expanded,
                        onClick = {
                            onDismissRequest()
                            onAction(StartChatMenuAction.InviteFriends)
                        },
                    )
                    MenuSeparator(separatorColor)
                    GlassMenuRow(
                        label = stringResource(R.string.aether_start_chat_menu_join_by_address),
                        icon = CompoundIcons.Room(),
                        labelColor = labelColor,
                        pressedFill = pressedFill,
                        enabled = expanded,
                        onClick = {
                            onDismissRequest()
                            onAction(StartChatMenuAction.JoinByAddress)
                        },
                    )
                }
            }
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val scrimPlaceable = measurables[0].measure(Constraints.fixed(width, height))
        val panelWidth = MenuWidth.roundToPx().coerceAtMost(width - marginPx * 2)
        val panel = measurables[2].measure(
            Constraints(minWidth = panelWidth, maxWidth = panelWidth),
        )
        val shadowPlate = measurables[1].measure(Constraints.fixed(panel.width, panel.height))

        val anchor = plusBoundsInWindow?.translate(-overlayOrigin)
        val maxX = (width - marginPx - panel.width).coerceAtLeast(marginPx)
        val panelX = if (anchor != null) {
            (anchor.right.roundToInt() - panel.width).coerceIn(marginPx, maxX)
        } else {
            maxX
        }
        val panelY = if (anchor != null) {
            (anchor.top.roundToInt() - gapPx - panel.height).coerceAtLeast(marginPx)
        } else {
            (height - panel.height - marginPx).coerceAtLeast(marginPx)
        }

        val growth: androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit = {
            val p = progress.value
            alpha = (p * 2.5f).coerceIn(0f, 1f)
            transformOrigin = TransformOrigin(1f, 1f)
            val scale = lerp(0.3f, 1f, p)
            scaleX = scale
            scaleY = scale
            compositingStrategy = CompositingStrategy.Offscreen
        }

        layout(width, height) {
            scrimPlaceable.place(0, 0)
            shadowPlate.placeWithLayer(panelX, panelY, layerBlock = growth)
            panel.placeWithLayer(panelX, panelY, layerBlock = growth)
        }
    }
}

@Composable
private fun MenuSeparator(color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .height(0.5.dp)
            .background(color),
    )
}

@Composable
private fun GlassMenuRow(
    label: String,
    icon: ImageVector,
    labelColor: Color,
    pressedFill: Color,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (pressed) pressedFill else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .heightIn(min = 44.dp)
            .padding(start = 12.dp, end = 14.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = labelColor,
            modifier = Modifier.size(21.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            color = labelColor,
            style = ElementTheme.typography.fontBodyLgRegular.copy(
                fontSize = 17.sp,
                lineHeight = 21.sp,
                letterSpacing = (-0.3).sp,
            ),
            modifier = Modifier.weight(1f),
        )
    }
}
