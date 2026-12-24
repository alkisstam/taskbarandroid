package com.alkisstam.taskbar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassContrastTest {

    private val modes = listOf(
        Triple("dark", DarkColorScheme, DarkGlassColors),
        Triple("light", LightColorScheme, LightGlassColors)
    )

    private fun contrast(a: Color, b: Color): Float {
        val (hi, lo) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (hi + 0.05f) / (lo + 0.05f)
    }

    private fun assertContrast(what: String, fg: Color, bg: Color, min: Float) {
        val ratio = contrast(fg, bg)
        assertTrue("$what is $ratio, needs $min", ratio >= min)
    }

    private fun washes(glass: GlassColors) = listOf(Color.Transparent, glass.sheen, glass.shade)

    @Test
    fun `text on default glass is readable over any backdrop`() = modes.forEach { (name, scheme, glass) ->
        for (backdrop in listOf(Color.Black, Color.White)) for (wash in washes(glass)) {
            val panel = wash.compositeOver(scheme.surface.copy(alpha = GlassTintAlpha).compositeOver(backdrop))
            val container = scheme.surfaceVariant.copy(alpha = GlassContainerAlpha).compositeOver(panel)
            assertContrast("$name onSurface", scheme.onSurface, panel, 4.5f)
            assertContrast("$name onSurfaceVariant", scheme.onSurfaceVariant, panel, 4.5f)
            assertContrast("$name onSurfaceVariant in container", scheme.onSurfaceVariant, container, 4.5f)
        }
    }

    @Test
    fun `tab bar icons are visible over the app's own colors`() = modes.forEach { (name, scheme, _) ->
        for (content in scheme.contentColors()) {
            val bar = scheme.surfaceContainer.copy(alpha = GlassLensTintAlpha).compositeOver(content)
            assertContrast("$name tab icon over $content", scheme.onSurfaceVariant, bar, 3f)
        }
    }

    private fun ColorScheme.contentColors() =
        listOf(background, surfaceVariant, primary, primaryContainer, onSurface, onSurfaceVariant, TelegramBlue)
}
