package com.alkisstam.taskbar.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.roundToInt

class SnapToStepTest {
    @Test
    fun `dragged values land on whole steps`() {
        assertEquals(43f, snapToStep(42.7f, 1f), 0f)
        assertEquals(0.57f, snapToStep(0.5683f, 0.01f), 0.0001f)
    }

    @Test
    fun `stepping through percentages never skips or repeats one`() {
        var value = 0f
        for (percent in 1..100) {
            value = snapToStep(value + 0.01f, 0.01f)
            assertEquals(percent, (value * 100).roundToInt())
        }
    }
}
