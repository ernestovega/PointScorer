package com.etologic.pointscorer.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.etologic.pointscorer.data.GamesRepository.Companion.MAX_POINTS
import com.etologic.pointscorer.data.GamesRepository.Companion.MIN_POINTS
import com.etologic.pointscorer.data.PlayerEntity
import com.etologic.pointscorer.resources.Res
import com.etologic.pointscorer.resources.add_points
import com.etologic.pointscorer.resources.always_show_quick_buttons
import com.etologic.pointscorer.resources.back_to_games
import com.etologic.pointscorer.resources.edit_player
import com.etologic.pointscorer.resources.player_options
import com.etologic.pointscorer.resources.quick_buttons
import com.etologic.pointscorer.resources.restore_all_points
import com.etologic.pointscorer.resources.restore_player_points
import com.etologic.pointscorer.resources.shield
import com.etologic.pointscorer.resources.subtract_points
import com.etologic.pointscorer.ui.theme.DownRed
import com.etologic.pointscorer.ui.theme.UpGreen
import com.etologic.pointscorer.ui.theme.scoreFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** What a player's menu can ask the game screen to do. */
enum class PlayerAction { EDIT, RESET_PLAYER, RESET_ALL, TOGGLE_ALWAYS_QUICK, BACK }

/**
 * One player: tap the top half to add a point and the bottom half to take one away, hold to
 * keep counting. The +N / -N of the last changes fades out after a few seconds.
 */
@Composable
fun PlayerCard(
    player: PlayerEntity,
    gamePlayers: Int,
    alwaysShowQuickButtons: Boolean,
    onAddPoints: (Int) -> Unit,
    onAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor = Color(player.color)
    val scoreFont = scoreFontFamily()
    var count by remember { mutableIntStateOf(0) }
    var countTick by remember { mutableIntStateOf(0) }
    val countAlpha = remember { Animatable(0f) }
    var quickButtonsOpen by remember { mutableStateOf(false) }
    var quickButtonsTick by remember { mutableIntStateOf(0) }
    val currentPoints by rememberUpdatedState(player.points)

    /** Adds [delta] and adds what actually changed (the limits may cut it) to the fading counter. */
    fun add(delta: Int) {
        val change = (currentPoints + delta).coerceIn(MIN_POINTS, MAX_POINTS) - currentPoints
        if (change == 0) return
        onAddPoints(delta)
        count += change
        countTick++
    }

    LaunchedEffect(countTick) {
        if (countTick == 0) return@LaunchedEffect
        countAlpha.snapTo(1f)
        countAlpha.animateTo(0f, tween(COUNTER_FADE_MILLIS, easing = LinearEasing))
        count = 0
    }
    LaunchedEffect(quickButtonsOpen, quickButtonsTick) {
        if (quickButtonsOpen) {
            delay(QUICK_BUTTONS_TIMEOUT_MILLIS)
            quickButtonsOpen = false
        }
    }

    BoxWithConstraints(modifier.fillMaxSize().testTag("player_${player.position}")) {
        val size = min(maxWidth, maxHeight)
        val pointsSize = (size.value * 0.26f).coerceIn(28f, 120f).sp
        val nameSize = (size.value * 0.075f).coerceIn(13f, 34f).sp

        // Entrance animation of the shield, as in version 2.
        val shieldScale = remember { Animatable(4f) }
        val shieldAlpha = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            launch { shieldScale.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
            shieldAlpha.animateTo(1f, tween(500))
        }
        Image(
            painter = painterResource(Res.drawable.shield),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(size * 0.12f)
                .graphicsLayer {
                    scaleX = shieldScale.value
                    scaleY = shieldScale.value
                    alpha = shieldAlpha.value
                    transformOrigin = TransformOrigin(0.5f, 0.3f)
                },
        )

        Text(
            text = player.name,
            color = textColor,
            fontFamily = scoreFont,
            fontSize = nameSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top = 12.dp, start = 48.dp, end = 48.dp),
        )

        Text(
            text = player.points.toString(),
            color = textColor,
            fontFamily = scoreFont,
            fontSize = pointsSize,
            maxLines = 1,
            modifier = Modifier.align(Alignment.Center).testTag("points_${player.position}"),
        )

        if (count != 0) {
            val up = count > 0
            Text(
                text = if (up) "+$count" else "$count",
                color = if (up) UpGreen else DownRed,
                fontFamily = scoreFont,
                fontSize = pointsSize * 0.5f,
                modifier = Modifier
                    .align(if (up) Alignment.TopStart else Alignment.BottomEnd)
                    .padding(horizontal = 24.dp, vertical = if (up) 48.dp else 24.dp)
                    .rotate(if (up) -15f else 15f)
                    .graphicsLayer { alpha = countAlpha.value }
                    .testTag("count_${player.position}"),
            )
        }

        // Touch areas: the top half adds, the bottom half subtracts.
        Column(Modifier.fillMaxSize()) {
            RepeatingTouchArea(
                label = stringResource(Res.string.add_points, 1),
                onStep = { add(1) },
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("up_${player.position}"),
            )
            RepeatingTouchArea(
                label = stringResource(Res.string.subtract_points, 1),
                onStep = { add(-1) },
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("down_${player.position}"),
            )
        }

        AnimatedVisibility(
            visible = alwaysShowQuickButtons || quickButtonsOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
        ) {
            QuickButtons(
                compact = size < 200.dp,
                maxWidth = maxWidth,
                onAdd = { delta -> add(delta); quickButtonsTick++ },
            )
        }

        PlayerMenu(
            playerName = player.name,
            showResetAll = gamePlayers > 1,
            alwaysShowQuickButtons = alwaysShowQuickButtons,
            onQuickButtons = { quickButtonsOpen = !quickButtonsOpen; quickButtonsTick++ },
            onAction = onAction,
            modifier = Modifier.align(Alignment.TopEnd),
        )
    }
}

@Composable
private fun RepeatingTouchArea(label: String, onStep: () -> Unit, modifier: Modifier = Modifier) {
    val step by rememberUpdatedState(onStep)
    val longPressTimeout = LocalViewConfiguration.current.longPressTimeoutMillis
    val scope = rememberCoroutineScope()
    Box(
        modifier
            .semantics { contentDescription = label }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    // A tap is one step; holding repeats every REPEAT_MILLIS after the long-press timeout.
                    var repeated = false
                    val repeater = scope.launch {
                        delay(longPressTimeout)
                        while (true) {
                            repeated = true
                            step()
                            delay(REPEAT_MILLIS)
                        }
                    }
                    val up = waitForUpOrCancellation()
                    repeater.cancel()
                    if (up != null && !repeated) step()
                }
            },
    )
}

@Composable
private fun QuickButtons(compact: Boolean, maxWidth: Dp, onAdd: (Int) -> Unit) {
    val spacing = if (compact) 2.dp else 6.dp
    // The 4 buttons, their spacing and the row padding must fit in the card, or "+10" wraps.
    val buttonSize: Dp = min(if (compact) 40.dp else 52.dp, (maxWidth - 8.dp - spacing * 3 - 8.dp) / 4)
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing),
        modifier = Modifier
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
            .padding(4.dp)
            .testTag("quickButtons"),
    ) {
        listOf(-10, -5, 5, 10).forEach { delta ->
            val label = if (delta > 0) stringResource(Res.string.add_points, delta) else stringResource(Res.string.subtract_points, -delta)
            TextButton(
                onClick = { onAdd(delta) },
                modifier = Modifier.size(buttonSize).semantics { contentDescription = label }.testTag("quick_$delta"),
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(
                    if (delta > 0) "+$delta" else "$delta",
                    color = if (delta > 0) UpGreen else DownRed,
                    style = TextStyle(fontSize = if (compact) 14.sp else 18.sp),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun PlayerMenu(
    playerName: String,
    showResetAll: Boolean,
    alwaysShowQuickButtons: Boolean,
    onQuickButtons: () -> Unit,
    onAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        IconButton(onClick = { open = true }, modifier = Modifier.testTag("menu")) {
            Icon(Icons.Default.MoreVert, contentDescription = stringResource(Res.string.player_options, playerName), tint = Color.White)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            fun pick(action: PlayerAction) { open = false; onAction(action) }
            DropdownMenuItem(text = { Text(stringResource(Res.string.edit_player)) }, onClick = { pick(PlayerAction.EDIT) })
            if (!alwaysShowQuickButtons) {
                DropdownMenuItem(text = { Text(stringResource(Res.string.quick_buttons)) }, onClick = { open = false; onQuickButtons() })
            }
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.always_show_quick_buttons)) },
                trailingIcon = { Checkbox(checked = alwaysShowQuickButtons, onCheckedChange = null) },
                onClick = { pick(PlayerAction.TOGGLE_ALWAYS_QUICK) },
            )
            HorizontalDivider()
            DropdownMenuItem(text = { Text(stringResource(Res.string.restore_player_points, playerName)) }, onClick = { pick(PlayerAction.RESET_PLAYER) })
            if (showResetAll) {
                DropdownMenuItem(text = { Text(stringResource(Res.string.restore_all_points)) }, onClick = { pick(PlayerAction.RESET_ALL) })
            }
            HorizontalDivider()
            DropdownMenuItem(text = { Text(stringResource(Res.string.back_to_games)) }, onClick = { pick(PlayerAction.BACK) })
        }
    }
}

private const val REPEAT_MILLIS = 100L
private const val COUNTER_FADE_MILLIS = 5_000
private const val QUICK_BUTTONS_TIMEOUT_MILLIS = 4_000L
