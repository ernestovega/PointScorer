package com.etologic.pointscorer.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory [GamesDao] with the same rules as the SQL one, for tests on every platform. */
class FakeGamesDao : GamesDao {

    private val games = MutableStateFlow<Map<Long, GameEntity>>(emptyMap())
    private val players = MutableStateFlow<Map<Long, PlayerEntity>>(emptyMap())
    private var nextGameId = 1L
    private var nextPlayerId = 1L

    private fun withPlayers(game: GameEntity, all: Map<Long, PlayerEntity>) =
        GameWithPlayers(game, all.values.filter { it.gameId == game.id })

    private fun snapshot(): List<GameWithPlayers> =
        games.value.values.sortedByDescending { it.updatedAt }.map { withPlayers(it, players.value) }

    override fun observeGames(): Flow<List<GameWithPlayers>> =
        // Re-reads both tables whenever either one changes.
        kotlinx.coroutines.flow.combine(games, players) { _, _ -> snapshot() }

    override fun observeGame(gameId: Long): Flow<GameWithPlayers?> = observeGames().map { list -> list.firstOrNull { it.game.id == gameId } }

    override suspend fun getGame(gameId: Long): GameWithPlayers? = games.value[gameId]?.let { withPlayers(it, players.value) }

    override suspend fun lastInitialPoints(): Int? = games.value.values.maxByOrNull { it.createdAt }?.initialPoints

    override suspend fun usedBackgrounds(): List<String> = players.value.values.map { it.background }.distinct()

    override suspend fun countGames(): Int = games.value.size

    override suspend fun insertGame(game: GameEntity): Long {
        val id = nextGameId++
        games.value = games.value + (id to game.copy(id = id))
        return id
    }

    override suspend fun insertPlayers(players: List<PlayerEntity>) {
        this.players.value = this.players.value + players.map { val id = nextPlayerId++; id to it.copy(id = id) }
    }

    override suspend fun updateGame(game: GameEntity) {
        if (game.id in games.value) games.value = games.value + (game.id to game)
    }

    override suspend fun updatePlayer(player: PlayerEntity) {
        if (player.id in players.value) players.value = players.value + (player.id to player)
    }

    override suspend fun deleteGame(gameId: Long) {
        games.value = games.value - gameId
        players.value = players.value.filterValues { it.gameId != gameId }
    }

    override suspend fun addPoints(playerId: Long, delta: Int, min: Int, max: Int) {
        val player = players.value[playerId] ?: return
        players.value = players.value + (playerId to player.copy(points = (player.points + delta).coerceIn(min, max)))
    }

    override suspend fun setPoints(playerId: Long, points: Int) {
        val player = players.value[playerId] ?: return
        players.value = players.value + (playerId to player.copy(points = points))
    }

    override suspend fun resetGamePoints(gameId: Long) {
        val initial = games.value[gameId]?.initialPoints ?: return
        players.value = players.value.mapValues { (_, p) -> if (p.gameId == gameId) p.copy(points = initial) else p }
    }

    override suspend fun touchGame(gameId: Long, time: Long) {
        val game = games.value[gameId] ?: return
        games.value = games.value + (gameId to game.copy(updatedAt = time))
    }
}
