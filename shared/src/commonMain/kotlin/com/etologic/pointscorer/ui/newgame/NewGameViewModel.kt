package com.etologic.pointscorer.ui.newgame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.etologic.pointscorer.data.GamesRepository
import com.etologic.pointscorer.data.GamesRepository.Companion.MAX_PLAYERS
import com.etologic.pointscorer.data.GamesRepository.Companion.MAX_POINTS
import com.etologic.pointscorer.data.GamesRepository.Companion.MIN_POINTS
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.default_game_name
import com.etologic.pointscorer.resources.player_n
import com.etologic.pointscorer.ui.theme.DEFAULT_PLAYER_COLOR
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.getString

data class NewPlayerForm(val name: String, val color: Long = DEFAULT_PLAYER_COLOR)

data class NewGameState(
    val loading: Boolean = true,
    val name: String = "",
    val initialPoints: String = "",
    val players: List<NewPlayerForm> = emptyList(),
    val creating: Boolean = false,
) {
    val initialPointsValue: Int? = initialPoints.trim().toIntOrNull()?.takeIf { it in MIN_POINTS..MAX_POINTS }
    val canCreate: Boolean = !loading && !creating && initialPointsValue != null && players.isNotEmpty()
}

class NewGameViewModel(private val repository: GamesRepository) : ViewModel() {

    private val _state = MutableStateFlow(NewGameState())
    val state: StateFlow<NewGameState> = _state.asStateFlow()

    /** Default names already handed out, so a renamed player keeps its name when the count changes. */
    private val defaultNames = mutableListOf<String>()

    init {
        viewModelScope.launch {
            val name = getString(Res.string.default_game_name, repository.nextGameNumber())
            val points = repository.defaultInitialPoints()
            val players = List(DEFAULT_PLAYERS) { NewPlayerForm(defaultName(it)) }
            _state.update { it.copy(loading = false, name = name, initialPoints = points.toString(), players = players) }
        }
    }

    fun setName(name: String) = _state.update { it.copy(name = name) }

    fun setInitialPoints(points: String) =
        _state.update { it.copy(initialPoints = points.filterIndexed { i, c -> c.isDigit() || (i == 0 && c == '-') }.take(5)) }

    fun setPlayerName(index: Int, name: String) =
        _state.update { it.copy(players = it.players.mapIndexed { i, p -> if (i == index) p.copy(name = name.take(MAX_NAME_LENGTH)) else p }) }

    fun setPlayerColor(index: Int, color: Long) =
        _state.update { it.copy(players = it.players.mapIndexed { i, p -> if (i == index) p.copy(color = color) else p }) }

    private val playersMutex = Mutex()

    /** Adds or removes players at the end. Taps are applied one after another, so fast taps all count. */
    fun changePlayersCount(delta: Int) {
        viewModelScope.launch {
            playersMutex.withLock {
                val size = _state.value.players.size
                val target = (size + delta).coerceIn(1, MAX_PLAYERS)
                if (target > size) {
                    val added = (size until target).map { NewPlayerForm(defaultName(it)) }
                    _state.update { it.copy(players = it.players + added) }
                } else {
                    _state.update { it.copy(players = it.players.take(target)) }
                }
            }
        }
    }

    fun create(onCreated: (Long) -> Unit) {
        val state = _state.value
        val points = state.initialPointsValue ?: return
        if (!state.canCreate) return
        _state.update { it.copy(creating = true) }
        viewModelScope.launch {
            val name = state.name.trim().ifEmpty { getString(Res.string.default_game_name, repository.nextGameNumber()) }
            val players = state.players.mapIndexed { i, p ->
                GamesRepository.NewPlayer(name = p.name.trim().ifEmpty { defaultName(i) }, color = p.color)
            }
            val gameId = repository.createGame(name, points, players)
            onCreated(gameId)
        }
    }

    private suspend fun defaultName(index: Int): String {
        while (defaultNames.size <= index) defaultNames += getString(Res.string.player_n, defaultNames.size + 1)
        return defaultNames[index]
    }

    companion object {
        const val DEFAULT_PLAYERS = 2
        const val MAX_NAME_LENGTH = 20
    }
}
