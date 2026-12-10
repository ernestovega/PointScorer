package com.etologic.pointscorer.ui.newgame

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.etologic.pointscorer.data.GamesRepository.Companion.MAX_PLAYERS
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.back
import com.etologic.pointscorer.resources.change_color
import com.etologic.pointscorer.resources.create_game
import com.etologic.pointscorer.resources.error_initial_points
import com.etologic.pointscorer.resources.fewer_players
import com.etologic.pointscorer.resources.game_name
import com.etologic.pointscorer.resources.initial_points
import com.etologic.pointscorer.resources.more_players
import com.etologic.pointscorer.resources.new_game
import com.etologic.pointscorer.resources.number_of_players
import com.etologic.pointscorer.resources.player_n
import com.etologic.pointscorer.resources.player_names
import com.etologic.pointscorer.ui.theme.PlayerColors
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NewGameScreen(
    onBack: () -> Unit,
    onGameCreated: (Long) -> Unit,
    viewModel: NewGameViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    NewGameContent(
        state = state,
        onBack = onBack,
        onNameChange = viewModel::setName,
        onInitialPointsChange = viewModel::setInitialPoints,
        onPlayersCountChange = viewModel::changePlayersCount,
        onPlayerNameChange = viewModel::setPlayerName,
        onPlayerColorChange = viewModel::setPlayerColor,
        onCreate = { viewModel.create(onGameCreated) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewGameContent(
    state: NewGameState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onInitialPointsChange: (String) -> Unit,
    /** -1 or +1. */
    onPlayersCountChange: (Int) -> Unit,
    onPlayerNameChange: (Int, String) -> Unit,
    onPlayerColorChange: (Int, Long) -> Unit,
    onCreate: () -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.new_game)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black.copy(alpha = 0.55f)),
            )
        },
    ) { padding ->
        if (state.loading) {
            Box(Modifier.fillMaxSize().padding(padding), Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }
        Box(Modifier.fillMaxSize().padding(padding).imePadding(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().testTag("newGameForm"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp),
            ) {
                item {
                    Section {
                        OutlinedTextField(
                            value = state.name,
                            onValueChange = onNameChange,
                            label = { Text(stringResource(Res.string.game_name)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("gameName"),
                        )
                        OutlinedTextField(
                            value = state.initialPoints,
                            onValueChange = onInitialPointsChange,
                            label = { Text(stringResource(Res.string.initial_points)) },
                            isError = state.initialPointsValue == null,
                            supportingText = if (state.initialPointsValue == null) {
                                { Text(stringResource(Res.string.error_initial_points)) }
                            } else null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).testTag("initialPoints"),
                        )
                    }
                }
                item {
                    Section {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(Res.string.number_of_players), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            val fewer = stringResource(Res.string.fewer_players)
                            FilledTonalIconButton(
                                onClick = { onPlayersCountChange(-1) },
                                enabled = state.players.size > 1,
                                modifier = Modifier.testTag("fewerPlayers").semantics { contentDescription = fewer },
                            ) { Text("−", style = MaterialTheme.typography.titleLarge) }
                            Text(
                                state.players.size.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(min = 56.dp).testTag("playersCount"),
                            )
                            FilledTonalIconButton(
                                onClick = { onPlayersCountChange(1) },
                                enabled = state.players.size < MAX_PLAYERS,
                                modifier = Modifier.testTag("morePlayers"),
                            ) { Icon(Icons.Default.Add, contentDescription = stringResource(Res.string.more_players)) }
                        }
                    }
                }
                item {
                    Text(
                        stringResource(Res.string.player_names),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp),
                    )
                }
                itemsIndexed(state.players) { index, player ->
                    Section {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ColorDot(
                                color = player.color,
                                onClick = {
                                    val next = PlayerColors[(PlayerColors.indexOf(player.color) + 1) % PlayerColors.size]
                                    onPlayerColorChange(index, next)
                                },
                                modifier = Modifier.testTag("playerColor_$index"),
                            )
                            OutlinedTextField(
                                value = player.name,
                                onValueChange = { onPlayerNameChange(index, it) },
                                placeholder = { Text(stringResource(Res.string.player_n, index + 1)) },
                                singleLine = true,
                                modifier = Modifier.weight(1f).padding(start = 12.dp).testTag("playerName_$index"),
                            )
                        }
                    }
                }
                item {
                    Button(
                        onClick = onCreate,
                        enabled = state.canCreate,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp).testTag("createGame"),
                    ) { Text(stringResource(Res.string.create_game)) }
                }
            }
        }
    }
}

@Composable
private fun Section(content: @Composable () -> Unit) {
    // contentColor: a translucent container has no matching content colour, so text would be black.
    Card(colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f), contentColor = Color.White)) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun ColorDot(color: Long, onClick: () -> Unit, modifier: Modifier = Modifier, selected: Boolean = false) {
    Box(
        modifier = modifier
            .size(36.dp)
            .background(Color(color), CircleShape)
            .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else Color.Gray, CircleShape)
            .clickable(onClickLabel = stringResource(Res.string.change_color), onClick = onClick),
    )
}
