package com.etologic.pointscorer.ui

import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.ui.common.KeepScreenOn
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KeepScreenOnTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theScreenStaysOnOnlyWhileInAGame() {
        var inGame by mutableStateOf(true)
        lateinit var view: View
        compose.setContent {
            view = LocalView.current
            if (inGame) KeepScreenOn()
        }
        compose.waitForIdle()
        assertThat(view.keepScreenOn).isTrue()

        inGame = false
        compose.waitForIdle()
        assertThat(view.keepScreenOn).isFalse()
    }
}
