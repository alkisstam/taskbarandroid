package com.alkisstam.taskbar.service

import android.view.View
import io.mockk.mockk
import org.junit.Assert.assertFalse
import org.junit.Test

// DELTA-015 (DockBlurWindow.kt): SemBlurInfo is a hidden One UI API; where it is missing or blocked the blur must degrade to "unsupported", never throw.
class DockBlurWindowTest {

    @Test
    fun `semBlurSupported is false when SemBlurInfo is absent`() {
        assertFalse(semBlurSupported())
    }

    @Test
    fun `semSetBlur returns false without throwing when SemBlurInfo is absent`() {
        val view = mockk<View>(relaxed = true)
        assertFalse(view.semSetBlur(24, 16f))
        assertFalse(view.semSetBlur(0, 0f))
    }
}
