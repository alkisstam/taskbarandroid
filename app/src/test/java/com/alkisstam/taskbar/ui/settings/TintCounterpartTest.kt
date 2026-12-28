package com.alkisstam.taskbar.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TintCounterpartTest {
    private val sky = 0xFFE3F2FD
    private val slate = 0xFF2D3748

    @Test
    fun `presets pair up both ways and custom colors have no pair`() {
        assertEquals(sky, tintCounterpart(slate))
        assertEquals(slate, tintCounterpart(sky))
        assertNull(tintCounterpart(0xFF123456))
    }
}
