/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.messages.impl.chatdesign

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.element.android.compound.theme.ElementTheme
import io.element.android.features.messages.impl.R

/**
 * Centered sheet grabber: grey in light mode, white in dark mode.
 * [onDrag] receives positive deltas when the user drags down.
 */
@Composable
fun AetherSheetDragHandle(
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val handleColor = if (ElementTheme.isLightTheme) {
        Color(0xFF9A9A9E)
    } else {
        Color.White.copy(alpha = 0.48f)
    }
    val a11y = stringResource(R.string.aether_sheet_drag_handle_a11y)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .semantics { contentDescription = a11y }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount -> onDrag(dragAmount) },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragEnd,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .padding(top = 4.dp)
                .width(36.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(handleColor),
        )
    }
}
