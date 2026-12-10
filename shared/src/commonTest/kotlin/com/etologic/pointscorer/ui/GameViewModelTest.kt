package com.etologic.pointscorer.ui

import com.etologic.pointscorer.data.BackgroundPhotos
import com.etologic.pointscorer.data.FakeGamesDao
import com.etologic.pointscorer.data.GamesRepository
import com.etologic.pointscorer.data.GamesRepository.NewPlayer
import com.etologic.pointscorer.ui.game.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModelTest {

    private val repository = GamesRepository(FakeGamesDao())

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private suspend fun newViewModel(): Pair<GameViewModel, Long> {
        val id = repository.createGame("Friday", 10, listOf(NewPlayer("Ana", 0xFFFFFFFF), NewPlayer("Bea", 0xFFFFFFFF)))
        return GameViewModel(id, repository, BackgroundPhotos(repository)) to id
    }

    private suspend fun GameViewModel.current() = game.filterNotNull().first()

    @Test
    fun showsTheGameAndItsPlayersInOrder() = runTest {
        val (vm, _) = newViewModel()
        backgroundScope.launch { vm.game.collect {} }
        val game = vm.current()
        assertEquals("Friday", game.game.name)
        assertEquals(listOf("Ana", "Bea"), game.sortedPlayers.map { it.name })
    }

    @Test
    fun scoringAndResetting() = runTest {
        val (vm, _) = newViewModel()
        backgroundScope.launch { vm.game.collect {} }
        val (ana, bea) = vm.current().sortedPlayers

        vm.addPoints(ana.id, 5)
        vm.addPoints(bea.id, -10)
        assertEquals(listOf(15, 0), vm.current().sortedPlayers.map { it.points })

        vm.resetPlayerPoints(ana.id)
        assertEquals(listOf(10, 0), vm.current().sortedPlayers.map { it.points })

        vm.addPoints(ana.id, 1)
        vm.resetAllPoints()
        assertEquals(listOf(10, 10), vm.current().sortedPlayers.map { it.points })
    }

    @Test
    fun editingAPlayerAndTheQuickButtonsSetting() = runTest {
        val (vm, _) = newViewModel()
        backgroundScope.launch { vm.game.collect {} }
        val ana = vm.current().sortedPlayers.first()

        vm.updatePlayer(ana.copy(name = "Anita", background = "shield_blue"))
        vm.setAlwaysShowQuickButtons(true)

        val game = vm.current()
        assertEquals("Anita", game.sortedPlayers.first().name)
        assertEquals("shield_blue", game.sortedPlayers.first().background)
        assertTrue(game.game.alwaysShowQuickButtons)
    }
}
