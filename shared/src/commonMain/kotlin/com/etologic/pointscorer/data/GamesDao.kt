package com.etologic.pointscorer.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GamesDao {

    @Transaction
    @Query("SELECT * FROM games ORDER BY updatedAt DESC")
    fun observeGames(): Flow<List<GameWithPlayers>>

    @Transaction
    @Query("SELECT * FROM games WHERE id = :gameId")
    fun observeGame(gameId: Long): Flow<GameWithPlayers?>

    @Transaction
    @Query("SELECT * FROM games WHERE id = :gameId")
    suspend fun getGame(gameId: Long): GameWithPlayers?

    @Query("SELECT initialPoints FROM games ORDER BY createdAt DESC LIMIT 1")
    suspend fun lastInitialPoints(): Int?

    @Query("SELECT DISTINCT background FROM players")
    suspend fun usedBackgrounds(): List<String>

    @Query("SELECT COUNT(*) FROM games")
    suspend fun countGames(): Int

    @Insert
    suspend fun insertGame(game: GameEntity): Long

    @Insert
    suspend fun insertPlayers(players: List<PlayerEntity>)

    @Update
    suspend fun updateGame(game: GameEntity)

    @Update
    suspend fun updatePlayer(player: PlayerEntity)

    @Query("DELETE FROM games WHERE id = :gameId")
    suspend fun deleteGame(gameId: Long)

    /** Adds [delta] in SQL, so fast repeated taps can't lose an update; the result stays within the limits. */
    @Query("UPDATE players SET points = MAX(:min, MIN(:max, points + :delta)) WHERE id = :playerId")
    suspend fun addPoints(playerId: Long, delta: Int, min: Int, max: Int)

    @Query("UPDATE players SET points = :points WHERE id = :playerId")
    suspend fun setPoints(playerId: Long, points: Int)

    @Query("UPDATE players SET points = (SELECT initialPoints FROM games WHERE games.id = players.gameId) WHERE gameId = :gameId")
    suspend fun resetGamePoints(gameId: Long)

    @Query("UPDATE games SET updatedAt = :time WHERE id = :gameId")
    suspend fun touchGame(gameId: Long, time: Long)

    @Transaction
    suspend fun insertGameWithPlayers(game: GameEntity, players: List<PlayerEntity>): Long {
        val gameId = insertGame(game)
        insertPlayers(players.map { it.copy(id = 0, gameId = gameId) })
        return gameId
    }
}
