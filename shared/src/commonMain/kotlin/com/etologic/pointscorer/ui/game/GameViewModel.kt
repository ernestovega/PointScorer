package com.etologic.pointscorer.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.etologic.pointscorer.data.BackgroundPhotos
import com.etologic.pointscorer.data.GameWithPlayers
import com.etologic.pointscorer.data.GamesRepository
import com.etologic.pointscorer.data.PlayerEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.launch

class GameViewModel(
    private val gameId: Long,
    private val repository: GamesRepository,
    private val photos: BackgroundPhotos,
) : ViewModel() {

    /** null while loading, or once the game was deleted. */
    val game: StateFlow<GameWithPlayers?> =
        repository.observeGame(gameId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun addPoints(playerId: Long, delta: Int) {
        viewModelScope.launch { repository.addPoints(gameId, playerId, delta) }
    }

    fun resetPlayerPoints(playerId: Long) {
        viewModelScope.launch { repository.resetPlayerPoints(gameId, playerId) }
    }

    fun resetAllPoints() {
        viewModelScope.launch { repository.resetGamePoints(gameId) }
    }

    fun updatePlayer(player: PlayerEntity) {
        viewModelScope.launch { repository.updatePlayer(player) }
    }

    fun setAlwaysShowQuickButtons(always: Boolean) {
        viewModelScope.launch { repository.setAlwaysShowQuickButtons(gameId, always) }
    }

    /** Copies a picked picture into the app; the dialog then saves it as the player's background. */
    suspend fun importPhoto(file: PlatformFile): String = photos.import(file)
}
