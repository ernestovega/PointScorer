package com.etologic.pointscorer.di

import com.etologic.pointscorer.data.buildDatabase
import com.etologic.pointscorer.data.databaseBuilder
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single { databaseBuilder(androidContext()).buildDatabase() }
}
