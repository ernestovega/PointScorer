package com.etologic.pointscorer.screenshots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.etologic.pointscorer.data.GameEntity
import com.etologic.pointscorer.data.GameWithPlayers
import com.etologic.pointscorer.data.PlayerBackground
import com.etologic.pointscorer.data.PlayerEntity
import com.etologic.pointscorer.ui.game.GameContent
import com.etologic.pointscorer.ui.game.PlayerSettingsDialog
import com.etologic.pointscorer.ui.history.HistoryContent
import com.etologic.pointscorer.ui.newgame.NewGameContent
import com.etologic.pointscorer.ui.newgame.NewGameState
import com.etologic.pointscorer.ui.newgame.NewPlayerForm
import com.etologic.pointscorer.ui.theme.PlayerColors
import com.etologic.pointscorer.ui.theme.PointScorerTheme
import com.etologic.pointscorer.ui.theme.WoodBackground
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Screenshot tests of every screen, rendered on the JVM (Robolectric + Roborazzi).
 * References are in src/test/screenshots; see the README there.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel7)
class ScreenshotTest {

    // The references show the game dates in UTC (as on CI), whatever the time zone of the machine.
    private val machineTimeZone = java.util.TimeZone.getDefault()

    @Before
    fun useUtc() = java.util.TimeZone.setDefault(java.util.TimeZone.getTimeZone("UTC"))

    @After
    fun restoreTimeZone() = java.util.TimeZone.setDefault(machineTimeZone)

    @get:Rule
    val compose = createComposeRule()

    private fun capture(name: String, content: @Composable () -> Unit) {
        compose.setContent { PointScorerTheme { WoodBackground { content() } } }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }

    private fun androidx.compose.ui.test.junit4.ComposeContentTestRule.onRoot() =
        onNode(androidx.compose.ui.test.isRoot())

    private fun game(players: Int, alwaysQuick: Boolean = false, backgrounds: List<String> = emptyList()) = GameWithPlayers(
        game = GameEntity(id = 1, name = "Friday", initialPoints = 100, createdAt = 0, updatedAt = 0, alwaysShowQuickButtons = alwaysQuick),
        players = List(players) { i ->
            PlayerEntity(
                id = i + 1L,
                gameId = 1,
                position = i,
                name = "Player ${i + 1}",
                color = PlayerColors[i % PlayerColors.size].let { if (it == 0xFF000000) 0xFFFFFFFF else it },
                points = 100 + i * 7,
                background = backgrounds.getOrNull(i) ?: PlayerBackground.DEFAULT,
            )
        },
    )

    private fun gameScreen(name: String, players: Int, alwaysQuick: Boolean = false, backgrounds: List<String> = emptyList()) = capture(name) {
        GameContent(
            game = game(players, alwaysQuick, backgrounds),
            onAddPoints = { _, _ -> },
            onResetPlayer = {},
            onResetAll = {},
            onUpdatePlayer = {},
            onSetAlwaysShowQuickButtons = {},
            onImportPhoto = { "" },
            onBack = {},
        )
    }

    @Test
    fun historyEmpty() = capture("history_empty") {
        HistoryContent(games = emptyList(), onNewGame = {}, onOpenGame = {}, onDelete = {}, onResetPoints = {}, onDuplicate = { _, _ -> })
    }

    @Test
    fun history() = capture("history") {
        HistoryContent(
            games = listOf(game(2), game(6).let { it.copy(game = it.game.copy(id = 2, name = "Board game night")) }),
            onNewGame = {}, onOpenGame = {}, onDelete = {}, onResetPoints = {}, onDuplicate = { _, _ -> },
        )
    }

    @Test
    fun newGame() = capture("new_game") {
        NewGameContent(
            state = NewGameState(
                loading = false,
                name = "Game 3",
                initialPoints = "100",
                players = listOf(NewPlayerForm("Ana", 0xFFDA0000), NewPlayerForm("Bea"), NewPlayerForm("Carlos", 0xFF1D9BFF)),
            ),
            onBack = {}, onNameChange = {}, onInitialPointsChange = {}, onPlayersCountChange = {},
            onPlayerNameChange = { _, _ -> }, onPlayerColorChange = { _, _ -> }, onCreate = {},
        )
    }

    @Test fun game1Player() = gameScreen("game_1_player", 1)
    @Test fun game2Players() = gameScreen("game_2_players", 2)
    @Test fun game3Players() = gameScreen("game_3_players", 3)
    @Test fun game4Players() = gameScreen("game_4_players", 4)
    @Test fun game5Players() = gameScreen("game_5_players", 5)
    @Test fun game8Players() = gameScreen("game_8_players", 8)
    @Test fun game12Players() = gameScreen("game_12_players", 12)
    @Test fun game6PlayersBackgrounds() = gameScreen("game_6_players_backgrounds", 6, backgrounds = listOf("shield_gold", "shield_bronze", "shield_red", "shield_blue", "shield_green", PlayerBackground.NONE))
    @Test fun game4PlayersWithQuickButtons() = gameScreen("game_4_players_quick_buttons", 4, alwaysQuick = true)

    @Test
    @Config(qualifiers = "+land")
    fun game4PlayersLandscape() = gameScreen("game_4_players_landscape", 4)

    @Test
    @Config(qualifiers = RobolectricDeviceQualifiers.MediumTablet)
    fun historyTablet() = capture("history_tablet") {
        HistoryContent(games = listOf(game(3)), onNewGame = {}, onOpenGame = {}, onDelete = {}, onResetPoints = {}, onDuplicate = { _, _ -> })
    }

    @Test
    fun playerSettingsDialog() = capture("player_settings_dialog") {
        PlayerSettingsDialog(player = game(1).players.single(), onDismiss = {}, onSave = {}, onImportPhoto = { "" })
    }
}
