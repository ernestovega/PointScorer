package com.etologic.pointscorer

import com.etologic.pointscorer.ui.common.formatDateTime
import com.etologic.pointscorer.ui.game.GameLayout
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

class GameLayoutTest {

    @Test
    fun oneToFourPlayersFitOnTheTableWithTheFarSideUpsideDown() {
        assertEquals(GameLayout.Table(listOf(listOf(0)), emptySet()), GameLayout.forPlayers(1, landscape = false))
        assertEquals(GameLayout.Table(listOf(listOf(0), listOf(1)), setOf(0)), GameLayout.forPlayers(2, landscape = false))
        assertEquals(GameLayout.Table(listOf(listOf(0), listOf(1), listOf(2)), emptySet()), GameLayout.forPlayers(3, landscape = false))
        assertEquals(GameLayout.Table(listOf(listOf(0, 1), listOf(2, 3)), setOf(0)), GameLayout.forPlayers(4, landscape = false))
    }

    @Test
    fun inLandscapeNobodyIsUpsideDown() {
        (1..4).forEach { count ->
            val layout = GameLayout.forPlayers(count, landscape = true) as GameLayout.Table
            assertEquals(emptySet(), layout.rotatedRows)
            assertEquals(count, layout.rows.flatten().size)
        }
    }

    @Test
    fun fiveOrMorePlayersGoInAGridThatScrollsPastEight() {
        assertEquals(GameLayout.Grid(columns = 2, visibleRows = 3), GameLayout.forPlayers(5, landscape = false))
        assertEquals(GameLayout.Grid(columns = 2, visibleRows = 4), GameLayout.forPlayers(8, landscape = false))
        assertEquals(GameLayout.Grid(columns = 2, visibleRows = 4), GameLayout.forPlayers(20, landscape = false))
        assertEquals(GameLayout.Grid(columns = 4, visibleRows = 2), GameLayout.forPlayers(12, landscape = true))
    }

    @Test
    fun datesAreDayMonthYear() {
        // 2026-03-05T09:07:00Z
        assertEquals("05/03/2026 09:07", formatDateTime(1_772_701_620_000, TimeZone.UTC))
    }
}
