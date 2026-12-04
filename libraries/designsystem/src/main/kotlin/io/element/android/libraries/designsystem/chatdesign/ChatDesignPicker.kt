/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.designsystem.chatdesign

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.libraries.designsystem.R
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.Text
import io.element.android.libraries.designsystem.theme.messageFromMeBackground
import io.element.android.libraries.designsystem.theme.messageFromOtherBackground

@Composable
fun ChatDesignPicker(
    selectedThemeId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    /** Opens the system gallery (same path as chat Plus → gallery). */
    onPickCustomImage: (() -> Unit)? = null,
    /** Clears the custom photo and typically falls back to Default. */
    onClearCustomImage: (() -> Unit)? = null,
    customBackgroundUri: String? = null,
) {
    val hasCustomPhoto = !customBackgroundUri.isNullOrBlank()
    val resolvedSelected = ChatDesignCatalog.byId(selectedThemeId).id
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.aether_chat_design_title),
            style = ElementTheme.typography.fontHeadingSmMedium,
            color = ElementTheme.colors.textPrimary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ChatDesignCatalog.themes.forEach { theme ->
                ChatDesignPreviewCard(
                    theme = theme,
                    selected = theme.id == resolvedSelected,
                    onClick = {
                        if (theme.id == ChatDesignCatalog.CustomId) {
                            if (!hasCustomPhoto && onPickCustomImage != null) {
                                onPickCustomImage()
                            } else {
                                onSelect(theme.id)
                            }
                        } else {
                            onSelect(theme.id)
                        }
                    },
                    onLongClick = if (theme.id == ChatDesignCatalog.CustomId) onPickCustomImage else null,
                    customBackgroundUri = customBackgroundUri.takeIf { theme.id == ChatDesignCatalog.CustomId },
                    modifier = Modifier.weight(1f),
                )
            }
            // Keep two-column rhythm if catalog ever grows odd.
            if (ChatDesignCatalog.themes.size < 2) {
                Spacer(Modifier.weight(1f))
            }
        }
        if (hasCustomPhoto && (onPickCustomImage != null || onClearCustomImage != null)) {
            CustomPhotoActions(
                onChange = onPickCustomImage,
                onRemove = onClearCustomImage,
            )
        }
    }
}

@Composable
private fun CustomPhotoActions(
    onChange: (() -> Unit)?,
    onRemove: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (onChange != null) {
            Text(
                text = stringResource(R.string.aether_chat_design_custom_change),
                style = ElementTheme.typography.fontBodyMdMedium,
                color = ElementTheme.colors.textActionPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onChange)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        if (onRemove != null) {
            Text(
                text = stringResource(R.string.aether_chat_design_custom_remove),
                style = ElementTheme.typography.fontBodyMdMedium,
                color = ElementTheme.colors.textCriticalPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onRemove)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun ChatDesignPreviewCard(
    theme: ChatDesignTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    customBackgroundUri: String? = null,
) {
    val shape = RoundedCornerShape(14.dp)
    val selectionBorder = if (ElementTheme.isLightTheme) {
        ElementTheme.colors.textPrimary
    } else {
        Color.White
    }
    Box(
        modifier = modifier
            .aspectRatio(0.72f)
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.border(2.dp, selectionBorder, shape)
                } else {
                    Modifier.border(
                        1.dp,
                        if (ElementTheme.isLightTheme) {
                            Color.Black.copy(alpha = 0.08f)
                        } else {
                            Color.White.copy(alpha = 0.10f)
                        },
                        shape,
                    )
                }
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        ChatDesignBackdrop(
            backdrop = theme.backdrop,
            modifier = Modifier.fillMaxSize(),
            customImageUri = customBackgroundUri,
        )
        if (theme.id == ChatDesignCatalog.CustomId && customBackgroundUri.isNullOrBlank()) {
            Icon(
                imageVector = CompoundIcons.Image(),
                contentDescription = stringResource(R.string.aether_chat_design_custom_pick),
                tint = ElementTheme.colors.iconPrimary,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp),
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PreviewBubble(
                    color = if (theme.id == ChatDesignCatalog.DefaultId) {
                        ElementTheme.colors.messageFromOtherBackground
                    } else {
                        theme.otherBubbleColor
                    },
                    alignEnd = false,
                )
                PreviewBubble(
                    color = if (theme.id == ChatDesignCatalog.DefaultId) {
                        ElementTheme.colors.messageFromMeBackground
                    } else {
                        theme.bubbleColor
                    },
                    alignEnd = true,
                )
            }
        }
        Text(
            text = stringResource(theme.titleRes),
            style = ElementTheme.typography.fontBodyXsMedium,
            color = ElementTheme.colors.textPrimary,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ElementTheme.colors.bgCanvasDefault.copy(alpha = 0.72f))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(selectionBorder),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = CompoundIcons.Check(),
                    contentDescription = null,
                    tint = if (ElementTheme.isLightTheme) Color.White else Color.Black,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
private fun PreviewBubble(
    color: Color,
    alignEnd: Boolean,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .width(42.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color),
        )
    }
}

@Composable
fun ChatDesignBackdrop(
    backdrop: ChatBackdrop,
    modifier: Modifier = Modifier,
    customImageUri: String? = LocalChatCustomBackgroundUri.current,
) {
    when (backdrop) {
        is ChatBackdrop.Solid -> {
            val color = if (backdrop.color == Color.Transparent) {
                ElementTheme.colors.bgCanvasDefault
            } else {
                backdrop.color
            }
            Box(modifier.background(color))
        }
        is ChatBackdrop.VerticalGradient -> {
            Box(
                modifier.background(
                    Brush.verticalGradient(listOf(backdrop.top, backdrop.bottom))
                )
            )
        }
        is ChatBackdrop.DiagonalGradient -> {
            Box(
                modifier.background(
                    Brush.linearGradient(listOf(backdrop.start, backdrop.end))
                )
            )
        }
        is ChatBackdrop.PatternDots -> {
            Box(modifier.background(backdrop.base)) {
                Canvas(Modifier.fillMaxSize()) {
                    val step = 28.dp.toPx()
                    var y = step / 2f
                    while (y < size.height) {
                        var x = step / 2f
                        while (x < size.width) {
                            drawCircle(
                                color = backdrop.dot.copy(alpha = 0.45f),
                                radius = 1.6.dp.toPx(),
                                center = Offset(x, y),
                            )
                            x += step
                        }
                        y += step
                    }
                }
            }
        }
        ChatBackdrop.CustomImage -> {
            if (!customImageUri.isNullOrBlank()) {
                AsyncImage(
                    model = customImageUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = modifier.background(ElementTheme.colors.bgCanvasDefault),
                )
            } else {
                Box(modifier.background(ElementTheme.colors.bgSubtleSecondary))
            }
        }
    }
}
