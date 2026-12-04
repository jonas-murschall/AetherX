/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.aetherglass

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Mirrors Yuno's `LocalLiquidGlassEnabled`. Home and Settings provide their own preference value.
 * Default is off so glass consumers that forget the provider stay frosted / non-lens.
 */
val LocalLiquidGlassEnabled = staticCompositionLocalOf { false }
