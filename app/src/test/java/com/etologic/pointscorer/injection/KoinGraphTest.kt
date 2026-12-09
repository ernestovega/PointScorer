package com.etologic.pointscorer.injection

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.data.AppDatabase
import com.etologic.pointscorer.data.GamesRepository
import com.etologic.pointscorer.data.LegacyScoresImporter
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** The application starts Koin; every singleton the app needs can be built. */
@RunWith(AndroidJUnit4::class)
class KoinGraphTest {

    @Test
    fun `the koin graph builds`() {
        val koin = GlobalContext.get()
        assertThat(koin.get<AppDatabase>()).isNotNull()
        assertThat(koin.get<GamesRepository>()).isNotNull()
        assertThat(koin.get<LegacyScoresImporter>()).isNotNull()
    }
}
