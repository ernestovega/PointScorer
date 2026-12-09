package com.etologic.pointscorer.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.etologic.pointscorer.data.GamesRepository.Companion.MAX_POINTS
import com.etologic.pointscorer.data.GamesRepository.Companion.MIN_POINTS
import com.etologic.pointscorer.data.GamesRepository.NewPlayer
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GamesRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: GamesRepository
    private var clock = 1_000L

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder<AppDatabase>(ApplicationProvider.getApplicationContext<Context>())
            .allowMainThreadQueries()
            .build()
        repository = GamesRepository(db.gamesDao(), now = { clock })
    }

    @After
    fun tearDown() = db.close()

    private fun players(vararg names: String) = names.map { NewPlayer(it, 0xFFFFFFFF) }

    private suspend fun game(id: Long) = repository.observeGame(id).first()!!

    @Test
    fun `a new game starts every player at the initial points, in order`() = runBlocking<Unit> {
        val id = repository.createGame("Friday", 50, players("Ana", "Bea", "Carlos"))

        val game = game(id)
        assertThat(game.game.name).isEqualTo("Friday")
        assertThat(game.sortedPlayers.map { it.name }).containsExactly("Ana", "Bea", "Carlos").inOrder()
        assertThat(game.sortedPlayers.map { it.points }).containsExactly(50, 50, 50)
        assertThat(game.sortedPlayers.map { it.background }).containsExactly(PlayerBackground.DEFAULT, PlayerBackground.DEFAULT, PlayerBackground.DEFAULT)
    }

    @Test
    fun `points change by any amount and stay within the limits`() = runBlocking<Unit> {
        val id = repository.createGame("Limits", 9990, players("Ana"))
        val ana = game(id).players.single()

        repository.addPoints(id, ana.id, 5)
        assertThat(game(id).players.single().points).isEqualTo(9995)
        repository.addPoints(id, ana.id, 10)
        assertThat(game(id).players.single().points).isEqualTo(MAX_POINTS)

        repository.addPoints(id, ana.id, -20_000)
        assertThat(game(id).players.single().points).isEqualTo(MIN_POINTS)
    }

    @Test
    fun `resetting a player or the whole game goes back to the initial points`() = runBlocking<Unit> {
        val id = repository.createGame("Reset", 100, players("Ana", "Bea"))
        val (ana, bea) = game(id).sortedPlayers
        repository.addPoints(id, ana.id, 7)
        repository.addPoints(id, bea.id, -3)

        repository.resetPlayerPoints(id, ana.id)
        assertThat(game(id).sortedPlayers.map { it.points }).containsExactly(100, 97).inOrder()

        repository.resetGamePoints(id)
        assertThat(game(id).sortedPlayers.map { it.points }).containsExactly(100, 100)
    }

    @Test
    fun `the list shows the most recently played game first`() = runBlocking<Unit> {
        val first = repository.createGame("First", 100, players("Ana"))
        clock = 2_000
        repository.createGame("Second", 100, players("Bea"))
        assertThat(repository.observeGames().first().map { it.game.name }).containsExactly("Second", "First").inOrder()

        clock = 3_000
        repository.addPoints(first, game(first).players.single().id, 1)
        assertThat(repository.observeGames().first().map { it.game.name }).containsExactly("First", "Second").inOrder()
    }

    @Test
    fun `duplicating keeps the players and restarts the points`() = runBlocking<Unit> {
        val id = repository.createGame("Original", 20, players("Ana", "Bea"))
        repository.addPoints(id, game(id).sortedPlayers.first().id, 4)
        repository.setAlwaysShowQuickButtons(id, true)

        val copyId = repository.duplicateGame(id, "Copy")!!

        val copy = game(copyId)
        assertThat(copy.game.name).isEqualTo("Copy")
        assertThat(copy.game.alwaysShowQuickButtons).isTrue()
        assertThat(copy.sortedPlayers.map { it.name }).containsExactly("Ana", "Bea").inOrder()
        assertThat(copy.sortedPlayers.map { it.points }).containsExactly(20, 20)
    }

    @Test
    fun `deleting a game removes its players`() = runBlocking<Unit> {
        val id = repository.createGame("Gone", 100, players("Ana", "Bea"))
        repository.deleteGame(id)
        assertThat(repository.observeGame(id).first()).isNull()
        assertThat(repository.observeGames().first()).isEmpty()
    }

    @Test
    fun `new games default to the initial points of the last game`() = runBlocking<Unit> {
        assertThat(repository.defaultInitialPoints()).isEqualTo(GamesRepository.DEFAULT_INITIAL_POINTS)
        repository.createGame("Golf", 0, players("Ana"))
        assertThat(repository.defaultInitialPoints()).isEqualTo(0)
        assertThat(repository.nextGameNumber()).isEqualTo(2)
    }

    @Test
    fun `used backgrounds include every player's, photos too`() = runBlocking<Unit> {
        repository.createGame("A", 100, listOf(NewPlayer("Ana", 0xFFFFFFFF, background = "shield_gold"), NewPlayer("Bea", 0xFFFFFFFF)))
        repository.createGame("B", 100, listOf(NewPlayer("Carlos", 0xFFFFFFFF, background = PlayerBackground.photo("/files/backgrounds/a.jpg"))))

        assertThat(repository.usedBackgrounds())
            .containsExactly("shield_gold", PlayerBackground.DEFAULT, "photo:/files/backgrounds/a.jpg")
        assertThat(PlayerBackground.photoPath("photo:/files/backgrounds/a.jpg")).isEqualTo("/files/backgrounds/a.jpg")
        assertThat(PlayerBackground.photoPath("shield_gold")).isNull()
    }
}
