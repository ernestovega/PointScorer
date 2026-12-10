package com.etologic.pointscorer.ui

import com.etologic.pointscorer.data.BackgroundPhotos
import com.etologic.pointscorer.data.FakeGamesDao
import com.etologic.pointscorer.data.GamesRepository
import com.etologic.pointscorer.data.GamesRepository.NewPlayer
import com.etologic.pointscorer.ui.history.HistoryViewModel
import kotlinx.coroutines.CompletableDeferred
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val repository = GamesRepository(FakeGamesDao())

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = HistoryViewModel(repository, BackgroundPhotos(repository))

    @Test
    fun startsLoadingThenShowsTheGames() = runTest {
        val vm = viewModel()
        assertNull(vm.games.value)
        backgroundScope.launch { vm.games.collect {} }
        assertTrue(vm.games.filterNotNull().first().isEmpty())

        repository.createGame("Friday", 100, listOf(NewPlayer("Ana", 0xFFFFFFFF)))
        assertEquals(listOf("Friday"), vm.games.filterNotNull().first { it.isNotEmpty() }.map { it.game.name })
    }

    @Test
    fun deleteResetAndDuplicate() = runTest {
        val id = repository.createGame("Friday", 100, listOf(NewPlayer("Ana", 0xFFFFFFFF)))
        val other = repository.createGame("Saturday", 100, listOf(NewPlayer("Bea", 0xFFFFFFFF)))
        val vm = viewModel()
        backgroundScope.launch { vm.games.collect {} }

        val playerId = repository.observeGame(id).first()!!.players.single().id
        repository.addPoints(id, playerId, 7)
        vm.resetPoints(id)
        assertEquals(100, repository.observeGame(id).first()!!.players.single().points)

        val copied = CompletableDeferred<Long>()
        vm.duplicate(id, "Friday (copy)") { copied.complete(it) }
        val copyId = copied.await()
        assertEquals("Friday (copy)", repository.observeGame(copyId).first()!!.game.name)

        vm.delete(other)
        val names = vm.games.filterNotNull().first { list -> list.none { it.game.id == other } }.map { it.game.name }.toSet()
        assertEquals(setOf("Friday", "Friday (copy)"), names)
    }
}
