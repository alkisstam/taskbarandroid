package com.alkisstam.taskbar.viewmodel

import android.app.KeyguardManager
import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager
import com.alkisstam.taskbar.data.AppInfo
import com.alkisstam.taskbar.data.AppRepository
import com.alkisstam.taskbar.data.AppSortOrder
import com.alkisstam.taskbar.data.MediaRepository
import com.alkisstam.taskbar.data.MediaState
import com.alkisstam.taskbar.data.PreferencesRepository
import com.alkisstam.taskbar.data.QuickControlsRepository
import com.alkisstam.taskbar.util.MainDispatcherRule
import androidx.lifecycle.ViewModelStore
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppMenuViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var context: Context
    private lateinit var audioManager: AudioManager
    private lateinit var appRepo: AppRepository
    private lateinit var prefsRepo: PreferencesRepository
    private lateinit var quickControls: QuickControlsRepository
    private lateinit var mediaRepo: MediaRepository

    @Before
    fun setUp() {
        audioManager = mockk<AudioManager>(relaxed = true) {
            every { ringerMode } returns AudioManager.RINGER_MODE_NORMAL
        }
        context = mockk<Context>(relaxed = true) {
            every { getSystemService(Context.AUDIO_SERVICE) } returns audioManager
        }
        appRepo = mockk<AppRepository>(relaxed = true) {
            every { apps } returns MutableStateFlow(emptyList())
        }
        prefsRepo = mockk<PreferencesRepository>(relaxed = true) {
            every { pinnedApps } returns flowOf(emptyList())
            every { musicPanelOpen } returns flowOf(false)
            every { caffeineOriginalTimeout } returns flowOf(null)
            every { hiddenApps } returns flowOf(emptySet())
            every { appSortOrder } returns flowOf(AppSortOrder.NAME)
            every { appLaunchCounts } returns flowOf(emptyMap())
        }
        quickControls = mockk<QuickControlsRepository>(relaxed = true) {
            every { getRingerMode() } returns AudioManager.RINGER_MODE_NORMAL
            every { canSetSilent() } returns true
        }
        mediaRepo = mockk<MediaRepository>(relaxed = true) {
            every { mediaState } returns MutableStateFlow(MediaState())
        }
    }

    private fun createViewModel() = AppMenuViewModel(context, appRepo, prefsRepo, quickControls, mediaRepo, mainDispatcherRule.dispatcher)

    // region Volume / brightness panel mutual exclusion

    @Test
    fun `toggleVolumePanel shows volume panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleVolumePanel()
        assertTrue(vm.volumePanelVisible.value)
    }

    @Test
    fun `toggleVolumePanel twice hides the panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleVolumePanel()
        vm.toggleVolumePanel()
        assertFalse(vm.volumePanelVisible.value)
    }

    @Test
    fun `toggleVolumePanel dismisses brightness panel`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.getBrightness() } returns 128
        val vm = createViewModel()
        vm.toggleBrightnessPanel()
        assertTrue(vm.brightnessPanelVisible.value)
        vm.toggleVolumePanel()
        assertFalse(vm.brightnessPanelVisible.value)
        assertTrue(vm.volumePanelVisible.value)
    }

    @Test
    fun `toggleBrightnessPanel shows brightness panel`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.getBrightness() } returns 128
        val vm = createViewModel()
        vm.toggleBrightnessPanel()
        assertTrue(vm.brightnessPanelVisible.value)
    }

    @Test
    fun `toggleBrightnessPanel dismisses volume panel`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.getBrightness() } returns 128
        val vm = createViewModel()
        vm.toggleVolumePanel()
        assertTrue(vm.volumePanelVisible.value)
        vm.toggleBrightnessPanel()
        assertFalse(vm.volumePanelVisible.value)
        assertTrue(vm.brightnessPanelVisible.value)
    }

    @Test
    fun `dismissVolumePanel hides the panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleVolumePanel()
        vm.dismissVolumePanel()
        assertFalse(vm.volumePanelVisible.value)
    }

    @Test
    fun `dismissBrightnessPanel hides the panel`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.getBrightness() } returns 128
        val vm = createViewModel()
        vm.toggleBrightnessPanel()
        vm.dismissBrightnessPanel()
        assertFalse(vm.brightnessPanelVisible.value)
    }

    // endregion

    // region Notes / clipboard panel mutual exclusion

    @Test
    fun `toggleNotesPanel shows notes panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleNotesPanel()
        assertTrue(vm.notesPanelVisible.value)
    }

    @Test
    fun `toggleNotesPanel twice hides the panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleNotesPanel()
        vm.toggleNotesPanel()
        assertFalse(vm.notesPanelVisible.value)
    }

    @Test
    fun `toggleNotesPanel dismisses clipboard panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleClipboardPanel()
        assertTrue(vm.clipboardPanelVisible.value)
        vm.toggleNotesPanel()
        assertFalse(vm.clipboardPanelVisible.value)
        assertTrue(vm.notesPanelVisible.value)
    }

    @Test
    fun `toggleClipboardPanel dismisses notes panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleNotesPanel()
        assertTrue(vm.notesPanelVisible.value)
        vm.toggleClipboardPanel()
        assertFalse(vm.notesPanelVisible.value)
        assertTrue(vm.clipboardPanelVisible.value)
    }

    @Test
    fun `sensitive panels stay closed over a secure keyguard`() = runTest(mainDispatcherRule.dispatcher) {
        every { context.getSystemService(Context.KEYGUARD_SERVICE) } returns mockk<KeyguardManager> {
            every { isKeyguardLocked } returns true
            every { isDeviceSecure } returns true
        }
        val vm = createViewModel()
        vm.toggleClipboardPanel()
        vm.toggleNotesPanel()
        vm.toggleNotificationPanel()
        vm.toggleQuickSettingsPanel()
        assertFalse(vm.clipboardPanelVisible.value)
        assertFalse(vm.notesPanelVisible.value)
        assertFalse(vm.notificationPanelVisible.value)
        assertFalse(vm.quickSettingsPanelVisible.value)
    }

    @Test
    fun `restorePanelAfterExternalOpen reopens the closed panel once`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleClipboardPanel()
        vm.dismissClipboardPanelForExternalOpen(dockVisible = true)
        assertFalse(vm.clipboardPanelVisible.value)
        assertTrue(vm.restorePanelAfterExternalOpen())
        assertTrue(vm.clipboardPanelVisible.value)
        assertTrue(vm.dockVisibleBeforeExternalOpen)
        assertFalse(vm.restorePanelAfterExternalOpen())
    }

    @Test
    fun `toggleNotificationPanel dismisses notes panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleNotesPanel()
        vm.toggleNotificationPanel()
        assertFalse(vm.notesPanelVisible.value)
        assertTrue(vm.notificationPanelVisible.value)
    }

    @Test
    fun `toggleCalculatorPanel dismisses notes panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleNotesPanel()
        vm.toggleCalculatorPanel()
        assertFalse(vm.notesPanelVisible.value)
        assertTrue(vm.calculatorPanelVisible.value)
    }

    @Test
    fun `dismissNotesPanel hides the panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleNotesPanel()
        vm.dismissNotesPanel()
        assertFalse(vm.notesPanelVisible.value)
    }

    @Test
    fun `handleQuickControlAction notes toggles notes panel`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.handleQuickControlAction("notes")
        assertTrue(vm.notesPanelVisible.value)
    }

    // endregion

    // region Menu and search

    @Test
    fun `dismissMenu also closes search`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.openSearch()
        assertTrue(vm.isSearching.value)
        vm.dismissMenu()
        assertFalse(vm.isSearching.value)
        assertFalse(vm.menuVisible.value)
    }

    @Test
    fun `openSearch sets isSearching and closes menu`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.toggleMenu()
        assertTrue(vm.menuVisible.value)
        vm.openSearch()
        assertTrue(vm.isSearching.value)
        assertFalse(vm.menuVisible.value)
    }

    @Test
    fun `closeSearch clears query and stops searching`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.openSearch()
        vm.setSearchQuery("test")
        assertEquals("test", vm.searchQuery.value)
        vm.closeSearch()
        assertEquals("", vm.searchQuery.value)
        assertFalse(vm.isSearching.value)
    }

    // endregion

    // region cycleRingerMode

    @Test
    fun `cycleRingerMode goes NORMAL to VIBRATE`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.getRingerMode() } returns AudioManager.RINGER_MODE_NORMAL
        val vm = createViewModel()
        vm.refreshQuickControls()

        vm.cycleRingerMode()

        assertEquals(AudioManager.RINGER_MODE_VIBRATE, vm.quickControlsState.value.ringerMode)
        verify { quickControls.setRingerMode(AudioManager.RINGER_MODE_VIBRATE) }
    }

    @Test
    fun `cycleRingerMode goes VIBRATE to SILENT when canSetSilent`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.getRingerMode() } returns AudioManager.RINGER_MODE_VIBRATE
        every { quickControls.canSetSilent() } returns true
        val vm = createViewModel()
        vm.refreshQuickControls()

        vm.cycleRingerMode()

        assertEquals(AudioManager.RINGER_MODE_SILENT, vm.quickControlsState.value.ringerMode)
        verify { quickControls.setRingerMode(AudioManager.RINGER_MODE_SILENT) }
    }

    @Test
    fun `cycleRingerMode goes VIBRATE to NORMAL when cannot set silent`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.getRingerMode() } returns AudioManager.RINGER_MODE_VIBRATE
        every { quickControls.canSetSilent() } returns false
        val vm = createViewModel()
        vm.refreshQuickControls()

        vm.cycleRingerMode()

        assertEquals(AudioManager.RINGER_MODE_NORMAL, vm.quickControlsState.value.ringerMode)
        verify { quickControls.setRingerMode(AudioManager.RINGER_MODE_NORMAL) }
    }

    @Test
    fun `cycleRingerMode goes SILENT to NORMAL`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.getRingerMode() } returns AudioManager.RINGER_MODE_SILENT
        val vm = createViewModel()
        vm.refreshQuickControls()

        vm.cycleRingerMode()

        assertEquals(AudioManager.RINGER_MODE_NORMAL, vm.quickControlsState.value.ringerMode)
        verify { quickControls.setRingerMode(AudioManager.RINGER_MODE_NORMAL) }
    }

    // endregion

    // region filteredApps

    @Test
    fun `recentApps leaves out hidden apps`() = runTest(mainDispatcherRule.dispatcher) {
        val icon = mockk<Bitmap>()
        every { appRepo.apps } returns MutableStateFlow(listOf(
            AppInfo("com.a", "Alpha", icon),
            AppInfo("com.b", "Beta", icon),
        ))
        every { prefsRepo.recentOpenedApps } returns flowOf(listOf("com.b", "com.a"))
        every { prefsRepo.hiddenApps } returns flowOf(setOf("com.b"))

        val vm = createViewModel()
        val collected = mutableListOf<List<AppInfo>>()
        val job = launch { vm.recentApps.collect { collected.add(it) } }
        advanceUntilIdle()

        assertEquals(listOf("com.a"), collected.last().map { it.packageName })
        job.cancel()
    }

    @Test
    fun `filteredApps returns all apps when query is empty`() = runTest(mainDispatcherRule.dispatcher) {
        val icon = mockk<Bitmap>()
        every { appRepo.apps } returns MutableStateFlow(listOf(
            AppInfo("com.a", "Alpha", icon),
            AppInfo("com.b", "Beta", icon),
        ))

        val vm = createViewModel()
        val collected = mutableListOf<List<AppInfo>>()
        val job = launch { vm.filteredApps.collect { collected.add(it) } }
        advanceUntilIdle()

        assertEquals(2, collected.last().size)
        job.cancel()
    }

    @Test
    fun `filteredApps filters by label case-insensitively`() = runTest(mainDispatcherRule.dispatcher) {
        val icon = mockk<Bitmap>()
        every { appRepo.apps } returns MutableStateFlow(listOf(
            AppInfo("com.a", "Alpha", icon),
            AppInfo("com.b", "Beta", icon),
            AppInfo("com.c", "ALPHABET", icon),
        ))

        val vm = createViewModel()
        val collected = mutableListOf<List<AppInfo>>()
        val job = launch { vm.filteredApps.collect { collected.add(it) } }
        advanceUntilIdle()

        vm.setSearchQuery("alph")
        advanceUntilIdle()

        val result = collected.last()
        assertEquals(2, result.size)
        assertTrue(result.any { it.packageName == "com.a" })
        assertTrue(result.any { it.packageName == "com.c" })
        job.cancel()
    }

    @Test
    fun `filteredApps returns empty list when no match`() = runTest(mainDispatcherRule.dispatcher) {
        val icon = mockk<Bitmap>()
        every { appRepo.apps } returns MutableStateFlow(listOf(AppInfo("com.a", "Alpha", icon)))

        val vm = createViewModel()
        val collected = mutableListOf<List<AppInfo>>()
        val job = launch { vm.filteredApps.collect { collected.add(it) } }
        advanceUntilIdle()

        vm.setSearchQuery("zzz")
        advanceUntilIdle()

        assertTrue(collected.last().isEmpty())
        job.cancel()
    }

    // endregion

    @Test
    fun `dismissing the music panel persists it as closed`() = runTest(mainDispatcherRule.dispatcher) {
        val vm = createViewModel()
        vm.dismissMusicPanel()
        advanceUntilIdle()
        coVerify { prefsRepo.setMusicPanelOpen(false) }
    }

    @Test
    fun `alternate launch is a normal launch when floating windows are off`() = runTest(mainDispatcherRule.dispatcher) {
        every { prefsRepo.floatingWindowsEnabled } returns flowOf(false)
        every { prefsRepo.floatingOnTapDrawer } returns flowOf(false)
        val vm = createViewModel()
        advanceUntilIdle()
        vm.launchAppAlternate("com.a", dock = false)
        advanceUntilIdle()
        verify { appRepo.launchApp("com.a") }
        verify(exactly = 0) { appRepo.launchAppFloating(any()) }
        coVerify(exactly = 1) { prefsRepo.recordLaunch("com.a") }
    }

    // region Caffeine

    @Test
    fun `leftover caffeine timeout is restored and cleared on start`() = runTest(mainDispatcherRule.dispatcher) {
        every { prefsRepo.caffeineOriginalTimeout } returns flowOf(30_000)
        every { quickControls.canWriteSettings() } returns true
        createViewModel()
        advanceUntilIdle()
        verify { quickControls.setScreenTimeout(30_000) }
        coVerify { prefsRepo.setCaffeineOriginalTimeout(null) }
    }

    @Test
    fun `caffeine cycle ends by restoring the original timeout`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.canWriteSettings() } returns true
        every { quickControls.getScreenTimeout() } returns 30_000
        val vm = createViewModel()
        advanceUntilIdle()
        repeat(4) { vm.cycleCaffeineTimeout() }
        advanceUntilIdle()
        verify { quickControls.setScreenTimeout(10 * 60 * 1000) }
        verify { quickControls.setScreenTimeout(30_000) }
        coVerify { prefsRepo.setCaffeineOriginalTimeout(30_000) }
        coVerify { prefsRepo.setCaffeineOriginalTimeout(null) }
        assertEquals(0, vm.quickControlsState.value.caffeineMinutes)
    }

    @Test
    fun `caffeine off restores the persisted timeout when the in-memory one is missing`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.canWriteSettings() } returns true
        every { quickControls.getScreenTimeout() } returns -1
        every { prefsRepo.caffeineOriginalTimeout } returnsMany listOf(flowOf(null), flowOf(45_000))
        val vm = createViewModel()
        advanceUntilIdle()
        repeat(4) { vm.cycleCaffeineTimeout() }
        advanceUntilIdle()
        verify { quickControls.setScreenTimeout(45_000) }
        assertEquals(0, vm.quickControlsState.value.caffeineMinutes)
    }

    @Test
    fun `clearing the view model with caffeine on clears the saved timeout`() = runTest(mainDispatcherRule.dispatcher) {
        every { quickControls.canWriteSettings() } returns true
        every { quickControls.getScreenTimeout() } returns 30_000
        val vm = createViewModel()
        advanceUntilIdle()
        vm.cycleCaffeineTimeout()
        // ViewModelStore.clear() cancels viewModelScope before onCleared, as the service does.
        ViewModelStore().apply { put("vm", vm) }.clear()
        advanceUntilIdle()
        verify { quickControls.setScreenTimeout(30_000) }
        coVerify { prefsRepo.setCaffeineOriginalTimeout(null) }
    }

    // endregion

    @Test
    fun `music panel opens on its own when its icon is hidden and media starts`() = runTest(mainDispatcherRule.dispatcher) {
        val media = MutableStateFlow(MediaState())
        every { mediaRepo.mediaState } returns media
        every { prefsRepo.musicPanelEnabled } returns flowOf(true)
        every { prefsRepo.musicIconHidden } returns flowOf(true)
        every { prefsRepo.alwaysShowMusicPanel } returns flowOf(false)
        val vm = createViewModel()
        advanceUntilIdle()
        assertFalse(vm.musicPanelVisible.value)

        media.value = MediaState(hasSession = true)
        advanceUntilIdle()
        assertTrue(vm.musicPanelVisible.value)

        vm.dismissMusicPanel()
        media.value = MediaState(hasSession = true, isPlaying = true)
        advanceUntilIdle()
        assertFalse(vm.musicPanelVisible.value)
    }

    @Test
    fun `music panel stays closed on media start while its icon is shown`() = runTest(mainDispatcherRule.dispatcher) {
        val media = MutableStateFlow(MediaState())
        every { mediaRepo.mediaState } returns media
        every { prefsRepo.musicPanelEnabled } returns flowOf(true)
        every { prefsRepo.musicIconHidden } returns flowOf(false)
        every { prefsRepo.alwaysShowMusicPanel } returns flowOf(false)
        val vm = createViewModel()
        media.value = MediaState(hasSession = true)
        advanceUntilIdle()
        assertFalse(vm.musicPanelVisible.value)
    }

    @Test
    fun `tap opens floating from the drawer and fullscreen from the dock`() = runTest(mainDispatcherRule.dispatcher) {
        every { prefsRepo.floatingWindowsEnabled } returns flowOf(true)
        every { prefsRepo.floatingOnTapDrawer } returns flowOf(true)
        every { prefsRepo.floatingOnTapDock } returns flowOf(false)
        val vm = createViewModel()
        advanceUntilIdle()
        vm.launchAppTap("com.drawer", dock = false)
        vm.launchAppTap("com.dock", dock = true)
        vm.launchAppAlternate("com.dockalt", dock = true)
        advanceUntilIdle()
        verify { appRepo.launchAppFloating("com.drawer") }
        verify { appRepo.launchApp("com.dock") }
        verify { appRepo.launchAppFloating("com.dockalt") }
    }
}
