package com.alkisstam.taskbar.viewmodel

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.compose.ui.unit.IntRect
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.data.AppGroup
import com.alkisstam.taskbar.data.AppInfo
import com.alkisstam.taskbar.data.AppRepository
import com.alkisstam.taskbar.data.AppSortOrder
import com.alkisstam.taskbar.data.DARK_TINT_PRESETS
import com.alkisstam.taskbar.data.LIGHT_TINT_PRESETS
import com.alkisstam.taskbar.data.IconPackInfo
import com.alkisstam.taskbar.data.IconPackRepository
import com.alkisstam.taskbar.data.PillSettings
import com.alkisstam.taskbar.data.PreferencesRepository
import com.alkisstam.taskbar.data.TaskbarSettings
import com.alkisstam.taskbar.data.ThemeMode
import com.alkisstam.taskbar.service.OverlayService
import com.alkisstam.taskbar.service.TaskBarAccessibilityService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskbarViewModel @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val appRepository: AppRepository,
    private val prefsRepository: PreferencesRepository,
    private val iconPackRepository: IconPackRepository
) : ViewModel() {

    val allApps: StateFlow<List<AppInfo>> = combine(
        appRepository.apps,
        prefsRepository.hiddenApps
    ) { apps, hidden ->
        apps.filter { it.packageName !in hidden }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val installedApps: StateFlow<List<AppInfo>> = appRepository.apps

    val hiddenAppsInfo: StateFlow<List<AppInfo>> = combine(
        prefsRepository.hiddenApps,
        appRepository.apps
    ) { hidden, apps ->
        val appMap = apps.associateBy { it.packageName }
        hidden.mapNotNull { pkg -> appMap[pkg] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pinnedApps: StateFlow<List<AppInfo>> = combine(
        prefsRepository.pinnedApps,
        appRepository.apps
    ) { pinnedPackages, apps ->
        val appMap = apps.associateBy { it.packageName }
        pinnedPackages.mapNotNull { pkg -> appMap[pkg] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeMode: StateFlow<ThemeMode> = prefsRepository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val overlayEnabled: StateFlow<Boolean> = prefsRepository.overlayEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val appLanguageTag: StateFlow<String> = prefsRepository.appLanguageTag
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val pillSettings: StateFlow<PillSettings> = prefsRepository.pillSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PillSettings())

    val taskbarSettings: StateFlow<TaskbarSettings> = prefsRepository.taskbarSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TaskbarSettings())

    val autoHideInFullscreen: StateFlow<Boolean> = prefsRepository.autoHideInFullscreen
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val autoHideInLandscape: StateFlow<Boolean> = prefsRepository.autoHideInLandscape
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val pinDockControlEnabled: StateFlow<Boolean> = prefsRepository.pinDockControlEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    // Starts hidden so the notice doesn't flash before DataStore loads for users who opted out.
    val a11yNoticeHidden: StateFlow<Boolean> = prefsRepository.a11yNoticeHidden
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    fun hideA11yNoticeForever() {
        viewModelScope.launch { prefsRepository.setA11yNoticeHidden() }
    }

    fun setPinDockControlEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setPinDockControlEnabled(enabled) }
    }

    // Pinned: the dock stays shown and only its own bounds take touches. Gated on the tile being
    // available, else a pinned dock could never be unpinned.
    val isDockPinned: StateFlow<Boolean> = combine(
        prefsRepository.dockPinned, pinDockControlEnabled
    ) { pinned, tileEnabled -> pinned && tileEnabled }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun toggleDockPinned() {
        val pinned = !isDockPinned.value
        viewModelScope.launch { prefsRepository.setDockPinned(pinned) }
    }

    val disableOnLockscreen: StateFlow<Boolean> = prefsRepository.disableOnLockscreen
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val quickControlsEnabled: StateFlow<Boolean> = prefsRepository.quickControlsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val quickSettingsPanelEnabled: StateFlow<Boolean> = prefsRepository.quickSettingsPanelEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val controlsOrder: StateFlow<List<String>> = prefsRepository.controlsOrder
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PreferencesRepository.ALL_CONTROL_IDS)

    val controlsDisabledIds: StateFlow<Set<String>> = prefsRepository.controlsDisabledIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _systemDarkTheme = MutableStateFlow(false)

    fun setSystemDarkTheme(dark: Boolean) {
        _systemDarkTheme.value = dark
    }

    // In SYSTEM theme mode a fixed tint preset must follow the device theme:
    // swap it for its index counterpart in the other preset list on flip.
    // Custom colors and fixed LIGHT/DARK modes pass through unchanged.
    val surfaceTintColor: StateFlow<Long> = combine(
        prefsRepository.surfaceTintColor, prefsRepository.themeMode, _systemDarkTheme
    ) { tint, mode, dark ->
        if (tint == 0L || mode != ThemeMode.SYSTEM) return@combine tint
        val lightIdx = LIGHT_TINT_PRESETS.indexOfFirst { it.second == tint }
        val darkIdx = DARK_TINT_PRESETS.indexOfFirst { it.second == tint }
        when {
            dark && lightIdx >= 0 -> DARK_TINT_PRESETS[lightIdx].second
            !dark && darkIdx >= 0 -> LIGHT_TINT_PRESETS[darkIdx].second
            else -> tint
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val iconPackPackage: StateFlow<String> = prefsRepository.iconPackPackage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _availableIconPacks = MutableStateFlow<List<IconPackInfo>>(emptyList())
    val availableIconPacks: StateFlow<List<IconPackInfo>> = _availableIconPacks.asStateFlow()

    fun loadIconPacks() {
        viewModelScope.launch(Dispatchers.IO) {
            _availableIconPacks.value = try {
                iconPackRepository.listInstalledPacks()
            } catch (e: Exception) {
                Log.w("TaskbarViewModel", "Failed to list icon packs", e)
                emptyList()
            }
        }
    }

    fun setIconPack(packageName: String) {
        viewModelScope.launch { prefsRepository.setIconPackPackage(packageName) }
    }

    val onboardingComplete: StateFlow<Boolean?> = prefsRepository.onboardingComplete
        .map { it as Boolean? }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Waiting to be shown, once there is a dock to practise on.
    val tutorialDue: StateFlow<Boolean?> = combine(
        prefsRepository.tutorialPending, prefsRepository.overlayEnabled
    ) { pending, enabled -> (pending && enabled) as Boolean? }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun markTutorialSeen() {
        viewModelScope.launch { prefsRepository.setTutorialSeen() }
    }

    val lastSeenVersionCode: StateFlow<Int?> = prefsRepository.lastSeenVersionCode
        .map { it as Int? }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val musicPanelEnabled: StateFlow<Boolean> = prefsRepository.musicPanelEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val appGroups: StateFlow<List<AppGroup>> = prefsRepository.appGroups
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val appGroupsResolved: StateFlow<List<Pair<AppGroup, List<AppInfo>>>> = combine(
        appGroups,
        appRepository.apps
    ) { groups, apps ->
        val appMap = apps.associateBy { it.packageName }
        groups.map { g -> g to g.packages.mapNotNull { appMap[it] } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quickControlsIconHidden: StateFlow<Boolean> = prefsRepository.quickControlsIconHidden
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val quickControlsPanelIconHidden: StateFlow<Boolean> = prefsRepository.quickControlsPanelIconHidden
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val musicIconHidden: StateFlow<Boolean> = prefsRepository.musicIconHidden
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Hiding only sticks while Keep Expanded can still open the panel, so the user is never locked out.
    val showQuickControlsIcon: StateFlow<Boolean> = combine(
        quickControlsEnabled, quickControlsIconHidden, taskbarSettings
    ) { enabled, hidden, settings -> enabled && !(hidden && settings.keepDockExpanded) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val showMusicIcon: StateFlow<Boolean> = combine(musicPanelEnabled, musicIconHidden) { enabled, hidden -> enabled && !hidden }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Icons in the pill above the dock: quick controls, one per enabled app group, music, pin dock.
    val pillIconCount: StateFlow<Int> = combine(
        showQuickControlsIcon, appGroups, showMusicIcon, pinDockControlEnabled
    ) { qc, groups, music, pin ->
        (if (qc) 1 else 0) + groups.count { it.enabled } + (if (music) 1 else 0) + (if (pin) 1 else 0)
    }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val iconsPillAutoHide: StateFlow<Boolean> = prefsRepository.iconsPillAutoHide
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val iconsPillCentered: StateFlow<Boolean> = prefsRepository.iconsPillCentered
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Auto-hide: revealed by a swipe up on the dock, until the dock hides.
    private val _pillRevealed = MutableStateFlow(false)

    fun setPillRevealed(revealed: Boolean) { _pillRevealed.value = revealed }

    val pillVisible: StateFlow<Boolean> = combine(
        pillIconCount, iconsPillAutoHide, _pillRevealed
    ) { count, autoHide, revealed -> count > 0 && (!autoHide || revealed) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val alwaysShowMusicPanel: StateFlow<Boolean> = prefsRepository.alwaysShowMusicPanel
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val fuzzySearchEnabled: StateFlow<Boolean> = prefsRepository.fuzzySearchEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val showRecentApps: StateFlow<Boolean> = prefsRepository.showRecentApps
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val showRecentAppsRow: StateFlow<Boolean> = prefsRepository.showRecentAppsRow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val appSortOrder: StateFlow<AppSortOrder> = prefsRepository.appSortOrder
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSortOrder.NAME)

    fun setAppSortOrder(order: AppSortOrder) {
        viewModelScope.launch { prefsRepository.setAppSortOrder(order) }
    }

    val hapticFeedbackEnabled: StateFlow<Boolean> = prefsRepository.hapticFeedbackEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val panelOutlineEnabled: StateFlow<Boolean> = prefsRepository.panelOutlineEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val translucentMode: StateFlow<Boolean> = prefsRepository.translucentMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val translucentAlpha: StateFlow<Float> = prefsRepository.translucentAlpha
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.80f)

    val grainAlpha: StateFlow<Float> = prefsRepository.grainAlpha
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.02f)

    val blurRadiusDp: StateFlow<Float> = prefsRepository.blurRadiusDp
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 24f)

    val blurTint: StateFlow<Boolean> = prefsRepository.blurTint
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val blurTintAlpha: StateFlow<Float> = prefsRepository.blurTintAlpha
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.80f)

    val appGridColumns: StateFlow<Int> = prefsRepository.appGridColumns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 4)

    val appGridIconSize: StateFlow<Float> = prefsRepository.appGridIconSize
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 48f)

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setHapticFeedbackEnabled(enabled)
        }
    }

    val floatingWindowsEnabled: StateFlow<Boolean> = prefsRepository.floatingWindowsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val floatingOnTapDrawer: StateFlow<Boolean> = prefsRepository.floatingOnTapDrawer
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setFloatingWindowsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setFloatingWindowsEnabled(enabled) }
    }

    val floatingOnTapDock: StateFlow<Boolean> = prefsRepository.floatingOnTapDock
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun setFloatingOnTapDock(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setFloatingOnTapDock(enabled) }
    }

    fun setFloatingOnTapDrawer(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setFloatingOnTapDrawer(enabled) }
    }

    fun setPanelOutlineEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setPanelOutlineEnabled(enabled) }
    }

    fun setTranslucentMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setTranslucentMode(enabled)
            if (enabled) prefsRepository.setPanelOutlineEnabled(false)
        }
    }

    fun setTranslucentAlpha(value: Float) {
        viewModelScope.launch { prefsRepository.setTranslucentAlpha(value) }
    }

    fun setGrainAlpha(value: Float) {
        viewModelScope.launch { prefsRepository.setGrainAlpha(value) }
    }

    fun setBlurRadiusDp(value: Float) {
        viewModelScope.launch { prefsRepository.setBlurRadiusDp(value) }
    }

    fun setBlurTint(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setBlurTint(enabled) }
    }

    fun setBlurTintAlpha(value: Float) {
        viewModelScope.launch { prefsRepository.setBlurTintAlpha(value) }
    }

    fun setAppGridColumns(value: Int) {
        viewModelScope.launch { prefsRepository.setAppGridColumns(value) }
    }

    fun setAppGridIconSize(value: Float) {
        viewModelScope.launch { prefsRepository.setAppGridIconSize(value) }
    }

    fun completeOnboarding(startDock: Boolean) {
        viewModelScope.launch {
            // Before onboarding is marked complete, so Settings doesn't flash up ahead of the tutorial.
            if (startDock) prefsRepository.setOverlayEnabled(true)
            prefsRepository.setOnboardingComplete()
            if (startDock) startOverlay()
        }
    }

    fun markVersionSeen(code: Int) {
        viewModelScope.launch { prefsRepository.setLastSeenVersionCode(code) }
    }

    fun setSurfaceTintColor(color: Long) {
        viewModelScope.launch { prefsRepository.setSurfaceTintColor(color) }
    }

    private val _isTaskbarVisible = MutableStateFlow(false)
    val isTaskbarVisible: StateFlow<Boolean> = _isTaskbarVisible.asStateFlow()

    private val _navBarInsetDp = MutableStateFlow(0f)
    val navBarInsetDp: StateFlow<Float> = _navBarInsetDp.asStateFlow()

    fun setNavBarInset(dp: Float) { _navBarInsetDp.value = dp }

    private val _statusBarInsetDp = MutableStateFlow(0f)
    val statusBarInsetDp: StateFlow<Float> = _statusBarInsetDp.asStateFlow()

    fun setStatusBarInset(dp: Float) { _statusBarInsetDp.value = dp }

    private val _sideInsetsDp = MutableStateFlow(0f to 0f)
    val sideInsetsDp: StateFlow<Pair<Float, Float>> = _sideInsetsDp.asStateFlow()

    fun setSideInsets(leftDp: Float, rightDp: Float) { _sideInsetsDp.value = leftDp to rightDp }

    private val _isDockExpanded = MutableStateFlow(false)
    val isDockExpanded: StateFlow<Boolean> = _isDockExpanded.asStateFlow()

    // Which panel an expanded dock shows: null is quick controls, else an app group id.
    private val _expandedGroupId = MutableStateFlow<String?>(null)
    val expandedGroupId: StateFlow<String?> = _expandedGroupId.asStateFlow()

    fun toggleDockExpanded() {
        val next = !(_isDockExpanded.value && _expandedGroupId.value == null)
        _expandedGroupId.value = null
        _isDockExpanded.value = next
        _dockExpandProgress.value = if (next) 1f else 0f
    }
    fun toggleGroupPanel(id: String) {
        val next = !(_isDockExpanded.value && _expandedGroupId.value == id)
        _expandedGroupId.value = if (next) id else null
        _isDockExpanded.value = next
        _dockExpandProgress.value = if (next) 1f else 0f
    }
    fun collapseDock() {
        _isDockExpanded.value = false
        _expandedGroupId.value = null
        _dockExpandProgress.value = 0f
    }

    private val _dockExpandProgress = MutableStateFlow(0f)
    val dockExpandProgress: StateFlow<Float> = _dockExpandProgress.asStateFlow()

    private val _dockRevealProgress = MutableStateFlow(0f)
    val dockRevealProgress: StateFlow<Float> = _dockRevealProgress.asStateFlow()

    fun setRevealProgress(p: Float) { _dockRevealProgress.value = p.coerceIn(0f, 1f) }
    fun cancelReveal() { _dockRevealProgress.value = 0f }

    // Last reported on-screen bounds of the dock surface (px). May be stale while the dock is
    // hidden; OverlayService gates the dock-only background blur on isTaskbarVisible too.
    private val _dockBounds = MutableStateFlow<IntRect?>(null)
    val dockBounds: StateFlow<IntRect?> = _dockBounds.asStateFlow()

    fun setDockBounds(bounds: IntRect?) { _dockBounds.value = bounds }

    // Unclipped layout height; dockBounds shrinks while the dock slides in from off-screen.
    private val _dockHeightPx = MutableStateFlow<Int?>(null)
    val dockHeightPx: StateFlow<Int?> = _dockHeightPx.asStateFlow()

    fun setDockHeightPx(height: Int) { _dockHeightPx.value = height }

    // Dock plus whatever sits above it (icons pill, controls or group panel).
    private val _dockStackHeightPx = MutableStateFlow<Int?>(null)
    val dockStackHeightPx: StateFlow<Int?> = _dockStackHeightPx.asStateFlow()

    fun setDockStackHeightPx(height: Int) { _dockStackHeightPx.value = height }

    // Pinned dock: the touch proxy needs this too, the button sits outside the dock bounds.
    private val _quickControlsButtonBounds = MutableStateFlow<IntRect?>(null)
    val quickControlsButtonBounds: StateFlow<IntRect?> = _quickControlsButtonBounds.asStateFlow()

    fun setQuickControlsButtonBounds(bounds: IntRect?) { _quickControlsButtonBounds.value = bounds }

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    fun setSettingsOpen(open: Boolean) { _isSettingsOpen.value = open }

    private val _isAccessibilityEnabled = MutableStateFlow(checkAccessibilityEnabled())
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled.asStateFlow()

    private val accessibilityObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean) {
            _isAccessibilityEnabled.value = checkAccessibilityEnabled()
        }
    }

    // Panel open when the dock was last hidden; "" is quick controls, else an app group id.
    private var lastPanel: String? = null

    fun showTaskbar() {
        _isTaskbarVisible.value = true
        val panel = lastPanel
        lastPanel = null
        if (panel == "" && quickControlsEnabled.value ||
            panel != null && appGroups.value.any { it.id == panel && it.enabled }) {
            _expandedGroupId.value = panel?.ifEmpty { null }
            _isDockExpanded.value = true
            // The panel was opened from the icons pill, so closing it should land back on the pill.
            _pillRevealed.value = true
            _dockExpandProgress.value = 1f
        } else if (taskbarSettings.value.keepDockExpanded && quickControlsEnabled.value) {
            _expandedGroupId.value = null
            _isDockExpanded.value = true
            _dockExpandProgress.value = 1f
        }
        viewModelScope.launch { prefsRepository.setTaskbarVisible(true) }
    }
    // [force] hides a pinned dock too (fullscreen auto-hide).
    fun hideTaskbar(force: Boolean = false) {
        // Skip repeat hides so they don't wipe the memory; a pinned dock stays, so nothing to restore.
        if (_isTaskbarVisible.value && (!isDockPinned.value || force)) {
            lastPanel = if (_isDockExpanded.value) _expandedGroupId.value ?: "" else null
        }
        _isDockExpanded.value = false
        _expandedGroupId.value = null
        _pillRevealed.value = false
        _dockExpandProgress.value = 0f
        if (isDockPinned.value && !force) return
        _isTaskbarVisible.value = false
        _dockRevealProgress.value = 0f
        viewModelScope.launch { prefsRepository.setTaskbarVisible(false) }
    }

    init {
        viewModelScope.launch {
            _isTaskbarVisible.value = prefsRepository.taskbarVisible.first()
            isDockPinned.collect { pinned -> if (pinned) showTaskbar() }
        }
        context.contentResolver.registerContentObserver(
            Settings.Secure.getUriFor(Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES),
            false,
            accessibilityObserver
        )
    }

    override fun onCleared() {
        super.onCleared()
        context.contentResolver.unregisterContentObserver(accessibilityObserver)
    }

    private fun checkAccessibilityEnabled(): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val componentName = ComponentName(context, TaskBarAccessibilityService::class.java)
        return flat.split(':').any { ComponentName.unflattenFromString(it.trim()) == componentName }
    }

    fun pinApp(packageName: String) {
        viewModelScope.launch {
            prefsRepository.pinApp(packageName)
        }
    }

    fun unpinApp(packageName: String) {
        viewModelScope.launch {
            prefsRepository.unpinApp(packageName)
        }
    }

    fun hideApp(packageName: String) {
        viewModelScope.launch {
            prefsRepository.hideApp(packageName)
        }
    }

    fun unhideApp(packageName: String) {
        viewModelScope.launch {
            prefsRepository.unhideApp(packageName)
        }
    }

    fun saveAppGroup(group: AppGroup) {
        if (!group.enabled && _expandedGroupId.value == group.id) collapseDock()
        viewModelScope.launch { prefsRepository.saveAppGroup(group) }
    }

    fun removeAppGroupPackage(id: String, packageName: String) {
        viewModelScope.launch { prefsRepository.removeAppGroupPackage(id, packageName) }
    }

    fun deleteAppGroup(id: String) {
        if (_expandedGroupId.value == id) collapseDock()
        viewModelScope.launch { prefsRepository.deleteAppGroup(id) }
    }

    fun reorderPinnedApps(newOrder: List<String>) {
        viewModelScope.launch {
            prefsRepository.savePinnedApps(newOrder)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(mode)
        }
    }

    fun setAppLanguage(tag: String) {
        viewModelScope.launch {
            prefsRepository.setAppLanguage(tag)
            if (overlayEnabled.value) {
                context.stopService(Intent(context, OverlayService::class.java))
                try {
                    context.startForegroundService(Intent(context, OverlayService::class.java))
                } catch (e: Exception) {
                    Log.w("TaskbarViewModel", "Failed to restart overlay service for language change", e)
                }
            }
        }
    }

    fun startOverlay() {
        viewModelScope.launch {
            prefsRepository.setOverlayEnabled(true)
        }
        try {
            context.startForegroundService(Intent(context, OverlayService::class.java))
        } catch (e: Exception) {
            Log.w("TaskbarViewModel", "Failed to start overlay service", e)
        }
    }

    fun savePillSettings(settings: PillSettings) {
        viewModelScope.launch {
            prefsRepository.savePillSettings(settings)
        }
    }

    fun saveTaskbarSettings(settings: TaskbarSettings) {
        viewModelScope.launch {
            prefsRepository.saveTaskbarSettings(settings)
        }
    }

    fun setAutoHideInFullscreen(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setAutoHideInFullscreen(enabled)
        }
    }

    fun setAutoHideInLandscape(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setAutoHideInLandscape(enabled)
        }
    }

    fun setDisableOnLockscreen(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setDisableOnLockscreen(enabled)
        }
    }

    fun setQuickControlsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setQuickControlsEnabled(enabled)
        }
    }

    fun setQuickSettingsPanelEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setQuickSettingsPanelEnabled(enabled)
        }
    }

    fun saveControlsOrder(order: List<String>) {
        viewModelScope.launch {
            prefsRepository.saveControlsOrder(order)
        }
    }

    fun saveControlsDisabledIds(ids: Set<String>) {
        viewModelScope.launch {
            prefsRepository.saveControlsDisabledIds(ids)
        }
    }

    fun setMusicPanelEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setMusicPanelEnabled(enabled)
        }
    }

    fun setIconsPillAutoHide(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setIconsPillAutoHide(enabled) }
    }

    fun setIconsPillCentered(enabled: Boolean) {
        viewModelScope.launch { prefsRepository.setIconsPillCentered(enabled) }
    }

    fun setQuickControlsIconHidden(hidden: Boolean) {
        viewModelScope.launch { prefsRepository.setQuickControlsIconHidden(hidden) }
    }

    fun setQuickControlsPanelIconHidden(hidden: Boolean) {
        viewModelScope.launch { prefsRepository.setQuickControlsPanelIconHidden(hidden) }
    }

    fun setMusicIconHidden(hidden: Boolean) {
        viewModelScope.launch { prefsRepository.setMusicIconHidden(hidden) }
    }

    fun setAlwaysShowMusicPanel(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setAlwaysShowMusicPanel(enabled)
        }
    }

    fun setFuzzySearchEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setFuzzySearchEnabled(enabled)
        }
    }

    fun setShowRecentApps(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setShowRecentApps(enabled)
        }
    }

    fun setShowRecentAppsRow(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setShowRecentAppsRow(enabled)
        }
    }

    private val _batteryLevel = MutableStateFlow(0)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging.asStateFlow()

    fun updateBattery(level: Int, charging: Boolean) {
        _batteryLevel.value = level
        _isCharging.value = charging
    }

    fun stopOverlay() {
        viewModelScope.launch {
            prefsRepository.setOverlayEnabled(false)
        }
        val intent = Intent(context, OverlayService::class.java)
        context.stopService(intent)
    }

    private val _backupError = MutableStateFlow<Int?>(null)
    val backupError: StateFlow<Int?> = _backupError.asStateFlow()

    fun clearBackupError() {
        _backupError.value = null
    }

    fun exportBackup(uri: android.net.Uri) {
        viewModelScope.launch {
            try {
                val json = prefsRepository.exportToJson()
                withContext(Dispatchers.IO) {
                    // A null stream means nothing was written; report it like any other failure.
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                        ?: throw java.io.IOException("No output stream for $uri")
                }
            } catch (e: Exception) {
                Log.w("TaskbarViewModel", "Failed to export backup", e)
                _backupError.value = R.string.settings_backup_export_failed
            }
        }
    }

    fun importBackup(uri: android.net.Uri) {
        viewModelScope.launch {
            try {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
                } ?: throw java.io.IOException("No input stream for $uri")
                prefsRepository.importFromJson(json)
            } catch (e: Exception) {
                Log.w("TaskbarViewModel", "Failed to import backup", e)
                _backupError.value = R.string.settings_backup_restore_failed
            }
        }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            prefsRepository.resetAllSettings()
            prefsRepository.setAppLanguage("")
        }
    }

}
