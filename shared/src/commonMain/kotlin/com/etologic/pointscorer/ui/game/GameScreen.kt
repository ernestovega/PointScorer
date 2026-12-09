package com.etologic.pointscorer.ui.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.etologic.pointscorer.data.GameWithPlayers
import com.etologic.pointscorer.data.PlayerEntity
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.are_you_sure
import com.etologic.pointscorer.resources.cancel
import com.etologic.pointscorer.resources.ok
import com.etologic.pointscorer.resources.restart_all_points_to_y
import com.etologic.pointscorer.resources.restart_x_points_to_y
import com.etologic.pointscorer.ui.common.KeepScreenOn
import io.github.vinceglb.filekit.PlatformFile
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun GameScreen(
    gameId: Long,
    onBack: () -> Unit,
    viewModel: GameViewModel = koinViewModel(key = "game_$gameId") { parametersOf(gameId) },
) {
    val game by viewModel.game.collectAsStateWithLifecycle()
    KeepScreenOn()
    val current = game
    if (current == null) {
        Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        return
    }
    GameContent(
        game = current,
        onAddPoints = viewModel::addPoints,
        onResetPlayer = viewModel::resetPlayerPoints,
        onResetAll = viewModel::resetAllPoints,
        onUpdatePlayer = viewModel::updatePlayer,
        onSetAlwaysShowQuickButtons = viewModel::setAlwaysShowQuickButtons,
        onImportPhoto = viewModel::importPhoto,
        onBack = onBack,
    )
}

private sealed interface PendingDialog {
    data class Edit(val player: PlayerEntity) : PendingDialog
    data class ResetPlayer(val player: PlayerEntity) : PendingDialog
    data object ResetAll : PendingDialog
}

@Composable
fun GameContent(
    game: GameWithPlayers,
    onAddPoints: (playerId: Long, delta: Int) -> Unit,
    onResetPlayer: (playerId: Long) -> Unit,
    onResetAll: () -> Unit,
    onUpdatePlayer: (PlayerEntity) -> Unit,
    onSetAlwaysShowQuickButtons: (Boolean) -> Unit,
    onImportPhoto: suspend (PlatformFile) -> String,
    onBack: () -> Unit,
) {
    val players = game.sortedPlayers
    var dialog by remember { mutableStateOf<PendingDialog?>(null) }

    @Composable
    fun Player(index: Int, modifier: Modifier) {
        val player = players[index]
        PlayerCard(
            player = player,
            gamePlayers = players.size,
            alwaysShowQuickButtons = game.game.alwaysShowQuickButtons,
            onAddPoints = { delta -> onAddPoints(player.id, delta) },
            onAction = { action ->
                when (action) {
                    PlayerAction.EDIT -> dialog = PendingDialog.Edit(player)
                    PlayerAction.RESET_PLAYER -> dialog = PendingDialog.ResetPlayer(player)
                    PlayerAction.RESET_ALL -> dialog = PendingDialog.ResetAll
                    PlayerAction.TOGGLE_ALWAYS_QUICK -> onSetAlwaysShowQuickButtons(!game.game.alwaysShowQuickButtons)
                    PlayerAction.BACK -> onBack()
                }
            },
            modifier = modifier,
        )
    }

    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).testTag("game")) {
        when (val layout = GameLayout.forPlayers(players.size, landscape = maxWidth > maxHeight)) {
            is GameLayout.Table -> Column(Modifier.fillMaxSize()) {
                layout.rows.forEachIndexed { rowIndex, row ->
                    Row(Modifier.weight(1f)) {
                        row.forEach { index ->
                            val rotated = rowIndex in layout.rotatedRows
                            Player(index, Modifier.weight(1f).then(if (rotated) Modifier.rotate(180f) else Modifier))
                        }
                    }
                }
            }
            is GameLayout.Grid -> {
                val rowHeight = maxHeight / layout.visibleRows
                LazyVerticalGrid(columns = GridCells.Fixed(layout.columns), modifier = Modifier.fillMaxSize().testTag("playersGrid")) {
                    itemsIndexed(
                        players,
                        key = { _, player -> player.id },
                        // A lone player in the last row takes the whole row.
                        span = { index, _ ->
                            val lastRowAlone = index == players.lastIndex && players.size % layout.columns == 1
                            GridItemSpan(if (lastRowAlone) layout.columns else 1)
                        },
                    ) { index, _ ->
                        Player(index, Modifier.height(rowHeight))
                    }
                }
            }
        }
    }

    when (val current = dialog) {
        is PendingDialog.Edit -> PlayerSettingsDialog(
            player = current.player,
            onDismiss = { dialog = null },
            onSave = { onUpdatePlayer(it); dialog = null },
            onImportPhoto = onImportPhoto,
        )
        is PendingDialog.ResetPlayer -> ConfirmDialog(
            message = stringResource(Res.string.restart_x_points_to_y, current.player.name, game.game.initialPoints),
            onConfirm = { onResetPlayer(current.player.id) },
            onDismiss = { dialog = null },
        )
        PendingDialog.ResetAll -> ConfirmDialog(
            message = stringResource(Res.string.restart_all_points_to_y, game.game.initialPoints),
            onConfirm = onResetAll,
            onDismiss = { dialog = null },
        )
        null -> Unit
    }
}

@Composable
private fun ConfirmDialog(message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.are_you_sure)) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = { onConfirm(); onDismiss() }) { Text(stringResource(Res.string.ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.cancel)) } },
    )
}
