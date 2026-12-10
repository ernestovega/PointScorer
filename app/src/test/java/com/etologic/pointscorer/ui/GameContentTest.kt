package com.etologic.pointscorer.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.data.GameWithPlayers
import com.etologic.pointscorer.data.GamesRepository.Companion.MAX_POINTS
import com.etologic.pointscorer.data.GamesRepository.Companion.MIN_POINTS
import com.etologic.pointscorer.data.PlayerEntity
import com.etologic.pointscorer.ui.game.GameContent
import com.etologic.pointscorer.ui.theme.PointScorerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameContentTest {

    @get:Rule
    val compose = createComposeRule()

    private val added = mutableListOf<Pair<Long, Int>>()
    private val resetPlayers = mutableListOf<Long>()
    private val updated = mutableListOf<PlayerEntity>()
    private val alwaysQuick = mutableListOf<Boolean>()
    private var resetAll = 0
    private var back = 0

    private fun show(game: GameWithPlayers) = compose.setContent {
        PointScorerTheme {
            GameContent(
                game = game,
                onAddPoints = { id, delta -> added += id to delta },
                onResetPlayer = { resetPlayers += it },
                onResetAll = { resetAll++ },
                onUpdatePlayer = { updated += it },
                onSetAlwaysShowQuickButtons = { alwaysQuick += it },
                onImportPhoto = { "" },
                onBack = { back++ },
            )
        }
    }

    private fun openMenu(player: Int) = compose.onAllNodesWithTag("menu")[player].performClick()

    @Test
    fun everyPlayerIsShownWithTheirPoints() {
        show(testGame(4, points = { 10 * (it + 1) }))
        (0..3).forEach { compose.onNodeWithTag("points_$it").assertTextEquals("${10 * (it + 1)}") }
        compose.onNodeWithText("Player 4").assertIsDisplayed()
    }

    @Test
    fun theTopHalfAddsAndTheBottomHalfSubtracts() {
        show(testGame(2))
        compose.onNodeWithTag("up_0").performClick()
        compose.onNodeWithTag("down_1").performClick()
        compose.onNodeWithTag("down_1").performClick()
        assertThat(added).containsExactly(100L to 1, 101L to -1, 101L to -1).inOrder()
    }

    @Test
    fun theFadingCounterShowsTheChangesThenGoesAway() {
        show(testGame(1))
        // With the clock running by itself, waiting for idle would play the whole 5 s fade at once.
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("up_0").performClick()
        compose.onNodeWithTag("up_0").performClick()
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithTag("count_0").assertTextEquals("+2")
        compose.mainClock.advanceTimeBy(6_000)
        compose.onAllNodesWithTag("count_0").assertCountEquals(0)
    }

    @Test
    fun holdingKeepsCounting() {
        show(testGame(1))
        // The repeat loop never lets the UI get idle, so the test drives the clock while the finger is down.
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("up_0").performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(1_500)
        compose.onNodeWithTag("up_0").performTouchInput { up() }
        assertThat(added.size).isGreaterThan(5)
        assertThat(added.all { it == 100L to 1 }).isTrue()
    }

    @Test
    fun atTheLimitsTapsDoNothing() {
        show(testGame(2, points = { if (it == 0) MAX_POINTS else MIN_POINTS }))
        compose.onNodeWithTag("up_0").performClick()
        compose.onNodeWithTag("down_1").performClick()
        assertThat(added).isEmpty()
        compose.onNodeWithTag("down_0").performClick()
        compose.onNodeWithTag("up_1").performClick()
        assertThat(added).containsExactly(100L to -1, 101L to 1).inOrder()
    }

    @Test
    fun theQuickButtonsAddFiveAndTen() {
        show(testGame(2, alwaysQuick = true))
        compose.onAllNodesWithTag("quickButtons").assertCountEquals(2)
        compose.onAllNodesWithTag("quick_10")[0].performClick()
        compose.onAllNodesWithTag("quick_-5")[1].performClick()
        assertThat(added).containsExactly(100L to 10, 101L to -5).inOrder()
    }

    @Test
    fun theQuickButtonsOpenFromTheMenuAndHideByThemselves() {
        show(testGame(1))
        compose.onAllNodesWithTag("quickButtons").assertCountEquals(0)
        openMenu(0)
        compose.onNodeWithText("Quick +5 / +10 buttons").performClick()
        compose.onNodeWithTag("quickButtons").assertIsDisplayed()
        compose.mainClock.advanceTimeBy(6_000)
        compose.onAllNodesWithTag("quickButtons").assertCountEquals(0)
    }

    @Test
    fun alwaysShowingTheQuickButtonsIsAGameSetting() {
        show(testGame(1))
        openMenu(0)
        compose.onNodeWithText("Always show +5 / +10").performClick()
        assertThat(alwaysQuick).containsExactly(true)
    }

    @Test
    fun resettingAPlayerAsksFirst() {
        show(testGame(2))
        openMenu(1)
        compose.onNodeWithText("Reset Player 2's points").performClick()
        compose.onNodeWithText("Player 2 will go back to 100 points.").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        assertThat(resetPlayers).isEmpty()

        openMenu(1)
        compose.onNodeWithText("Reset Player 2's points").performClick()
        compose.onNodeWithText("OK").performClick()
        assertThat(resetPlayers).containsExactly(101L)
    }

    @Test
    fun resettingEverybodyAsksFirstAndIsHiddenWithOnePlayer() {
        show(testGame(3))
        openMenu(0)
        compose.onNodeWithText("Reset everybody's points").performClick()
        compose.onNodeWithText("Everybody will go back to 100 points.").assertIsDisplayed()
        compose.onNodeWithText("OK").performClick()
        assertThat(resetAll).isEqualTo(1)
    }

    @Test
    fun withOnePlayerThereIsNoResetEverybody() {
        show(testGame(1))
        openMenu(0)
        compose.onAllNodesWithText("Reset everybody's points").assertCountEquals(0)
    }

    @Test
    fun editingAPlayer() {
        show(testGame(2))
        openMenu(0)
        compose.onNodeWithText("Edit player").performClick()
        compose.onNodeWithTag("editName").performTextReplacement("Ana")
        compose.onNodeWithTag("color_1").performClick()
        compose.onNodeWithTag("background_shield_gold").performClick()
        compose.onNodeWithTag("savePlayer").performClick()

        val saved = updated.single()
        assertThat(saved.id).isEqualTo(100L)
        assertThat(saved.name).isEqualTo("Ana")
        assertThat(saved.color).isEqualTo(0xFFDA0000)
        assertThat(saved.background).isEqualTo("shield_gold")
        compose.onAllNodesWithTag("editName").assertCountEquals(0)
    }

    @Test
    fun theMenuCanGoBackToTheGames() {
        show(testGame(2))
        openMenu(0)
        compose.onNodeWithText("Back to games").performClick()
        assertThat(back).isEqualTo(1)
    }

    @Test
    fun manyPlayersUseAScrollingGrid() {
        show(testGame(12))
        compose.onNodeWithTag("playersGrid").assertIsDisplayed()
        compose.onAllNodesWithTag("game").assertCountEquals(1)
    }

    @Test
    fun upToFourPlayersUseTheTable() {
        show(testGame(4))
        compose.onAllNodesWithTag("playersGrid").assertCountEquals(0)
        compose.onAllNodesWithTag("menu").assertCountEquals(4)
    }
}
