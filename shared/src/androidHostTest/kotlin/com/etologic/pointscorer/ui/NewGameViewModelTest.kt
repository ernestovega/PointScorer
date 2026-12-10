package com.etologic.pointscorer.ui

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.etologic.pointscorer.data.AppDatabase
import com.etologic.pointscorer.data.GamesRepository
import com.etologic.pointscorer.data.GamesRepository.Companion.MAX_PLAYERS
import com.etologic.pointscorer.ui.newgame.NewGameState
import com.etologic.pointscorer.ui.newgame.NewGameViewModel
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Robolectric because the view model reads its default names from the Compose resources. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class NewGameViewModelTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: GamesRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = Room.inMemoryDatabaseBuilder<AppDatabase>(ApplicationProvider.getApplicationContext<Context>())
            .allowMainThreadQueries()
            .build()
        repository = GamesRepository(db.gamesDao())
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    private suspend fun NewGameViewModel.awaitState(predicate: (NewGameState) -> Boolean = { true }) =
        withTimeout(5_000) { state.first { !it.loading && predicate(it) } }

    @Test
    fun `starts with two players, a numbered name and the default points`() = runBlocking<Unit> {
        val state = NewGameViewModel(repository).awaitState()
        assertThat(state.name).isEqualTo("Game 1")
        assertThat(state.initialPoints).isEqualTo("100")
        assertThat(state.players.map { it.name }).containsExactly("Player 1", "Player 2").inOrder()
        assertThat(state.canCreate).isTrue()
    }

    @Test
    fun `remembers the initial points of the last game and numbers the next one`() = runBlocking<Unit> {
        repository.createGame("Golf", 0, listOf(GamesRepository.NewPlayer("Ana", 0xFFFFFFFF)))
        val state = NewGameViewModel(repository).awaitState()
        assertThat(state.name).isEqualTo("Game 2")
        assertThat(state.initialPoints).isEqualTo("0")
    }

    @Test
    fun `fast taps on plus and minus all count, within 1 and the maximum`() = runBlocking<Unit> {
        val vm = NewGameViewModel(repository)
        vm.awaitState()
        repeat(5) { vm.changePlayersCount(1) }
        assertThat(vm.awaitState { it.players.size == 7 }.players.last().name).isEqualTo("Player 7")

        repeat(20) { vm.changePlayersCount(-1) }
        vm.awaitState { it.players.size == 1 }

        repeat(MAX_PLAYERS + 10) { vm.changePlayersCount(1) }
        vm.awaitState { it.players.size == MAX_PLAYERS }
    }

    @Test
    fun `a renamed player keeps the name when players are removed and added back`() = runBlocking<Unit> {
        val vm = NewGameViewModel(repository)
        vm.awaitState()
        vm.setPlayerName(0, "Ana")
        vm.changePlayersCount(-1)
        vm.awaitState { it.players.size == 1 }
        vm.changePlayersCount(1)
        val players = vm.awaitState { it.players.size == 2 }.players
        assertThat(players.map { it.name }).containsExactly("Ana", "Player 2").inOrder()
    }

    @Test
    fun `names are cut at 20 characters and points accept only a signed number`() = runBlocking<Unit> {
        val vm = NewGameViewModel(repository)
        vm.awaitState()
        vm.setPlayerName(1, "A".repeat(30))
        vm.setInitialPoints("-12a3")
        vm.setPlayerColor(1, 0xFFDA0000)
        val state = vm.state.value
        assertThat(state.players[1].name).hasLength(20)
        assertThat(state.players[1].color).isEqualTo(0xFFDA0000)
        assertThat(state.initialPoints).isEqualTo("-123")

        vm.setInitialPoints("1-2")
        assertThat(vm.state.value.initialPoints).isEqualTo("12")
    }

    @Test
    fun `creating saves the game with trimmed names and default names for blank ones`() = runBlocking<Unit> {
        val vm = NewGameViewModel(repository)
        vm.awaitState()
        vm.setName("  Friday  ")
        vm.setInitialPoints("40")
        vm.setPlayerName(0, "  Ana ")
        vm.setPlayerName(1, "   ")

        val created = CompletableDeferred<Long>()
        vm.create { created.complete(it) }
        val id = withTimeout(5_000) { created.await() }

        val game = repository.observeGame(id).first()!!
        assertThat(game.game.name).isEqualTo("Friday")
        assertThat(game.game.initialPoints).isEqualTo(40)
        assertThat(game.sortedPlayers.map { it.name }).containsExactly("Ana", "Player 2").inOrder()
        assertThat(game.sortedPlayers.map { it.points }).containsExactly(40, 40)
    }

    @Test
    fun `invalid points or a blank name are handled when creating`() = runBlocking<Unit> {
        val vm = NewGameViewModel(repository)
        vm.awaitState()
        vm.setInitialPoints("")
        var created = false
        vm.create { created = true }
        assertThat(created).isFalse()

        vm.setInitialPoints("5")
        vm.setName("")
        val id = CompletableDeferred<Long>()
        vm.create { id.complete(it) }
        assertThat(repository.observeGame(withTimeout(5_000) { id.await() }).first()!!.game.name).isEqualTo("Game 1")
    }
}
