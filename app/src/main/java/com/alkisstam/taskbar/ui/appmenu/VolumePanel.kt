package com.alkisstam.taskbar.ui.appmenu

import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.ui.common.LocalHapticEnabled
import com.alkisstam.taskbar.ui.theme.TaskbarOutlineGreen
import com.alkisstam.taskbar.ui.theme.glassSheen
import com.alkisstam.taskbar.ui.theme.GlassBackdrop
import com.alkisstam.taskbar.ui.theme.GlassBlur
import com.alkisstam.taskbar.ui.theme.grain
import com.alkisstam.taskbar.ui.theme.LocalGlassSurface
import com.alkisstam.taskbar.ui.theme.glassFill
import com.alkisstam.taskbar.ui.theme.glassGloss
import com.alkisstam.taskbar.ui.theme.glassRim
import com.alkisstam.taskbar.ui.theme.Radius
import com.alkisstam.taskbar.ui.theme.Spacing
import com.alkisstam.taskbar.ui.theme.Elevation
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

data class VolumeStreamInfo(
    val streamType: Int,
    val label: String,
    val icon: ImageVector,
    val current: Int,
    val max: Int
)

@Composable
fun VolumePanel(
    streams: List<VolumeStreamInfo>,
    onVolumeChange: (streamType: Int, value: Int) -> Unit,
    panelOutlineEnabled: Boolean = true,
    translucentMode: Boolean = false,
    translucentAlpha: Float = 0.80f,
    grainAlpha: Float = 0.10f,
    surfaceTintColor: Long = 0L,
    modifier: Modifier = Modifier
) {
    val surfaceColor = if (surfaceTintColor != 0L) Color(surfaceTintColor) else MaterialTheme.colorScheme.surface
    Surface(
        modifier = modifier
            .then(if (panelOutlineEnabled) Modifier.border(1.dp, TaskbarOutlineGreen, MaterialTheme.shapes.largeIncreased) else Modifier)
            .clip(MaterialTheme.shapes.largeIncreased)
            .grain(enabled = translucentMode && grainAlpha > 0f, alpha = grainAlpha)
            .glassSheen(enabled = translucentMode && !panelOutlineEnabled, shape = MaterialTheme.shapes.largeIncreased),
        shape = MaterialTheme.shapes.largeIncreased,
        color = if (translucentMode) surfaceColor.copy(alpha = GlassBlur.surfaceAlpha(translucentAlpha)) else surfaceColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = if (translucentMode || surfaceTintColor != 0L) 0.dp else Elevation.raised
    ) {
        GlassBackdrop(enabled = translucentMode, cornerRadius = Radius.largeIncreased, tint = surfaceColor.copy(alpha = translucentAlpha), windowBlur = true) {
            Row(
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                verticalAlignment = Alignment.Bottom
            ) {
                streams.forEach { stream ->
                    VolumeSliderColumn(
                        stream = stream,
                        onVolumeChange = { onVolumeChange(stream.streamType, it) }
                    )
                }
            }
        }
    }
}

// Same look as the settings slider track.
@Composable
private fun Modifier.sliderTrack(): Modifier {
    val rim = glassRim()
    return clip(CircleShape)
        .background(glassFill(MaterialTheme.colorScheme.surfaceVariant))
        .then(if (rim != null) Modifier.border(rim, CircleShape) else Modifier)
}

@Composable
private fun Modifier.sliderFill(glassShape: Shape): Modifier =
    if (LocalGlassSurface.current) glassGloss(glassShape).background(MaterialTheme.colorScheme.primary, glassShape)
    else background(MaterialTheme.colorScheme.primary)

@Composable
private fun VolumeSliderColumn(
    stream: VolumeStreamInfo,
    onVolumeChange: (Int) -> Unit
) {
    // In phone landscape the full column is taller than the space above the dock. The icon keeps the label for screen readers.
    val shortScreen = LocalConfiguration.current.screenHeightDp < 480
    var trackHeightPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var localCurrent by remember(stream.streamType) { mutableIntStateOf(stream.current) }
    // Only sync from ViewModel when not dragging; syncing mid-drag resets localCurrent
    // if the AudioManager hasn't flushed the write yet (returns the old value).
    SideEffect { if (!isDragging) localCurrent = stream.current }
    val fraction = if (stream.max > 0) localCurrent.toFloat() / stream.max else 0f
    var dragAccumulator by remember(stream.streamType) { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val draggableState = rememberDraggableState { delta ->
        if (stream.max <= 0) return@rememberDraggableState
        val pxPerStep = trackHeightPx / stream.max
        dragAccumulator -= delta
        val steps = (dragAccumulator / pxPerStep).toInt()
        if (steps != 0) {
            dragAccumulator -= steps * pxPerStep
            val newVal = (localCurrent + steps).coerceIn(0, stream.max)
            if (newVal != localCurrent) {
                localCurrent = newVal
                onVolumeChange(newVal)
                if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .glassGloss(MaterialTheme.shapes.small)
                .background(glassFill(MaterialTheme.colorScheme.surfaceVariant), MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = stream.icon,
                contentDescription = stream.label,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(if (shortScreen) 80.dp else 140.dp)
                .sliderTrack()
                .onSizeChanged { trackHeightPx = it.height.toFloat() }
                .draggable(
                    state = draggableState,
                    orientation = Orientation.Vertical,
                    onDragStarted = { isDragging = true; dragAccumulator = 0f },
                    onDragStopped = { isDragging = false }
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction)
                    .sliderFill(RoundedCornerShape(topStart = Radius.medium, topEnd = Radius.medium)),
                contentAlignment = Alignment.TopCenter
            ) {
                if (LocalGlassSurface.current) Box(
                    Modifier
                        .padding(top = Spacing.sm)
                        .size(20.dp, 4.dp)
                        .background(MaterialTheme.colorScheme.onPrimary, CircleShape)
                )
            }
        }
        if (!shortScreen) Text(
            text = stream.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun BrightnessPanel(
    brightnessLevel: Int,
    maxBrightness: Int,
    onBrightnessChange: (Int) -> Unit,
    autoBrightnessEnabled: Boolean,
    onAutoBrightnessToggle: () -> Unit,
    panelOutlineEnabled: Boolean = true,
    translucentMode: Boolean = false,
    translucentAlpha: Float = 0.80f,
    grainAlpha: Float = 0.10f,
    surfaceTintColor: Long = 0L,
    modifier: Modifier = Modifier
) {
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var localCurrent by remember { mutableIntStateOf(brightnessLevel) }
    SideEffect { if (!isDragging) localCurrent = brightnessLevel }
    val fraction = localCurrent.toFloat() / maxBrightness
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val hapticStepCount = 24
    val draggableState = rememberDraggableState { delta ->
        val pxPerStep = trackWidthPx / maxBrightness
        dragAccumulator += delta
        val steps = (dragAccumulator / pxPerStep).toInt()
        if (steps != 0) {
            dragAccumulator -= steps * pxPerStep
            val newVal = (localCurrent + steps).coerceIn(1, maxBrightness)
            if (newVal != localCurrent) {
                val oldHapticStep = localCurrent * hapticStepCount / maxBrightness
                val newHapticStep = newVal * hapticStepCount / maxBrightness
                localCurrent = newVal
                onBrightnessChange(newVal)
                if (hapticEnabled && newHapticStep != oldHapticStep) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            }
        }
    }

    val surfaceColor2 = if (surfaceTintColor != 0L) Color(surfaceTintColor) else MaterialTheme.colorScheme.surface
    Surface(
        modifier = modifier
            .then(if (panelOutlineEnabled) Modifier.border(1.dp, TaskbarOutlineGreen, MaterialTheme.shapes.largeIncreased) else Modifier)
            .clip(MaterialTheme.shapes.largeIncreased)
            .grain(enabled = translucentMode && grainAlpha > 0f, alpha = grainAlpha)
            .glassSheen(enabled = translucentMode && !panelOutlineEnabled, shape = MaterialTheme.shapes.largeIncreased),
        shape = MaterialTheme.shapes.largeIncreased,
        color = if (translucentMode) surfaceColor2.copy(alpha = GlassBlur.surfaceAlpha(translucentAlpha)) else surfaceColor2,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = if (translucentMode || surfaceTintColor != 0L) 0.dp else Elevation.raised
    ) {
        GlassBackdrop(enabled = translucentMode, cornerRadius = Radius.largeIncreased, tint = surfaceColor2.copy(alpha = translucentAlpha), windowBlur = true) {
            Row(
                modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconToggleButton(
                    checked = autoBrightnessEnabled,
                    onCheckedChange = { onAutoBrightnessToggle() },
                    modifier = Modifier.size(32.dp),
                    shape = MaterialTheme.shapes.small,
                    colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                        containerColor = glassFill(MaterialTheme.colorScheme.surfaceVariant),
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    // The button's own modifier spans its 48dp touch target, so the gloss goes on the 32dp tile.
                    Box(Modifier.size(32.dp).glassGloss(MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (autoBrightnessEnabled) Icons.Filled.BrightnessAuto else Icons.Filled.BrightnessHigh,
                            contentDescription = if (autoBrightnessEnabled) stringResource(R.string.brightness_panel_disable_auto_description) else stringResource(R.string.brightness_panel_enable_auto_description),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .alpha(if (autoBrightnessEnabled) 0.4f else 1f)
                        .sliderTrack()
                        .onSizeChanged { trackWidthPx = it.width.toFloat() }
                        .draggable(
                            state = draggableState,
                            orientation = Orientation.Horizontal,
                            onDragStarted = { isDragging = true; dragAccumulator = 0f },
                            onDragStopped = { isDragging = false }
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .sliderFill(RoundedCornerShape(topEnd = Radius.medium, bottomEnd = Radius.medium)),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        if (LocalGlassSurface.current) Box(
                            Modifier
                                .padding(end = Spacing.sm)
                                .size(4.dp, 20.dp)
                                .background(MaterialTheme.colorScheme.onPrimary, CircleShape)
                        )
                    }
                }
            }
        }
    }
}

fun buildVolumeStreams(context: Context, audioManager: AudioManager): List<VolumeStreamInfo> {
    val streams = mutableListOf<VolumeStreamInfo>()
    streams += VolumeStreamInfo(
        streamType = AudioManager.STREAM_MUSIC,
        label = context.getString(R.string.volume_stream_media),
        icon = Icons.Filled.MusicNote,
        current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC),
        max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    )
    streams += VolumeStreamInfo(
        streamType = AudioManager.STREAM_RING,
        label = context.getString(R.string.volume_stream_ring),
        icon = Icons.AutoMirrored.Filled.VolumeUp,
        current = audioManager.getStreamVolume(AudioManager.STREAM_RING),
        max = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)
    )
    streams += VolumeStreamInfo(
        streamType = AudioManager.STREAM_NOTIFICATION,
        label = context.getString(R.string.volume_stream_notification),
        icon = Icons.Filled.Notifications,
        current = audioManager.getStreamVolume(AudioManager.STREAM_NOTIFICATION),
        max = audioManager.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)
    )
    streams += VolumeStreamInfo(
        streamType = AudioManager.STREAM_ALARM,
        label = context.getString(R.string.volume_stream_alarm),
        icon = Icons.Filled.Alarm,
        current = audioManager.getStreamVolume(AudioManager.STREAM_ALARM),
        max = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
    )
    return streams
}
