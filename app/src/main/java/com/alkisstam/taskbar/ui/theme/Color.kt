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
const val GlassLensTintAlpha = 0.60f

// Neutral containers sitting on glass.
const val GlassContainerAlpha = 0.5f

@Immutable
class GlassColors(
    val sheen: Color,
    val shade: Color,
    val rimBright: Color,
    val rimDim: Color,
    val rimSoft: Color
)

val DarkGlassColors = GlassColors(
    sheen = Color.White.copy(alpha = 0.06f),
    shade = Color.Black.copy(alpha = 0.12f),
    rimBright = Color.White.copy(alpha = 0.50f),
    rimDim = Color.White.copy(alpha = 0.08f),
    rimSoft = Color.White.copy(alpha = 0.24f)
)

// White alone vanishes on a light surface, so the far side of the rim is a dark hairline.
val LightGlassColors = GlassColors(
    sheen = Color.White.copy(alpha = 0.40f),
    shade = Color.Black.copy(alpha = 0.04f),
    rimBright = Color.White.copy(alpha = 0.90f),
    rimDim = Color.Black.copy(alpha = 0.08f),
    rimSoft = Color.Black.copy(alpha = 0.16f)
)

val LocalGlassColors = staticCompositionLocalOf { DarkGlassColors }
