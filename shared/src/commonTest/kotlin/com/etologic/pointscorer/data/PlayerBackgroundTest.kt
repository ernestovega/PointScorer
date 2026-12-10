package com.etologic.pointscorer.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PlayerBackgroundTest {

    @Test
    fun photosAreStoredByFileName() {
        val value = PlayerBackground.photo("abc.jpg")
        assertEquals("photo:abc.jpg", value)
        assertEquals("abc.jpg", PlayerBackground.photoFileName(value))
    }

    @Test
    fun builtInBackgroundsAreNotPhotos() {
        PlayerBackground.BUILT_IN.forEach { assertNull(PlayerBackground.photoFileName(it), it) }
    }

    @Test
    fun theDefaultIsThePlainMetalShieldAndTheListEndsWithNone() {
        assertEquals(PlayerBackground.DEFAULT, PlayerBackground.BUILT_IN.first())
        assertEquals(0L, PlayerBackground.SHIELDS.getValue(PlayerBackground.DEFAULT))
        assertEquals(PlayerBackground.NONE, PlayerBackground.BUILT_IN.last())
        assertTrue(PlayerBackground.SHIELDS.filterKeys { it != PlayerBackground.DEFAULT }.values.all { it != 0L })
    }
}
