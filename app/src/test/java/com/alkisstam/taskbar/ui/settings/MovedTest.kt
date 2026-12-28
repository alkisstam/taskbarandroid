package com.alkisstam.taskbar.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class MovedTest {

    private val list = listOf("a", "b", "c")

    @Test
    fun `moves one place earlier`() {
        assertEquals(listOf("a", "c", "b"), list.moved(2, 1))
    }

    @Test
    fun `moves one place later`() {
        assertEquals(listOf("b", "a", "c"), list.moved(0, 1))
    }
}
