package com.etologic.pointscorer.data

import com.etologic.pointscorer.data.GamesRepository.Companion.MAX_POINTS
import com.etologic.pointscorer.data.GamesRepository.Companion.MIN_POINTS
import com.etologic.pointscorer.data.GamesRepository.NewPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Repository rules that don't depend on SQL; they also run on iOS. The Room version is in androidHostTest. */
class GamesRepositoryCommonTest {

    private var clock = 1_000L
    private val repository = GamesRepository(FakeGamesDao(), now = { clock })

    private suspend fun game(id: Long) = repository.observeGame(id).first()!!

    @Test
    fun initialPointsOutsideTheLimitsAreClamped() = runTest {
        val high = repository.createGame("High", 20_000, listOf(NewPlayer("Ana", 0xFFFFFFFF)))
        val low = repository.createGame("Low", -5_000, listOf(NewPlayer("Bea", 0xFFFFFFFF)))
        assertEquals(MAX_POINTS, game(high).game.initialPoints)
        assertEquals(MAX_POINTS, game(high).players.single().points)
        assertEquals(MIN_POINTS, game(low).players.single().points)
    }

    @Test
    fun aPlayerCanStartWithTheirOwnPoints() = runTest {
        val id = repository.createGame("Mixed", 10, listOf(NewPlayer("Ana", 0xFFFFFFFF, points = 3), NewPlayer("Bea", 0xFFFFFFFF)))
        assertEquals(listOf(3, 10), game(id).sortedPlayers.map { it.points })
    }

    @Test
    fun scoringMovesTheGameToTheTopOfTheList() = runTest {
        val first = repository.createGame("First", 0, listOf(NewPlayer("Ana", 0xFFFFFFFF)))
        clock = 2_000
        repository.createGame("Second", 0, listOf(NewPlayer("Bea", 0xFFFFFFFF)))
        clock = 3_000
        repository.addPoints(first, game(first).players.single().id, 1)
        assertEquals(listOf("First", "Second"), repository.observeGames().first().map { it.game.name })
        assertEquals(3_000, game(first).game.updatedAt)
    }

    @Test
    fun editingAPlayerKeepsTheOthers() = runTest {
        val id = repository.createGame("Edit", 0, listOf(NewPlayer("Ana", 0xFFFFFFFF), NewPlayer("Bea", 0xFFFFFFFF)))
        val ana = game(id).sortedPlayers.first()
        repository.updatePlayer(ana.copy(name = "Anita", color = 0xFFDA0000, background = "shield_gold"))
        val players = game(id).sortedPlayers
        assertEquals("Anita", players[0].name)
        assertEquals(0xFFDA0000, players[0].color)
        assertEquals("shield_gold", players[0].background)
        assertEquals("Bea", players[1].name)
    }

    @Test
    fun renamingAGame() = runTest {
        val id = repository.createGame("Old", 0, listOf(NewPlayer("Ana", 0xFFFFFFFF)))
        repository.renameGame(id, "New")
        assertEquals("New", game(id).game.name)
    }

    @Test
    fun actionsOnAGameThatNoLongerExistsDoNothing() = runTest {
        repository.resetPlayerPoints(gameId = 99, playerId = 1)
        repository.setAlwaysShowQuickButtons(99, true)
        repository.renameGame(99, "Ghost")
        assertNull(repository.duplicateGame(99, "Copy"))
        assertTrue(repository.observeGames().first().isEmpty())
    }

    @Test
    fun theQuickButtonsSettingIsPerGame() = runTest {
        val a = repository.createGame("A", 0, listOf(NewPlayer("Ana", 0xFFFFFFFF)))
        val b = repository.createGame("B", 0, listOf(NewPlayer("Bea", 0xFFFFFFFF)))
        repository.setAlwaysShowQuickButtons(a, true)
        assertTrue(game(a).game.alwaysShowQuickButtons)
        assertEquals(false, game(b).game.alwaysShowQuickButtons)
    }
}
