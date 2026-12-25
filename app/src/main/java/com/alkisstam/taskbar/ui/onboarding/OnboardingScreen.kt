package com.alkisstam.taskbar.ui.onboarding

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.data.PillEdgePosition
import com.alkisstam.taskbar.ui.common.toComposeShape
import com.alkisstam.taskbar.ui.settings.AllAppGridItem
import com.alkisstam.taskbar.ui.settings.LANGUAGE_OPTIONS
import com.alkisstam.taskbar.ui.settings.GradientDropdownField
import com.alkisstam.taskbar.viewmodel.TaskbarViewModel
import kotlinx.coroutines.launch
import com.alkisstam.taskbar.ui.common.GlassButton
import com.alkisstam.taskbar.ui.common.GlassOutlinedButton
import com.alkisstam.taskbar.ui.common.GlassTextButton
import com.alkisstam.taskbar.ui.theme.LocalGlassSurface
import com.alkisstam.taskbar.ui.theme.Spacing
import com.alkisstam.taskbar.ui.theme.glassRim
import com.alkisstam.taskbar.ui.theme.glassSheen

@Composable
fun OnboardingScreen(
    hasOverlayPermission: Boolean,
    hasAccessibilityPermission: Boolean,
    hasWriteSettingsPermission: Boolean,
    hasNotificationPolicyPermission: Boolean,
    hasNotificationsPermission: Boolean,
    hasNotificationListenerPermission: Boolean,
    hasBatteryOptimizationExcluded: Boolean,
    selectedPosition: PillEdgePosition,
    onPositionSelected: (PillEdgePosition) -> Unit,
    selectedLanguageTag: String,
    onLanguageSelected: (String) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestAccessibilityPermission: () -> Unit,
    onRequestWriteSettingsPermission: () -> Unit,
    onRequestNotificationPolicyPermission: () -> Unit,
    onRequestNotificationsPermission: () -> Unit,
    onRequestNotificationListenerPermission: () -> Unit,
    onRequestBatteryOptimizationExclusion: () -> Unit,
    viewModel: TaskbarViewModel,
    onComplete: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 6 })
    val scope = rememberCoroutineScope()

    Scaffold(contentWindowInsets = WindowInsets(0)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = false,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> LanguageSelectionPage(
                        selectedLanguageTag = selectedLanguageTag,
                        onLanguageSelected = onLanguageSelected
                    )
                    1 -> WelcomePage()
                    2 -> HandlePositionPage(
                        selectedPosition = selectedPosition,
                        onPositionSelected = onPositionSelected
                    )
                    3 -> RequiredPermissionPage(
                        hasOverlayPermission = hasOverlayPermission,
                        onRequestOverlayPermission = onRequestOverlayPermission
                    )
                    4 -> OptionalPermissionsPage(
                        hasAccessibilityPermission = hasAccessibilityPermission,
                        hasWriteSettingsPermission = hasWriteSettingsPermission,
                        hasNotificationPolicyPermission = hasNotificationPolicyPermission,
                        hasNotificationsPermission = hasNotificationsPermission,
                        hasNotificationListenerPermission = hasNotificationListenerPermission,
                        hasBatteryOptimizationExcluded = hasBatteryOptimizationExcluded,
                        onRequestAccessibilityPermission = onRequestAccessibilityPermission,
                        onRequestWriteSettingsPermission = onRequestWriteSettingsPermission,
                        onRequestNotificationPolicyPermission = onRequestNotificationPolicyPermission,
                        onRequestNotificationsPermission = onRequestNotificationsPermission,
                        onRequestNotificationListenerPermission = onRequestNotificationListenerPermission,
                        onRequestBatteryOptimizationExclusion = onRequestBatteryOptimizationExclusion
                    )
                    else -> AppsPickerPage(viewModel)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing.xl, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PageDots(currentPage = pagerState.currentPage, totalPages = 6)
                Spacer(modifier = Modifier.weight(1f))
                if (pagerState.currentPage < 5) {
                    GlassButton(onClick = {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }) {
                        Text(stringResource(R.string.onboarding_next))
                    }
                } else {
                    GlassTextButton(onClick = onComplete) {
                        Text(stringResource(R.string.onboarding_skip))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    GlassButton(onClick = onComplete) {
                        Text(stringResource(R.string.onboarding_get_started))
                    }
                }
            }
        }
    }
}

@Composable
private fun PageDots(currentPage: Int, totalPages: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(totalPages) { index ->
            val width by animateDpAsState(
                targetValue = if (index == currentPage) 20.dp else 6.dp,
                label = "dot_width"
            )
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(width)
                    .background(
                        color = if (index == currentPage)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        shape = CircleShape
                    )
            )
        }
    }
}

// Short landscape windows (folded outer screen, phone landscape) can't fit these pages, so they
// scroll; heightIn keeps them centred when they do fit.
@Composable
private fun CenteredPage(content: @Composable ColumnScope.() -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
private fun LanguageSelectionPage(
    selectedLanguageTag: String,
    onLanguageSelected: (String) -> Unit
) {
    CenteredPage {
        Icon(
            Icons.Filled.Language,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.onboarding_language_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        GradientDropdownField(
            icon = Icons.Filled.Language,
            selectedLabel = LANGUAGE_OPTIONS.firstOrNull { it.second == selectedLanguageTag }?.first
                ?: stringResource(R.string.system_default),
            options = LANGUAGE_OPTIONS,
            isSelected = { it == selectedLanguageTag },
            onSelect = onLanguageSelected
        )
    }
}

@Composable
private fun AppsPickerPage(viewModel: TaskbarViewModel) {
    val allApps by viewModel.allApps.collectAsState()
    val pinnedApps by viewModel.pinnedApps.collectAsState()
    val pinnedPackages = remember(pinnedApps) { pinnedApps.map { it.packageName }.toSet() }
    val taskbarSettings by viewModel.taskbarSettings.collectAsState()
    val iconShape = taskbarSettings.iconShape.toComposeShape()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.onboarding_apps_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            items(allApps, key = { it.packageName }) { app ->
                AllAppGridItem(
                    app = app,
                    isPinned = app.packageName in pinnedPackages,
                    iconShape = iconShape,
                    onTogglePin = {
                        if (app.packageName in pinnedPackages)
                            viewModel.unpinApp(app.packageName)
                        else
                            viewModel.pinApp(app.packageName)
                    }
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun WelcomePage() {
    CenteredPage {
        PhoneWithDockGraphic()

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = stringResource(R.string.onboarding_welcome_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.onboarding_welcome_desc),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HandlePositionPage(
    selectedPosition: PillEdgePosition,
    onPositionSelected: (PillEdgePosition) -> Unit
) {
    var showBottomPositionDialog by rememberSaveable { mutableStateOf(false) }

    if (showBottomPositionDialog) {
        AlertDialog(
            onDismissRequest = { showBottomPositionDialog = false },
            modifier = Modifier.glassSheen(LocalGlassSurface.current, AlertDialogDefaults.shape),
            title = {
                Text(
                    stringResource(R.string.onboarding_bottom_position_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Text(
                    stringResource(R.string.onboarding_bottom_position_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            dismissButton = {
                GlassTextButton(onClick = { showBottomPositionDialog = false }) {
                    Text(stringResource(R.string.onboarding_back))
                }
            },
            confirmButton = {
                GlassButton(onClick = {
                    showBottomPositionDialog = false
                    onPositionSelected(PillEdgePosition.BOTTOM)
                }) {
                    Text(stringResource(R.string.onboarding_okay))
                }
            }
        )
    }

    CenteredPage {
        Text(
            text = stringResource(R.string.onboarding_handle_position_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.onboarding_handle_position_gesture_warning),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_select_edge_prompt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(24.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            listOf(
                PillEdgePosition.LEFT to stringResource(R.string.onboarding_position_left),
                PillEdgePosition.RIGHT to stringResource(R.string.onboarding_position_right),
                PillEdgePosition.BOTH to stringResource(R.string.onboarding_position_both_sides),
                PillEdgePosition.BOTTOM to stringResource(R.string.onboarding_position_bottom)
            ).forEach { (pos, label) ->
                val isSelected = selectedPosition == pos
                val onClick = {
                    if (pos == PillEdgePosition.BOTTOM) showBottomPositionDialog = true
                    else onPositionSelected(pos)
                }
                if (isSelected) {
                    GlassButton(
                        onClick = onClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(label.uppercase(), style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    GlassOutlinedButton(
                        onClick = onClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(label.uppercase(), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = if (selectedPosition == PillEdgePosition.BOTTOM)
                stringResource(R.string.onboarding_hint_double_tap)
            else
                stringResource(R.string.onboarding_hint_swipe_up),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PhoneWithDockGraphic() {
    val frameColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
    val primaryColor = MaterialTheme.colorScheme.primary
    val iconBg = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)

    Box(
        modifier = Modifier
            .size(width = 130.dp, height = 220.dp)
            .background(frameColor, RoundedCornerShape(20.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Screen content area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Simulated status bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(borderColor, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.weight(1f))
            // App icon grid row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(iconBg, RoundedCornerShape(5.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            // Dock bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(primaryColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    .border(1.dp, primaryColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(5) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(primaryColor.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun RequiredPermissionPage(
    hasOverlayPermission: Boolean,
    onRequestOverlayPermission: () -> Unit
) {
    CenteredPage {
        ThreePillPositionsGraphic()

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = stringResource(R.string.onboarding_required_permission_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.onboarding_required_permission_desc),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))

        PermissionCard(
            icon = {
                Icon(
                    Icons.Filled.Layers,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = stringResource(R.string.onboarding_permission_overlay_title),
            description = stringResource(R.string.onboarding_permission_overlay_desc),
            granted = hasOverlayPermission,
            onGrant = onRequestOverlayPermission
        )
    }
}

@Composable
private fun ThreePillPositionsGraphic() {
    val frameColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
    val pillColor = MaterialTheme.colorScheme.primary

    val frameW = 60.dp
    val frameH = 100.dp

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Bottom pill
        Box(
            modifier = Modifier
                .size(frameW, frameH)
                .background(frameColor, RoundedCornerShape(10.dp))
                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .width(28.dp)
                    .height(4.dp)
                    .background(pillColor, CircleShape)
            )
        }

        // Left pill
        Box(
            modifier = Modifier
                .size(frameW, frameH)
                .background(frameColor, RoundedCornerShape(10.dp))
                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 3.dp)
                    .width(4.dp)
                    .height(28.dp)
                    .background(pillColor, CircleShape)
            )
        }

        // Right pill
        Box(
            modifier = Modifier
                .size(frameW, frameH)
                .background(frameColor, RoundedCornerShape(10.dp))
                .border(1.dp, borderColor, RoundedCornerShape(10.dp))
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 3.dp)
                    .width(4.dp)
                    .height(28.dp)
                    .background(pillColor, CircleShape)
            )
        }
    }
}

@Composable
private fun OptionalPermissionsPage(
    hasAccessibilityPermission: Boolean,
    hasWriteSettingsPermission: Boolean,
    hasNotificationPolicyPermission: Boolean,
    hasNotificationsPermission: Boolean,
    hasNotificationListenerPermission: Boolean,
    hasBatteryOptimizationExcluded: Boolean,
    onRequestAccessibilityPermission: () -> Unit,
    onRequestWriteSettingsPermission: () -> Unit,
    onRequestNotificationPolicyPermission: () -> Unit,
    onRequestNotificationsPermission: () -> Unit,
    onRequestNotificationListenerPermission: () -> Unit,
    onRequestBatteryOptimizationExclusion: () -> Unit
) {
    var showAccessibilityDialog by rememberSaveable { mutableStateOf(false) }
    var showBatteryDialog by rememberSaveable { mutableStateOf(false) }

    if (showAccessibilityDialog) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDialog = false },
            modifier = Modifier.glassSheen(LocalGlassSurface.current, AlertDialogDefaults.shape),
            title = {
                Text(
                    stringResource(R.string.onboarding_accessibility_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Text(
                    stringResource(R.string.onboarding_accessibility_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            dismissButton = {
                GlassTextButton(onClick = { showAccessibilityDialog = false }) {
                    Text(stringResource(R.string.onboarding_cancel))
                }
            },
            confirmButton = {
                GlassButton(onClick = {
                    showAccessibilityDialog = false
                    onRequestAccessibilityPermission()
                }) {
                    Text(stringResource(R.string.onboarding_accept))
                }
            }
        )
    }

    if (showBatteryDialog) {
        AlertDialog(
            onDismissRequest = { showBatteryDialog = false },
            modifier = Modifier.glassSheen(LocalGlassSurface.current, AlertDialogDefaults.shape),
            title = {
                Text(
                    stringResource(R.string.onboarding_battery_optimization_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Text(
                    stringResource(R.string.onboarding_battery_optimization_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            dismissButton = {
                GlassTextButton(onClick = { showBatteryDialog = false }) {
                    Text(stringResource(R.string.onboarding_cancel))
                }
            },
            confirmButton = {
                GlassButton(onClick = {
                    showBatteryDialog = false
                    onRequestBatteryOptimizationExclusion()
                }) {
                    Text(stringResource(R.string.onboarding_open_settings))
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.xl)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.onboarding_optional_features_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.onboarding_optional_features_desc),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        PermissionCard(
            icon = {
                Icon(
                    Icons.Filled.Accessibility,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = stringResource(R.string.onboarding_accessibility_dialog_title),
            description = stringResource(R.string.onboarding_accessibility_dialog_desc),
            granted = hasAccessibilityPermission,
            onGrant = { showAccessibilityDialog = true }
        )

        PermissionCard(
            icon = {
                Icon(
                    Icons.Filled.Settings,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = stringResource(R.string.onboarding_permission_write_settings_title),
            description = stringResource(R.string.onboarding_permission_write_settings_desc),
            granted = hasWriteSettingsPermission,
            onGrant = onRequestWriteSettingsPermission
        )

        PermissionCard(
            icon = {
                Icon(
                    Icons.Filled.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = stringResource(R.string.onboarding_permission_dnd_title),
            description = stringResource(R.string.onboarding_permission_dnd_desc),
            granted = hasNotificationPolicyPermission,
            onGrant = onRequestNotificationPolicyPermission
        )

        PermissionCard(
            icon = {
                Icon(
                    Icons.Filled.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = stringResource(R.string.onboarding_permission_notifications_title),
            description = stringResource(R.string.onboarding_permission_notifications_desc),
            granted = hasNotificationsPermission,
            onGrant = onRequestNotificationsPermission
        )

        PermissionCard(
            icon = {
                Icon(
                    Icons.Filled.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = stringResource(R.string.onboarding_permission_notification_listener_title),
            description = stringResource(R.string.onboarding_permission_notification_listener_desc),
            granted = hasNotificationListenerPermission,
            onGrant = onRequestNotificationListenerPermission
        )

        PermissionCard(
            icon = {
                Icon(
                    Icons.Filled.BatteryFull,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = stringResource(R.string.onboarding_battery_optimization_title),
            description = stringResource(R.string.onboarding_battery_optimization_card_desc),
            granted = hasBatteryOptimizationExcluded,
            onGrant = { showBatteryDialog = true }
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PermissionCard(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    granted: Boolean,
    onGrant: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = glassRim()
    ) {
        Row(
            modifier = Modifier.padding(Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(28.dp)) { icon() }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (granted) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = stringResource(R.string.onboarding_granted),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                GlassOutlinedButton(onClick = onGrant) {
                    Text(stringResource(R.string.onboarding_grant))
                }
            }
        }
    }
}
