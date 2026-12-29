package com.alkisstam.taskbar.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.alkisstam.taskbar.data.DARK_TINT_PRESETS
import com.alkisstam.taskbar.data.LIGHT_TINT_PRESETS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassContrastTest {

    private val modes = listOf(
        Triple("dark", DarkColorScheme, DarkGlassColors),
        Triple("light", LightColorScheme, LightGlassColors),
        Triple("Galaxy S25+ dark", GalaxyDark, DarkGlassColors),
        Triple("Galaxy S25+ light", GalaxyLight, LightGlassColors)
    ).map { (name, scheme, glass) -> Triple(name, scheme.withReadableAccents(), glass) }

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

    @Test
    fun `accent text on cards is readable`() = modes.forEach { (name, scheme, _) ->
        for (card in scheme.cardColors()) {
            assertContrast("$name primary on $card", scheme.primary, card, 4.5f)
            assertContrast("$name error on $card", scheme.error, card, 4.5f)
        }
    }

    @Test
    fun `accents that are already readable stay as they are`() =
        listOf(DarkColorScheme, LightColorScheme).forEach {
            assertEquals(it.primary, it.withReadableAccents().primary)
        }

    @Test
    fun `labels on glass controls are readable`() = modes.forEach { (name, scheme, glass) ->
        for (card in scheme.cardColors()) for (sheen in listOf(Color.Transparent, glass.controlSheen)) {
            fun check(what: String, label: Color, fill: Color) = assertContrast(
                "$name $what",
                sheen.compositeOver(label),
                sheen.compositeOver(fill.compositeOver(card)),
                4.5f
            )
            check("primary button", scheme.onPrimary, scheme.primary)
            check("selected menu item", scheme.onPrimaryContainer, scheme.primaryContainer)
            check("clear button", scheme.primary, glass.control)
            check("clear destructive button", scheme.error, glass.control)
            check("clear dropdown", scheme.onSurface, glass.control)
            check("unselected segment", scheme.onSurfaceVariant, glass.control)
        }
    }

    @Test
    fun `switch and slider states are visible`() = modes.forEach { (name, scheme, glass) ->
        for (card in scheme.cardColors()) {
            val track = glass.control.compositeOver(card)
            assertContrast("$name switch thumb off", scheme.onSurfaceVariant, track, 3f)
            assertContrast("$name switch thumb on", scheme.onPrimary, scheme.primary, 3f)
            assertContrast("$name switch track on", scheme.primary, card, 3f)
            assertContrast("$name slider fill", scheme.primary, track, 3f)
        }
    }

    @Test
    fun `panel cards are readable over any backdrop and tint preset`() = modes.forEach { (name, scheme, glass) ->
        for (panel in scheme.tintedPanels(glass)) for (light in listOf(glass.cardLit, glass.cardDim)) {
            val card = light.compositeOver(scheme.surfaceContainerHigh.copy(alpha = GlassCardAlpha).compositeOver(panel))
            assertContrast("$name card title", scheme.onSurface, card, 4.5f)
            assertContrast("$name card text", scheme.onSurfaceVariant, card, 4.5f)
            assertContrast("$name card accent", scheme.primary, card, 4.5f)
            assertContrast("$name card error", scheme.error, card, 4.5f)
            assertContrast("$name card button", scheme.primary, glass.control.compositeOver(card), 4.5f)
            val badge = scheme.secondaryContainer.copy(alpha = GlassContainerAlpha).compositeOver(card)
            assertContrast("$name card badge icon", scheme.onSecondaryContainer, badge, 3f)
            val label = scheme.surface.copy(alpha = GlassContainerAlpha).compositeOver(card)
            assertContrast("$name card source label", scheme.onSurface, label, 4.5f)
        }
    }

    @Test
    fun `panel sliders are visible over any backdrop and tint preset`() = modes.forEach { (name, scheme, glass) ->
        for (panel in scheme.tintedPanels(glass)) {
            val track = glass.control.compositeOver(panel)
            assertContrast("$name panel slider fill", scheme.primary, track, 3f)
            assertContrast("$name panel slider icon", scheme.onSurfaceVariant, glass.controlSheen.compositeOver(track), 3f)
        }
        assertContrast("$name panel slider handle", scheme.onPrimary, scheme.primary, 3f)
    }

    private fun ColorScheme.tintedPanels(glass: GlassColors): List<Color> {
        val presets = if (glass === DarkGlassColors) DARK_TINT_PRESETS else LIGHT_TINT_PRESETS
        return presets.flatMap { (_, tint) ->
            val pane = if (tint != 0L) Color(tint) else surface
            listOf(Color.Black, Color.White).flatMap { backdrop ->
                washes(glass).map { it.compositeOver(pane.copy(alpha = GlassTintAlpha).compositeOver(backdrop)) }
            }
        }
    }

    // Settings cards, dialogs and menus, and the bare onboarding background.
    private fun ColorScheme.cardColors() = listOf(surfaceVariant, surfaceContainerHigh, background)

    private fun ColorScheme.contentColors() =
        listOf(background, surfaceVariant, primary, primaryContainer, onSurface, onSurfaceVariant, TelegramBlue)
}

// Wallpaper palette read from a Galaxy S25+ (android:color/system_*). Its blue is too weak on
// cards as it comes.
private val GalaxyLight = lightColorScheme(
    primary = Color(0xFF387AFF),
    onPrimary = Color(0xFFFCFCFF),
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF244EA3),
    background = Color(0xFFF8F8FA),
    surface = Color(0xFFF8F8FA),
    surfaceVariant = Color(0xFFE4E4E7),
    surfaceContainer = Color(0xFFEFEFF1),
    surfaceContainerHigh = Color(0xFFE9E9EC),
    onSurface = Color(0xFF252528),
    onSurfaceVariant = Color(0xFF4D4D52),
    error = Color(0xFFD93E36)
)

private val GalaxyDark = darkColorScheme(
    primary = Color(0xFF94B8FF),
    onPrimary = Color(0xFF1B3B7A),
    primaryContainer = Color(0xFF244EA3),
    onPrimaryContainer = Color(0xFFD6E3FF),
    background = Color(0xFF1D1D20),
    surface = Color(0xFF1D1D20),
    surfaceVariant = Color(0xFF4D4D52),
    surfaceContainer = Color(0xFF2A2A2D),
    surfaceContainerHigh = Color(0xFF343437),
    onSurface = Color(0xFFE4E4E7),
    onSurfaceVariant = Color(0xFFCCCCCE),
    error = Color(0xFFFFAAA6)
)
