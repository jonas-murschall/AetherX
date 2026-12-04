/*
 * Copyright (c) 2025 Element Creations Ltd.
 * Copyright 2024, 2025 New Vector Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.preferences.impl.root

import com.google.common.truth.Truth.assertThat
import io.element.android.libraries.matrix.test.core.aBuildMeta
import kotlinx.coroutines.test.runTest
import org.junit.Test

class VersionFormatterTest {
    @Test
    fun `version formatter returns the application name`() = runTest {
        val sut = DefaultVersionFormatter(
            buildMeta = aBuildMeta(
                applicationName = "Aether X",
                gitBranchName = "main",
                versionName = "26.11.1",
                versionCode = 123
            )
        )
        assertThat(sut.get()).isEqualTo("Aether X")
    }
}
