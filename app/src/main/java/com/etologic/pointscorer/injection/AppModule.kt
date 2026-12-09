package com.etologic.pointscorer.injection

import com.etologic.pointscorer.data.LegacyScoresImporter
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/** Android-only definitions; the rest of the graph is in the shared module. */
val appModule = module {
    single { LegacyScoresImporter(androidContext(), get()) }
}
