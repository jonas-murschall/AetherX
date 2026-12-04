/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.startchat.api

import android.os.Parcelable
import com.bumble.appyx.core.modality.BuildContext
import com.bumble.appyx.core.node.Node
import com.bumble.appyx.core.plugin.Plugin
import io.element.android.libraries.architecture.FeatureEntryPoint
import io.element.android.libraries.architecture.NodeInputs
import io.element.android.libraries.matrix.api.core.RoomIdOrAlias
import kotlinx.parcelize.Parcelize

interface StartChatEntryPoint : FeatureEntryPoint {
    sealed interface InitialTarget : Parcelable {
        /** Full Start Chat screen (user search + action list). */
        @Parcelize
        data object Root : InitialTarget

        /** Create-room flow only (Plus menu → New room). */
        @Parcelize
        data object NewRoom : InitialTarget

        /** Join by address sheet (Plus menu). */
        @Parcelize
        data object JoinByAddress : InitialTarget
    }

    data class Params(
        val initialElement: InitialTarget = InitialTarget.Root,
    ) : NodeInputs

    fun createNode(
        parentNode: Node,
        buildContext: BuildContext,
        callback: Callback,
        params: Params = Params(),
    ): Node

    interface Callback : Plugin {
        fun onRoomCreated(roomIdOrAlias: RoomIdOrAlias, serverNames: List<String>)
        fun navigateToRoomDirectory()
    }
}
