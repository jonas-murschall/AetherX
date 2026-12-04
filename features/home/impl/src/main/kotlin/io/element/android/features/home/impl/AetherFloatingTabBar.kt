/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.home.impl

import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BadgedBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.features.home.impl.glass.FlatSelectionPill
import io.element.android.features.home.impl.glass.GlassPillMotion
import io.element.android.features.home.impl.glass.GlassSelectionPill
import io.element.android.features.home.impl.glass.PILL_GROW_HEIGHT
import io.element.android.features.home.impl.glass.pillPlacement
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled
import io.element.android.libraries.aetherglass.backdrop.backdrops.layerBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.rememberLayerBackdrop
import io.element.android.libraries.aetherglass.glass.LocalGlassExport
import io.element.android.libraries.aetherglass.glass.glassContentColor
import io.element.android.libraries.aetherglass.glass.glassIndicatorColor
import io.element.android.libraries.aetherglass.glass.isGlassSupported
import io.element.android.libraries.aetherglass.glass.yunoBlurredBar
import io.element.android.libraries.aetherglass.glass.yunoLiquidBar
import io.element.android.libraries.designsystem.atomic.atoms.UnreadIndicatorAtom
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.PreviewsDayNight
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.Text
import kotlin.math.abs
import kotlin.math.roundToInt

/** Yuno `NavHeight` / expanded bar. */
private val BarHeight = 62.dp

/** Yuno `TabPillInset` and `FloatingTabBarDefaults` content padding. */
private val BarInset = 4.dp

/** Yuno `TabIconSize`. */
private val TabIconSize = 28.dp

/** Yuno `TabIconLabelGap`. */
private val TabIconLabelGap = 1.dp

/** Yuno `TabVerticalPadding` in `GlassNav.kt`. */
private val TabVerticalPadding = 6.5.dp

/** Equal slot. Yuno shares the pill width with `Modifier.weight(1f)`. */
private val TabWidth = 88.dp

/** Yuno `componentSpacing` between the tab pill and the standalone action. */
private val ActionGap = 8.dp

/** Yuno `NavBarLift`: gap above the navigation inset. */
private val BarLift = 6.dp

/** Yuno `GlassSpring`: damping 0.72, stiffness 320. */
private val GlassSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 320f)

/** Yuno `PillStretch` / `PillSquash` in `NavBar.kt`. */
private const val PillStretch = 0.16f
private const val PillSquash = 0.5f

private val BarShape = RoundedCornerShape(percent = 50)

/**
 * Floating glass tab bar for the existing home tabs, plus a matching circular action.
 *
 * Visuals follow Yuno's `GlassNavBar` / `ExpandedStandaloneTab`: one capsule, one circle, the same
 * frost, hairline and shadow. Liquid Glass adds the travelling selection pill (Yuno `NavPill`).
 * The refraction lens and `withFrameNanos` loop from `GlassSelectionPill` are not ported.
 * The bar is composed on the home scaffold only, so it is not shown inside a chat.
 */
@Composable
fun AetherFloatingTabBar(
    selected: HomeNavigationBarItem,
    totalUnreadCount: Int,
    onItemClick: (HomeNavigationBarItem) -> Unit,
    onActionClick: () -> Unit,
    actionContentDescription: String,
    modifier: Modifier = Modifier,
    onPlusBoundsInWindow: (androidx.compose.ui.geometry.Rect) -> Unit = {},
) {
    val liquid = LocalLiquidGlassEnabled.current
    val items = HomeNavigationBarItem.entries
    val selectedIndex = items.indexOf(selected).coerceAtLeast(0)
    val reduced = rememberReducedMotion()
    val view = LocalView.current
    var overrideIndex by remember { mutableStateOf<Int?>(null) }
    val shownIndex = overrideIndex ?: selectedIndex
    LaunchedEffect(selectedIndex) {
        overrideIndex = null
    }

    Row(
        modifier = modifier
            .padding(bottom = BarLift)
            .zIndex(1f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ActionGap),
    ) {
        TabCapsule(
            items = items,
            selectedIndex = shownIndex,
            liquid = liquid,
            reduced = reduced,
            totalUnreadCount = totalUnreadCount,
            onSelect = { index ->
                if (index != shownIndex) {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    overrideIndex = index
                }
                onItemClick(items[index])
            },
        )
        GlassActionButton(
            liquid = liquid,
            contentDescription = actionContentDescription,
            onClick = onActionClick,
            onBoundsInWindow = onPlusBoundsInWindow,
        )
    }
}

@Composable
private fun TabCapsule(
    items: List<HomeNavigationBarItem>,
    selectedIndex: Int,
    liquid: Boolean,
    reduced: Boolean,
    totalUnreadCount: Int,
    onSelect: (Int) -> Unit,
) {
    if (liquid && isGlassSupported()) {
        LensTabCapsule(
            items = items,
            selectedIndex = selectedIndex,
            liquid = liquid,
            reduced = reduced,
            totalUnreadCount = totalUnreadCount,
            onSelect = onSelect,
        )
        return
    }
    val view = LocalView.current
    val density = LocalDensity.current
    val tabStepPx = with(density) { TabWidth.toPx() }
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val currentIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)
    var dragging by remember { mutableStateOf(false) }
    var dragPosition by remember { mutableFloatStateOf(selectedIndex.toFloat()) }
    val travelTarget = if (liquid && dragging) dragPosition else selectedIndex.toFloat()
    val travelled by animateFloatAsState(
        targetValue = travelTarget,
        animationSpec = if (reduced) snap() else GlassSpring,
        label = "aetherGlassPill",
    )
    val lag = abs(travelTarget - travelled).coerceIn(0f, 1f)

    Box(Modifier.height(BarHeight)) {
        // Same chrome surface as GlassActionButton (Yuno tabBarContentModifier on both).
        Box(Modifier.matchParentSize().yunoBlurredBar(BarShape))
        Box(
            modifier = Modifier
                .padding(BarInset)
                .height(BarHeight - BarInset * 2),
        ) {
            SelectionPill(
                travelled = travelled,
                lag = lag,
                bright = liquid,
                modifier = Modifier.fillMaxHeight(),
            )
            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .pointerInput(tabStepPx, direction) {
                        var totalDrag = 0f
                        var startIndex = currentIndex
                        var lastHaptic = currentIndex
                        detectHorizontalDragGestures(
                            onDragStart = {
                                totalDrag = 0f
                                startIndex = currentIndex
                                lastHaptic = currentIndex
                                dragging = true
                                dragPosition = currentIndex.toFloat()
                            },
                            onDragCancel = { dragging = false },
                            onDragEnd = {
                                dragging = false
                                val last = items.lastIndex.toFloat()
                                val absolute = (startIndex + totalDrag / tabStepPx).coerceIn(0f, last)
                                val newIndex = absolute.roundToInt()
                                if (newIndex != currentIndex) {
                                    currentOnSelect(newIndex)
                                }
                            },
                            onHorizontalDrag = { _, delta ->
                                val last = items.lastIndex.toFloat()
                                totalDrag += delta * direction
                                val absolute = (startIndex + totalDrag / tabStepPx).coerceIn(0f, last)
                                dragPosition = absolute
                                val approximate = absolute.roundToInt()
                                if (approximate != lastHaptic) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    lastHaptic = approximate
                                }
                            },
                        )
                    },
            ) {
                items.forEachIndexed { index, item ->
                    HomeTab(
                        item = item,
                        selected = index == selectedIndex,
                        liquid = liquid,
                        reduced = reduced,
                        unreadCount = totalUnreadCount.takeIf { item == HomeNavigationBarItem.Chats && it > 0 },
                        onClick = { currentOnSelect(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LensTabCapsule(
    items: List<HomeNavigationBarItem>,
    selectedIndex: Int,
    liquid: Boolean,
    reduced: Boolean,
    totalUnreadCount: Int,
    onSelect: (Int) -> Unit,
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val pill = remember { GlassPillMotion(scope, selectedIndex.coerceAtLeast(0)) }
    pill.reduceMotion = reduced
    pill.stepDp = TabWidth.value
    val barGlass = rememberLayerBackdrop()
    val tabRow = rememberLayerBackdrop()
    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHaptic by remember { mutableIntStateOf(selectedIndex) }
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val tabWidthPx = with(density) { TabWidth.toPx() }
    val padPx = with(density) { BarInset.toPx() }
    val innerHeightPx = with(density) { (BarHeight - BarInset * 2).toPx() }
    val currentIndex by rememberUpdatedState(selectedIndex)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentStep by rememberUpdatedState(tabWidthPx)
    val currentRtl by rememberUpdatedState(isRtl)
    LaunchedEffect(selectedIndex) {
        pill.animateTo(selectedIndex)
    }
    val restSize = Size(tabWidthPx, innerHeightPx)
    val liftedHeight = innerHeightPx + padPx * 2f + with(density) { PILL_GROW_HEIGHT.toPx() }
    val liftedSize = if (innerHeightPx > 0f) {
        Size(liftedHeight * tabWidthPx / innerHeightPx, liftedHeight)
    } else {
        restSize
    }
    val centerInRow: (Float) -> Offset = { position ->
        val x = position * tabWidthPx + tabWidthPx / 2f
        Offset(if (isRtl) rowSize.width - x else x, innerHeightPx / 2f)
    }
    val showPill = rowSize.width > 0
    Box(Modifier.height(BarHeight)) {
        CompositionLocalProvider(LocalGlassExport provides barGlass) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .yunoLiquidBar(BarShape)
                    .padding(BarInset),
            ) {
                if (showPill && pill.isFlat) {
                    FlatSelectionPill(
                        color = glassIndicatorColor(),
                        modifier = Modifier
                            .matchParentSize()
                            .pillPlacement(
                                center = { centerInRow(pill.position) },
                                size = { pill.liveSize(restSize, liftedSize) },
                            ),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .onSizeChanged { rowSize = it }
                        .layerBackdrop(tabRow)
                        .pointerInput(Unit) {
                            var totalDrag = 0f
                            var startIndex = currentIndex
                            var holding = false
                            detectHorizontalDragGestures(
                                onDragStart = {
                                    holding = currentStep > 0f
                                    if (!holding) return@detectHorizontalDragGestures
                                    totalDrag = 0f
                                    startIndex = currentIndex
                                    pill.startDrag()
                                },
                                onDragCancel = {
                                    if (holding) pill.release(currentIndex)
                                    holding = false
                                },
                                onDragEnd = {
                                    if (!holding) return@detectHorizontalDragGestures
                                    holding = false
                                    val last = items.lastIndex.toFloat()
                                    val absolute = (startIndex + totalDrag / currentStep).coerceIn(0f, last)
                                    val newIndex = absolute.roundToInt()
                                    pill.release(newIndex)
                                    if (newIndex != currentIndex) currentOnSelect(newIndex)
                                },
                                onHorizontalDrag = { _, delta ->
                                    if (!holding) return@detectHorizontalDragGestures
                                    val direction = if (currentRtl) -1f else 1f
                                    totalDrag += delta * direction
                                    val last = items.lastIndex.toFloat()
                                    val absolute = (startIndex + totalDrag / currentStep).coerceIn(0f, last)
                                    pill.dragTo(absolute)
                                    val approximate = absolute.roundToInt()
                                    if (approximate != lastHaptic) {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        lastHaptic = approximate
                                    }
                                },
                            )
                        },
                ) {
                    items.forEachIndexed { index, item ->
                        HomeTab(
                            item = item,
                            selected = index == selectedIndex,
                            liquid = liquid,
                            reduced = reduced,
                            unreadCount = totalUnreadCount.takeIf { item == HomeNavigationBarItem.Chats && it > 0 },
                            onClick = { currentOnSelect(index) },
                        )
                    }
                }
            }
        }
        if (showPill && !pill.isFlat) {
            GlassSelectionPill(
                motion = pill,
                fillColor = glassIndicatorColor(),
                barGlass = barGlass,
                tabRow = tabRow,
                modifier = Modifier
                    .matchParentSize()
                    .pillPlacement(
                        center = { centerInRow(pill.position) + Offset(padPx, padPx) },
                        size = { pill.liveSize(restSize, liftedSize) },
                    ),
            )
        }
    }
}

@Composable
private fun SelectionPill(
    travelled: Float,
    lag: Float,
    bright: Boolean,
    modifier: Modifier = Modifier,
) {
    val light = ElementTheme.isLightTheme
    val fill = if (!bright) {
        ElementTheme.colors.bgAccentRest.copy(alpha = 0.14f)
    } else if (light) {
        Color.White.copy(alpha = 0.88f)
    } else {
        Color.White.copy(alpha = 0.34f)
    }
    val rim = Color.White.copy(alpha = if (light) 0.95f else 0.62f)
    Box(
        modifier
            .offset(x = TabWidth * travelled)
            .width(TabWidth)
            .fillMaxHeight()
            .graphicsLayer {
                val stretch = lag * PillStretch
                scaleX = 1f + stretch
                scaleY = 1f - stretch * PillSquash
                transformOrigin = TransformOrigin.Center
            }
            .then(
                if (bright) {
                    Modifier
                        .shadow(elevation = 8.dp, shape = BarShape, clip = false, ambientColor = Color.Black, spotColor = Color.Black)
                        .clip(BarShape)
                        .background(fill)
                        .border(width = 1.dp, color = rim, shape = BarShape)
                        .drawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = if (light) 0.55f else 0.28f),
                                    0.45f to Color.Transparent,
                                ),
                            )
                        }
                } else {
                    Modifier
                        .clip(BarShape)
                        .background(fill)
                },
            ),
    )
}

@Composable
private fun HomeTab(
    item: HomeNavigationBarItem,
    selected: Boolean,
    liquid: Boolean,
    reduced: Boolean,
    unreadCount: Int?,
    onClick: () -> Unit,
) {
    val label = stringResource(item.labelRes)
    val tint = tabTint(selected = selected, liquid = liquid)
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = if (reduced) snap() else GlassSpring,
        label = "aetherTabScale",
    )
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(TabWidth)
            .fillMaxHeight()
            .semantics(mergeDescendants = true) {
                this.selected = selected
                contentDescription = label
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = TabVerticalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        BadgedBox(
            badge = {
                if (unreadCount != null) {
                    UnreadIndicatorAtom(count = unreadCount.toLong())
                }
            },
        ) {
            Icon(
                imageVector = item.icon(isSelected = selected),
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .size(TabIconSize)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
            )
        }
        Spacer(Modifier.height(TabIconLabelGap))
        Text(
            text = label,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = ElementTheme.typography.fontBodyXsMedium.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp,
                lineHeight = 12.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

/**
 * Yuno `ExpandedStandaloneTab`: a circle with the same frost, edge and shadow as the tab capsule.
 * This replaces Element's solid accent floating action button.
 * Press briefly scales the circle so the tap reads as a physical push.
 */
@Composable
private fun GlassActionButton(
    liquid: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    onBoundsInWindow: (androidx.compose.ui.geometry.Rect) -> Unit = {},
) {
    val tint = if (liquid) glassContentColor() else ElementTheme.colors.iconPrimary
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // Animate both press-in and release so the circle dips and springs back (not snap-in).
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = GlassSpring,
        label = "aetherPlusPressScale",
    )
    val pressOffsetY by animateFloatAsState(
        targetValue = if (pressed) 2.5f else 0f,
        animationSpec = GlassSpring,
        label = "aetherPlusPressOffset",
    )
    Box(
        modifier = Modifier
            .size(BarHeight)
            .onGloballyPositioned { coords ->
                val pos = coords.positionInWindow()
                onBoundsInWindow(
                    androidx.compose.ui.geometry.Rect(
                        left = pos.x,
                        top = pos.y,
                        right = pos.x + coords.size.width,
                        bottom = pos.y + coords.size.height,
                    ),
                )
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = pressOffsetY
            }
            // Yuno ExpandedStandaloneTab: surface on the circle itself (same as TabCapsule).
            .then(
                if (liquid && isGlassSupported()) {
                    Modifier.yunoLiquidBar(CircleShape)
                } else {
                    Modifier.yunoBlurredBar(CircleShape)
                },
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .semantics {
                role = Role.Button
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = CompoundIcons.Plus(),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(TabIconSize),
        )
    }
}

@Composable
private fun tabTint(selected: Boolean, liquid: Boolean): Color {
    return if (liquid) {
        val glass = glassContentColor()
        if (selected) glass else glass.copy(alpha = 0.65f)
    } else if (selected) {
        ElementTheme.colors.iconPrimary
    } else {
        ElementTheme.colors.iconSecondary
    }
}

/** Yuno `rememberReducedMotion`: animator scale 0 snaps the pill instead of springing it. */
@Composable
private fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
}

@PreviewsDayNight
@Composable
internal fun AetherFloatingTabBarPreview() = ElementPreview {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF8EC5FF), Color(0xFFFFD6A5)),
                ),
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalLiquidGlassEnabled provides false) {
            AetherFloatingTabBar(
                selected = HomeNavigationBarItem.Chats,
                totalUnreadCount = 3,
                onItemClick = {},
                onActionClick = {},
                actionContentDescription = "New",
            )
        }
        CompositionLocalProvider(LocalLiquidGlassEnabled provides true) {
            AetherFloatingTabBar(
                selected = HomeNavigationBarItem.Spaces,
                totalUnreadCount = 3,
                onItemClick = {},
                onActionClick = {},
                actionContentDescription = "New",
            )
        }
    }
}
