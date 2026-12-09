package com.etologic.pointscorer.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.etologic.pointscorer.data.BackgroundPhotos
import com.etologic.pointscorer.data.GameWithPlayers
import com.etologic.pointscorer.data.GamesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val repository: GamesRepository,
    private val photos: BackgroundPhotos,
) : ViewModel() {

    init {
        // Pictures of deleted games or replaced backgrounds.
        viewModelScope.launch { photos.deleteUnused() }
    }

    /** null while loading. */
    val games: StateFlow<List<GameWithPlayers>?> =
        repository.observeGames().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun delete(gameId: Long) {
        viewModelScope.launch { repository.deleteGame(gameId) }
    }

    fun resetPoints(gameId: Long) {
        viewModelScope.launch { repository.resetGamePoints(gameId) }
    }

    fun duplicate(gameId: Long, name: String, onDuplicated: (Long) -> Unit) {
        viewModelScope.launch { repository.duplicateGame(gameId, name)?.let(onDuplicated) }
    }
}
