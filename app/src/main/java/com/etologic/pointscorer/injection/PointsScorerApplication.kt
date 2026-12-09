package com.etologic.pointscorer.injection

import android.app.Application
import com.etologic.pointscorer.data.LegacyScoresImporter
import com.etologic.pointscorer.di.platformModule
import com.etologic.pointscorer.di.sharedModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

open class PointsScorerApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@PointsScorerApplication)
            modules(sharedModule, platformModule, appModule)
        }
        // Brings the scores saved by version 2 into the games list (only the first time).
        appScope.launch { get<LegacyScoresImporter>().importIfNeeded() }
    }
}
