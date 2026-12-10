package com.etologic.pointscorer.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.data.PlayerBackground
import com.etologic.pointscorer.data.PlayerEntity
import com.etologic.pointscorer.ui.game.PlayerSettingsDialog
import com.etologic.pointscorer.ui.theme.PointScorerTheme
import com.google.common.truth.Truth.assertThat
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.manualFileKitCoreInitialization
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlayerSettingsDialogTest {

    @get:Rule
    val compose = createComposeRule()

    private var saved: PlayerEntity? = null
    private var dismissed = 0

    @Before
    fun initFileKit() {
        // MainActivity does this in the app. Photo backgrounds need it to find their files.
        FileKit.manualFileKitCoreInitialization(ApplicationProvider.getApplicationContext())
    }

    private fun show(player: PlayerEntity = testGame(1).players.single()) = compose.setContent {
        PointScorerTheme {
            PlayerSettingsDialog(player = player, onDismiss = { dismissed++ }, onSave = { saved = it }, onImportPhoto = { "" })
        }
    }

    @Test
    fun savingWithoutChangesKeepsThePlayer() {
        val player = testGame(1).players.single()
        show(player)
        compose.onNodeWithTag("savePlayer").performClick()
        assertThat(saved).isEqualTo(player)
    }

    @Test
    fun aBlankNameKeepsTheOldOne() {
        show()
        compose.onNodeWithTag("editName").performTextReplacement("   ")
        compose.onNodeWithTag("savePlayer").performClick()
        assertThat(saved!!.name).isEqualTo("Player 1")
    }

    @Test
    fun namesAreTrimmedAndCutAt20Characters() {
        show()
        compose.onNodeWithTag("editName").performTextReplacement("  " + "B".repeat(30))
        compose.onNodeWithTag("savePlayer").performClick()
        assertThat(saved!!.name.length).isAtMost(20)
        assertThat(saved!!.name).startsWith("B")
    }

    @Test
    fun everyBuiltInBackgroundCanBePicked() {
        show()
        // The dialog stays open here (onSave only records), so pick and save each one in turn.
        PlayerBackground.BUILT_IN.reversed().forEach { background ->
            compose.onNodeWithTag("background_$background").performScrollTo().performClick()
            compose.onNodeWithTag("savePlayer").performClick()
            assertThat(saved!!.background).isEqualTo(background)
        }
    }

    @Test
    fun aPlayerWithAPhotoSeesItAmongTheOptions() {
        val player = testGame(1).players.single().copy(background = PlayerBackground.photo("me.jpg"))
        show(player)
        compose.onNodeWithTag("background_photo:me.jpg").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("background_shield").performScrollTo().performClick()
        compose.onNodeWithTag("background_photo:me.jpg").performScrollTo().performClick()
        compose.onNodeWithTag("savePlayer").performClick()
        assertThat(saved!!.background).isEqualTo("photo:me.jpg")
    }

    @Test
    fun cancelDoesNotSave() {
        show()
        compose.onNodeWithText("Cancel").performClick()
        assertThat(dismissed).isEqualTo(1)
        assertThat(saved).isNull()
    }
}
