/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.preferences.test

import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.preferences.api.store.RoomChatDesignStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class InMemoryRoomChatDesignStore(
    initial: Map<String, String> = emptyMap(),
) : RoomChatDesignStore {
    private val themes = MutableStateFlow(initial)
    private val customUris = MutableStateFlow<Map<String, String>>(emptyMap())

    override fun themeIdFlow(roomId: RoomId): Flow<String> =
        themes.map { it[roomId.value] ?: RoomChatDesignStore.DefaultThemeId }

    override suspend fun setThemeId(roomId: RoomId, themeId: String) {
        themes.value = if (themeId == RoomChatDesignStore.DefaultThemeId) {
            themes.value - roomId.value
        } else {
            themes.value + (roomId.value to themeId)
        }
    }

    override fun customBackgroundUriFlow(roomId: RoomId): Flow<String?> =
        customUris.map { it[roomId.value] }

    override suspend fun setCustomBackgroundUri(roomId: RoomId, uri: String?) {
        customUris.value = if (uri.isNullOrBlank()) {
            customUris.value - roomId.value
        } else {
            customUris.value + (roomId.value to uri)
        }
    }
}
