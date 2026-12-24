package com.alkisstam.taskbar.ui.taskbar

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.Dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.data.AppInfo
import com.alkisstam.taskbar.data.IconShape
import com.alkisstam.taskbar.ui.common.AboveAnchorPopupPosition
import com.alkisstam.taskbar.ui.common.AppIconImage
import com.alkisstam.taskbar.ui.common.LocalHapticEnabled
import com.alkisstam.taskbar.ui.common.rememberPressMorphShape
import com.alkisstam.taskbar.ui.common.toComposeShape
import com.alkisstam.taskbar.ui.theme.GlassBackdrop
import com.alkisstam.taskbar.ui.theme.LocalGlassSurface
import com.alkisstam.taskbar.ui.theme.Radius
import com.alkisstam.taskbar.ui.theme.Elevation
import com.alkisstam.taskbar.ui.theme.GlassTintAlpha
import com.alkisstam.taskbar.ui.theme.glassSheen
import androidx.compose.material3.ripple

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PinnedAppItem(
    app: AppInfo,
    iconSize: Dp = 48.dp,
    showLabel: Boolean = false,
    iconShape: IconShape = IconShape.DEFAULT,
    onLaunch: () -> Unit,
    altLaunchLabel: String?,
    onAltLaunch: () -> Unit,
    onUnpin: () -> Unit,
    modifier: Modifier = Modifier,
    unpinLabel: String? = null
) {
    var showMenu by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppIconImage(
            icon = app.icon,
            contentDescription = app.label,
            shape = rememberPressMorphShape(iconShape, interactionSource),
            modifier = Modifier
                .size(iconSize)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(focusRingShape = iconShape.toComposeShape()),
                    onClick = onLaunch,
                    onLongClick = {
                        if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showMenu = true
                    }
                )
        )

        if (showLabel) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(52.dp)
            )
        }

        if (showMenu) {
            Popup(
                popupPositionProvider = AboveAnchorPopupPosition,
                onDismissRequest = { showMenu = false },
                properties = PopupProperties(focusable = true)
            ) {
                Surface(
                    modifier = Modifier.glassSheen(LocalGlassSurface.current, MaterialTheme.shapes.medium),
                    shape = MaterialTheme.shapes.medium,
                    tonalElevation = Elevation.raised,
                    shadowElevation = Elevation.panel
                ) {
                    // Popups inherit the panel's glass state, so the menu frosts like the panel it opens from.
                    GlassBackdrop(enabled = LocalGlassSurface.current, cornerRadius = Radius.medium, tint = MaterialTheme.colorScheme.surface.copy(alpha = GlassTintAlpha)) {
                        Column(Modifier.width(IntrinsicSize.Max)) {
                            AppMenuAction(stringResource(R.string.pinned_app_menu_open)) { onLaunch(); showMenu = false }
                            altLaunchLabel?.let { AppMenuAction(it) { onAltLaunch(); showMenu = false } }
                            AppMenuAction(unpinLabel ?: stringResource(R.string.pinned_app_menu_unpin)) { onUnpin(); showMenu = false }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppMenuAction(label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
