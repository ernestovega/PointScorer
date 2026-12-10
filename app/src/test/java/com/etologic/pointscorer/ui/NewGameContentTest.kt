package com.etologic.pointscorer.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.ui.newgame.NewGameContent
import com.etologic.pointscorer.ui.newgame.NewGameState
import com.etologic.pointscorer.ui.newgame.NewPlayerForm
import com.etologic.pointscorer.ui.theme.PlayerColors
import com.etologic.pointscorer.ui.theme.PointScorerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NewGameContentTest {

    @get:Rule
    val compose = createComposeRule()

    private val countChanges = mutableListOf<Int>()
    private val names = mutableListOf<Pair<Int, String>>()
    private val colors = mutableListOf<Pair<Int, Long>>()
    private var gameName: String? = null
    private var points: String? = null
    private var created = 0
    private var back = 0

    // The text fields show what the state says, so the state follows the edits as the view model does.
    private fun show(initial: NewGameState) = compose.setContent {
        var state by remember { mutableStateOf(initial) }
        PointScorerTheme {
            NewGameContent(
                state = state,
                onBack = { back++ },
                onNameChange = { gameName = it; state = state.copy(name = it) },
                onInitialPointsChange = { points = it; state = state.copy(initialPoints = it) },
                onPlayersCountChange = { countChanges += it },
                onPlayerNameChange = { i, n ->
                    names += i to n
                    state = state.copy(players = state.players.mapIndexed { j, p -> if (j == i) p.copy(name = n) else p })
                },
                onPlayerColorChange = { i, c -> colors += i to c },
                onCreate = { created++ },
            )
        }
    }

    private fun ready(players: Int = 2, initialPoints: String = "100") = NewGameState(
        loading = false,
        name = "Game 1",
        initialPoints = initialPoints,
        players = List(players) { NewPlayerForm("Player ${it + 1}") },
    )

    private fun scrollTo(tag: String) = compose.onNodeWithTag("newGameForm").performScrollToNode(hasTestTag(tag))

    @Test
    fun editingTheFormReportsEveryChange() {
        show(ready())
        compose.onNodeWithTag("gameName").performTextReplacement("Friday")
        compose.onNodeWithTag("initialPoints").performTextReplacement("50")
        compose.onNodeWithTag("playersCount").assertTextEquals("2")
        compose.onNodeWithTag("morePlayers").performClick()
        compose.onNodeWithTag("fewerPlayers").performClick()
        scrollTo("playerName_1")
        compose.onNodeWithTag("playerName_1").performTextReplacement("Bea")
        compose.onNodeWithTag("playerColor_1").performClick()

        assertThat(gameName).isEqualTo("Friday")
        assertThat(points).isEqualTo("50")
        assertThat(countChanges).containsExactly(1, -1).inOrder()
        assertThat(names).containsExactly(1 to "Bea")
        // White is the first colour, so the next one is the second.
        assertThat(colors).containsExactly(1 to PlayerColors[1])
    }

    @Test
    fun startingTheGame() {
        show(ready())
        scrollTo("createGame")
        compose.onNodeWithTag("createGame").assertIsEnabled().performClick()
        assertThat(created).isEqualTo(1)
    }

    @Test
    fun invalidPointsShowAnErrorAndBlockStarting() {
        show(ready(initialPoints = "10000"))
        compose.onNodeWithText("Enter a number between -999 and 9999").assertIsDisplayed()
        scrollTo("createGame")
        compose.onNodeWithTag("createGame").assertIsNotEnabled()
    }

    @Test
    fun withOnePlayerTheMinusButtonIsOff() {
        show(ready(players = 1))
        compose.onNodeWithTag("fewerPlayers").assertIsNotEnabled()
        compose.onNodeWithTag("morePlayers").assertIsEnabled()
    }

    @Test
    fun theBackArrowGoesBack() {
        show(ready())
        compose.onNodeWithContentDescription("Back").performClick()
        assertThat(back).isEqualTo(1)
    }
}
