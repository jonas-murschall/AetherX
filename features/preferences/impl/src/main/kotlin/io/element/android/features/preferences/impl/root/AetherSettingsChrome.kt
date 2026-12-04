/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.preferences.impl.root

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import io.element.android.compound.theme.ElementTheme
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled
import io.element.android.libraries.aetherglass.backdrop.backdrops.layerBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.rememberLayerBackdrop
import io.element.android.libraries.aetherglass.glass.LocalAppBackdrop
import io.element.android.libraries.aetherglass.glass.isGlassSupported
import io.element.android.libraries.aetherglass.glass.yunoBlurredBar
import io.element.android.libraries.aetherglass.glass.yunoLiquidBar
import io.element.android.libraries.designsystem.components.button.BackButton
import io.element.android.libraries.designsystem.theme.aliasScreenTitle
import io.element.android.libraries.designsystem.theme.components.HorizontalDivider
import io.element.android.libraries.designsystem.theme.components.Scaffold
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.designsystem.utils.lazyColumnContentPadding
import io.element.android.libraries.designsystem.utils.scaffoldScrollableContentInsets
import java.util.Locale

/** Yuno `GroupShape` — inset floating settings cards. */
internal val AetherSettingsGroupShape = RoundedCornerShape(14.dp)

/** Yuno `GROUP_INSET`. */
internal val AetherSettingsGroupInset = 16.dp

/** Yuno text inset for row dividers (`ROW_INSET + ICON_SIZE + ICON_GAP`). */
private val AetherSettingsTextInset = 52.dp

/** Same capsule geometry as the home nav bar (`BarShape`). */
private val SettingsChromeShape = RoundedCornerShape(percent = 50)

private val SettingsTopBarInset = 12.dp
private val SettingsChromeHeight = 52.dp
private val SettingsTitleEndPaddingIdle = 8.dp
private val SettingsTitleEndPaddingScrolled = 18.dp

/** Scroll distance over which the top chrome morphs from plain text to glass capsule. */
private val SettingsChromeCollapseRange = 56.dp

/**
 * Settings root scaffold. At the top of the page the back + title are plain (no chip).
 * As the user scrolls, a content-width glass capsule (same [yunoLiquidBar] / [yunoBlurredBar]
 * as the home nav bar) fades and settles in behind them.
 */
@Composable
internal fun AetherSettingsPage(
    title: String,
    onBackClick: () -> Unit,
    settingsLiquidGlassEnabled: Boolean,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    val collapseRangePx = with(density) { SettingsChromeCollapseRange.toPx() }.coerceAtLeast(1f)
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
    val recordBackdrop = isGlassSupported()
    val liquid = settingsLiquidGlassEnabled

    CompositionLocalProvider(
        LocalAppBackdrop provides appBackdrop,
        LocalLiquidGlassEnabled provides liquid,
    ) {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .imePadding(),
            contentWindowInsets = scaffoldScrollableContentInsets,
            containerColor = ElementTheme.colors.bgCanvasDefault,
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = SettingsTopBarInset, vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    AetherSettingsTopChrome(
                        title = title,
                        onBackClick = onBackClick,
                        liquid = liquid,
                        chromeProgress = chromeProgress,
                    )
                }
            },
            snackbarHost = snackbarHost,
            content = { contentPadding ->
                Column(
                    modifier = Modifier
                        .then(if (recordBackdrop) Modifier.layerBackdrop(appBackdrop) else Modifier)
                        .verticalScroll(scrollState)
                        .padding(contentPadding + lazyColumnContentPadding)
                        .consumeWindowInsets(contentPadding + lazyColumnContentPadding)
                ) {
                    content()
                }
            },
        )
    }
}

/**
 * Back + title always drawn as normal chrome. A glass capsule (nav-bar recipe) sits behind
 * them and fades/scales in with [chromeProgress] (0 = plain, 1 = full glass chip).
 */
@Composable
private fun AetherSettingsTopChrome(
    title: String,
    onBackClick: () -> Unit,
    liquid: Boolean,
    chromeProgress: Float,
) {
    val titleEndPadding = lerp(
        SettingsTitleEndPaddingIdle,
        SettingsTitleEndPaddingScrolled,
        chromeProgress,
    )
    Box(
        modifier = Modifier
            .wrapContentWidth()
            .widthIn(max = 360.dp)
            .height(SettingsChromeHeight),
    ) {
        if (chromeProgress > 0.001f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        alpha = chromeProgress
                        val scale = 0.94f + 0.06f * chromeProgress
                        scaleX = scale
                        scaleY = scale
                    }
                    .then(
                        if (liquid && isGlassSupported()) {
                            Modifier.yunoLiquidBar(SettingsChromeShape)
                        } else {
                            Modifier.yunoBlurredBar(SettingsChromeShape)
                        },
                    ),
            )
        }
        Row(
            modifier = Modifier
                .wrapContentWidth()
                .fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(onClick = onBackClick)
            Text(
                modifier = Modifier
                    .semantics { heading() }
                    .padding(end = titleEndPadding),
                text = title,
                style = ElementTheme.typography.aliasScreenTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = ElementTheme.colors.textPrimary,
            )
        }
    }
}

/**
 * Large page title under the top bar, matching Yuno's `SettingsPageTitle`.
 */
@Composable
internal fun AetherSettingsPageTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = ElementTheme.typography.fontHeadingLgBold,
        color = ElementTheme.colors.textPrimary,
        modifier = modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 14.dp),
    )
}

/**
 * One inset floating card of preference rows (Yuno `SettingsGroup`).
 * Uppercase [header] sits above the card; rows are clipped into a rounded surface.
 */
@Composable
internal fun AetherSettingsGroup(
    modifier: Modifier = Modifier,
    header: String? = null,
    topSpacing: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (header != null) {
        Text(
            text = header.uppercase(Locale.ROOT),
            style = ElementTheme.typography.fontBodySmMedium,
            color = ElementTheme.colors.textSecondary,
            modifier = Modifier.padding(
                start = AetherSettingsGroupInset + 4.dp,
                end = AetherSettingsGroupInset,
                top = 20.dp,
                bottom = 8.dp,
            ),
        )
    } else {
        Spacer(Modifier.height(topSpacing))
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AetherSettingsGroupInset)
            .shadow(
                elevation = 8.dp,
                shape = AetherSettingsGroupShape,
                clip = false,
                ambientColor = ElementTheme.colors.bgCanvasDefault.copy(alpha = 0.12f),
                spotColor = ElementTheme.colors.bgCanvasDefault.copy(alpha = 0.18f),
            )
            .clip(AetherSettingsGroupShape)
            .background(ElementTheme.colors.bgSubtleSecondary),
    ) {
        content()
    }
}

/** Hairline between rows, inset to the title column like Yuno `RowDivider`. */
@Composable
internal fun AetherSettingsRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = AetherSettingsTextInset),
        thickness = 0.5.dp,
        color = ElementTheme.colors.borderDisabled,
    )
}
