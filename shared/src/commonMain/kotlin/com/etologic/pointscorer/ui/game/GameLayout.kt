package com.etologic.pointscorer.ui.game

/**
 * How the players of a game are placed on the table.
 *
 * Up to 4 players everything fits on one screen and the players sitting across the table see
 * their score the right way up ([Table]). From 5 players on they go in a grid that scrolls when
 * there are more rows than fit ([Grid]).
 */
sealed interface GameLayout {

    /** [rows] of player indexes; a player in a [rotatedRows] row is drawn upside down. */
    data class Table(val rows: List<List<Int>>, val rotatedRows: Set<Int>) : GameLayout

    data class Grid(val columns: Int, val visibleRows: Int) : GameLayout

    companion object {
        const val MAX_VISIBLE_ROWS_PORTRAIT = 4
        const val MAX_VISIBLE_ROWS_LANDSCAPE = 2

        fun forPlayers(count: Int, landscape: Boolean): GameLayout = when (count) {
            1 -> Table(listOf(listOf(0)), emptySet())
            2 -> if (landscape) Table(listOf(listOf(0, 1)), emptySet())
                 else Table(listOf(listOf(0), listOf(1)), rotatedRows = setOf(0))
            3 -> if (landscape) Table(listOf(listOf(0, 1, 2)), emptySet())
                 else Table(listOf(listOf(0), listOf(1), listOf(2)), emptySet())
            4 -> if (landscape) Table(listOf(listOf(0, 1), listOf(2, 3)), emptySet())
                 else Table(listOf(listOf(0, 1), listOf(2, 3)), rotatedRows = setOf(0))
            else -> {
                val columns = if (landscape) 4 else 2
                val rows = (count + columns - 1) / columns
                val maxRows = if (landscape) MAX_VISIBLE_ROWS_LANDSCAPE else MAX_VISIBLE_ROWS_PORTRAIT
                Grid(columns = columns, visibleRows = rows.coerceAtMost(maxRows))
            }
        }
    }
}
