package com.etologic.pointscorer.data

import kotlinx.coroutines.flow.Flow
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class GamesRepository(
    private val dao: GamesDao,
    private val now: () -> Long = ::currentTimeMillis,
) {

    fun observeGames(): Flow<List<GameWithPlayers>> = dao.observeGames()

    fun observeGame(gameId: Long): Flow<GameWithPlayers?> = dao.observeGame(gameId)

    suspend fun defaultInitialPoints(): Int = dao.lastInitialPoints() ?: DEFAULT_INITIAL_POINTS

    suspend fun nextGameNumber(): Int = dao.countGames() + 1

    suspend fun createGame(name: String, initialPoints: Int, players: List<NewPlayer>): Long {
        val time = now()
        val points = initialPoints.coerceIn(MIN_POINTS, MAX_POINTS)
        return dao.insertGameWithPlayers(
            GameEntity(name = name, initialPoints = points, createdAt = time, updatedAt = time),
            players.mapIndexed { index, player ->
                PlayerEntity(
                    gameId = 0,
                    position = index,
                    name = player.name,
                    color = player.color,
                    points = player.points ?: points,
                    background = player.background,
                )
            },
        )
    }

    /** A new game with the same players, names, colours and backgrounds, and the points back at the start. */
    suspend fun duplicateGame(gameId: Long, name: String): Long? {
        val source = dao.getGame(gameId) ?: return null
        return createGame(
            name = name,
            initialPoints = source.game.initialPoints,
            players = source.sortedPlayers.map { NewPlayer(it.name, it.color, background = it.background) },
        ).also { newId ->
            if (source.game.alwaysShowQuickButtons) setAlwaysShowQuickButtons(newId, true)
        }
    }

    suspend fun deleteGame(gameId: Long) = dao.deleteGame(gameId)

    suspend fun usedBackgrounds(): Set<String> = dao.usedBackgrounds().toSet()

    suspend fun addPoints(gameId: Long, playerId: Long, delta: Int) {
        dao.addPoints(playerId, delta, MIN_POINTS, MAX_POINTS)
        dao.touchGame(gameId, now())
    }

    suspend fun resetPlayerPoints(gameId: Long, playerId: Long) {
        val game = dao.getGame(gameId) ?: return
        dao.setPoints(playerId, game.game.initialPoints)
        dao.touchGame(gameId, now())
    }

    suspend fun resetGamePoints(gameId: Long) {
        dao.resetGamePoints(gameId)
        dao.touchGame(gameId, now())
    }

    suspend fun updatePlayer(player: PlayerEntity) {
        dao.updatePlayer(player)
        dao.touchGame(player.gameId, now())
    }

    suspend fun setAlwaysShowQuickButtons(gameId: Long, always: Boolean) {
        val game = dao.getGame(gameId)?.game ?: return
        dao.updateGame(game.copy(alwaysShowQuickButtons = always))
    }

    suspend fun renameGame(gameId: Long, name: String) {
        val game = dao.getGame(gameId)?.game ?: return
        dao.updateGame(game.copy(name = name, updatedAt = now()))
    }

    data class NewPlayer(
        val name: String,
        val color: Long,
        val points: Int? = null,
        val background: String = PlayerBackground.DEFAULT,
    )

    companion object {
        const val DEFAULT_INITIAL_POINTS = 100
        const val MAX_POINTS = 9999
        const val MIN_POINTS = -999
        const val MAX_PLAYERS = 50
    }
}

@OptIn(ExperimentalTime::class)
internal fun currentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()
