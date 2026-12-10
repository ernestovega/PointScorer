package com.etologic.pointscorer.data

import android.content.Context
import androidx.core.content.edit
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

@RunWith(RobolectricTestRunner::class)
class LegacyScoresImporterTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val prefs = context.getSharedPreferences(LegacyScoresImporter.FILE_NAME, Context.MODE_PRIVATE)
    private lateinit var db: AppDatabase
    private lateinit var repository: GamesRepository
    private lateinit var importer: LegacyScoresImporter

    @Before
    fun setUp() {
        prefs.edit { clear() }
        db = Room.inMemoryDatabaseBuilder<AppDatabase>(context).allowMainThreadQueries().build()
        repository = GamesRepository(db.gamesDao())
        importer = LegacyScoresImporter(context, repository)
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun `nothing saved means no games`() = runBlocking {
        importer.importIfNeeded()
        assertThat(repository.observeGames().first()).isEmpty()
    }

    @Test
    fun `each played screen of version 2 becomes a game with its names, colours and points`() = runBlocking {
        prefs.edit {
            putInt("initial_points", 40)
            putInt("points_player_21", 45)
            putString("name_player_22", "Bea")
            putInt("color_player_22", 0xFFDA0000.toInt())
            putInt("points_player_41", 12)
        }

        importer.importIfNeeded()

        val games = repository.observeGames().first().sortedBy { it.players.size }
        assertThat(games.map { it.players.size }).containsExactly(2, 4).inOrder()
        val two = games[0]
        assertThat(two.game.initialPoints).isEqualTo(40)
        assertThat(two.sortedPlayers.map { it.points }).containsExactly(45, 40).inOrder()
        assertThat(two.sortedPlayers[1].name).isEqualTo("Bea")
        assertThat(two.sortedPlayers[1].color).isEqualTo(0xFFDA0000)
        assertThat(two.sortedPlayers[0].color).isEqualTo(0xFFFFFFFF)
        assertThat(games[1].sortedPlayers.map { it.points }).containsExactly(12, 40, 40, 40).inOrder()
    }

    @Test
    fun `the import only happens once`() = runBlocking {
        prefs.edit { putInt("points_player_11", 3) }
        importer.importIfNeeded()
        importer.importIfNeeded()
        assertThat(repository.observeGames().first()).hasSize(1)
    }

    @Test
    fun `players nobody renamed get numbered names, and black text is kept`() = runBlocking<Unit> {
        prefs.edit {
            putString("name_player_31", "Player name")
            putString("name_player_32", "  ")
            putString("name_player_33", "Carlos")
            putInt("color_player_33", 0xFF000000.toInt())
        }

        importer.importIfNeeded()

        val players = repository.observeGames().first().single().sortedPlayers
        assertThat(players.map { it.name }).containsExactly("Player 1", "Player 2", "Carlos").inOrder()
        assertThat(players[2].color).isEqualTo(0xFF000000)
        assertThat(players.map { it.points }).containsExactly(100, 100, 100)
    }

    @Test
    fun `games are named after their number of players`() = runBlocking<Unit> {
        prefs.edit {
            putInt("points_player_11", 5)
            putInt("points_player_51", 5)
        }
        importer.importIfNeeded()
        assertThat(repository.observeGames().first().map { it.game.name })
            .containsExactly("Saved 1-player game", "Saved 5-player game")
    }
}
