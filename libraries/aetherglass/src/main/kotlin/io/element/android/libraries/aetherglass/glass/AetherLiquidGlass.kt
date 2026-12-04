/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.aetherglass.glass

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.element.android.compound.theme.ElementTheme
import io.element.android.libraries.aetherglass.LocalLiquidGlassEnabled
import io.element.android.libraries.aetherglass.backdrop.Backdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.LayerBackdrop
import io.element.android.libraries.aetherglass.backdrop.backdrops.emptyBackdrop
import io.element.android.libraries.aetherglass.backdrop.drawBackdrop
import io.element.android.libraries.aetherglass.backdrop.effects.blur
import io.element.android.libraries.aetherglass.backdrop.effects.colorControls
import io.element.android.libraries.aetherglass.backdrop.effects.lens
import io.element.android.libraries.aetherglass.backdrop.highlight.Highlight

/**
 * The recorded page content a glass surface samples. Empty until a screen provides the layer
 * (Home or Settings), so a preview still draws the tint instead of crashing.
 */
val LocalAppBackdrop = staticCompositionLocalOf<Backdrop> { emptyBackdrop() }

/**
 * Backdrop for floating glass menus (Plus, attachments, overflow). Prefer a [io.element.android.libraries.aetherglass.backdrop.backdrops.SnapshotBackdrop]
 * so the panel shows a correct still of the page — not a live LayerBackdrop warped by the open
 * animation, and not a broken sample from an Android Popup window.
 */
val LocalGlassMenuBackdrop = staticCompositionLocalOf<Backdrop?> { null }

/** The bar's own glass, exported so the selection lens can refract it. Yuno `LocalGlassExport`. */
val LocalGlassExport = compositionLocalOf<LayerBackdrop?> { null }

fun isGlassSupported(sdkInt: Int = Build.VERSION.SDK_INT): Boolean =
    sdkInt >= Build.VERSION_CODES.S

private const val VIBRANCY = 1f
private const val BLUR_RADIUS_DP = 8f
private const val LENS_HEIGHT = 0.5f
private const val LENS_AMOUNT = 0.5f
private const val LENS_MAX_DP = 48f
private const val SURFACE_OPACITY = 0.4f
private const val GLASS_RESOLUTION_SCALE = 0.33f

/** Yuno `GLASS_EDGE_WIDTH` / `GLASS_EDGE_COLOR`. */
val GlassEdgeWidth = 0.5.dp
val GlassEdgeColor = Color.White.copy(alpha = 0.10f)

private const val DARK_INDICATOR_OPACITY = 0.14f

/** Haze's regular blur, which Yuno uses on the bar while Liquid Glass is off. */
private const val HAZE_BLUR_RADIUS_DP = 20f

/** Yuno tints the off-state blur with the container at this alpha. */
private const val HAZE_TINT_ALPHA = 0.72f

@Composable
fun glassContentColor(): Color =
    if (ElementTheme.isLightTheme) Color.Black else Color.White

@Composable
fun glassIndicatorColor(): Color =
    if (ElementTheme.colors.bgCanvasDefault.luminance() > 0.5f) {
        Color.White.copy(alpha = 0.5f)
    } else {
        Color.White.copy(alpha = DARK_INDICATOR_OPACITY)
    }

/**
 * Yuno `Modifier.liquidGlass`. Samples [LocalAppBackdrop], blurs it, and from API 33 refracts it.
 * Below API 31 this is a no-op and the caller keeps the fill painted underneath.
 */
@Composable
fun Modifier.liquidGlass(shape: CornerBasedShape): Modifier {
    if (!isGlassSupported() || !LocalLiquidGlassEnabled.current) return this
    val backdrop = LocalAppBackdrop.current
    val exportedBackdrop = LocalGlassExport.current
    val density = LocalDensity.current
    val blurPx = with(density) { BLUR_RADIUS_DP.dp.toPx() } * GLASS_RESOLUTION_SCALE
    val lensHeightPx = with(density) { (LENS_HEIGHT * LENS_MAX_DP).dp.toPx() } * GLASS_RESOLUTION_SCALE
    val lensAmountPx = with(density) { (LENS_AMOUNT * LENS_MAX_DP).dp.toPx() } * GLASS_RESOLUTION_SCALE
    val themeTint = if (ElementTheme.colors.bgCanvasDefault.luminance() > 0.5f) {
        Color(0xFFFAFAFA)
    } else {
        Color(0xFF121212)
    }
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            colorControls(saturation = 1f + 0.5f * VIBRANCY)
            blur(blurPx)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                lens(
                    refractionHeight = lensHeightPx,
                    refractionAmount = lensAmountPx,
                    depthEffect = true,
                    chromaticAberration = true,
                )
            }
        },
        highlight = { Highlight.Default },
        onDrawSurface = { drawRect(color = themeTint.copy(alpha = SURFACE_OPACITY)) },
        exportedBackdrop = exportedBackdrop,
        backdropScale = GLASS_RESOLUTION_SCALE,
    )
}

/**
 * Yuno's bar with Liquid Glass off: a blurred sample of the page (Haze regular), a 0.72 container
 * tint, a hairline, and optionally the soft black shadow. Below API 31 the blur cannot run, so the fill is solid.
 *
 * @param elevated when false, skips the drop shadow (useful for floating chat composer chips over a timeline).
 */
@Composable
fun Modifier.yunoBlurredBar(shape: Shape, elevated: Boolean = true): Modifier {
    val corner = shape as? CornerBasedShape ?: return this
    val container = if (ElementTheme.isLightTheme) Color(0xFFFAFAFA) else Color(0xFF121212)
    val base = if (elevated) {
        this.shadow(
            elevation = 12.dp,
            shape = shape,
            clip = false,
            ambientColor = Color.Black,
            spotColor = Color.Black,
        )
    } else {
        this
    }
    if (!isGlassSupported()) {
        return base
            .background(container, shape)
            .border(GlassEdgeWidth, GlassEdgeColor, shape)
    }
    val density = LocalDensity.current
    val blurPx = with(density) { HAZE_BLUR_RADIUS_DP.dp.toPx() } * GLASS_RESOLUTION_SCALE
    // Yuno `NavBar.navBarSurface`: filled capsule first, Haze/blur sits on top, then hairline.
    return base
        .background(container, shape)
        .clip(shape)
        .drawBackdrop(
            backdrop = LocalAppBackdrop.current,
            shape = { corner },
            effects = { blur(blurPx) },
            highlight = { null },
            shadow = { null },
            onDrawSurface = { drawRect(container.copy(alpha = HAZE_TINT_ALPHA)) },
            backdropScale = GLASS_RESOLUTION_SCALE,
        )
        .border(GlassEdgeWidth, GlassEdgeColor, shape)
}

/**
 * Yuno `GlassNavBar` / FloatingTabBar `tabBarContentModifier`: transparent Material fill,
 * [liquidGlass] paints refraction + surface tint. No opaque underlay (that made the Plus
 * circle read as a solid disc next to the frosted tab pill). Elevation 0 — glass brings its own shadow.
 */
@Composable
fun Modifier.yunoLiquidBar(shape: Shape): Modifier {
    val corner = shape as? CornerBasedShape ?: return this
    return this
        .clip(shape)
        .liquidGlass(corner)
}

/** Yuno menu frost blur (stronger than the bar so the page reads through the slab). */
private const val MENU_BLUR_RADIUS_DP = 24f
private const val MENU_BACKDROP_SCALE = 0.25f
private const val MENU_FROST_LIGHT_ALPHA = 0.72f
private const val MENU_FROST_DARK_ALPHA = 0.60f

/**
 * Plus / overflow menu with Liquid Glass on — same recipe as [yunoLiquidBar] / [liquidGlass]
 * (vibrancy, blur, lens + chromatic aberration, edge highlight).
 *
 * Samples [LocalAppBackdrop] like the floating tab bar so the look matches the chrome.
 * Scale-undo in LayerBackdrop keeps the sample aligned while the panel grows in.
 * Outer rim is drawn by the menu itself.
 */
@Composable
fun Modifier.yunoMenuLiquid(shape: Shape): Modifier {
    val corner = shape as? CornerBasedShape ?: return this
    val container = if (ElementTheme.isLightTheme) Color(0xFFFAFAFA) else Color(0xFF121212)
    if (!isGlassSupported() || !LocalLiquidGlassEnabled.current) {
        return clip(shape).background(container.copy(alpha = 0.92f), shape)
    }
    val density = LocalDensity.current
    val blurPx = with(density) { BLUR_RADIUS_DP.dp.toPx() } * GLASS_RESOLUTION_SCALE
    val lensHeightPx = with(density) { (LENS_HEIGHT * LENS_MAX_DP).dp.toPx() } * GLASS_RESOLUTION_SCALE
    val lensAmountPx = with(density) { (LENS_AMOUNT * LENS_MAX_DP).dp.toPx() } * GLASS_RESOLUTION_SCALE
    // Live page sample — same source as the bottom bar — so Liquid Glass matches the chrome.
    val backdrop = LocalAppBackdrop.current
    return this
        .background(container, shape)
        .clip(shape)
        .drawBackdrop(
            backdrop = backdrop,
            shape = { corner },
            effects = {
                colorControls(saturation = 1f + 0.5f * VIBRANCY)
                blur(blurPx)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    lens(
                        refractionHeight = lensHeightPx,
                        refractionAmount = lensAmountPx,
                        depthEffect = true,
                        chromaticAberration = true,
                    )
                }
            },
            highlight = { Highlight.Default },
            shadow = { null },
            onDrawSurface = { drawRect(color = container.copy(alpha = SURFACE_OPACITY)) },
            backdropScale = GLASS_RESOLUTION_SCALE,
        )
}

/**
 * Plus-menu panel with Liquid Glass off: blurred page sample + frost tint.
 * Prefers [LocalGlassMenuBackdrop] (snapshot) so open/scale animation cannot warp the blur.
 */
@Composable
fun Modifier.yunoMenuFrost(shape: Shape): Modifier {
    val corner = shape as? CornerBasedShape ?: return this
    val container = if (ElementTheme.isLightTheme) Color(0xFFFAFAFA) else Color(0xFF121212)
    val tintAlpha = if (ElementTheme.isLightTheme) MENU_FROST_LIGHT_ALPHA else MENU_FROST_DARK_ALPHA
    if (!isGlassSupported()) {
        return clip(shape).background(container.copy(alpha = tintAlpha), shape)
    }
    val density = LocalDensity.current
    val blurPx = with(density) { MENU_BLUR_RADIUS_DP.dp.toPx() } * MENU_BACKDROP_SCALE
    val backdrop = LocalGlassMenuBackdrop.current ?: LocalAppBackdrop.current
    return clip(shape)
        .drawBackdrop(
            backdrop = backdrop,
            shape = { corner },
            effects = {
                colorControls(saturation = 1f)
                blur(blurPx)
            },
            highlight = { null },
            shadow = { null },
            onDrawSurface = { drawRect(container.copy(alpha = tintAlpha)) },
            backdropScale = MENU_BACKDROP_SCALE,
        )
}
