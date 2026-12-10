package com.etologic.pointscorer.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The SQL of [GamesDao] on a real (in-memory) Room database. */
@RunWith(RobolectricTestRunner::class)
class GamesDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: GamesDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder<AppDatabase>(ApplicationProvider.getApplicationContext<Context>())
            .allowMainThreadQueries()
            .build()
        dao = db.gamesDao()
    }

    @After
    fun tearDown() = db.close()

    private fun game(name: String, initial: Int = 100, created: Long = 0) =
        GameEntity(name = name, initialPoints = initial, createdAt = created, updatedAt = created)

    private fun player(position: Int, points: Int = 100) =
        PlayerEntity(gameId = 0, position = position, name = "P$position", color = 0xFFFFFFFF, points = points)

    @Test
    fun `deleting a game deletes its players only`() = runBlocking<Unit> {
        val a = dao.insertGameWithPlayers(game("A"), listOf(player(0), player(1)))
        val b = dao.insertGameWithPlayers(game("B"), listOf(player(0)))

        dao.deleteGame(a)

        assertThat(dao.getGame(a)).isNull()
        assertThat(dao.getGame(b)!!.players).hasSize(1)
        assertThat(dao.usedBackgrounds()).containsExactly(PlayerBackground.DEFAULT)
    }

    @Test
    fun `adding points is clamped in SQL`() = runBlocking<Unit> {
        val id = dao.insertGameWithPlayers(game("A"), listOf(player(0, points = 95)))
        val playerId = dao.getGame(id)!!.players.single().id

        dao.addPoints(playerId, 10, min = -999, max = 100)
        assertThat(dao.getGame(id)!!.players.single().points).isEqualTo(100)
        dao.addPoints(playerId, -5000, min = -999, max = 100)
        assertThat(dao.getGame(id)!!.players.single().points).isEqualTo(-999)
    }

    @Test
    fun `resetting a game only touches its own players`() = runBlocking<Unit> {
        val a = dao.insertGameWithPlayers(game("A", initial = 10), listOf(player(0, 3), player(1, 4)))
        val b = dao.insertGameWithPlayers(game("B", initial = 50), listOf(player(0, 7)))

        dao.resetGamePoints(a)

        assertThat(dao.getGame(a)!!.players.map { it.points }).containsExactly(10, 10)
        assertThat(dao.getGame(b)!!.players.single().points).isEqualTo(7)
    }

    @Test
    fun `the last initial points come from the most recently created game`() = runBlocking<Unit> {
        assertThat(dao.lastInitialPoints()).isNull()
        dao.insertGameWithPlayers(game("Old", initial = 20, created = 1), listOf(player(0)))
        dao.insertGameWithPlayers(game("New", initial = 0, created = 2), listOf(player(0)))
        assertThat(dao.lastInitialPoints()).isEqualTo(0)
        assertThat(dao.countGames()).isEqualTo(2)
    }

    @Test
    fun `the games list is ordered by last use and updates live`() = runBlocking<Unit> {
        val a = dao.insertGameWithPlayers(game("A", created = 1), listOf(player(0)))
        dao.insertGameWithPlayers(game("B", created = 2), listOf(player(0)))
        assertThat(dao.observeGames().first().map { it.game.name }).containsExactly("B", "A").inOrder()

        dao.touchGame(a, 3)
        assertThat(dao.observeGames().first().map { it.game.name }).containsExactly("A", "B").inOrder()
    }

    @Test
    fun `players keep their order through the relation`() = runBlocking<Unit> {
        val id = dao.insertGameWithPlayers(game("A"), listOf(player(2), player(0), player(1)))
        assertThat(dao.getGame(id)!!.sortedPlayers.map { it.position }).containsExactly(0, 1, 2).inOrder()
    }
}
