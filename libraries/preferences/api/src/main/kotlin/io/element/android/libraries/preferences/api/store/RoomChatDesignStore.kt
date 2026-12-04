/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.preferences.api.store

import io.element.android.libraries.matrix.api.core.RoomId
import kotlinx.coroutines.flow.Flow

/**
 * Per-room chat look preference.
 * [themeIdFlow] stores a catalog id (or [CustomThemeId]); [customBackgroundUriFlow] holds the
 * content URI for a user-picked gallery image used when the theme is custom.
 */
interface RoomChatDesignStore {
    fun themeIdFlow(roomId: RoomId): Flow<String>
    suspend fun setThemeId(roomId: RoomId, themeId: String)

    fun customBackgroundUriFlow(roomId: RoomId): Flow<String?>
    suspend fun setCustomBackgroundUri(roomId: RoomId, uri: String?)

    companion object {
        const val DefaultThemeId = "default"
        const val CustomThemeId = "custom"
    }
}
