package com.etologic.pointscorer

import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.app.MainActivity
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** End-to-end flows on a device or emulator. Each test starts with wiped app data (see build.gradle.kts). */
@RunWith(AndroidJUnit4::class)
class GameUiTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private fun waitFor(tag: String) = compose.waitUntil(10_000) {
        compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun waitForText(tag: String, text: String) = compose.waitUntil(10_000) {
        runCatching { compose.onNodeWithTag(tag).assertTextEquals(text) }.isSuccess
    }

    private fun points(tag: String): Int {
        val node = compose.onNodeWithTag(tag).fetchSemanticsNode()
        return node.config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString("").toInt()
    }

    private fun createGame(players: Int, initialPoints: String = "100") {
        waitFor("newGame")
        compose.onNodeWithTag("newGame").performClick()
        // The form is a lazy list: the create button is only composed once scrolled to.
        waitFor("newGameForm")
        compose.onNodeWithTag("initialPoints").performTextReplacement(initialPoints)
        // A new game starts with 2 players. Wait for each change: the view model adds players asynchronously.
        var count = 2
        while (count != players) {
            val more = players > count
            count += if (more) 1 else -1
            compose.onNodeWithTag(if (more) "morePlayers" else "fewerPlayers").performClick()
            waitForText("playersCount", count.toString())
        }
        compose.onNodeWithTag("newGameForm").performScrollToNode(hasTestTag("createGame"))
        compose.onNodeWithTag("createGame").performClick()
        waitFor("points_0")
    }

    @Test
    fun tapsAddAndSubtractOnePoint() {
        createGame(players = 2)
        waitForText("points_0", "100")
        compose.onNodeWithTag("up_1").performClick()
        compose.onNodeWithTag("up_1").performClick()
        waitForText("points_1", "102")
        compose.onNodeWithTag("down_0").performClick()
        waitForText("points_0", "99")
    }

    @Test
    fun holdingKeepsCounting() {
        createGame(players = 1)
        compose.onNodeWithTag("up_0").performTouchInput { longClick(durationMillis = 2_000) }
        compose.waitUntil(10_000) { points("points_0") > 105 }
    }

    @Test
    fun quickButtonsAddFiveAndTen() {
        createGame(players = 3)
        compose.onAllNodes(hasTestTag("menu"))[2].performClick()
        compose.onNode(hasText("Quick +5 / +10 buttons").or(hasText("Botones rápidos +5 / +10"))).performClick()
        waitFor("quick_10")
        // The quick buttons hide after 4 idle seconds. With auto-advance on, every wait for idle runs the
        // test clock past that delay, so the buttons would hide right after the first tap.
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("quick_10").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.onNodeWithTag("quick_-5").performClick()
        compose.mainClock.advanceTimeBy(500)
        compose.mainClock.autoAdvance = true
        waitForText("points_2", "105")
    }

    @Test
    fun manyPlayersScroll() {
        createGame(players = 12)
        waitFor("playersGrid")
        assertThat(compose.onAllNodes(hasTestTag("points_11")).fetchSemanticsNodes()).isEmpty()
        compose.onNodeWithTag("playersGrid").performTouchInput { swipeUp() }
        compose.onNodeWithTag("playersGrid").performTouchInput { swipeUp() }
        waitFor("points_11")
    }
}
