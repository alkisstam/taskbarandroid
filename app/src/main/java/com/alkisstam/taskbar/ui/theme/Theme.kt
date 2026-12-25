package com.alkisstam.taskbar.ui.theme

import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.compose.material3.LocalRippleThemeConfiguration
import androidx.compose.material3.RippleDefaults
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.positionInRoot
import android.graphics.RenderEffect as PlatformRenderEffect
import android.view.View
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.alkisstam.taskbar.service.DockBlurWindow
import com.alkisstam.taskbar.service.semSetBlur
import kotlinx.coroutines.delay
import com.alkisstam.taskbar.data.ThemeMode

internal val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

internal val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40
)

@Composable
fun TaskBarTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val context = LocalContext.current
    val colorScheme = remember(context, darkTheme) {
        val dynamic = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Some ROMs report API 34 but lack the android.R.color.system_* resources Material3 reads
            try {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } catch (_: Resources.NotFoundException) {
                null
            }
        } else null
        (dynamic ?: if (darkTheme) DarkColorScheme else LightColorScheme).withReadableAccents()
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = Shapes,
        typography = Typography
    ) {
        CompositionLocalProvider(
            LocalGlassColors provides if (darkTheme) DarkGlassColors else LightGlassColors,
            // The default 10% focus overlay is invisible on glass.
            LocalRippleThemeConfiguration provides RippleDefaults.InsetFocusRingThemeConfiguration,
            content = content
        )
    }
}

// Wallpaper palettes don't guarantee text contrast (One UI's blue is 3:1 on a card), and the accent
// is used for text everywhere.
internal fun ColorScheme.withReadableAccents() =
    copy(primary = primary.readableOn(surfaceVariant), error = error.readableOn(surfaceVariant))

private fun Color.readableOn(background: Color): Color {
    val end = if (background.luminance() < 0.18f) Color.White else Color.Black
    return (0..100).asSequence().map { lerp(this, end, it / 100f) }
        .firstOrNull { it.contrastWith(background) >= AccentContrast } ?: end
}

private fun Color.contrastWith(other: Color): Float {
    val a = luminance() + 0.05f
    val b = other.luminance() + 0.05f
    return maxOf(a, b) / minOf(a, b)
}

// Full-screen panels stop growing past this so tablets don't get edge-to-edge sheets.
val PanelMaxWidth = 720.dp

// The specular rim. The wash that goes with it is drawn by GlassBackdrop, under the content.
@Composable
fun Modifier.glassSheen(enabled: Boolean, shape: Shape): Modifier {
    if (!enabled) return this
    val glass = LocalGlassColors.current
    return drawWithContent {
        drawContent()
        // Stroke straddles the clip edge, so 2dp width leaves a 1dp inner rim.
        drawOutline(
            outline = shape.createOutline(size, layoutDirection, this),
            brush = glass.rimBrush(),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

// In dark mode a dialog is nearly the same color as the dimmed cards behind it, so it always
// needs an edge: the glass rim, or a plain outline in solid mode.
@Composable
fun Modifier.dialogEdge(): Modifier {
    val shape = AlertDialogDefaults.shape
    return if (LocalGlassSurface.current) glassSheen(true, shape)
    else border(1.dp, MaterialTheme.colorScheme.outline, shape)
}

private fun GlassColors.rimBrush() = Brush.linearGradient(0f to rimBright, 0.5f to rimDim, 1f to rimSoft)

// The same rim for components that take a border; null in solid mode.
@Composable
fun glassRim(): BorderStroke? =
    if (LocalGlassSurface.current) BorderStroke(1.dp, LocalGlassColors.current.rimBrush()) else null

// Highlight and rim over a control that fills its bounds. Does nothing in solid mode.
@Composable
fun Modifier.glassGloss(shape: Shape): Modifier {
    val rim = glassRim() ?: return this
    val sheen = LocalGlassColors.current.controlSheen
    return border(rim, shape).drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val highlight = Brush.verticalGradient(0f to sheen, 0.5f to sheen.copy(alpha = 0f))
        onDrawWithContent {
            drawContent()
            drawOutline(outline, highlight)
        }
    }
}

// Fill of an untinted control: clear glass, or [solid] in solid mode.
@Composable
fun glassFill(solid: Color): Color = if (LocalGlassSurface.current) LocalGlassColors.current.control else solid

fun Modifier.grain(enabled: Boolean = true, alpha: Float = 0.10f): Modifier {
    if (!enabled) return this
    return composed {
        val noiseBitmap: ImageBitmap = remember(alpha) {
            val tileSize = 128
            val bmp = android.graphics.Bitmap.createBitmap(tileSize, tileSize, android.graphics.Bitmap.Config.ARGB_8888)
            val pixels = IntArray(tileSize * tileSize)
            val rng = java.util.Random(0xAB1C3D)
            for (i in pixels.indices) {
                val a = (rng.nextFloat() * alpha * 255).toInt()
                val g = rng.nextInt(256)
                pixels[i] = android.graphics.Color.argb(a, g, g, g)
            }
            bmp.setPixels(pixels, 0, tileSize, 0, 0, tileSize, tileSize)
            bmp.asImageBitmap()
        }
        val noiseBrush = remember(noiseBitmap) { ShaderBrush(ImageShader(noiseBitmap, TileMode.Repeated, TileMode.Repeated)) }
        drawWithContent {
            drawContent()
            drawRect(noiseBrush)
        }
    }
}

// Set by OverlayService. Shared by every overlay window so panels don't each need the settings
// threaded through as parameters.
object GlassBlur {
    var available by mutableStateOf(false)
    var radiusPx by mutableIntStateOf(0)
    var tintOverBlur by mutableStateOf(true)
    var tintAlpha by mutableFloatStateOf(GlassTintAlpha)
    // Stock Android: cross-window blur on and the a11y service running, so per-panel blur
    // windows stack below the panels.
    var windowBlur by mutableStateOf(false)

    fun activeFor(enabled: Boolean) = enabled && available && radiusPx > 0
    fun windowActiveFor(enabled: Boolean) = enabled && windowBlur && radiusPx > 0

    // Samsung's blur covers the panel surface, so there the tint is re-drawn by GlassBackdrop.
    // A blur window, or a [screenBlurred] panel's full-screen blur, sits under the panel
    // window instead, so drop the surface's own tint.
    fun surfaceAlpha(translucentAlpha: Float, screenBlurred: Boolean = false) =
        if (radiusPx > 0 && (windowBlur || (screenBlurred && available))) {
            if (tintOverBlur) tintAlpha else 0f
        } else translucentAlpha
}

// True inside a transparent panel, so its inner backgrounds can go see-through too.
val LocalGlassSurface = compositionLocalOf { false }

// Neutral container backgrounds at half opacity on glass (matches the notification cards).
@Composable
fun Color.glass(): Color = if (LocalGlassSurface.current) copy(alpha = alpha * GlassContainerAlpha) else this

// Frosts what's behind this panel via Samsung's per-view blur, which draws opaquely over the
// panel's own surface colour; [tint] is re-drawn on top only when the user asks for it.
// With [windowBlur], stock Android gets a blur window under the panel instead; leave it off
// where the window already blurs the whole screen or has its own blur window (dock).
// [screenBlurred] panels sit in a window that frosts the whole screen, so blurring the panel
// again would double the blur inside it.
@Composable
fun GlassBackdrop(
    enabled: Boolean,
    cornerRadius: Dp,
    tint: Color,
    windowBlur: Boolean = false,
    screenBlurred: Boolean = false,
    content: @Composable () -> Unit
) {
    val cornerPx = with(LocalDensity.current) { cornerRadius.toPx() }
    Box(propagateMinConstraints = true) {
        if (!screenBlurred && GlassBlur.activeFor(enabled)) {
            AndroidView(
                factory = { View(it) },
                modifier = Modifier.matchParentSize(),
                update = { it.semSetBlur(GlassBlur.radiusPx, cornerPx) },
                onRelease = { it.semSetBlur(0, 0f) }
            )
            if (GlassBlur.tintOverBlur) Box(Modifier.matchParentSize().background(tint.copy(alpha = GlassBlur.tintAlpha)))
        } else if (windowBlur && GlassBlur.windowActiveFor(enabled) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PanelBlurWindow(cornerPx, Modifier.matchParentSize())
        }
        if (enabled) {
            val glass = LocalGlassColors.current
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(
                        0f to glass.sheen,
                        0.4f to glass.sheen.copy(alpha = 0f),
                        0.8f to glass.shade.copy(alpha = 0f),
                        1f to glass.shade
                    )
                )
            )
        }
        CompositionLocalProvider(LocalGlassSurface provides enabled) { content() }
    }
}

// The blur is a separate window, so it can't follow the panel frame-by-frame: hide it while
// the panel moves or its window is GONE, fade it back in once the bounds settle.
@RequiresApi(Build.VERSION_CODES.S)
@Composable
private fun PanelBlurWindow(cornerPx: Float, modifier: Modifier) {
    val host = LocalView.current
    val blur = remember { DockBlurWindow(host.context) }
    var bounds by remember { mutableStateOf<IntRect?>(null) }
    var shown by remember { mutableStateOf(host.isShown) }
    DisposableEffect(blur) {
        blur.attach()
        onDispose { blur.detach() }
    }
    SideEffect { blur.setBlurRadius(GlassBlur.radiusPx) }
    LaunchedEffect(bounds, shown, cornerPx) {
        blur.hide()
        val target = bounds ?: return@LaunchedEffect
        if (!shown) return@LaunchedEffect
        delay(PANEL_BLUR_SETTLE_MS)
        blur.show(target, cornerPx)
    }
    AndroidView(
        factory = { VisibilityProbe(it) { visible -> shown = visible } },
        modifier = modifier.onGloballyPositioned { coords ->
            val b = coords.boundsInWindow()
            val origin = IntArray(2).also { host.getLocationOnScreen(it) }
            bounds = if (b.isEmpty) null else IntRect(
                origin[0] + b.left.toInt(), origin[1] + b.top.toInt(),
                origin[0] + b.right.toInt(), origin[1] + b.bottom.toInt()
            )
        }
    )
}

private const val PANEL_BLUR_SETTLE_MS = 120L

// Panel windows are hidden by setting their root GONE, which keeps the composition alive.
private class VisibilityProbe(context: Context, private val onChange: (Boolean) -> Unit) : View(context) {
    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        onChange(isVisible && windowVisibility == VISIBLE)
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        onChange(visibility == VISIBLE && isShown)
    }
}

// Glass over this app's own content (the settings tab bar). No window blur is involved: the
// content is recorded as it draws, and GlassLens redraws it blurred and bent at the rim.
class GlassSource(internal val layer: GraphicsLayer) {
    internal var origin by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberGlassSource(): GlassSource {
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassSource(layer) }
}

fun Modifier.glassSource(source: GlassSource): Modifier =
    onGloballyPositioned { source.origin = it.positionInRoot() }
        .drawWithContent {
            source.layer.record { this@drawWithContent.drawContent() }
            drawLayer(source.layer)
        }

@get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
val glassLensSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun GlassLens(source: GlassSource, modifier: Modifier = Modifier) {
    val lens = rememberGraphicsLayer()
    val backdrop = MaterialTheme.colorScheme.background
    val tint = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = GlassLensTintAlpha)
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier
            .onGloballyPositioned { origin = it.positionInRoot() }
            .drawWithCache {
                lens.renderEffect = lensEffect(size, blurPx = 6.dp.toPx(), bendPx = 18.dp.toPx())
                onDrawBehind {
                    lens.record {
                        drawRect(backdrop)
                        translate(source.origin.x - origin.x, source.origin.y - origin.y) { drawLayer(source.layer) }
                    }
                    drawLayer(lens)
                    drawRect(tint)
                }
            }
    )
}

@RequiresApi(Build.VERSION_CODES.S)
private fun lensEffect(size: Size, blurPx: Float, bendPx: Float): RenderEffect {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return BlurEffect(blurPx, blurPx, TileMode.Clamp)
    val shader = RuntimeShader(PILL_LENS).apply {
        setFloatUniform("size", size.width, size.height)
        setFloatUniform("bend", bendPx)
    }
    return PlatformRenderEffect.createChainEffect(
        PlatformRenderEffect.createRuntimeShaderEffect(shader, "content"),
        PlatformRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
    ).asComposeRenderEffect()
}

// Within [bend] of a pill's edge, samples from further inside, like the rim of a thick lens.
private const val PILL_LENS = """
uniform shader content;
uniform float2 size;
uniform float bend;
half4 main(float2 p) {
    float2 c = size * 0.5;
    float r = min(c.x, c.y);
    float2 q = max(abs(p - c) - c + r, 0.0);
    float edge = clamp(1.0 - (r - length(q)) / bend, 0.0, 1.0);
    float2 outward = sign(p - c) * q / max(length(q), 0.001);
    return content.eval(p - outward * edge * edge * bend);
}
"""
