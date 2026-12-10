package com.etologic.pointscorer.ui

import com.etologic.pointscorer.ui.newgame.NewGameState
import com.etologic.pointscorer.ui.newgame.NewPlayerForm
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NewGameStateTest {

    private val ready = NewGameState(loading = false, name = "Game 1", initialPoints = "100", players = listOf(NewPlayerForm("Ana")))

    @Test
    fun aValidFormCanBeCreated() {
        assertEquals(100, ready.initialPointsValue)
        assertTrue(ready.canCreate)
    }

    @Test
    fun initialPointsMustBeANumberWithinTheLimits() {
        assertEquals(-999, ready.copy(initialPoints = "-999").initialPointsValue)
        assertEquals(9999, ready.copy(initialPoints = " 9999 ").initialPointsValue)
        listOf("", "-", "abc", "10000", "-1000").forEach { value ->
            val state = ready.copy(initialPoints = value)
            assertNull(state.initialPointsValue, value)
            assertFalse(state.canCreate, value)
        }
    }

    @Test
    fun cannotCreateWhileLoadingCreatingOrWithoutPlayers() {
        assertFalse(ready.copy(loading = true).canCreate)
        assertFalse(ready.copy(creating = true).canCreate)
        assertFalse(ready.copy(players = emptyList()).canCreate)
    }
}
