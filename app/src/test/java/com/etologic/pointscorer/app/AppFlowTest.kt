package com.etologic.pointscorer.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The real app (Koin, Room, navigation) on the JVM with Robolectric: create a game, score and
 * come back to the list. The same flow runs on a device in src/androidTest.
 */
@RunWith(AndroidJUnit4::class)
class AppFlowTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun waitFor(tag: String) = compose.waitUntil(5_000) {
        compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun waitForText(tag: String, text: String) = compose.waitUntil(5_000) {
        runCatching { compose.onNodeWithTag(tag).assertTextEquals(text) }.isSuccess
    }

    @Test
    fun createAGameScoreAndSeeItInTheList() {
        waitFor("newGame")
        compose.onNodeWithTag("newGame").performClick()

        waitFor("createGame")
        compose.onNodeWithTag("gameName").performTextReplacement("Friday")
        compose.onNodeWithTag("initialPoints").performTextReplacement("20")
        compose.onNodeWithTag("morePlayers").performClick()
        compose.onNodeWithTag("playersCount").assertTextEquals("3")
        compose.onNodeWithTag("playerName_0").performTextReplacement("Ana")
        compose.onNodeWithTag("createGame").performClick()

        waitFor("points_2")
        waitForText("points_0", "20")
        compose.onNodeWithTag("up_0").performClick()
        waitForText("points_0", "21")
        compose.onNodeWithTag("down_1").performClick()
        waitForText("points_1", "19")

        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitFor("newGame")
        compose.onNode(hasTestTag("newGame")).assertIsDisplayed()
        compose.waitUntil(5_000) {
            compose.onAllNodes(androidx.compose.ui.test.hasText("Friday")).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
