package com.etologic.pointscorer.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.etologic.pointscorer.data.GameWithPlayers
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.app_name
import com.etologic.pointscorer.resources.cancel
import com.etologic.pointscorer.resources.delete
import com.etologic.pointscorer.resources.delete_game_message
import com.etologic.pointscorer.resources.delete_game_question
import com.etologic.pointscorer.resources.duplicate
import com.etologic.pointscorer.resources.duplicate_name
import com.etologic.pointscorer.resources.game_options
import com.etologic.pointscorer.resources.new_game
import com.etologic.pointscorer.resources.no_games_hint
import com.etologic.pointscorer.resources.no_games_yet
import com.etologic.pointscorer.resources.one_player_count
import com.etologic.pointscorer.resources.players_count
import com.etologic.pointscorer.resources.reset_points
import com.etologic.pointscorer.ui.common.formatDateTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HistoryScreen(
    onNewGame: () -> Unit,
    onOpenGame: (Long) -> Unit,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val games by viewModel.games.collectAsStateWithLifecycle()
    HistoryContent(
        games = games,
        onNewGame = onNewGame,
        onOpenGame = onOpenGame,
        onDelete = viewModel::delete,
        onResetPoints = viewModel::resetPoints,
        onDuplicate = { id, name -> viewModel.duplicate(id, name, onOpenGame) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryContent(
    games: List<GameWithPlayers>?,
    onNewGame: () -> Unit,
    onOpenGame: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onResetPoints: (Long) -> Unit,
    onDuplicate: (Long, String) -> Unit,
) {
    var gameToDelete by remember { mutableStateOf<GameWithPlayers?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black.copy(alpha = 0.55f)),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewGame,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.new_game)) },
                modifier = Modifier.testTag("newGame"),
            )
        },
    ) { padding ->
        when {
            games == null -> Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
            games.isEmpty() -> EmptyHistory(Modifier.padding(padding))
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 16.dp, bottom = padding.calculateBottomPadding() + 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxSize(),
            ) {
                items(games, key = { it.game.id }) { game ->
                    val copyName = stringResource(Res.string.duplicate_name, game.game.name)
                    GameCard(
                        game = game,
                        onClick = { onOpenGame(game.game.id) },
                        onDuplicate = { onDuplicate(game.game.id, copyName) },
                        onResetPoints = { onResetPoints(game.game.id) },
                        onDelete = { gameToDelete = game },
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    )
                }
            }
        }
    }

    gameToDelete?.let { game ->
        AlertDialog(
            onDismissRequest = { gameToDelete = null },
            title = { Text(stringResource(Res.string.delete_game_question, game.game.name)) },
            text = { Text(stringResource(Res.string.delete_game_message)) },
            confirmButton = {
                TextButton(onClick = { onDelete(game.game.id); gameToDelete = null }) { Text(stringResource(Res.string.delete)) }
            },
            dismissButton = { TextButton(onClick = { gameToDelete = null }) { Text(stringResource(Res.string.cancel)) } },
        )
    }
}

@Composable
private fun EmptyHistory(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(Res.string.no_games_yet), style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
        Text(
            stringResource(Res.string.no_games_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GameCard(
    game: GameWithPlayers,
    onClick: () -> Unit,
    onDuplicate: () -> Unit,
    onResetPoints: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val players = game.sortedPlayers
    Card(
        modifier = modifier.clickable(onClick = onClick).testTag("game_${game.game.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f)),
    ) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(game.game.name, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        (if (players.size == 1) stringResource(Res.string.one_player_count) else stringResource(Res.string.players_count, players.size)) +
                            " · " + formatDateTime(game.game.updatedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.7f),
                    )
                }
                Box {
                    IconButton(onClick = { menuOpen = true }, modifier = Modifier.testTag("gameMenu_${game.game.id}")) {
                        Icon(Icons.Default.MoreVert, contentDescription = stringResource(Res.string.game_options), tint = Color.White)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text(stringResource(Res.string.duplicate)) }, onClick = { menuOpen = false; onDuplicate() })
                        DropdownMenuItem(text = { Text(stringResource(Res.string.reset_points)) }, onClick = { menuOpen = false; onResetPoints() })
                        DropdownMenuItem(text = { Text(stringResource(Res.string.delete)) }, onClick = { menuOpen = false; onDelete() })
                    }
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 8.dp, end = 16.dp),
            ) {
                players.forEach { player ->
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(player.name, color = Color(player.color).readableOnDark(), style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                        Text(
                            player.points.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

/** Black names would vanish on the dark cards. */
private fun Color.readableOnDark(): Color = if (this == Color.Black) Color.White.copy(alpha = 0.8f) else this
