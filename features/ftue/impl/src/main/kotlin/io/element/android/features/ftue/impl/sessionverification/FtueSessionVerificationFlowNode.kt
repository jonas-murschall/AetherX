/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2024, 2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.ftue.impl.sessionverification

import android.os.Parcelable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.bumble.appyx.core.modality.BuildContext
import com.bumble.appyx.core.node.Node
import com.bumble.appyx.core.plugin.Plugin
import com.bumble.appyx.navmodel.backstack.BackStack
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedInject
import io.element.android.annotations.ContributesNode
import io.element.android.features.logout.api.direct.DirectLogoutEvent
import io.element.android.features.logout.api.direct.DirectLogoutState
import io.element.android.features.logout.api.direct.DirectLogoutView
import io.element.android.features.securebackup.api.SecureBackupEntryPoint
import io.element.android.libraries.architecture.BackstackView
import io.element.android.libraries.architecture.BaseFlowNode
import io.element.android.libraries.architecture.Presenter
import io.element.android.libraries.architecture.callback
import io.element.android.libraries.di.SessionScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.parcelize.Parcelize

@ContributesNode(SessionScope::class)
@AssistedInject
class FtueSessionVerificationFlowNode(
    @Assisted buildContext: BuildContext,
    @Assisted plugins: List<Plugin>,
    private val secureBackupEntryPoint: SecureBackupEntryPoint,
    private val directLogoutPresenter: Presenter<DirectLogoutState>,
    private val directLogoutView: DirectLogoutView,
) : BaseFlowNode<FtueSessionVerificationFlowNode.NavTarget>(
    backstack = BackStack(
        initialElement = NavTarget.EnterRecoveryKey,
        savedStateMap = buildContext.savedStateMap,
    ),
    buildContext = buildContext,
    plugins = plugins,
) {
    sealed interface NavTarget : Parcelable {
        @Parcelize
        data object EnterRecoveryKey : NavTarget
    }

    interface Callback : Plugin {
        fun onDone()
    }

    private val callback: Callback = callback()
    private val signOutRequests = Channel<Unit>(Channel.CONFLATED)

    override fun resolve(navTarget: NavTarget, buildContext: BuildContext): Node {
        check(navTarget == NavTarget.EnterRecoveryKey)
        return secureBackupEntryPoint.createNode(
            parentNode = this,
            buildContext = buildContext,
            params = SecureBackupEntryPoint.Params(SecureBackupEntryPoint.InitialTarget.EnterRecoveryKey),
            callback = object : SecureBackupEntryPoint.Callback {
                override fun onDone() {
                    // Recovery already verified the device. Do not open interactive verification.
                    callback.onDone()
                }

                override fun onSignOut() = signOut()
            },
        )
    }

    private fun signOut() {
        signOutRequests.trySend(Unit)
    }

    @Composable
    override fun View(modifier: Modifier) {
        BackstackView()

        val directLogoutState = directLogoutPresenter.present()
        val logoutEventSink by rememberUpdatedState(directLogoutState.eventSink)
        LaunchedEffect(Unit) {
            signOutRequests.receiveAsFlow().collect {
                // Nothing can be lost before the identity is confirmed, so there is no need to ask for confirmation.
                logoutEventSink(DirectLogoutEvent.Logout(ignoreSdkError = false, skipConfirmation = true))
            }
        }
        directLogoutView.Render(state = directLogoutState)
    }
}
