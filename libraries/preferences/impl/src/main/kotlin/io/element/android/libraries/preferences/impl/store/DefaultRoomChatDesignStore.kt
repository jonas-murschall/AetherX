/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.preferences.impl.store

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import io.element.android.libraries.matrix.api.core.RoomId
import io.element.android.libraries.preferences.api.store.PreferenceDataStoreFactory
import io.element.android.libraries.preferences.api.store.RoomChatDesignStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@ContributesBinding(AppScope::class)
@Inject
class DefaultRoomChatDesignStore(
    preferenceDataStoreFactory: PreferenceDataStoreFactory,
) : RoomChatDesignStore {
    private val store = preferenceDataStoreFactory.create("elementx_room_chat_design")

    override fun themeIdFlow(roomId: RoomId): Flow<String> {
        val key = stringPreferencesKey(roomId.value)
        return store.data.map { prefs ->
            prefs[key] ?: RoomChatDesignStore.DefaultThemeId
        }
    }

    override suspend fun setThemeId(roomId: RoomId, themeId: String) {
        val key = stringPreferencesKey(roomId.value)
        store.edit { prefs ->
            if (themeId == RoomChatDesignStore.DefaultThemeId) {
                prefs.remove(key)
            } else {
                prefs[key] = themeId
            }
        }
    }

    override fun customBackgroundUriFlow(roomId: RoomId): Flow<String?> {
        val key = stringPreferencesKey(customKey(roomId))
        return store.data.map { prefs -> prefs[key] }
    }

    override suspend fun setCustomBackgroundUri(roomId: RoomId, uri: String?) {
        val key = stringPreferencesKey(customKey(roomId))
        store.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(key)
            } else {
                prefs[key] = uri
            }
        }
    }

    private fun customKey(roomId: RoomId) = "custom_bg:${roomId.value}"
}
