package com.etologic.pointscorer.di

import com.etologic.pointscorer.data.buildDatabase
import com.etologic.pointscorer.data.databaseBuilder
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { databaseBuilder().buildDatabase() }
}

/** Called once from the iOS app before the first screen is shown. */
fun initKoin() {
    startKoin { modules(sharedModule, platformModule) }
}
