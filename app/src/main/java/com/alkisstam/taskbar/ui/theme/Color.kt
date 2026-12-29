package com.alkisstam.taskbar.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)
val TaskbarOutlineGreen = Color(0xFF00FF00)
val TelegramBlue = Color(0xFF26A5E4)

// Tint over an unknown backdrop: keeps onSurfaceVariant text at 4.5:1 even over pure black or
// white (GlassContrastTest).
const val GlassTintAlpha = 0.80f

// Bars over the app's own content only carry icons on the glass itself, which need 3:1.
const val GlassLensTintAlpha = 0.62f

// Neutral containers sitting on glass.
const val GlassContainerAlpha = 0.5f

// Cards carry accent and error text, which needs a denser fill than other containers to stay at
// 4.5:1 over any backdrop and tint preset (GlassContrastTest).
const val GlassCardAlpha = 0.70f

// Accent text on a card needs 4.5:1; the rest is headroom for the highlight across glass controls.
const val AccentContrast = 4.8f

@Immutable
class GlassColors(
    val sheen: Color,
    val shade: Color,
    val rimBright: Color,
    val rimDim: Color,
    val rimSoft: Color,
    // Untinted buttons, tracks and menus, and the highlight across the top of every control.
    val control: Color,
    val controlSheen: Color,
    // Light falling through a card, top to bottom. Drawn under its content.
    val cardLit: Color,
    val cardDim: Color
)

val DarkGlassColors = GlassColors(
    sheen = Color.White.copy(alpha = 0.06f),
    shade = Color.Black.copy(alpha = 0.12f),
    rimBright = Color.White.copy(alpha = 0.50f),
    rimDim = Color.White.copy(alpha = 0.08f),
    rimSoft = Color.White.copy(alpha = 0.24f),
    control = Color.Black.copy(alpha = 0.25f),
    controlSheen = Color.White.copy(alpha = 0.12f),
    cardLit = Color.White.copy(alpha = 0.04f),
    cardDim = Color.Transparent
)

// White alone vanishes on a light surface, so the far side of the rim is a dark hairline.
val LightGlassColors = GlassColors(
    sheen = Color.White.copy(alpha = 0.40f),
    shade = Color.Black.copy(alpha = 0.04f),
    rimBright = Color.White.copy(alpha = 0.90f),
    rimDim = Color.Black.copy(alpha = 0.08f),
    rimSoft = Color.Black.copy(alpha = 0.16f),
    control = Color.White.copy(alpha = 0.70f),
    controlSheen = Color.White.copy(alpha = 0.10f),
    cardLit = Color.White.copy(alpha = 0.50f),
    cardDim = Color.White.copy(alpha = 0.15f)
)

val LocalGlassColors = staticCompositionLocalOf { DarkGlassColors }
