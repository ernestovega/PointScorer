package com.etologic.pointscorer.injection

import android.content.Context
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class AppModuleTest {

    /** Fails if any definition in the Koin graph asks for a type nobody provides. */
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `the koin module is complete`() {
        appModule.verify(extraTypes = listOf(Context::class))
    }
}
