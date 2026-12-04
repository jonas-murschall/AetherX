/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.designsystem.chatdesign

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

/**
 * Tint overrides for the chat composer (field text + action icons) so they stay
 * readable on strong chat-design backdrops. Null = Element theme defaults.
 */
@Immutable
data class ChatComposerColors(
    val text: Color,
    val placeholder: Color,
    val icon: Color,
)

val LocalChatComposerColors = staticCompositionLocalOf<ChatComposerColors?> { null }

val LocalChatCustomBackgroundUri = staticCompositionLocalOf<String?> { null }

private val LightComposer = ChatComposerColors(
    text = Color(0xFF111111),
    placeholder = Color(0xFF111111).copy(alpha = 0.45f),
    icon = Color(0xFF111111),
)

private val DarkComposer = ChatComposerColors(
    text = Color.White,
    placeholder = Color.White.copy(alpha = 0.55f),
    icon = Color.White,
)

fun composerColorsForLuminance(luminance: Float): ChatComposerColors =
    if (luminance > 0.45f) LightComposer else DarkComposer

/** Derive composer colours from the active chat design backdrop. */
fun composerColorsForDesign(design: ChatDesignTheme): ChatComposerColors? {
    if (design.id == ChatDesignCatalog.DefaultId) return null
    val sample = when (val bg = design.backdrop) {
        is ChatBackdrop.Solid -> bg.color.takeUnless { it == Color.Transparent } ?: return null
        is ChatBackdrop.VerticalGradient -> averageColor(bg.top, bg.bottom)
        is ChatBackdrop.DiagonalGradient -> averageColor(bg.start, bg.end)
        is ChatBackdrop.PatternDots -> bg.base
        ChatBackdrop.CustomImage -> return DarkComposer // until image is sampled
    }
    return composerColorsForLuminance(sample.luminance())
}

private fun averageColor(a: Color, b: Color): Color = Color(
    red = (a.red + b.red) / 2f,
    green = (a.green + b.green) / 2f,
    blue = (a.blue + b.blue) / 2f,
    alpha = 1f,
)

/**
 * Resolves composer colours for the active design, sampling custom photo luminance when needed.
 */
@Composable
fun rememberComposerColorsForChat(
    design: ChatDesignTheme,
    customImageUri: String?,
): ChatComposerColors? {
    if (design.id == ChatDesignCatalog.DefaultId) return null
    if (design.backdrop !is ChatBackdrop.CustomImage) {
        return remember(design.id) { composerColorsForDesign(design) }
    }
    return rememberCustomImageComposerColors(customImageUri)
}

@Composable
fun rememberCustomImageComposerColors(uri: String?): ChatComposerColors {
    var colors by remember(uri) { mutableStateOf(DarkComposer) }
    val context = LocalContext.current
    LaunchedEffect(uri) {
        if (uri.isNullOrBlank()) {
            colors = DarkComposer
            return@LaunchedEffect
        }
        val sampled = withContext(Dispatchers.IO) {
            runCatching {
                val parsed = uri.toUri()
                val stream = when (parsed.scheme) {
                    "file" -> parsed.path?.let { java.io.File(it).inputStream() }
                    else -> context.contentResolver.openInputStream(parsed)
                } ?: return@runCatching DarkComposer
                stream.use { input ->
                    val options = BitmapFactory.Options().apply { inSampleSize = 16 }
                    val bitmap = BitmapFactory.decodeStream(input, null, options)
                        ?: return@runCatching DarkComposer
                    composerColorsForLuminance(averageLuminance(bitmap))
                }
            }.getOrDefault(DarkComposer)
        }
        colors = sampled
    }
    return colors
}

private fun averageLuminance(bitmap: Bitmap): Float {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return 0.2f
    val step = max(1, min(w, h) / 12)
    var total = 0.0
    var count = 0
    var y = 0
    while (y < h) {
        var x = 0
        while (x < w) {
            val color = Color(bitmap.getPixel(x, y))
            total += color.luminance()
            count++
            x += step
        }
        y += step
    }
    return if (count == 0) 0.2f else (total / count).toFloat()
}
