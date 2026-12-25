package com.alkisstam.taskbar.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.InstallMobile
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoNotDisturbOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotationAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.alkisstam.taskbar.R
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.launch
import androidx.compose.foundation.border
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alkisstam.taskbar.data.AppGroup
import com.alkisstam.taskbar.data.AppInfo
import com.alkisstam.taskbar.ui.whatsnew.WhatsNewDialog
import com.alkisstam.taskbar.ui.whatsnew.whatsNewReleases
import com.alkisstam.taskbar.data.MAX_APP_GROUPS
import com.alkisstam.taskbar.data.TaskbarSettings
import com.alkisstam.taskbar.data.AppSortOrder
import com.alkisstam.taskbar.ui.common.AppGroupIcons
import com.alkisstam.taskbar.ui.common.AppIconImage
import com.alkisstam.taskbar.ui.common.appGroupIcon
import com.alkisstam.taskbar.ui.common.CookiePolygon
import com.alkisstam.taskbar.ui.common.PolygonShape
import com.alkisstam.taskbar.ui.common.LocalHapticEnabled
import com.alkisstam.taskbar.ui.common.toComposeShape
import com.alkisstam.taskbar.viewmodel.TaskbarViewModel
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.math.roundToInt
import com.alkisstam.taskbar.ui.theme.glassLensSupported
import com.alkisstam.taskbar.ui.theme.rememberGlassSource
import com.alkisstam.taskbar.ui.theme.glassSource
import com.alkisstam.taskbar.ui.theme.glassSheen
import com.alkisstam.taskbar.ui.theme.glassFill
import com.alkisstam.taskbar.ui.theme.glassGloss
import com.alkisstam.taskbar.ui.theme.glassRim
import com.alkisstam.taskbar.ui.theme.GlassLens
import com.alkisstam.taskbar.ui.theme.LocalGlassSurface
import com.alkisstam.taskbar.ui.common.GlassButton
import com.alkisstam.taskbar.ui.common.GlassOutlinedButton
import com.alkisstam.taskbar.ui.common.GlassSwitch
import com.alkisstam.taskbar.ui.common.GlassTextButton
import com.alkisstam.taskbar.ui.theme.TelegramBlue
import com.alkisstam.taskbar.ui.theme.Spacing
import com.alkisstam.taskbar.ui.theme.Elevation
import com.alkisstam.taskbar.ui.theme.dialogEdge
import androidx.compose.material3.ripple

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: TaskbarViewModel,
    hasOverlayPermission: Boolean,
    hasAccessibilityPermission: Boolean,
    hasWriteSettingsPermission: Boolean,
    hasNotificationPolicyPermission: Boolean,
    hasNotificationsPermission: Boolean,
    hasNotificationListenerPermission: Boolean,
    hasBatteryOptimizationExcluded: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onRequestAccessibilityPermission: () -> Unit,
    onRequestWriteSettingsPermission: () -> Unit,
    onRequestNotificationPolicyPermission: () -> Unit,
    onRequestNotificationsPermission: () -> Unit,
    onRequestNotificationListenerPermission: () -> Unit,
    onRequestBatteryOptimizationExclusion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        stringResource(R.string.settings_tab_general),
        stringResource(R.string.settings_tab_apps),
        stringResource(R.string.settings_tab_controls),
        stringResource(R.string.settings_tab_design)
    )
    val tabIcons = listOf(
        Icons.Filled.Tune,
        Icons.Filled.PushPin,
        Icons.Filled.Dashboard,
        Icons.Filled.Palette
    )
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val coroutineScope = rememberCoroutineScope()
    // A focused text field (panel name) would otherwise keep focus off-screen and reopen
    // the keyboard when the app comes back.
    val focusManager = LocalFocusManager.current
    LaunchedEffect(pagerState.currentPage) { focusManager.clearFocus() }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { focusManager.clearFocus() }
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val navBottomPadding = 88.dp + navBarPadding
    // Narrow split-screen / freeform windows (down to ~220dp) can't fit the labelled tab bar.
    val compact = LocalConfiguration.current.screenWidthDp < COMPACT_WIDTH_DP
    val translucentMode by viewModel.translucentMode.collectAsState()
    val glassBar = translucentMode && glassLensSupported
    val glassSource = rememberGlassSource()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_top_bar_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                // Side nav bar (3-button landscape) and side cutouts; top/bottom are handled below.
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize().then(if (glassBar) Modifier.glassSource(glassSource) else Modifier)
            ) { page ->
                when (page) {
                    0 -> GeneralTab(
                        viewModel = viewModel,
                        hasOverlayPermission = hasOverlayPermission,
                        hasAccessibilityPermission = hasAccessibilityPermission,
                        hasWriteSettingsPermission = hasWriteSettingsPermission,
                        hasNotificationPolicyPermission = hasNotificationPolicyPermission,
                        hasNotificationsPermission = hasNotificationsPermission,
                        hasNotificationListenerPermission = hasNotificationListenerPermission,
                        hasBatteryOptimizationExcluded = hasBatteryOptimizationExcluded,
                        onRequestOverlayPermission = onRequestOverlayPermission,
                        onRequestAccessibilityPermission = onRequestAccessibilityPermission,
                        onRequestWriteSettingsPermission = onRequestWriteSettingsPermission,
                        onRequestNotificationPolicyPermission = onRequestNotificationPolicyPermission,
                        onRequestNotificationsPermission = onRequestNotificationsPermission,
                        onRequestNotificationListenerPermission = onRequestNotificationListenerPermission,
                        onRequestBatteryOptimizationExclusion = onRequestBatteryOptimizationExclusion,
                        bottomPadding = navBottomPadding
                    )
                    1 -> PinnedAppsTab(viewModel = viewModel, bottomPadding = navBottomPadding)
                    2 -> ControlsTab(viewModel = viewModel, bottomPadding = navBottomPadding)
                    3 -> PillSettingsScreen(viewModel = viewModel, bottomPadding = navBottomPadding)
                }
            }

            androidx.compose.material3.Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = Spacing.lg, start = if (compact) Spacing.sm else Spacing.lg, end = if (compact) Spacing.sm else Spacing.lg)
                    .glassSheen(glassBar, CircleShape),
                shape = CircleShape,
                color = if (glassBar) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                shadowElevation = if (glassBar) Elevation.panel else Elevation.floating
            ) {
                if (glassBar) GlassLens(glassSource, Modifier.matchParentSize())
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = if (compact) Spacing.xs else Spacing.sm, vertical = Spacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 0.dp else Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, title ->
                        val selected = pagerState.currentPage == index
                        if (selected && compact) {
                            OutlinedIconButton(
                                onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                                shape = CircleShape,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(),
                                border = glassRim()
                            ) {
                                Icon(imageVector = tabIcons[index], contentDescription = title, modifier = Modifier.size(22.dp))
                            }
                        } else if (selected) {
                            androidx.compose.material3.Surface(onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } },
                                modifier = if (glassBar) Modifier.heightIn(min = 48.dp).glassGloss(CircleShape) else Modifier,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = Spacing.lg, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                                ) {
                                    Icon(
                                        imageVector = tabIcons[index],
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        } else {
                            IconButton(onClick = { coroutineScope.launch { pagerState.animateScrollToPage(index) } }) {
                                Icon(
                                    imageVector = tabIcons[index],
                                    contentDescription = title,
                                    modifier = Modifier.size(22.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GeneralTab(
    viewModel: TaskbarViewModel,
    hasOverlayPermission: Boolean,
    hasAccessibilityPermission: Boolean,
    hasWriteSettingsPermission: Boolean,
    hasNotificationPolicyPermission: Boolean,
    hasNotificationsPermission: Boolean,
    hasNotificationListenerPermission: Boolean,
    hasBatteryOptimizationExcluded: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onRequestAccessibilityPermission: () -> Unit,
    onRequestWriteSettingsPermission: () -> Unit,
    onRequestNotificationPolicyPermission: () -> Unit,
    onRequestNotificationsPermission: () -> Unit,
    onRequestNotificationListenerPermission: () -> Unit,
    onRequestBatteryOptimizationExclusion: () -> Unit,
    bottomPadding: Dp = 0.dp
) {
    val overlayEnabled by viewModel.overlayEnabled.collectAsState()
    val a11yNoticeHidden by viewModel.a11yNoticeHidden.collectAsState()
    val a11yNoticeDismissed by viewModel.a11yNoticeDismissed.collectAsState()
    val context = LocalContext.current
    var batteryUsageExpanded by rememberSaveable { mutableStateOf(false) }
    var permissionsExpanded by rememberSaveable { mutableStateOf(false) }

    val backupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let { viewModel.exportBackup(it) }
    }
    val restoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let { viewModel.importBackup(it) }
    }

    val backupError by viewModel.backupError.collectAsState()
    LaunchedEffect(backupError) {
        backupError?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearBackupError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = Spacing.lg, end = Spacing.lg, top = Spacing.lg, bottom = Spacing.lg + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        SettingsCard(title = stringResource(R.string.settings_overlay_status_title)) {
            if (!hasOverlayPermission) {
                Text(
                    text = stringResource(R.string.settings_overlay_permission_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlassButton(onClick = onRequestOverlayPermission) {
                    Text(stringResource(R.string.settings_grant_permission_button))
                }
            } else {
                // Stack the button under the text in narrow windows so the status isn't squeezed.
                val compact = LocalConfiguration.current.screenWidthDp < COMPACT_WIDTH_DP
                val statusText: @Composable () -> Unit = {
                    Column {
                        Text(
                            text = if (overlayEnabled) stringResource(R.string.settings_overlay_status_running) else stringResource(R.string.settings_overlay_status_stopped),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = if (overlayEnabled) stringResource(R.string.settings_overlay_status_running_desc) else stringResource(R.string.settings_overlay_status_stopped_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                val toggleButton: @Composable () -> Unit = {
                    if (overlayEnabled) {
                        GlassOutlinedButton(
                            onClick = viewModel::stopOverlay,
                            contentColor = MaterialTheme.colorScheme.error
                        ) {
                            Icon(Icons.Filled.PowerSettingsNew, contentDescription = null)
                            Spacer(modifier = Modifier.padding(horizontal = Spacing.xs))
                            Text(stringResource(R.string.settings_stop_button))
                        }
                    } else {
                        GlassButton(onClick = viewModel::startOverlay) {
                            Icon(Icons.Filled.PowerSettingsNew, contentDescription = null)
                            Spacer(modifier = Modifier.padding(horizontal = Spacing.xs))
                            Text(stringResource(R.string.settings_start_button))
                        }
                    }
                }
                if (compact) {
                    statusText()
                    Spacer(modifier = Modifier.height(8.dp))
                    toggleButton()
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) { statusText() }
                        toggleButton()
                    }
                }
                if (!hasAccessibilityPermission && !a11yNoticeHidden && !a11yNoticeDismissed) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(start = Spacing.md, end = Spacing.md, top = Spacing.md, bottom = Spacing.xs)) {
                            Text(
                                text = stringResource(R.string.settings_a11y_notice_text),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val buttonGap = if (LocalGlassSurface.current) Spacing.sm else 0.dp
                            FlowRow(
                                modifier = Modifier.fillMaxWidth().padding(vertical = buttonGap),
                                verticalArrangement = Arrangement.spacedBy(buttonGap),
                                horizontalArrangement = Arrangement.spacedBy(buttonGap, Alignment.End)
                            ) {
                                GlassTextButton(
                                    onClick = viewModel::hideA11yNoticeForever,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                    // The control fill is made for neutral cards; this one is tinted.
                                    fill = Color.Transparent
                                ) {
                                    Text(stringResource(R.string.settings_a11y_notice_dont_show))
                                }
                                GlassTextButton(
                                    onClick = viewModel::dismissA11yNotice,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                    // The control fill is made for neutral cards; this one is tinted.
                                    fill = Color.Transparent
                                ) {
                                    Text(stringResource(R.string.settings_a11y_notice_understand))
                                }
                            }
                        }
                    }
                }
            }
        }

        SettingsCard(title = stringResource(R.string.settings_language_card_title)) {
            val appLanguageTag by viewModel.appLanguageTag.collectAsState()
            GradientDropdownField(
                icon = Icons.Filled.Language,
                selectedLabel = LANGUAGE_OPTIONS.firstOrNull { it.second == appLanguageTag }?.first
                    ?: stringResource(R.string.settings_language_system_default),
                options = LANGUAGE_OPTIONS,
                isSelected = { it == appLanguageTag },
                onSelect = { viewModel.setAppLanguage(it) }
            )
        }

        BehaviourCard(viewModel = viewModel)

        FloatingWindowsCard(viewModel = viewModel)

        MusicPanelSettingsCard(
            viewModel = viewModel,
            context = context,
            notificationAccessGranted = hasNotificationListenerPermission
        )

        SearchSettingsCard(viewModel = viewModel)

        SettingsCard(title = stringResource(R.string.settings_navbar_overlay_title)) {
            if (!hasAccessibilityPermission) {
                Text(
                    text = stringResource(R.string.settings_navbar_overlay_enable_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlassButton(
                    onClick = onRequestAccessibilityPermission,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.settings_enable_accessibility_button))
                }
            } else {
                Text(
                    text = stringResource(R.string.settings_navbar_overlay_active_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        ExpandableSection(
            title = stringResource(R.string.settings_permissions_card_title),
            expanded = permissionsExpanded,
            onToggle = { permissionsExpanded = !permissionsExpanded }
        ) {
            PermissionStatusRow(
                name = stringResource(R.string.settings_permission_overlay_name),
                description = stringResource(R.string.settings_permission_overlay_desc),
                granted = hasOverlayPermission,
                onClick = onRequestOverlayPermission
            )
            PermissionStatusRow(
                name = stringResource(R.string.settings_permission_accessibility_name),
                description = stringResource(R.string.settings_permission_accessibility_desc),
                granted = hasAccessibilityPermission,
                onClick = onRequestAccessibilityPermission
            )
            PermissionStatusRow(
                name = stringResource(R.string.settings_permission_write_settings_name),
                description = stringResource(R.string.settings_permission_write_settings_desc),
                granted = hasWriteSettingsPermission,
                onClick = onRequestWriteSettingsPermission
            )
            PermissionStatusRow(
                name = stringResource(R.string.settings_permission_dnd_name),
                description = stringResource(R.string.settings_permission_dnd_desc),
                granted = hasNotificationPolicyPermission,
                onClick = onRequestNotificationPolicyPermission
            )
            PermissionStatusRow(
                name = stringResource(R.string.settings_permission_notifications_name),
                description = stringResource(R.string.settings_permission_notifications_desc),
                granted = hasNotificationsPermission,
                onClick = onRequestNotificationsPermission
            )
            PermissionStatusRow(
                name = stringResource(R.string.settings_permission_notification_listener_name),
                description = stringResource(R.string.settings_permission_notification_listener_desc),
                granted = hasNotificationListenerPermission,
                onClick = onRequestNotificationListenerPermission
            )
            PermissionStatusRow(
                name = stringResource(R.string.settings_permission_battery_name),
                description = stringResource(R.string.settings_permission_battery_desc),
                granted = hasBatteryOptimizationExcluded,
                onClick = onRequestBatteryOptimizationExclusion
            )
        }

        ExpandableSection(
            title = stringResource(R.string.settings_battery_usage_section_title),
            expanded = batteryUsageExpanded,
            onToggle = { batteryUsageExpanded = !batteryUsageExpanded }
        ) {
            Text(
                text = stringResource(R.string.settings_battery_usage_intro),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            BatteryUsageDeviceSection(R.string.settings_battery_usage_samsung_title, R.string.settings_battery_usage_samsung_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_miui_title, R.string.settings_battery_usage_miui_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_oneplus_title, R.string.settings_battery_usage_oneplus_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_redmi_title, R.string.settings_battery_usage_redmi_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_oppo_title, R.string.settings_battery_usage_oppo_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_vivo_title, R.string.settings_battery_usage_vivo_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_realme_title, R.string.settings_battery_usage_realme_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_motorola_title, R.string.settings_battery_usage_motorola_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_pixel_title, R.string.settings_battery_usage_pixel_steps)
            BatteryUsageDeviceSection(R.string.settings_battery_usage_huawei_title, R.string.settings_battery_usage_huawei_steps, isLast = true)
        }

        SettingsCard(title = stringResource(R.string.settings_backup_restore_title)) {
            GlassOutlinedButton(
                onClick = { backupLauncher.launch("taskbar_backup.json") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.FileUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.settings_backup_button))
            }
            Spacer(modifier = Modifier.height(8.dp))
            GlassOutlinedButton(
                onClick = { restoreLauncher.launch(arrayOf("application/json", "*/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.FileDownload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.settings_restore_button))
            }
        }

        var showResetDialog by rememberSaveable { mutableStateOf(false) }
        SettingsCard(title = stringResource(R.string.settings_reset_card_title)) {
            GlassOutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth(),
                contentColor = MaterialTheme.colorScheme.error
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.settings_reset_button))
            }
        }
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                modifier = Modifier.dialogEdge(),
                title = { Text(stringResource(R.string.settings_reset_dialog_title)) },
                text = { Text(stringResource(R.string.settings_reset_dialog_message)) },
                confirmButton = {
                    GlassTextButton(onClick = {
                        viewModel.resetAllSettings()
                        showResetDialog = false
                    }) {
                        Text(stringResource(R.string.settings_reset_confirm_button), color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    GlassTextButton(onClick = { showResetDialog = false }) {
                        Text(stringResource(R.string.settings_reset_dialog_cancel_button))
                    }
                }
            )
        }

        ContactCard()
        AboutCard()
    }
}

@Composable
private fun ContactCard() {
    val context = LocalContext.current
    SettingsCard(title = stringResource(R.string.settings_contact_feedback_card_title)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:alkisstam@icloud.com"))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, R.string.settings_no_email_app_toast, Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .background(
                        Brush.horizontalGradient(
                            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                        ),
                        CircleShape
                    )
                    .glassGloss(CircleShape),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.onPrimary),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Icon(Icons.Filled.Email, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    stringResource(R.string.settings_contact_feedback_label),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledIconButton(
                onClick = { openUrl(context, "https://t.me/floatingdock") },
                modifier = Modifier.size(56.dp).glassGloss(CircleShape),
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = TelegramBlue, contentColor = Color.White)
            ) {
                Icon(
                    painterResource(R.drawable.ic_telegram),
                    contentDescription = stringResource(R.string.settings_telegram_content_description),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: Exception) {
        Toast.makeText(context, context.getString(R.string.settings_no_link_app_toast), Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun AboutCard() {
    val context = LocalContext.current
    val versionName = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    var showAboutWhatsNew by rememberSaveable { mutableStateOf(false) }
    val openLink = { url: String -> openUrl(context, url) }
    SettingsCard(title = stringResource(R.string.settings_about_card_title)) {
        Text(
            stringResource(R.string.settings_about_version, versionName),
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(12.dp))
        GlassOutlinedButton(onClick = { showAboutWhatsNew = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.NewReleases, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.whats_new_dialog_title))
        }
        Spacer(modifier = Modifier.height(8.dp))
        GlassOutlinedButton(
            onClick = { openLink("https://alkisstam.github.io/taskbarandroid/privacy-policy.html") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.PrivacyTip, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.settings_about_privacy))
        }
        Spacer(modifier = Modifier.height(8.dp))
        GlassOutlinedButton(
            onClick = { openLink("https://alkisstam.github.io/taskbarandroid/terms.html") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.Description, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.settings_about_terms))
        }
    }
    if (showAboutWhatsNew) {
        WhatsNewDialog(listOf(whatsNewReleases.maxBy { it.versionCode })) { showAboutWhatsNew = false }
    }
}

@Composable
internal fun BehaviourCard(viewModel: TaskbarViewModel) {
    val autoHideInFullscreen by viewModel.autoHideInFullscreen.collectAsState()
    val autoHideInLandscape by viewModel.autoHideInLandscape.collectAsState()
    val disableOnLockscreen by viewModel.disableOnLockscreen.collectAsState()
    val hapticFeedbackEnabled by viewModel.hapticFeedbackEnabled.collectAsState()
    val iconsPillAutoHide by viewModel.iconsPillAutoHide.collectAsState()
    val iconsPillCentered by viewModel.iconsPillCentered.collectAsState()

    SettingsCard(title = stringResource(R.string.settings_behaviour_card_title)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_pill_auto_hide_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_pill_auto_hide_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = iconsPillAutoHide,
                onCheckedChange = { viewModel.setIconsPillAutoHide(it) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_pill_centered_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_pill_centered_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = iconsPillCentered,
                onCheckedChange = { viewModel.setIconsPillCentered(it) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_autohide_fullscreen_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_autohide_fullscreen_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = autoHideInFullscreen,
                onCheckedChange = { viewModel.setAutoHideInFullscreen(it) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_autohide_landscape_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_autohide_landscape_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = autoHideInLandscape,
                onCheckedChange = { viewModel.setAutoHideInLandscape(it) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_disable_lockscreen_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_disable_lockscreen_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = disableOnLockscreen,
                onCheckedChange = { viewModel.setDisableOnLockscreen(it) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_vibrate_feedback_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_vibrate_feedback_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = hapticFeedbackEnabled,
                onCheckedChange = { viewModel.setHapticFeedbackEnabled(it) }
            )
        }
    }
}

@Composable
internal fun FloatingWindowsCard(viewModel: TaskbarViewModel) {
    val floatingWindowsEnabled by viewModel.floatingWindowsEnabled.collectAsState()
    val floatingOnTapDrawer by viewModel.floatingOnTapDrawer.collectAsState()
    val floatingOnTapDock by viewModel.floatingOnTapDock.collectAsState()

    SettingsCard(title = stringResource(R.string.settings_floating_windows_card_title)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_floating_windows_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_floating_windows_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = floatingWindowsEnabled,
                onCheckedChange = { viewModel.setFloatingWindowsEnabled(it) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_floating_on_tap_dock_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_floating_on_tap_dock_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = floatingOnTapDock,
                enabled = floatingWindowsEnabled,
                onCheckedChange = { viewModel.setFloatingOnTapDock(it) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_floating_on_tap_drawer_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_floating_on_tap_drawer_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = floatingOnTapDrawer,
                enabled = floatingWindowsEnabled,
                onCheckedChange = { viewModel.setFloatingOnTapDrawer(it) }
            )
        }
        Text(
            stringResource(R.string.settings_floating_windows_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun MusicPanelSettingsCard(
    viewModel: TaskbarViewModel,
    context: android.content.Context,
    notificationAccessGranted: Boolean
) {
    val musicPanelEnabled by viewModel.musicPanelEnabled.collectAsState()
    val alwaysShowMusicPanel by viewModel.alwaysShowMusicPanel.collectAsState()
    val musicIconHidden by viewModel.musicIconHidden.collectAsState()

    SettingsCard(title = stringResource(R.string.settings_music_panel_title)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_show_music_panel_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_show_music_panel_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = musicPanelEnabled,
                onCheckedChange = { viewModel.setMusicPanelEnabled(it) }
            )
        }
        if (musicPanelEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                    Text(stringResource(R.string.settings_always_show_panel_title), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        stringResource(R.string.settings_always_show_panel_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GlassSwitch(
                    checked = alwaysShowMusicPanel,
                    onCheckedChange = { viewModel.setAlwaysShowMusicPanel(it) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                    Text(stringResource(R.string.settings_hide_music_icon_title), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        stringResource(R.string.settings_hide_music_icon_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GlassSwitch(
                    checked = musicIconHidden,
                    onCheckedChange = { viewModel.setMusicIconHidden(it) }
                )
            }
        }
        if (!notificationAccessGranted) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.settings_music_panel_notification_required_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            GlassOutlinedButton(
                onClick = {
                    try {
                        context.startActivity(
                            android.content.Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    } catch (e: Exception) {
                        Toast.makeText(context, context.getString(R.string.settings_couldnt_open_settings_toast), Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.settings_grant_notification_access_button))
            }
        }
    }
}

@Composable
internal fun SearchSettingsCard(viewModel: TaskbarViewModel) {
    val fuzzySearchEnabled by viewModel.fuzzySearchEnabled.collectAsState()
    val showRecentApps by viewModel.showRecentApps.collectAsState()
    SettingsCard(title = stringResource(R.string.settings_search_card_title)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_fuzzy_search_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_fuzzy_search_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = fuzzySearchEnabled,
                onCheckedChange = { viewModel.setFuzzySearchEnabled(it) }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_show_recent_apps_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_show_recent_apps_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = showRecentApps,
                onCheckedChange = { viewModel.setShowRecentApps(it) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PinnedAppsTab(viewModel: TaskbarViewModel, bottomPadding: Dp = 0.dp) {
    val pinnedApps by viewModel.pinnedApps.collectAsState()
    val allApps by viewModel.allApps.collectAsState()
    val hiddenApps by viewModel.hiddenAppsInfo.collectAsState()
    val appGroups by viewModel.appGroupsResolved.collectAsState()
    val taskbarSettings by viewModel.taskbarSettings.collectAsState()
    val iconShape = taskbarSettings.iconShape.toComposeShape()
    val appGridColumns by viewModel.appGridColumns.collectAsState()
    val appGridIconSize by viewModel.appGridIconSize.collectAsState()
    val showRecentAppsRow by viewModel.showRecentAppsRow.collectAsState()
    var showHideAppPicker by rememberSaveable { mutableStateOf(false) }
    var editingGroupId by rememberSaveable { mutableStateOf<String?>(null) }
    val defaultGroupName = stringResource(R.string.app_group_default_name, appGroups.size + 1)
    val editingGroup = editingGroupId?.let { id ->
        appGroups.firstOrNull { it.first.id == id }?.first ?: AppGroup(id, defaultGroupName, "folder", emptyList())
    }

    editingGroup?.let { group ->
        AppGroupDialog(
            initial = group,
            isNew = appGroups.none { it.first.id == group.id },
            allApps = allApps,
            iconShape = iconShape,
            onSave = {
                viewModel.saveAppGroup(it)
                editingGroupId = null
            },
            onDelete = {
                viewModel.deleteAppGroup(group.id)
                editingGroupId = null
            },
            onDismiss = { editingGroupId = null }
        )
    }

    if (showHideAppPicker) {
        AppPickerDialog(
            title = stringResource(R.string.settings_hide_apps_dialog_title),
            apps = allApps,
            selected = emptySet(),
            iconShape = iconShape,
            onToggle = { viewModel.hideApp(it) },
            onDismiss = { showHideAppPicker = false }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, top = Spacing.lg, bottom = Spacing.lg + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_pinned_apps_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            PinnedAppsReorderCard(
                viewModel = viewModel,
                pinnedApps = pinnedApps,
                iconShape = iconShape
            )
        }
        items(appGroups, key = { it.first.id }) { (group, apps) ->
            AppGroupPreview(
                group = group,
                apps = apps,
                settings = taskbarSettings,
                iconShape = iconShape,
                onClick = { editingGroupId = group.id }
            )
        }
        if (appGroups.size < MAX_APP_GROUPS) {
            item(key = "add_panel") {
                GlassOutlinedButton(
                    onClick = {
                        editingGroupId = java.util.UUID.randomUUID().toString()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.app_group_add_button))
                }
            }
        }
        item {
            SettingsCard(title = stringResource(R.string.settings_hidden_apps_title, hiddenApps.size)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    contentPadding = PaddingValues(vertical = Spacing.xs)
                ) {
                    item {
                        AddAppTile(onClick = { showHideAppPicker = true })
                    }
                    items(hiddenApps, key = { it.packageName }) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            Box {
                                AppIconImage(
                                    icon = app.icon,
                                    contentDescription = app.label,
                                    shape = iconShape,
                                    modifier = Modifier.size(48.dp)
                                )
                                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) { Surface(
                                    onClick = { viewModel.unhideApp(app.packageName) },
                                    modifier = Modifier.align(Alignment.TopEnd).size(16.dp).glassGloss(CircleShape),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondary
                                ) { Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = stringResource(R.string.settings_unhide_content_description),
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.size(10.dp)
                                    )
                                } } }
                            }
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.width(48.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
        item {
            SettingsCard(title = stringResource(R.string.settings_recent_apps_title)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                        Text(stringResource(R.string.settings_show_recent_apps_panel_title), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.settings_show_recent_apps_panel_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    GlassSwitch(
                        checked = showRecentAppsRow,
                        onCheckedChange = { viewModel.setShowRecentAppsRow(it) }
                    )
                }
            }
        }
        item {
            AppOrderCard(viewModel = viewModel)
        }
        item {
            AppGridCard(viewModel = viewModel, appGridColumns = appGridColumns, appGridIconSize = appGridIconSize)
        }
        item {
            SettingsCard(title = stringResource(R.string.app_menu)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                        Text(stringResource(R.string.settings_hide_app_menu_title), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.settings_hide_app_menu_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    GlassSwitch(
                        checked = taskbarSettings.hideAppMenuButton,
                        onCheckedChange = { viewModel.saveTaskbarSettings(taskbarSettings.copy(hideAppMenuButton = it)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AddAppTile(onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        FilledTonalIconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp).glassGloss(CircleShape),
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.settings_add_app_content_description)
            )
        }
        Text(
            text = stringResource(R.string.settings_add_label),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            modifier = Modifier.widthIn(min = 48.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// Inline picker for the overlay quick settings panel, where a Dialog has no window token.
@Composable
internal fun PinnedAppsReorderCard(
    viewModel: TaskbarViewModel,
    pinnedApps: List<AppInfo>,
    iconShape: Shape,
    inlinePicker: Boolean = false
) {
    val allApps by viewModel.allApps.collectAsState()
    val pinnedPackages = remember(pinnedApps) { pinnedApps.map { it.packageName }.toSet() }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val onToggle: (String) -> Unit = { pkg ->
        if (pkg in pinnedPackages) viewModel.unpinApp(pkg) else viewModel.pinApp(pkg)
    }
    SettingsCard(title = stringResource(R.string.settings_pinned_apps_title, pinnedApps.size)) {
        ReorderableAppRow(
            apps = pinnedApps,
            iconShape = iconShape,
            onAdd = { showPicker = !showPicker },
            onRemove = { viewModel.unpinApp(it) },
            onReorder = { viewModel.reorderPinnedApps(it) }
        )
        if (showPicker) {
            if (inlinePicker) {
                AppPickerGrid(apps = allApps, selected = pinnedPackages, iconShape = iconShape, showSearch = false, onToggle = onToggle)
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    GlassTextButton(onClick = { showPicker = false }) {
                        Text(stringResource(R.string.settings_hide_apps_done_button))
                    }
                }
            } else {
                AppPickerDialog(
                    title = stringResource(R.string.settings_choose_apps_dialog_title),
                    apps = allApps,
                    selected = pinnedPackages,
                    iconShape = iconShape,
                    onToggle = onToggle,
                    onDismiss = { showPicker = false }
                )
            }
        }
    }
}

// Settings-side look-alike of the overlay AppGroupPanel; the real one needs overlay gestures and blur.
@Composable
private fun AppGroupPreview(
    group: AppGroup,
    apps: List<AppInfo>,
    settings: TaskbarSettings,
    iconShape: Shape,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.alpha(if (group.enabled) 1f else 0.5f),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = group.name,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = Spacing.xs)
        )
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(settings.cornerRadiusDp.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .height(settings.dockHeightDp.dp)
                .glassGloss(RoundedCornerShape(settings.cornerRadiusDp.dp))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!group.hideIcon) Box(
                    modifier = Modifier
                        .padding(start = Spacing.sm)
                        .size(settings.pinnedIconSizeDp.dp)
                        .clip(PolygonShape(CookiePolygon))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = appGroupIcon(group.iconKey),
                        contentDescription = group.name,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                if (apps.isEmpty()) {
                    Text(
                        text = stringResource(R.string.app_group_preview_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = Spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(settings.pinnedIconPaddingDp.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        apps.forEach { app ->
                            AppIconImage(
                                icon = app.icon,
                                contentDescription = app.label,
                                shape = iconShape,
                                modifier = Modifier.size(settings.pinnedIconSizeDp.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private const val COMPACT_WIDTH_DP = 360

private val AppGroupSaver = listSaver<AppGroup, Any>(
    save = { listOf(it.id, it.name, it.iconKey, ArrayList(it.packages), it.enabled, it.hideIcon) },
    restore = { AppGroup(it[0] as String, it[1] as String, it[2] as String, (it[3] as List<*>).map { p -> p as String }, it[4] as Boolean, it[5] as Boolean) }
)

@Composable
private fun AppGroupDialog(
    initial: AppGroup,
    isNew: Boolean,
    allApps: List<AppInfo>,
    iconShape: Shape,
    onSave: (AppGroup) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    if (!lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) return
    var draft by rememberSaveable(initial.id, stateSaver = AppGroupSaver) { mutableStateOf(initial) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var showIcons by rememberSaveable { mutableStateOf(false) }
    val appsByPackage = remember(allApps) { allApps.associateBy { it.packageName } }
    val draftApps = remember(draft.packages, appsByPackage) { draft.packages.mapNotNull { appsByPackage[it] } }

    if (showPicker) {
        AppPickerDialog(
            title = stringResource(R.string.settings_choose_apps_dialog_title),
            apps = allApps,
            selected = draft.packages.toSet(),
            iconShape = iconShape,
            onToggle = { pkg ->
                draft = draft.copy(packages = if (pkg in draft.packages) draft.packages - pkg else draft.packages + pkg)
            },
            onDismiss = { showPicker = false }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.dialogEdge(),
        title = {
            Text(stringResource(if (isNew) R.string.app_group_dialog_new_title else R.string.app_group_dialog_edit_title))
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                ) {
                    FilledTonalIconButton(
                        onClick = { showIcons = !showIcons },
                        modifier = Modifier.size(48.dp).glassGloss(CircleShape),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = appGroupIcon(draft.iconKey),
                            contentDescription = stringResource(R.string.app_group_choose_icon)
                        )
                    }
                    val focusManager = LocalFocusManager.current
                    val interactionSource = remember { MutableInteractionSource() }
                    BasicTextField(
                        value = draft.name,
                        onValueChange = { draft = draft.copy(name = it) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        interactionSource = interactionSource,
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) { innerTextField ->
                        OutlinedTextFieldDefaults.DecorationBox(
                            value = draft.name,
                            innerTextField = innerTextField,
                            enabled = true,
                            singleLine = true,
                            visualTransformation = VisualTransformation.None,
                            interactionSource = interactionSource,
                            contentPadding = PaddingValues(horizontal = Spacing.lg, vertical = Spacing.sm),
                            container = {
                                OutlinedTextFieldDefaults.Container(
                                    enabled = true,
                                    isError = false,
                                    interactionSource = interactionSource,
                                    colors = OutlinedTextFieldDefaults.colors(),
                                    shape = CircleShape
                                )
                            }
                        )
                    }
                }
                if (showIcons) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        AppGroupIcons.chunked(6).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                                row.forEach { (key, icon) ->
                                    val selected = key == draft.iconKey
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primary
                                                else glassFill(MaterialTheme.colorScheme.surfaceVariant)
                                            )
                                            .glassGloss(CircleShape)
                                            .clickable(interactionSource = null, indication = ripple(focusRingShape = CircleShape)) {
                                                draft = draft.copy(iconKey = key)
                                                showIcons = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = key,
                                            tint = if (selected) MaterialTheme.colorScheme.onPrimary
                                                   else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.app_group_enabled_label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    GlassSwitch(
                        checked = draft.enabled,
                        onCheckedChange = { draft = draft.copy(enabled = it) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                        Text(stringResource(R.string.panel_hide_icon_title), style = MaterialTheme.typography.bodyLarge)
                        Text(
                            stringResource(R.string.panel_hide_icon_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    GlassSwitch(
                        checked = draft.hideIcon,
                        onCheckedChange = { draft = draft.copy(hideIcon = it) }
                    )
                }
                ReorderableAppRow(
                    apps = draftApps,
                    iconShape = iconShape,
                    onAdd = { showPicker = true },
                    onRemove = { pkg -> draft = draft.copy(packages = draft.packages - pkg) },
                    onReorder = { draft = draft.copy(packages = it.distinct()) }
                )
                if (!isNew) {
                    GlassTextButton(onClick = onDelete) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.app_group_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            GlassTextButton(onClick = { onSave(draft) }) { Text(stringResource(R.string.app_group_dialog_save)) }
        },
        dismissButton = {
            GlassTextButton(onClick = onDismiss) { Text(stringResource(R.string.app_group_dialog_cancel)) }
        }
    )
}

@Composable
private fun ReorderableAppRow(
    apps: List<AppInfo>,
    iconShape: Shape,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit,
    onReorder: (List<String>) -> Unit
) {
    val lazyListState = rememberLazyListState()
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val hapticEnabled = LocalHapticEnabled.current
    // Local working copy during a drag: persisting per-swap races the async
    // DataStore save and can store a stale intermediate order.
    var localApps by remember(apps) { mutableStateOf(apps) }
    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
        // Keyed lookup: the add tile shifts LazyRow indices by one.
        localApps = localApps.toMutableList().apply {
            val fromIndex = indexOfFirst { it.packageName == from.key }
            val toIndex = indexOfFirst { it.packageName == to.key }
            if (fromIndex >= 0 && toIndex >= 0) add(toIndex, removeAt(fromIndex))
        }
    }
    LazyRow(
        state = lazyListState,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        contentPadding = PaddingValues(vertical = Spacing.xs)
    ) {
        item(key = "add") {
            AddAppTile(onClick = onAdd)
        }
        items(localApps, key = { it.packageName }) { app ->
            ReorderableItem(reorderableState, key = app.packageName) { isDragging ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                    modifier = Modifier
                        .longPressDraggableHandle(
                            onDragStarted = {
                                if (hapticEnabled) haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            },
                            onDragStopped = {
                                onReorder(localApps.map { it.packageName })
                            }
                        )
                ) {
                    Box {
                        AppIconImage(
                            icon = app.icon,
                            contentDescription = app.label,
                            shape = iconShape,
                            modifier = Modifier
                                .size(48.dp)
                                .then(
                                    if (isDragging) Modifier.background(
                                        MaterialTheme.colorScheme.primaryContainer,
                                        iconShape
                                    ) else Modifier
                                )
                        )
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) { Surface(
                            onClick = { onRemove(app.packageName) },
                            modifier = Modifier.align(Alignment.TopEnd).size(16.dp).glassGloss(CircleShape),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.error
                        ) { Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.settings_pinned_app_unpin_content_description),
                                tint = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.size(10.dp)
                            )
                        } } }
                    }
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.width(48.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
internal fun AppOrderCard(viewModel: TaskbarViewModel) {
    SettingsCard(title = stringResource(R.string.settings_app_order_title)) {
        Text(
            text = stringResource(R.string.settings_app_order_sort_by),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val appSortOrder by viewModel.appSortOrder.collectAsState()
        val options = listOf(
            stringResource(R.string.settings_app_order_name) to AppSortOrder.NAME,
            stringResource(R.string.settings_app_order_install) to AppSortOrder.INSTALL_TIME,
            stringResource(R.string.settings_app_order_usage) to AppSortOrder.USAGE
        )
        GradientDropdownField(
            icon = Icons.Filled.SortByAlpha,
            selectedLabel = options.first { it.second == appSortOrder }.first,
            options = options,
            optionIcon = { Icon(when (it) {
                AppSortOrder.NAME -> Icons.Filled.SortByAlpha
                AppSortOrder.INSTALL_TIME -> Icons.Filled.InstallMobile
                AppSortOrder.USAGE -> Icons.Filled.Insights
            }, contentDescription = null, modifier = Modifier.size(ToggleButtonDefaults.IconSize)) },
            isSelected = { it == appSortOrder },
            onSelect = { viewModel.setAppSortOrder(it) }
        )
    }
}

@Composable
internal fun AppGridCard(viewModel: TaskbarViewModel, appGridColumns: Int, appGridIconSize: Float) {
    SettingsCard(title = stringResource(R.string.settings_app_grid_title)) {
        Column {
            SettingsSlider(
                label = stringResource(R.string.settings_app_grid_columns_label),
                value = appGridColumns.toFloat(),
                valueRange = 3f..6f,
                unit = "",
                step = 1f,
                sliderSteps = 2,
                displayTransform = { "${it.toInt()}" },
                onValueChange = { viewModel.setAppGridColumns(it.roundToInt()) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            SettingsSlider(
                label = stringResource(R.string.settings_app_grid_icon_size_label),
                value = appGridIconSize,
                valueRange = 32f..120f,
                unit = "dp",
                step = 1f,
                onValueChange = { viewModel.setAppGridIconSize(it) }
            )
        }
    }
}

@Composable
internal fun AllAppGridItem(
    app: AppInfo,
    isPinned: Boolean,
    iconShape: Shape = RectangleShape,
    onTogglePin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Box {
            AppIconImage(
                icon = app.icon,
                contentDescription = app.label,
                shape = iconShape,
                modifier = Modifier.size(52.dp)
            )
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) { Surface(
                onClick = onTogglePin,
                modifier = Modifier.align(Alignment.BottomEnd).size(20.dp).glassGloss(MaterialTheme.shapes.extraSmall),
                shape = MaterialTheme.shapes.extraSmall,
                color = if (isPinned) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
            ) { Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPinned) Icons.Filled.Check else Icons.Filled.Add,
                    contentDescription = if (isPinned) stringResource(R.string.settings_all_apps_unpin_content_description) else stringResource(R.string.settings_all_apps_pin_content_description),
                    tint = if (isPinned) MaterialTheme.colorScheme.onPrimary
                           else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            } } }
        }
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AppPickerDialog(
    title: String,
    apps: List<AppInfo>,
    selected: Set<String>,
    iconShape: Shape = RectangleShape,
    onToggle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // Compose defers Dialog.show() a frame; if the activity is finishing or
    // being recreated by then, addView hits a dead window token (BadTokenException).
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    if (!lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) return
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.dialogEdge(),
        title = { Text(title) },
        text = { AppPickerGrid(apps = apps, selected = selected, iconShape = iconShape, showSearch = true, onToggle = onToggle) },
        confirmButton = { GlassTextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_hide_apps_done_button)) } }
    )
}

@Composable
private fun AppPickerGrid(
    apps: List<AppInfo>,
    selected: Set<String>,
    iconShape: Shape,
    showSearch: Boolean,
    onToggle: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter { it.label.contains(query, ignoreCase = true) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        if (showSearch) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.settings_hide_apps_search_placeholder)) },
                singleLine = true
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.height(340.dp),
            contentPadding = PaddingValues(Spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            verticalArrangement = Arrangement.spacedBy(Spacing.xs)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                Column(
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .clickable(interactionSource = null, indication = ripple(focusRingShape = MaterialTheme.shapes.small)) { onToggle(app.packageName) }
                        .padding(vertical = Spacing.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Box {
                        AppIconImage(
                            icon = app.icon,
                            contentDescription = app.label,
                            shape = iconShape,
                            modifier = Modifier.size(52.dp)
                        )
                        if (app.packageName in selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(20.dp)
                                    .background(MaterialTheme.colorScheme.primary, MaterialTheme.shapes.extraSmall),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
internal fun QuickControlsToggleCard(viewModel: TaskbarViewModel) {
    val quickControlsEnabled by viewModel.quickControlsEnabled.collectAsState()
    val taskbarSettings by viewModel.taskbarSettings.collectAsState()
    val quickSettingsPanelEnabled by viewModel.quickSettingsPanelEnabled.collectAsState()
    val pinDockControlEnabled by viewModel.pinDockControlEnabled.collectAsState()
    val quickControlsIconHidden by viewModel.quickControlsIconHidden.collectAsState()
    val quickControlsPanelIconHidden by viewModel.quickControlsPanelIconHidden.collectAsState()

    SettingsCard(title = stringResource(R.string.settings_quick_controls_title)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_enable_quick_controls_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_enable_quick_controls_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = quickControlsEnabled,
                onCheckedChange = { viewModel.setQuickControlsEnabled(it) }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (quickControlsEnabled) 1f else 0.38f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.settings_show_control_labels_title), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            GlassSwitch(
                checked = taskbarSettings.showControlLabels,
                onCheckedChange = { viewModel.saveTaskbarSettings(taskbarSettings.copy(showControlLabels = it)) },
                enabled = quickControlsEnabled
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (quickControlsEnabled) 1f else 0.38f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_keep_controls_expanded_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_keep_controls_expanded_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = taskbarSettings.keepDockExpanded,
                onCheckedChange = { viewModel.saveTaskbarSettings(taskbarSettings.copy(keepDockExpanded = it)) },
                enabled = quickControlsEnabled
            )
        }
        if (taskbarSettings.keepDockExpanded) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (quickControlsEnabled) 1f else 0.38f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                    Text(stringResource(R.string.settings_hide_quick_controls_icon_title), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        stringResource(R.string.settings_hide_quick_controls_icon_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                GlassSwitch(
                    checked = quickControlsIconHidden,
                    onCheckedChange = { viewModel.setQuickControlsIconHidden(it) },
                    enabled = quickControlsEnabled
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (quickControlsEnabled) 1f else 0.38f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.panel_hide_icon_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.panel_hide_icon_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = quickControlsPanelIconHidden,
                onCheckedChange = { viewModel.setQuickControlsPanelIconHidden(it) },
                enabled = quickControlsEnabled
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (quickControlsEnabled) 1f else 0.38f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_enable_quick_settings_panel_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_enable_quick_settings_panel_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = quickSettingsPanelEnabled,
                onCheckedChange = { viewModel.setQuickSettingsPanelEnabled(it) },
                enabled = quickControlsEnabled
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
                Text(stringResource(R.string.settings_enable_pin_dock_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                    stringResource(R.string.settings_enable_pin_dock_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassSwitch(
                checked = pinDockControlEnabled,
                onCheckedChange = { viewModel.setPinDockControlEnabled(it) }
            )
        }
    }
}

@Composable
private fun ControlsTab(viewModel: TaskbarViewModel, bottomPadding: Dp = 0.dp) {
    val quickControlsEnabled by viewModel.quickControlsEnabled.collectAsState()
    val taskbarSettings by viewModel.taskbarSettings.collectAsState()
    val controlsOrder by viewModel.controlsOrder.collectAsState()
    val controlsDisabledIds by viewModel.controlsDisabledIds.collectAsState()

    val torchLabel = stringResource(R.string.settings_control_torch)
    val ringerLabel = stringResource(R.string.settings_control_ringer)
    val rotateLabel = stringResource(R.string.settings_control_rotate)
    val brightnessLabel = stringResource(R.string.settings_control_brightness)
    val dndLabel = stringResource(R.string.settings_control_dnd)
    val qrLabel = stringResource(R.string.settings_control_qr)
    val powerLabel = stringResource(R.string.settings_control_power)
    val volumeLabel = stringResource(R.string.settings_control_volume)
    val screenshotLabel = stringResource(R.string.settings_control_screenshot)
    val lockLabel = stringResource(R.string.settings_control_lock)
    val caffeineLabel = stringResource(R.string.settings_control_caffeine)
    val clipboardLabel = stringResource(R.string.settings_control_clipboard)
    val notesLabel = stringResource(R.string.settings_control_notes)
    val calculatorLabel = stringResource(R.string.settings_control_calculator)
    val wifiLabel = stringResource(R.string.settings_control_wifi)
    val bluetoothLabel = stringResource(R.string.settings_control_bluetooth)
    val shareLabel = stringResource(R.string.settings_control_share)
    val notifHistoryLabel = stringResource(R.string.settings_control_notifications)
    val controlMeta = remember(
        torchLabel, ringerLabel, rotateLabel, brightnessLabel, dndLabel, qrLabel, powerLabel,
        volumeLabel, screenshotLabel, lockLabel, caffeineLabel, clipboardLabel, notesLabel,
        calculatorLabel, wifiLabel, bluetoothLabel, shareLabel, notifHistoryLabel
    ) {
        listOf(
            Triple("torch",             torchLabel,      Icons.Filled.FlashlightOn),
            Triple("ringer",            ringerLabel,     Icons.AutoMirrored.Filled.VolumeUp),
            Triple("rotate",            rotateLabel,     Icons.Filled.ScreenRotationAlt),
            Triple("brightness_slider", brightnessLabel, Icons.Filled.BrightnessMedium),
            Triple("dnd",               dndLabel,        Icons.Filled.DoNotDisturbOff),
            Triple("qr",                qrLabel,         Icons.Filled.QrCodeScanner),
            Triple("power",             powerLabel,      Icons.Filled.PowerSettingsNew),
            Triple("volume",            volumeLabel,     Icons.Filled.Tune),
            Triple("screenshot",        screenshotLabel, Icons.Filled.PhotoCamera),
            Triple("lockscreen",        lockLabel,       Icons.Filled.Lock),
            Triple("caffeine",          caffeineLabel,   Icons.Filled.FreeBreakfast),
            Triple("clipboard",         clipboardLabel,  Icons.Filled.ContentPaste),
            Triple("notes",             notesLabel,      Icons.Filled.EditNote),
            Triple("calculator",        calculatorLabel, Icons.Filled.Calculate),
            Triple("wifi",              wifiLabel,       Icons.Filled.Wifi),
            Triple("bluetooth",         bluetoothLabel,  Icons.Filled.Bluetooth),
            Triple("share",             shareLabel,      Icons.Filled.Share),
            Triple("notif_history",     notifHistoryLabel, Icons.Filled.Notifications)
        )
    }
    val metaMap = remember(controlMeta) { controlMeta.associateBy { it.first } }

    val activeIds = remember(controlsOrder, controlsDisabledIds) {
        controlsOrder.filter { it !in controlsDisabledIds }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Spacing.lg, end = Spacing.lg, top = Spacing.lg, bottom = Spacing.lg + bottomPadding),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        item {
            QuickControlsToggleCard(viewModel = viewModel)
        }

        item {
            SettingsCard(
                title = stringResource(R.string.settings_active_controls_title),
                modifier = Modifier.alpha(if (quickControlsEnabled) 1f else 0.38f)
            ) {
                if (activeIds.isEmpty()) {
                    Text(
                        stringResource(R.string.settings_no_controls_enabled_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        stringResource(R.string.settings_active_controls_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val lazyListState = rememberLazyListState()
                    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
                    val hapticEnabled = LocalHapticEnabled.current
                    var localActiveIds by remember(activeIds) { mutableStateOf(activeIds) }
                    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
                        localActiveIds = localActiveIds.toMutableList().apply {
                            if (from.index in indices && to.index in indices) add(to.index, removeAt(from.index))
                        }
                    }
                    LazyRow(
                        state = lazyListState,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        contentPadding = PaddingValues(vertical = Spacing.xs)
                    ) {
                        items(localActiveIds, key = { it }) { id ->
                            ReorderableItem(reorderableState, key = id) { isDragging ->
                                val meta = metaMap[id] ?: return@ReorderableItem
                                ActiveControlItem(
                                    label = meta.second,
                                    icon = meta.third,
                                    isDragging = isDragging,
                                    modifier = Modifier.longPressDraggableHandle(
                                        onDragStarted = {
                                            if (hapticEnabled) haptic.performHapticFeedback(
                                                androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                                            )
                                        },
                                        onDragStopped = {
                                            viewModel.saveControlsOrder(
                                                localActiveIds + controlsOrder.filter { it in controlsDisabledIds }
                                            )
                                        }
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            SettingsCard(
                title = stringResource(R.string.settings_all_controls_title),
                modifier = Modifier.alpha(if (quickControlsEnabled) 1f else 0.38f)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.height(260.dp),
                    contentPadding = PaddingValues(Spacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    items(controlMeta, key = { it.first }) { meta ->
                        val (id, label, icon) = meta
                        ControlGridItem(
                            label = label,
                            icon = icon,
                            isEnabled = id !in controlsDisabledIds,
                            isInteractive = quickControlsEnabled,
                            onToggle = {
                                val newDisabled = controlsDisabledIds.toMutableSet()
                                if (id !in controlsDisabledIds) {
                                    newDisabled.add(id)
                                } else {
                                    newDisabled.remove(id)
                                    if (id !in controlsOrder) {
                                        viewModel.saveControlsOrder(controlsOrder + id)
                                    }
                                }
                                viewModel.saveControlsDisabledIds(newDisabled)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveControlItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isDragging: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(
                    if (isDragging) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.primaryContainer,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(60.dp)
        )
    }
}

@Composable
private fun ControlGridItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isEnabled: Boolean,
    isInteractive: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = Spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.xs)
    ) {
        Box {
            val toggleColors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                containerColor = glassFill(MaterialTheme.colorScheme.surfaceVariant),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            FilledTonalIconToggleButton(
                checked = isEnabled,
                onCheckedChange = { onToggle() },
                enabled = isInteractive,
                modifier = Modifier.size(52.dp).glassGloss(CircleShape),
                shape = CircleShape,
                // Non-interactive tiles are a read-only preview, not a disabled control.
                colors = toggleColors.copy(
                    disabledContainerColor = if (isEnabled) toggleColors.checkedContainerColor else toggleColors.containerColor,
                    disabledContentColor = if (isEnabled) toggleColors.checkedContentColor else toggleColors.contentColor
                )
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
                    .background(
                        color = if (isEnabled) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                        shape = MaterialTheme.shapes.extraSmall
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isEnabled) Icons.Filled.Check else Icons.Filled.Add,
                    contentDescription = null,
                    tint = if (isEnabled) MaterialTheme.colorScheme.onPrimary
                           else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PermissionStatusRow(
    name: String,
    description: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(interactionSource = null, indication = ripple(focusRingShape = MaterialTheme.shapes.small), onClick = onClick)
            .padding(vertical = Spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = Spacing.sm)) {
            Text(name, style = MaterialTheme.typography.bodyLarge)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = if (granted) Icons.Filled.Check else Icons.Filled.Close,
            contentDescription = if (granted) stringResource(R.string.settings_permission_granted_content_description) else stringResource(R.string.settings_permission_not_granted_content_description),
            tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
    }
}

@Composable
private fun BatteryUsageDeviceSection(titleRes: Int, stepsRes: Int, isLast: Boolean = false) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary
    )
    Text(
        text = stringResource(stepsRes),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    if (!isLast) {
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
internal fun SettingsCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = glassRim()
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

