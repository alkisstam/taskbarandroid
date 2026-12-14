package com.alkisstam.taskbar.viewmodel

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.util.Log
import com.alkisstam.taskbar.ui.appmenu.VolumeStreamInfo
import com.alkisstam.taskbar.ui.appmenu.buildVolumeStreams
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.data.AppInfo
import com.alkisstam.taskbar.data.AppRepository
import com.alkisstam.taskbar.data.AppSortOrder
import com.alkisstam.taskbar.data.MediaRepository
import com.alkisstam.taskbar.data.MediaState
import com.alkisstam.taskbar.data.PreferencesRepository
import com.alkisstam.taskbar.data.QuickControlsChangeListener
import com.alkisstam.taskbar.data.QuickControlsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class QuickControlItemData(
    val id: String,
    val icon: ImageVector,
    val label: String,
    val active: Boolean,
    val badge: String? = null
)

data class QuickControlsState(
    val torchOn: Boolean = false,
    val ringerMode: Int = AudioManager.RINGER_MODE_NORMAL,
    val autoRotate: Boolean = false,
    val autoBrightness: Boolean = false,
    val canWriteSettings: Boolean = false,
    val hasTorch: Boolean = false,
    val canSetSilent: Boolean = false,
    val dndEnabled: Boolean = false,
    val dndPermissionGranted: Boolean = false,
    val canShowPowerMenu: Boolean = false,
    val canTakeScreenshot: Boolean = false,
    val canLockScreen: Boolean = false,
    val caffeineMinutes: Int = 0,
    val wifiEnabled: Boolean = false,
    val bluetoothEnabled: Boolean = false
)

data class LevelIndicator(val isBrightness: Boolean, val level: Int, val max: Int)

private const val TAG = "AppMenuViewModel"
private const val LEVEL_INDICATOR_LINGER_MS = 800L
private const val PILL_FADE_BEFORE_SHOT_MS = 400L
private const val PILL_RESTORE_AFTER_SHOT_MS = 1200L

private fun sortApps(apps: List<AppInfo>, order: AppSortOrder, counts: Map<String, Int>): List<AppInfo> =
    when (order) {
        AppSortOrder.NAME -> apps.sortedBy { it.label.lowercase() }
        AppSortOrder.INSTALL_TIME -> apps.sortedWith(
            compareByDescending<AppInfo> { it.firstInstallTime }.thenBy { it.label.lowercase() }
        )
        AppSortOrder.USAGE -> apps.sortedWith(
            compareByDescending<AppInfo> { counts[it.packageName] ?: 0 }.thenBy { it.label.lowercase() }
        )
    }

private fun fuzzyScore(label: String, query: String): Int? {
    val l = label.lowercase()
    val q = query.trim().lowercase()
    if (q.isEmpty()) return 0
    val idx = l.indexOf(q)
    if (idx >= 0) return idx
    var qi = 0
    var score = 1000
    var lastMatch = -1
    for (li in l.indices) {
        if (qi < q.length && l[li] == q[qi]) {
            score += if (lastMatch == li - 1) 0 else 2
            lastMatch = li
            qi++
        }
    }
    return if (qi == q.length) score else null
}

// Built by OverlayViewModelFactory inside the overlay service, not by Hilt.
class AppMenuViewModel(
    private val context: Context,
    private val appRepository: AppRepository,
    private val prefsRepository: PreferencesRepository,
    private val quickControls: QuickControlsRepository,
    private val mediaRepository: MediaRepository,
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    private val appSortOrder: StateFlow<AppSortOrder> = prefsRepository.appSortOrder
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSortOrder.NAME)

    val appLaunchCounts: StateFlow<Map<String, Int>> = prefsRepository.appLaunchCounts
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    val floatingWindowsEnabled: StateFlow<Boolean> = prefsRepository.floatingWindowsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val floatingOnTapDrawer: StateFlow<Boolean> = prefsRepository.floatingOnTapDrawer
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val floatingOnTapDock: StateFlow<Boolean> = prefsRepository.floatingOnTapDock
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private fun floatingOnTap(dock: Boolean) =
        floatingWindowsEnabled.value && (if (dock) floatingOnTapDock.value else floatingOnTapDrawer.value)

    val allApps: StateFlow<List<AppInfo>> = combine(
        appRepository.apps, appSortOrder, appLaunchCounts
    ) { apps, order, counts ->
        sortApps(apps, order, counts)
    }.flowOn(defaultDispatcher)
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val fuzzySearchEnabled: StateFlow<Boolean> = prefsRepository.fuzzySearchEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val alwaysShowMusicPanel: StateFlow<Boolean> = prefsRepository.alwaysShowMusicPanel
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val showRecentApps: StateFlow<Boolean> = prefsRepository.showRecentApps
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val showRecentAppsRow: StateFlow<Boolean> = prefsRepository.showRecentAppsRow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val recentApps: StateFlow<List<AppInfo>> = combine(prefsRepository.recentOpenedApps, appRepository.apps, prefsRepository.hiddenApps) { recentPackages, apps, hidden ->
        val byPackage = apps.associateBy { it.packageName }
        recentPackages.filter { it !in hidden }.mapNotNull { byPackage[it] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hiddenApps: StateFlow<Set<String>> = prefsRepository.hiddenApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val filteredApps: StateFlow<List<AppInfo>> = combine(allApps, _searchQuery, fuzzySearchEnabled, prefsRepository.hiddenApps) { sorted, query, fuzzyEnabled, hidden ->
        val apps = sorted.filter { it.packageName !in hidden }
        val q = query.trim()
        when {
            q.isEmpty() -> apps
            fuzzyEnabled -> apps.mapNotNull { app -> fuzzyScore(app.label, q)?.let { app to it } }
                .sortedBy { it.second }
                .map { it.first }
            else -> apps.filter { it.label.contains(q, ignoreCase = true) }
                .sortedBy { it.label.lowercase() }
        }
    }.flowOn(defaultDispatcher)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _quickControlsState = MutableStateFlow(QuickControlsState())
    val quickControlsState: StateFlow<QuickControlsState> = _quickControlsState.asStateFlow()

    val pinnedPackages: StateFlow<List<String>> = prefsRepository.pinnedApps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _menuVisible = MutableStateFlow(false)
    val menuVisible: StateFlow<Boolean> = _menuVisible.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _volumePanelVisible = MutableStateFlow(false)
    val volumePanelVisible: StateFlow<Boolean> = _volumePanelVisible.asStateFlow()

    private val _brightnessPanelVisible = MutableStateFlow(false)
    val brightnessPanelVisible: StateFlow<Boolean> = _brightnessPanelVisible.asStateFlow()

    private val _musicPanelVisible = MutableStateFlow(false)
    val musicPanelVisible: StateFlow<Boolean> = _musicPanelVisible.asStateFlow()
    private var _musicWasVisibleBeforeOverlay = false

    private val _noMediaMessage = MutableStateFlow<Int?>(null)
    val noMediaMessage: StateFlow<Int?> = _noMediaMessage.asStateFlow()

    private val _clipboardPanelVisible = MutableStateFlow(false)
    val clipboardPanelVisible: StateFlow<Boolean> = _clipboardPanelVisible.asStateFlow()

    private val _calculatorPanelVisible = MutableStateFlow(false)
    val calculatorPanelVisible: StateFlow<Boolean> = _calculatorPanelVisible.asStateFlow()

    private val _notificationPanelVisible = MutableStateFlow(false)
    val notificationPanelVisible: StateFlow<Boolean> = _notificationPanelVisible.asStateFlow()

    private val _notesPanelVisible = MutableStateFlow(false)
    val notesPanelVisible: StateFlow<Boolean> = _notesPanelVisible.asStateFlow()

    private val _quickSettingsPanelVisible = MutableStateFlow(false)
    val quickSettingsPanelVisible: StateFlow<Boolean> = _quickSettingsPanelVisible.asStateFlow()

    val sheetPanelOpen: StateFlow<Boolean> = combine(
        _clipboardPanelVisible, _notificationPanelVisible, _notesPanelVisible, _quickSettingsPanelVisible
    ) { a, b, c, d -> a || b || c || d }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val mediaState: StateFlow<MediaState> = mediaRepository.mediaState

    private val _brightnessLevel = MutableStateFlow(128)
    val brightnessLevel: StateFlow<Int> = _brightnessLevel.asStateFlow()

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val volumeMutex = Mutex()
    private var originalScreenTimeoutMs: Int = -1

    private val _volumeStreams = MutableStateFlow<List<VolumeStreamInfo>>(emptyList())
    val volumeStreams: StateFlow<List<VolumeStreamInfo>> = _volumeStreams.asStateFlow()

    private fun refreshVolumeStreams() {
        _volumeStreams.value = buildVolumeStreams(context, audioManager)
    }

    private fun anyOverlayPanelVisible(): Boolean =
        _volumePanelVisible.value || _brightnessPanelVisible.value || _calculatorPanelVisible.value

    private fun hideMusicForOverlay() {
        if (!anyOverlayPanelVisible()) _musicWasVisibleBeforeOverlay = _musicPanelVisible.value
        _musicPanelVisible.value = false
    }

    private fun restoreMusicAfterOverlay() {
        if (anyOverlayPanelVisible()) return
        if (_musicWasVisibleBeforeOverlay) _musicPanelVisible.value = true
        _musicWasVisibleBeforeOverlay = false
    }

    fun toggleVolumePanel() {
        val nowVisible = !_volumePanelVisible.value
        if (nowVisible) {
            refreshVolumeStreams()
            hideMusicForOverlay()
            _brightnessPanelVisible.value = false
            _calculatorPanelVisible.value = false
        }
        _volumePanelVisible.value = nowVisible
        if (!nowVisible) restoreMusicAfterOverlay()
    }

    fun dismissVolumePanel() {
        _volumePanelVisible.value = false
        restoreMusicAfterOverlay()
    }

    fun toggleBrightnessPanel() {
        val nowVisible = !_brightnessPanelVisible.value
        if (nowVisible) {
            _brightnessLevel.value = quickControls.getBrightness()
            hideMusicForOverlay()
            _volumePanelVisible.value = false
            _calculatorPanelVisible.value = false
        }
        _brightnessPanelVisible.value = nowVisible
        if (!nowVisible) restoreMusicAfterOverlay()
    }

    fun dismissBrightnessPanel() {
        _brightnessPanelVisible.value = false
        restoreMusicAfterOverlay()
    }

    fun toggleMusicPanel() {
        if (!_musicPanelVisible.value && !mediaState.value.hasSession && !alwaysShowMusicPanel.value) {
            _noMediaMessage.value = R.string.music_no_media_playing
            return
        }
        val newValue = !_musicPanelVisible.value
        if (newValue) _calculatorPanelVisible.value = false
        _musicPanelVisible.value = newValue
        _musicWasVisibleBeforeOverlay = false
        viewModelScope.launch { prefsRepository.setMusicPanelOpen(newValue) }
    }

    fun dismissMusicPanel() {
        _musicPanelVisible.value = false
        _musicWasVisibleBeforeOverlay = false
        viewModelScope.launch { prefsRepository.setMusicPanelOpen(false) }
    }

    fun clearNoMediaMessage() {
        _noMediaMessage.value = null
    }

    private var panelClosedForExternalOpen: String? = null
    var dockVisibleBeforeExternalOpen = false
        private set

    // Clipboard, notes and notification history hold private data, and quick settings changes app config; never show them over a secure keyguard.
    private fun isSecurelyLocked(): Boolean {
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager ?: return false
        return km.isKeyguardLocked && km.isDeviceSecure
    }

    fun toggleClipboardPanel() {
        val newValue = !_clipboardPanelVisible.value
        if (newValue && isSecurelyLocked()) return
        if (newValue) {
            _calculatorPanelVisible.value = false
            _notificationPanelVisible.value = false
            _notesPanelVisible.value = false
            _quickSettingsPanelVisible.value = false
        }
        _clipboardPanelVisible.value = newValue
    }

    fun dismissClipboardPanel() {
        _clipboardPanelVisible.value = false
    }

    fun toggleNotesPanel() {
        val newValue = !_notesPanelVisible.value
        if (newValue && isSecurelyLocked()) return
        if (newValue) {
            _calculatorPanelVisible.value = false
            _notificationPanelVisible.value = false
            _clipboardPanelVisible.value = false
            _quickSettingsPanelVisible.value = false
        }
        _notesPanelVisible.value = newValue
    }

    fun dismissNotesPanel() {
        _notesPanelVisible.value = false
    }

    fun dismissNotesPanelForExternalOpen(dockVisible: Boolean) {
        panelClosedForExternalOpen = "notes"
        dockVisibleBeforeExternalOpen = dockVisible
        _notesPanelVisible.value = false
    }

    // Returns false when nothing was closed for an external open, so the caller leaves the dock alone.
    fun restorePanelAfterExternalOpen(): Boolean {
        val panel = panelClosedForExternalOpen ?: return false
        panelClosedForExternalOpen = null
        when (panel) {
            "clipboard" -> if (!_clipboardPanelVisible.value) toggleClipboardPanel()
            "notes" -> if (!_notesPanelVisible.value) toggleNotesPanel()
        }
        return true
    }

    fun toggleQuickSettingsPanel() {
        val newValue = !_quickSettingsPanelVisible.value
        if (newValue && isSecurelyLocked()) return
        if (newValue) {
            _calculatorPanelVisible.value = false
            _notificationPanelVisible.value = false
            _clipboardPanelVisible.value = false
            _notesPanelVisible.value = false
        }
        _quickSettingsPanelVisible.value = newValue
    }

    fun dismissQuickSettingsPanel() {
        _quickSettingsPanelVisible.value = false
    }

    fun toggleCalculatorPanel() {
        val newValue = !_calculatorPanelVisible.value
        if (newValue) {
            hideMusicForOverlay()
            _volumePanelVisible.value = false
            _brightnessPanelVisible.value = false
            _clipboardPanelVisible.value = false
            _notificationPanelVisible.value = false
            _notesPanelVisible.value = false
            _quickSettingsPanelVisible.value = false
            _menuVisible.value = false
            _isSearching.value = false
        }
        _calculatorPanelVisible.value = newValue
        if (!newValue) restoreMusicAfterOverlay()
    }

    fun dismissCalculatorPanel() {
        _calculatorPanelVisible.value = false
        restoreMusicAfterOverlay()
    }

    fun toggleNotificationPanel() {
        val newValue = !_notificationPanelVisible.value
        if (newValue && isSecurelyLocked()) return
        if (newValue) {
            _calculatorPanelVisible.value = false
            _clipboardPanelVisible.value = false
            _notesPanelVisible.value = false
            _quickSettingsPanelVisible.value = false
        }
        _notificationPanelVisible.value = newValue
    }

    fun dismissNotificationPanel() {
        _notificationPanelVisible.value = false
    }

    fun dismissClipboardPanelForExternalOpen(dockVisible: Boolean) {
        panelClosedForExternalOpen = "clipboard"
        dockVisibleBeforeExternalOpen = dockVisible
        _clipboardPanelVisible.value = false
    }

    fun playPause() { mediaRepository.playPause() }
    fun nextTrack() { mediaRepository.next() }
    fun prevTrack() { mediaRepository.prev() }

    fun setBrightnessLevel(value: Int) {
        try {
            quickControls.setBrightness(value)
            _brightnessLevel.value = value
        } catch (e: Exception) {
            Log.w(TAG, "Failed to set brightness", e)
        }
    }

    val brightnessMax: Int get() = quickControls.brightnessMax

    fun beginBrightnessDrag(): Int? {
        if (quickControls.canWriteSettings()) {
            return quickControls.getBrightness().also { _brightnessLevel.value = it }
        }
        val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
            data = android.net.Uri.parse("package:${context.packageName}")
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to open write-settings screen", e)
        }
        return null
    }

    private val _levelIndicator = MutableStateFlow<LevelIndicator?>(null)
    val levelIndicator: StateFlow<LevelIndicator?> = _levelIndicator.asStateFlow()
    private var levelIndicatorHideJob: Job? = null

    fun showLevelIndicator(isBrightness: Boolean, level: Int, max: Int) {
        levelIndicatorHideJob?.cancel()
        _levelIndicator.value = LevelIndicator(isBrightness, level, max)
    }

    fun hideLevelIndicatorSoon() {
        levelIndicatorHideJob?.cancel()
        levelIndicatorHideJob = viewModelScope.launch {
            delay(LEVEL_INDICATOR_LINGER_MS)
            _levelIndicator.value = null
        }
    }

    private val _pillHiddenForScreenshot = MutableStateFlow(false)
    val pillHiddenForScreenshot: StateFlow<Boolean> = _pillHiddenForScreenshot.asStateFlow()

    fun captureScreenshotHidingPill(fadeDelayMs: Long = PILL_FADE_BEFORE_SHOT_MS, capture: () -> Unit) {
        viewModelScope.launch {
            _pillHiddenForScreenshot.value = true
            try {
                delay(fadeDelayMs)
                capture()
                delay(PILL_RESTORE_AFTER_SHOT_MS)
            } finally {
                _pillHiddenForScreenshot.value = false
            }
        }
    }

    fun musicVolumeSnapshot(): Pair<Int, Int> =
        audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) to audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

    fun setStreamVolume(streamType: Int, value: Int) {
        // Off the main thread: a large jump means up to hundreds of synchronous binder
        // calls. Mutex keeps rapid slider events from interleaving their adjust loops.
        viewModelScope.launch(Dispatchers.Default) {
            volumeMutex.withLock {
                try {
                    // Absolute setStreamVolume is blocked for the media stream on some OEM
                    // ROMs (e.g. ColorOS rejects it as "no setStreamVolume permission").
                    // Step toward the target with adjustStreamVolume — the same path the
                    // hardware volume keys use — which those ROMs do allow.
                    var guard = 0
                    while (guard < 400) {
                        val current = audioManager.getStreamVolume(streamType)
                        if (current == value) break
                        val dir = if (value > current) AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
                        audioManager.adjustStreamVolume(streamType, dir, 0)
                        val next = audioManager.getStreamVolume(streamType)
                        if (next == current) break // no movement: blocked or at min/max
                        // stop once we reach or pass the target (OEM step size may exceed 1)
                        if ((dir == AudioManager.ADJUST_RAISE && next >= value) ||
                            (dir == AudioManager.ADJUST_LOWER && next <= value)) break
                        guard++
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to set stream volume", e)
                }
                // Reflect the real resulting volume (may differ from target if the OEM
                // steps coarsely) so the slider settles on the actual position.
                val actual = audioManager.getStreamVolume(streamType)
                _volumeStreams.value = _volumeStreams.value.map {
                    if (it.streamType == streamType) it.copy(current = actual) else it
                }
            }
        }
    }

    fun openSearch() {
        _isSearching.value = true
        _menuVisible.value = false
        _calculatorPanelVisible.value = false
    }

    fun closeSearch() {
        _isSearching.value = false
        _searchQuery.value = ""
    }

    private val quickControlsChangeListener = object : QuickControlsChangeListener {
        override fun onQuickControlsChanged() { refreshQuickControls() }
    }

    init {
        viewModelScope.launch {
            _musicPanelVisible.value = prefsRepository.musicPanelOpen.first()
            // No pill icon to open it, so open on each new reason to show (media starts, setting turned on).
            combine(
                prefsRepository.musicPanelEnabled, prefsRepository.musicIconHidden,
                alwaysShowMusicPanel, mediaState.map { it.hasSession }
            ) { enabled, hidden, always, session -> enabled && hidden && (session || always) }
                .distinctUntilChanged()
                .collect { show ->
                    if (!show) return@collect
                    if (anyOverlayPanelVisible()) _musicWasVisibleBeforeOverlay = true
                    else _musicPanelVisible.value = true
                }
        }
        viewModelScope.launch {
            // Leftover value means the process died while caffeine was active; put the
            // user's real screen timeout back.
            val storedTimeout = prefsRepository.caffeineOriginalTimeout.first()
            if (storedTimeout != null) {
                if (quickControls.canWriteSettings()) quickControls.setScreenTimeout(storedTimeout)
                prefsRepository.setCaffeineOriginalTimeout(null)
            }
        }
        refreshQuickControls()
        quickControls.addChangeListener(quickControlsChangeListener)
    }

    override fun onCleared() {
        // Dock stopping with caffeine on would otherwise leave the system timeout raised.
        // viewModelScope is already cancelled here, so clear the saved timeout on another scope.
        deactivateCaffeine(CoroutineScope(defaultDispatcher))
        super.onCleared()
        quickControls.removeChangeListener(quickControlsChangeListener)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleMenu() {
        _menuVisible.value = !_menuVisible.value
        if (_menuVisible.value) {
            refreshQuickControls()
            _volumePanelVisible.value = false
            _brightnessPanelVisible.value = false
            _calculatorPanelVisible.value = false
            _clipboardPanelVisible.value = false
            _notificationPanelVisible.value = false
            _notesPanelVisible.value = false
            _quickSettingsPanelVisible.value = false
            restoreMusicAfterOverlay()
        }
    }

    fun dismissMenu() {
        _menuVisible.value = false
        closeSearch()
    }

    suspend fun packageIcon(packageName: String): Bitmap? =
        kotlinx.coroutines.withContext(Dispatchers.IO) { appRepository.packageIcon(packageName) }

    fun launchApp(packageName: String) {
        appRepository.launchApp(packageName)
        recordLaunchAndClose(packageName)
    }

    fun launchAppTap(packageName: String, dock: Boolean) {
        if (floatingOnTap(dock)) appRepository.launchAppFloating(packageName)
        else appRepository.launchApp(packageName)
        recordLaunchAndClose(packageName)
    }

    // With floating windows off, the alternate gesture is a normal launch, like a tap.
    fun launchAppAlternate(packageName: String, dock: Boolean) {
        if (!floatingWindowsEnabled.value || floatingOnTap(dock)) appRepository.launchApp(packageName)
        else appRepository.launchAppFloating(packageName)
        recordLaunchAndClose(packageName)
    }

    private fun recordLaunchAndClose(packageName: String) {
        viewModelScope.launch { prefsRepository.recordLaunch(packageName) }
        _menuVisible.value = false
        closeSearch()
    }

    fun refreshQuickControls() {
        _quickControlsState.value = QuickControlsState(
            torchOn = quickControls.getTorchState(),
            ringerMode = quickControls.getRingerMode(),
            autoRotate = quickControls.isAutoRotateEnabled(),
            autoBrightness = quickControls.isAutoBrightnessEnabled(),
            canWriteSettings = quickControls.canWriteSettings(),
            hasTorch = quickControls.hasTorch(),
            canSetSilent = quickControls.canSetSilent(),
            dndEnabled = quickControls.isDndEnabled(),
            dndPermissionGranted = quickControls.isDndPermissionGranted(),
            canShowPowerMenu = quickControls.canShowPowerMenu(),
            canTakeScreenshot = quickControls.canTakeScreenshot(),
            canLockScreen = quickControls.canLockScreen(),
            caffeineMinutes = _quickControlsState.value.caffeineMinutes,
            wifiEnabled = quickControls.isWifiEnabled(),
            bluetoothEnabled = quickControls.isBluetoothEnabled()
        )
    }

    fun toggleTorch() {
        val newState = !_quickControlsState.value.torchOn
        try {
            quickControls.setTorch(newState)
            _quickControlsState.value = _quickControlsState.value.copy(torchOn = newState)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to toggle torch", e)
        }
    }

    fun cycleRingerMode() {
        val current = _quickControlsState.value.ringerMode
        val canSilent = _quickControlsState.value.canSetSilent
        val next = when (current) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> if (canSilent) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        quickControls.setRingerMode(next)
        _quickControlsState.value = _quickControlsState.value.copy(ringerMode = next)
    }

    fun toggleAutoRotate() {
        if (!_quickControlsState.value.canWriteSettings) return
        val newState = !_quickControlsState.value.autoRotate
        quickControls.setAutoRotate(newState)
        _quickControlsState.value = _quickControlsState.value.copy(autoRotate = newState)
    }

    fun toggleAutoBrightness() {
        if (!_quickControlsState.value.canWriteSettings) return
        val newState = !_quickControlsState.value.autoBrightness
        quickControls.setAutoBrightness(newState)
        _quickControlsState.value = _quickControlsState.value.copy(autoBrightness = newState)
    }

    fun toggleDnd() {
        quickControls.toggleDnd()
        _quickControlsState.value = _quickControlsState.value.copy(
            dndEnabled = quickControls.isDndEnabled()
        )
    }

    fun openQrScanner() {
        quickControls.openQrScanner()
        _menuVisible.value = false
    }

    fun showPowerMenu() {
        quickControls.showPowerMenu()
        _menuVisible.value = false
    }

    fun takeScreenshot() {
        quickControls.takeScreenshot()
    }

    fun lockScreen() {
        quickControls.lockScreen()
    }

    fun openWifiPanel() {
        quickControls.openWifiPanel()
    }

    fun openBluetoothPanel() {
        quickControls.openBluetoothPanel()
    }

    fun openQuickShare() {
        quickControls.openQuickShare()
    }

    fun openDndSettings() {
        val intent = android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).apply {
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.w(TAG, "Failed to open DND settings", e)
        }
    }

    fun handleQuickControlAction(id: String) {
        when (id) {
            "volume" -> toggleVolumePanel()
            "torch" -> toggleTorch()
            "ringer" -> cycleRingerMode()
            "rotate" -> if (_quickControlsState.value.canWriteSettings) toggleAutoRotate() else {
                val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                    data = android.net.Uri.parse("package:${context.packageName}")
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to open write-settings screen", e)
                }
            }
            "brightness_slider" -> if (_quickControlsState.value.canWriteSettings) toggleBrightnessPanel() else {
                val intent = android.content.Intent(android.provider.Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                    data = android.net.Uri.parse("package:${context.packageName}")
                    addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to open write-settings screen", e)
                }
            }
            "dnd" -> if (_quickControlsState.value.dndPermissionGranted) toggleDnd() else openDndSettings()
            "qr" -> openQrScanner()
            "power" -> showPowerMenu()
            "screenshot" -> captureScreenshotHidingPill(fadeDelayMs = 700) { takeScreenshot() }
            "lockscreen" -> lockScreen()
            "caffeine" -> cycleCaffeineTimeout()
            "clipboard" -> toggleClipboardPanel()
            "notes" -> toggleNotesPanel()
            "calculator" -> toggleCalculatorPanel()
            "wifi" -> openWifiPanel()
            "bluetooth" -> openBluetoothPanel()
            "share" -> openQuickShare()
            "notif_history" -> toggleNotificationPanel()
        }
    }

    fun cycleCaffeineTimeout() {
        if (!_quickControlsState.value.canWriteSettings) return
        val current = _quickControlsState.value.caffeineMinutes
        when (current) {
            0 -> {
                originalScreenTimeoutMs = quickControls.getScreenTimeout()
                viewModelScope.launch { prefsRepository.setCaffeineOriginalTimeout(originalScreenTimeoutMs) }
                quickControls.setScreenTimeout(3 * 60 * 1000)
                _quickControlsState.value = _quickControlsState.value.copy(caffeineMinutes = 3)
            }
            3 -> {
                quickControls.setScreenTimeout(5 * 60 * 1000)
                _quickControlsState.value = _quickControlsState.value.copy(caffeineMinutes = 5)
            }
            5 -> {
                quickControls.setScreenTimeout(10 * 60 * 1000)
                _quickControlsState.value = _quickControlsState.value.copy(caffeineMinutes = 10)
            }
            else -> {
                restoreScreenTimeout(viewModelScope)
                _quickControlsState.value = _quickControlsState.value.copy(caffeineMinutes = 0)
            }
        }
    }

    fun deactivateCaffeine(scope: CoroutineScope = viewModelScope) {
        if (_quickControlsState.value.caffeineMinutes == 0) return
        restoreScreenTimeout(scope)
        _quickControlsState.value = _quickControlsState.value.copy(caffeineMinutes = 0)
    }

    // Fall back to the persisted original when the in-memory copy is missing, so the
    // user's real timeout is never left forced.
    private fun restoreScreenTimeout(scope: CoroutineScope) {
        val inMemory = originalScreenTimeoutMs
        scope.launch {
            val ms = inMemory.takeIf { it > 0 } ?: prefsRepository.caffeineOriginalTimeout.first()
            if (ms != null && ms > 0) quickControls.setScreenTimeout(ms)
            prefsRepository.setCaffeineOriginalTimeout(null)
        }
    }
}
