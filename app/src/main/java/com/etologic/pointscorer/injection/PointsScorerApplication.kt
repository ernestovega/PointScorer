package com.etologic.pointscorer.injection

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

open class PointsScorerApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@PointsScorerApplication)
            modules(appModule)
        }
    }
}
