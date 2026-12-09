package com.etologic.pointscorer.data

import android.content.Context
import androidx.core.content.edit
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.imported_game_name
import com.etologic.pointscorer.resources.imported_one_player_game_name
import com.etologic.pointscorer.resources.player_n
import com.etologic.pointscorer.ui.theme.DEFAULT_PLAYER_COLOR
import org.jetbrains.compose.resources.getString

/**
 * Version 2 kept one game per screen (1 to 8 players) in SharedPreferences. The first time
 * version 3 starts, every one of those games that was played or edited becomes a game in the list.
 */
class LegacyScoresImporter(
    context: Context,
    private val repository: GamesRepository,
) {
    private val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    suspend fun importIfNeeded() {
        if (prefs.getBoolean(KEY_IMPORTED, false)) return
        val initialPoints = prefs.getInt(KEY_INITIAL_POINTS, GamesRepository.DEFAULT_INITIAL_POINTS)
        for (playersNum in 1..MAX_OLD_PLAYERS) {
            val ids = (1..playersNum).map { "$playersNum$it" }
            val used = ids.any { id -> prefs.contains(KEY_POINTS + id) || prefs.contains(KEY_NAME + id) || prefs.contains(KEY_COLOR + id) }
            if (!used) continue
            val players = ids.mapIndexed { index, id ->
                GamesRepository.NewPlayer(
                    name = prefs.getString(KEY_NAME + id, null)?.takeIf { it.isNotBlank() && it != OLD_DEFAULT_NAME }
                        ?: getString(Res.string.player_n, index + 1),
                    color = prefs.getInt(KEY_COLOR + id, DEFAULT_PLAYER_COLOR.toInt()).toLong() and 0xFFFFFFFFL,
                    points = prefs.getInt(KEY_POINTS + id, initialPoints),
                )
            }
            val name = if (playersNum == 1) getString(Res.string.imported_one_player_game_name)
            else getString(Res.string.imported_game_name, playersNum)
            repository.createGame(name, initialPoints, players)
        }
        prefs.edit { putBoolean(KEY_IMPORTED, true) }
    }

    companion object {
        const val FILE_NAME = "points_scorer_shared_prefs"
        const val KEY_IMPORTED = "imported_into_games_v3"
        const val KEY_INITIAL_POINTS = "initial_points"
        const val KEY_NAME = "name_player_"
        const val KEY_POINTS = "points_player_"
        const val KEY_COLOR = "color_player_"
        private const val MAX_OLD_PLAYERS = 8
        /** The name version 2 saved for players nobody renamed. */
        private const val OLD_DEFAULT_NAME = "Player name"
    }
}
