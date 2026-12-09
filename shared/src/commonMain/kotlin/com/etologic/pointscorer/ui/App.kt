package com.etologic.pointscorer.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.etologic.pointscorer.ui.game.GameScreen
import com.etologic.pointscorer.ui.history.HistoryScreen
import com.etologic.pointscorer.ui.newgame.NewGameScreen
import com.etologic.pointscorer.ui.theme.PointScorerTheme
import com.etologic.pointscorer.ui.theme.WoodBackground
import kotlinx.serialization.Serializable

@Serializable
object HistoryRoute

@Serializable
object NewGameRoute

@Serializable
data class GameRoute(val gameId: Long)

@Composable
fun App() {
    PointScorerTheme {
        WoodBackground {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = HistoryRoute) {
                composable<HistoryRoute> {
                    HistoryScreen(
                        onNewGame = { navController.navigate(NewGameRoute) },
                        onOpenGame = { navController.navigate(GameRoute(it)) },
                    )
                }
                composable<NewGameRoute> {
                    NewGameScreen(
                        onBack = { navController.popBackStack() },
                        onGameCreated = { gameId ->
                            navController.navigate(GameRoute(gameId)) {
                                popUpTo(HistoryRoute)
                            }
                        },
                    )
                }
                composable<GameRoute> { entry ->
                    GameScreen(
                        gameId = entry.toRoute<GameRoute>().gameId,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
