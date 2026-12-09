package com.etologic.pointscorer.injection

import org.koin.core.context.stopKoin

/** Used by Robolectric (see robolectric.properties): Koin is global, so stop the last test's graph first. */
class TestPointsScorerApplication : PointsScorerApplication() {

    override fun onCreate() {
        stopKoin()
        super.onCreate()
    }
}
