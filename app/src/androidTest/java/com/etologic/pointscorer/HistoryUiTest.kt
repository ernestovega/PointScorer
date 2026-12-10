package com.etologic.pointscorer

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.app.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** The games list and what survives leaving a game, on a device. Each test starts with wiped app data. */
@RunWith(AndroidJUnit4::class)
class HistoryUiTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun waitFor(tag: String) = compose.waitUntil(10_000) {
        compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun waitForText(text: String, present: Boolean = true) = compose.waitUntil(10_000) {
        compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() == present
    }

    private fun waitForPoints(tag: String, text: String) = compose.waitUntil(10_000) {
        runCatching { compose.onNodeWithTag(tag).assertTextEquals(text) }.isSuccess
    }

    private fun createGame(name: String) {
        waitFor("newGame")
        compose.onNodeWithTag("newGame").performClick()
        waitFor("newGameForm")
        compose.onNodeWithTag("gameName").performTextReplacement(name)
        compose.onNodeWithTag("newGameForm").performScrollToNode(hasTestTag("createGame"))
        compose.onNodeWithTag("createGame").performClick()
        waitFor("points_0")
    }

    private fun backToList() {
        compose.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitFor("newGame")
    }

    @Test
    fun scoresAndNamesAreKeptWhenLeavingAndReopeningAGame() {
        createGame("Friday")
        compose.onNodeWithTag("up_0").performClick()
        waitForPoints("points_0", "101")

        compose.onAllNodes(hasTestTag("menu"))[1].performClick()
        compose.onNodeWithText("Edit player").performClick()
        compose.onNodeWithTag("editName").performTextReplacement("Bea")
        compose.onNodeWithTag("savePlayer").performClick()
        waitForText("Bea")

        backToList()
        waitForText("Friday")
        compose.onNodeWithText("Friday").performClick()
        waitForPoints("points_0", "101")
        waitForText("Bea")
    }

    @Test
    fun severalGamesAreKeptSeparately() {
        createGame("Friday")
        compose.onNodeWithTag("up_0").performClick()
        waitForPoints("points_0", "101")
        backToList()

        createGame("Saturday")
        waitForPoints("points_0", "100")
        backToList()

        waitForText("Friday")
        waitForText("Saturday")
    }

    @Test
    fun duplicatingAndDeletingGames() {
        createGame("Friday")
        backToList()

        compose.onNode(hasTestTag("gameMenu_1")).performClick()
        compose.onNodeWithText("Duplicate").performClick()
        // Duplicating opens the copy.
        waitFor("points_0")
        backToList()
        waitForText("Friday (copy)")

        compose.onNode(hasTestTag("gameMenu_1")).performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onAllNodesWithText("Delete").onLast().performClick()
        waitForText("Friday", present = false)
        waitForText("Friday (copy)")
    }
}
