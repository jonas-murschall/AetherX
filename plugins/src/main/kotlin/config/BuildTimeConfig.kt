/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package config

object BuildTimeConfig {
    // Install identity. Distinct from Element X (`io.element.android.x`) so both apps can sit side by side.
    // Kotlin packages and the app `namespace` stay `io.element.android.*`. Those are the R/BuildConfig packages, not the install id.
    const val APPLICATION_ID = "de.aether.x"
    const val APPLICATION_NAME = "Aether X"
    // OAuth custom scheme. matrix.org (MAS) only accepts a native redirect whose scheme is the
    // reverse-DNS of the client_uri host `element.io`, so it must start with `io.element.`.
    // `de.aether.x` is rejected as invalid_redirect_uri. `io.element.android` would pass, but Element X
    // already owns that scheme. `io.element.aether` passes the same check and stays unique.
    // Debug and nightly append `.debug` / `.nightly` in app/build.gradle.kts.
    // The install id stays APPLICATION_ID (`de.aether.x`) and is independent of this scheme.
    val METADATA_HOST_REVERSED: String? = "io.element.aether"
    val OAUTH_CLIENT_URL_PATH: String? = "apps/android"
    val URL_WEBSITE: String? = null
    val URL_LOGO: String? = null
    val URL_COPYRIGHT: String? = null
    val URL_ACCEPTABLE_USE: String? = null
    val URL_PRIVACY: String? = null
    val URL_POLICY: String? = null
    val SERVICES_MAPTILER_BASE_URL: String? = null
    val SERVICES_MAPTILER_APIKEY: String? = null
    val SERVICES_MAPTILER_LIGHT_MAPID: String? = null
    val SERVICES_MAPTILER_DARK_MAPID: String? = null
    val SERVICES_POSTHOG_HOST: String? = null
    val SERVICES_POSTHOG_APIKEY: String? = null
    val SERVICES_SENTRY_DSN: String? = null
    val SERVICES_SENTRY_DSN_RUST: String? = null
    val BUG_REPORT_URL: String? = null
    val BUG_REPORT_APP_NAME: String? = null
    const val PUSH_CONFIG_INCLUDE_FIREBASE: Boolean = true
    const val PUSH_CONFIG_INCLUDE_UNIFIED_PUSH: Boolean = true
    val PUSHER_APP_ID_RELEASE: String? = null
    val PUSHER_APP_ID_DEBUG: String? = null
    val PUSHER_APP_ID_NIGHTLY: String? = null
    const val ELEMENT_LINKS_ENABLED: Boolean = true
    const val ELEMENT_MOBILE_LINK_PATH: String = "/element/"
}
