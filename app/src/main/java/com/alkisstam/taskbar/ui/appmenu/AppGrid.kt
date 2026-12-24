package com.alkisstam.taskbar.ui.appmenu

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.alkisstam.taskbar.ui.common.LocalHapticEnabled
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.data.AppInfo
import com.alkisstam.taskbar.data.IconShape
import com.alkisstam.taskbar.ui.common.AppIconImage
import com.alkisstam.taskbar.ui.common.AboveAnchorPopupPosition
import com.alkisstam.taskbar.ui.common.rememberPressMorphShape
import com.alkisstam.taskbar.ui.theme.GlassBackdrop
import com.alkisstam.taskbar.ui.theme.LocalGlassSurface
import com.alkisstam.taskbar.ui.theme.Radius
import com.alkisstam.taskbar.ui.theme.Spacing
import com.alkisstam.taskbar.ui.theme.Elevation
import com.alkisstam.taskbar.ui.theme.GlassTintAlpha
import com.alkisstam.taskbar.ui.theme.glassSheen
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppGrid(
    apps: List<AppInfo>,
    pinnedPackages: List<String>,
    onLaunchApp: (String) -> Unit,
    altLaunchLabel: String?,
    onAltLaunchApp: (String) -> Unit,
    onPinApp: (String) -> Unit,
    onUnpinApp: (String) -> Unit,
    onHideApp: (String) -> Unit,
    columns: Int = 3,
    iconShape: IconShape = IconShape.DEFAULT,
    iconSize: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = PaddingValues(Spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(apps, key = { it.packageName }) { app ->
            val isPinned = pinnedPackages.contains(app.packageName)
            AppGridItem(
                app = app,
                isPinned = isPinned,
                iconShape = iconShape,
                iconSize = iconSize,
                onLaunch = { onLaunchApp(app.packageName) },
                altLaunchLabel = altLaunchLabel,
                onAltLaunch = { onAltLaunchApp(app.packageName) },
                onPin = {
                    if (isPinned) onUnpinApp(app.packageName)
                    else onPinApp(app.packageName)
                },
                onHide = { onHideApp(app.packageName) }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppGridItem(
    app: AppInfo,
    isPinned: Boolean,
    iconShape: IconShape,
    iconSize: Dp,
    onLaunch: () -> Unit,
    altLaunchLabel: String?,
    onAltLaunch: () -> Unit,
    onPin: () -> Unit,
    onHide: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(focusRingShape = MaterialTheme.shapes.medium),
                onClick = onLaunch,
                onLongClick = {
                    if (hapticEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    showMenu = true
                }
            )
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Box {
            AppIconImage(
                icon = app.icon,
                contentDescription = app.label,
                shape = rememberPressMorphShape(iconShape, interactionSource),
                // Clamped to the cell width so large sizes shrink instead of overflowing.
                modifier = Modifier.widthIn(max = iconSize).fillMaxWidth().aspectRatio(1f)
            )
            if (isPinned) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(12.dp)
                        .background(
                            MaterialTheme.colorScheme.primary,
                            CircleShape
                        )
                )
            }
        }
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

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
                            altLaunchLabel?.let { AppGridMenuAction(it) { onAltLaunch(); showMenu = false } }
                            AppGridMenuAction(
                                if (isPinned) stringResource(R.string.app_action_unpin_from_dock) else stringResource(R.string.app_action_pin_to_dock)
                            ) { onPin(); showMenu = false }
                            AppGridMenuAction(stringResource(R.string.app_action_hide_app)) { onHide(); showMenu = false }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppGridMenuAction(label: String, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xs)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
