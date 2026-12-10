package com.etologic.pointscorer.ui

import com.etologic.pointscorer.data.GameEntity
import com.etologic.pointscorer.data.GameWithPlayers
import com.etologic.pointscorer.data.PlayerEntity

fun testGame(
    players: Int,
    id: Long = 1,
    name: String = "Friday",
    initialPoints: Int = 100,
    points: (Int) -> Int = { 100 },
    alwaysQuick: Boolean = false,
) = GameWithPlayers(
    game = GameEntity(id = id, name = name, initialPoints = initialPoints, createdAt = 0, updatedAt = 0, alwaysShowQuickButtons = alwaysQuick),
    players = List(players) { i ->
        PlayerEntity(id = id * 100 + i, gameId = id, position = i, name = "Player ${i + 1}", color = 0xFFFFFFFF, points = points(i))
    },
)
