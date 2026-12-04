/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2023-2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.appconfig

object ApplicationConfig {
    /**
     * Application name used in the UI for string. If empty, the value is taken from the resources `R.string.app_name`.
     * Note that this value is not used for the launcher icon.
     * Empty on purpose, so the launcher name comes from `BuildTimeConfig.APPLICATION_NAME` via `R.string.app_name`:
     * - "Aether X" for release builds;
     * - "Aether X dbg" for debug builds;
     * - "Aether X nightly" for nightly builds.
     */
    const val APPLICATION_NAME: String = ""

    /**
     * Used in the strings to reference this client.
     * Cannot be empty.
     */
    const val PRODUCTION_APPLICATION_NAME: String = "Aether X"

    /**
     * Name of the desktop client in the other-device sign-in copy.
     * Stays "Element": that flow still talks about Element on another device, not this app.
     * Do not point it at "Aether X" until that flow is removed.
     */
    const val DESKTOP_APPLICATION_NAME: String = "Element"
}
