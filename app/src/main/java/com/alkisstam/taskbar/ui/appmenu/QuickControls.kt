package com.alkisstam.taskbar.ui.appmenu

import android.media.AudioManager
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import com.alkisstam.taskbar.data.IconShape
import com.alkisstam.taskbar.ui.common.buttonShape
import com.alkisstam.taskbar.ui.common.rememberPressMorphShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DoNotDisturb
import androidx.compose.material.icons.filled.DoNotDisturbOff
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.ScreenRotationAlt
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.viewmodel.QuickControlItemData
import com.alkisstam.taskbar.viewmodel.QuickControlsState
import com.alkisstam.taskbar.data.PreferencesRepository
import com.alkisstam.taskbar.ui.theme.glass
import com.alkisstam.taskbar.ui.theme.Spacing
import com.alkisstam.taskbar.ui.theme.TileBadgeTextStyle

@Composable
fun QuickControls(
    state: QuickControlsState,
    onAction: (String) -> Unit,
    order: List<String> = PreferencesRepository.ALL_CONTROL_IDS,
    disabledIds: Set<String> = emptySet(),
    showMusicIcon: Boolean = false,
    musicPanelActive: Boolean = false,
    onMusicToggle: () -> Unit = {},
    showLabels: Boolean = true,
    tileSize: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val items = state.toItems(order, disabledIds)
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(vertical = Spacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        if (showMusicIcon) {
            QuickControlTile(
                icon = Icons.Filled.MusicNote,
                label = stringResource(R.string.quick_control_music_label),
                active = musicPanelActive,
                onClick = onMusicToggle,
                showLabel = showLabels,
                tileSize = tileSize
            )
        }
        items.forEach { item ->
            QuickControlTile(
                icon = item.icon,
                label = item.label,
                active = item.active,
                onClick = { onAction(item.id) },
                showLabel = showLabels,
                badge = item.badge,
                tileSize = tileSize
            )
        }
    }
}

@Composable
fun QuickControlsState.toItems(
    order: List<String> = PreferencesRepository.ALL_CONTROL_IDS,
    disabledIds: Set<String> = emptySet()
): List<QuickControlItemData> {
    val ringerIcon = when (ringerMode) {
        AudioManager.RINGER_MODE_NORMAL -> Icons.AutoMirrored.Filled.VolumeUp
        AudioManager.RINGER_MODE_VIBRATE -> Icons.Filled.Vibration
        else -> Icons.AutoMirrored.Filled.VolumeOff
    }
    val ringerLabel = when (ringerMode) {
        AudioManager.RINGER_MODE_NORMAL -> stringResource(R.string.quick_control_ring_label)
        AudioManager.RINGER_MODE_VIBRATE -> stringResource(R.string.quick_control_vibrate_label)
        else -> stringResource(R.string.quick_control_silent_label)
    }
    val caffeineMinutesLabel = stringResource(R.string.quick_control_caffeine_minutes_format, caffeineMinutes)
    val all = mapOf(
        "torch" to QuickControlItemData(id = "torch", label = stringResource(R.string.torch), active = torchOn,
            icon = if (torchOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff),
        "ringer" to QuickControlItemData(id = "ringer", label = ringerLabel,
            active = ringerMode == AudioManager.RINGER_MODE_NORMAL, icon = ringerIcon),
        "rotate" to QuickControlItemData(id = "rotate", label = stringResource(R.string.quick_control_rotate_label),
            active = canWriteSettings && autoRotate,
            icon = if (autoRotate) Icons.Filled.ScreenRotation else Icons.Filled.ScreenRotationAlt),
        "brightness_slider" to QuickControlItemData(id = "brightness_slider", label = stringResource(R.string.quick_control_brightness_label),
            active = false, icon = Icons.Filled.BrightnessMedium),
        "dnd" to QuickControlItemData(id = "dnd", label = stringResource(R.string.quick_control_dnd_label), active = dndEnabled,
            icon = if (dndEnabled) Icons.Filled.DoNotDisturb else Icons.Filled.DoNotDisturbOff),
        "qr" to QuickControlItemData(id = "qr", label = stringResource(R.string.quick_control_qr_label), active = false, icon = Icons.Filled.QrCodeScanner),
        "power" to QuickControlItemData(id = "power", label = stringResource(R.string.quick_control_power_label), active = false, icon = Icons.Filled.PowerSettingsNew),
        "volume" to QuickControlItemData(id = "volume", label = stringResource(R.string.quick_control_volume_label), active = false, icon = Icons.Filled.Tune),
        "screenshot" to QuickControlItemData(id = "screenshot", label = stringResource(R.string.quick_control_screenshot_label), active = false, icon = Icons.Filled.PhotoCamera),
        "lockscreen" to QuickControlItemData(id = "lockscreen", label = stringResource(R.string.quick_control_lock_label), active = false, icon = Icons.Filled.Lock),
        "caffeine" to QuickControlItemData(id = "caffeine",
            label = if (caffeineMinutes == 0) stringResource(R.string.quick_control_caffeine_label) else caffeineMinutesLabel,
            active = caffeineMinutes != 0,
            badge = if (caffeineMinutes != 0) caffeineMinutesLabel else null,
            icon = Icons.Filled.FreeBreakfast),
        "clipboard" to QuickControlItemData(id = "clipboard", label = stringResource(R.string.quick_control_clipboard_label),
            active = false, icon = Icons.Filled.ContentPaste),
        "notes" to QuickControlItemData(id = "notes", label = stringResource(R.string.quick_control_notes_label),
            active = false, icon = Icons.Filled.EditNote),
        "calculator" to QuickControlItemData(id = "calculator", label = stringResource(R.string.quick_control_calculator_label),
            active = false, icon = Icons.Filled.Calculate),
        "wifi" to QuickControlItemData(id = "wifi", label = stringResource(R.string.quick_control_wifi_label), active = wifiEnabled,
            icon = if (wifiEnabled) Icons.Filled.Wifi else Icons.Filled.WifiOff),
        "bluetooth" to QuickControlItemData(id = "bluetooth", label = stringResource(R.string.quick_control_bluetooth_label), active = bluetoothEnabled,
            icon = if (bluetoothEnabled) Icons.Filled.Bluetooth else Icons.Filled.BluetoothDisabled),
        "share" to QuickControlItemData(id = "share", label = stringResource(R.string.quick_control_share_label), active = false, icon = Icons.Filled.Share),
        "notif_history" to QuickControlItemData(id = "notif_history", label = stringResource(R.string.quick_control_notif_history_label),
            active = false, icon = Icons.Filled.Notifications)
    )
    val effectiveOrder = order.ifEmpty { PreferencesRepository.ALL_CONTROL_IDS }
    return effectiveOrder
        .filter { id -> id !in disabledIds }
        .filter { id -> id != "power" || canShowPowerMenu }
        .filter { id -> id != "screenshot" || canTakeScreenshot }
        .filter { id -> id != "lockscreen" || canLockScreen }
        .filter { id -> id != "caffeine" || canWriteSettings }
        .mapNotNull { id -> all[id] }
}

@Composable
fun QuickControlItem(
    item: QuickControlItemData,
    onToggle: () -> Unit,
    showLabel: Boolean = true,
    tileSize: Dp = 44.dp,
    modifier: Modifier = Modifier,
    iconShape: IconShape = IconShape.CIRCLE
) {
    QuickControlTile(
        icon = item.icon,
        label = item.label,
        active = item.active,
        onClick = onToggle,
        showLabel = showLabel,
        badge = item.badge,
        tileSize = tileSize,
        modifier = modifier,
        iconShape = iconShape
    )
}

@Composable
private fun QuickControlTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    showLabel: Boolean = true,
    badge: String? = null,
    tileSize: Dp = 44.dp,
    modifier: Modifier = Modifier,
    iconShape: IconShape = IconShape.CIRCLE
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = rememberPressMorphShape(iconShape.buttonShape(), interactionSource)
    val containerColor = if (active)
        MaterialTheme.colorScheme.primaryContainer
    else
        MaterialTheme.colorScheme.surfaceVariant.glass()

    val contentColor = if (active)
        MaterialTheme.colorScheme.onPrimaryContainer
    else
        MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier.width(tileSize),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(tileSize)) {
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            Surface(
                onClick = onClick,
                modifier = Modifier.fillMaxSize(),
                interactionSource = interactionSource,
                color = containerColor,
                shape = shape
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(tileSize / 2),
                        tint = contentColor
                    )
                }
            }
            }
            if (badge != null && !showLabel) {
                Surface(
                    modifier = Modifier.align(Alignment.BottomEnd),
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.extraSmall
                ) {
                    Text(
                        text = badge,
                        style = TileBadgeTextStyle,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }
        if (showLabel) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
