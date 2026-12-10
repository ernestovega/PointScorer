package com.etologic.pointscorer.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.data.GameWithPlayers
import com.etologic.pointscorer.ui.history.HistoryContent
import com.etologic.pointscorer.ui.theme.PointScorerTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryContentTest {

    @get:Rule
    val compose = createComposeRule()

    private val opened = mutableListOf<Long>()
    private val deleted = mutableListOf<Long>()
    private val reset = mutableListOf<Long>()
    private val duplicated = mutableListOf<Pair<Long, String>>()
    private var newGames = 0

    private fun show(games: List<GameWithPlayers>?) = compose.setContent {
        PointScorerTheme {
            HistoryContent(
                games = games,
                onNewGame = { newGames++ },
                onOpenGame = { opened += it },
                onDelete = { deleted += it },
                onResetPoints = { reset += it },
                onDuplicate = { id, name -> duplicated += id to name },
            )
        }
    }

    @Test
    fun anEmptyListInvitesToCreateAGame() {
        show(emptyList())
        compose.onNodeWithText("No games yet").assertIsDisplayed()
        compose.onNodeWithTag("newGame").performClick()
        assertThat(newGames).isEqualTo(1)
    }

    @Test
    fun whileLoadingNothingIsListed() {
        show(null)
        compose.onAllNodesWithText("No games yet").assertCountEquals(0)
    }

    @Test
    fun eachGameShowsItsPlayersAndPointsAndOpensOnTap() {
        show(listOf(testGame(2, id = 1, points = { 10 + it }), testGame(1, id = 2, name = "Golf")))
        compose.onNodeWithText("Friday").assertIsDisplayed()
        compose.onNodeWithText("Golf").assertIsDisplayed()
        compose.onNodeWithText("11").assertIsDisplayed()
        compose.onNodeWithText("1 player", substring = true).assertIsDisplayed()
        compose.onNodeWithText("2 players", substring = true).assertIsDisplayed()

        compose.onNodeWithTag("game_2").performClick()
        assertThat(opened).containsExactly(2L)
    }

    @Test
    fun theMenuDuplicatesAndResets() {
        show(listOf(testGame(2)))
        compose.onNodeWithTag("gameMenu_1").performClick()
        compose.onNodeWithText("Duplicate").performClick()
        assertThat(duplicated).containsExactly(1L to "Friday (copy)")

        compose.onNodeWithTag("gameMenu_1").performClick()
        compose.onNodeWithText("Reset points").performClick()
        assertThat(reset).containsExactly(1L)
    }

    @Test
    fun deletingAsksFirst() {
        show(listOf(testGame(2)))
        compose.onNodeWithTag("gameMenu_1").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("Delete \"Friday\"?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        assertThat(deleted).isEmpty()

        compose.onNodeWithTag("gameMenu_1").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onAllNodesWithText("Delete").onLast().performClick()
        assertThat(deleted).containsExactly(1L)
    }
}
