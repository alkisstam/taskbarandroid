package com.alkisstam.taskbar

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import com.alkisstam.taskbar.ui.common.GlassTextButton
import com.alkisstam.taskbar.ui.theme.LocalGlassSurface
import androidx.compose.ui.res.stringResource
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.alkisstam.taskbar.data.forOnboardingEdge
import com.alkisstam.taskbar.service.DockStatus
import com.alkisstam.taskbar.service.OverlayService
import com.alkisstam.taskbar.ui.onboarding.OnboardingScreen
import com.alkisstam.taskbar.ui.settings.SettingsScreen
import com.alkisstam.taskbar.ui.common.LocalHapticEnabled
import com.alkisstam.taskbar.ui.theme.TaskBarTheme
import com.alkisstam.taskbar.ui.tutorial.TutorialScreen
import com.alkisstam.taskbar.ui.theme.dialogEdge
import com.alkisstam.taskbar.ui.whatsnew.WhatsNewDialog
import com.alkisstam.taskbar.ui.whatsnew.whatsNewReleases
import com.alkisstam.taskbar.viewmodel.TaskbarViewModel
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.review.ReviewManagerFactory
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.lifecycleScope
import com.alkisstam.taskbar.data.PreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val taskbarViewModel: TaskbarViewModel by viewModels()

    @Inject lateinit var preferencesRepository: PreferencesRepository
    @Inject lateinit var dockStatus: DockStatus

    private lateinit var appUpdateManager: AppUpdateManager
    private val installStateListener = InstallStateUpdatedListener { state ->
        if (state.installStatus() == InstallStatus.DOWNLOADED) showUpdateDownloadedPrompt()
    }

    private var hasOverlayPermission by mutableStateOf(false)
    private var hasWriteSettingsPermission by mutableStateOf(false)
    private var hasNotificationPolicyPermission by mutableStateOf(false)
    private var hasNotificationsPermission by mutableStateOf(false)
    private var hasNotificationListenerPermission by mutableStateOf(false)
    private var hasBatteryOptimizationExcluded by mutableStateOf(false)
    private var showUpdatePrompt by mutableStateOf(false)
    private var tutorialReplay by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        hasOverlayPermission = Settings.canDrawOverlays(this)
    }

    private val notificationsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasNotificationsPermission = granted }

    private val updateFlowLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { /* RESULT_CANCELED just means the user dismissed the flexible update prompt */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        tutorialReplay = savedInstanceState?.getBoolean(KEY_TUTORIAL_REPLAY) == true
        appUpdateManager = AppUpdateManagerFactory.create(this)
        checkForUpdate()
        maybeRequestReview()
        hasOverlayPermission = Settings.canDrawOverlays(this)
        hasWriteSettingsPermission = Settings.System.canWrite(this)
        hasNotificationPolicyPermission = getNotificationPolicyAccess()
        hasNotificationsPermission = getNotificationsPermission()
        hasNotificationListenerPermission = getNotificationListenerPermission()
        hasBatteryOptimizationExcluded = getBatteryOptimizationExcluded()

        setContent {
            val systemDark = isSystemInDarkTheme()
            LaunchedEffect(systemDark) { taskbarViewModel.setSystemDarkTheme(systemDark) }
            val themeMode by taskbarViewModel.themeMode.collectAsState()
            val hasAccessibilityPermission by taskbarViewModel.isAccessibilityEnabled.collectAsState()
            val onboardingComplete by taskbarViewModel.onboardingComplete.collectAsState()
            val pillSettings by taskbarViewModel.pillSettings.collectAsState()
            val appLanguageTag by taskbarViewModel.appLanguageTag.collectAsState()
            val hapticEnabled by taskbarViewModel.hapticFeedbackEnabled.collectAsState()
            val lastSeenVersionCode by taskbarViewModel.lastSeenVersionCode.collectAsState()
            val translucentMode by taskbarViewModel.translucentMode.collectAsState()
            val tutorialDue by taskbarViewModel.tutorialDue.collectAsState()
            val showTutorial = onboardingComplete == true && hasOverlayPermission && (tutorialReplay || tutorialDue == true)
            var settingsTab by rememberSaveable { mutableIntStateOf(0) }
            TaskBarTheme(themeMode = themeMode) {
              CompositionLocalProvider(LocalHapticEnabled provides hapticEnabled, LocalGlassSurface provides translucentMode) {
                when {
                    onboardingComplete == null || tutorialDue == null -> Box(modifier = Modifier.fillMaxSize())
                    onboardingComplete == false -> OnboardingScreen(
                        hasOverlayPermission = hasOverlayPermission,
                        hasAccessibilityPermission = hasAccessibilityPermission,
                        hasWriteSettingsPermission = hasWriteSettingsPermission,
                        hasNotificationPolicyPermission = hasNotificationPolicyPermission,
                        hasNotificationsPermission = hasNotificationsPermission,
                        hasNotificationListenerPermission = hasNotificationListenerPermission,
                        hasBatteryOptimizationExcluded = hasBatteryOptimizationExcluded,
                        selectedPosition = pillSettings.edgePosition,
                        onPositionSelected = { taskbarViewModel.savePillSettings(pillSettings.forOnboardingEdge(it)) },
                        selectedLanguageTag = appLanguageTag,
                        onLanguageSelected = taskbarViewModel::setAppLanguage,
                        onRequestOverlayPermission = ::requestOverlayPermission,
                        onRequestAccessibilityPermission = ::requestAccessibilityPermission,
                        onRequestWriteSettingsPermission = ::requestWriteSettingsPermission,
                        onRequestNotificationPolicyPermission = ::requestNotificationPolicyPermission,
                        onRequestNotificationsPermission = ::requestNotificationsPermission,
                        onRequestNotificationListenerPermission = ::requestNotificationListenerPermission,
                        onRequestBatteryOptimizationExclusion = ::requestBatteryOptimizationExclusion,
                        viewModel = taskbarViewModel,
                        onComplete = { taskbarViewModel.completeOnboarding(startDock = hasOverlayPermission) }
                    )
                    showTutorial -> TutorialScreen(
                        viewModel = taskbarViewModel,
                        dockStatus = dockStatus,
                        hasAccessibilityPermission = hasAccessibilityPermission,
                        onEnd = { tab ->
                            settingsTab = tab
                            tutorialReplay = false
                            taskbarViewModel.markTutorialSeen()
                        }
                    )
                    else -> {
                        val currentVersionCode = remember { getAppVersionCode() }
                        var showWhatsNew by remember { mutableStateOf(false) }
                        var seenAtDialogOpen by remember { mutableStateOf(0) }
                        LaunchedEffect(lastSeenVersionCode) {
                            val seen = lastSeenVersionCode ?: return@LaunchedEffect
                            when {
                                seen == 0 -> taskbarViewModel.markVersionSeen(currentVersionCode)
                                seen < currentVersionCode -> {
                                    seenAtDialogOpen = seen
                                    showWhatsNew = true
                                }
                            }
                        }
                        SettingsScreen(
                            viewModel = taskbarViewModel,
                            hasOverlayPermission = hasOverlayPermission,
                            hasAccessibilityPermission = hasAccessibilityPermission,
                            hasWriteSettingsPermission = hasWriteSettingsPermission,
                            hasNotificationPolicyPermission = hasNotificationPolicyPermission,
                            hasNotificationsPermission = hasNotificationsPermission,
                            hasNotificationListenerPermission = hasNotificationListenerPermission,
                            hasBatteryOptimizationExcluded = hasBatteryOptimizationExcluded,
                            onRequestOverlayPermission = ::requestOverlayPermission,
                            onRequestAccessibilityPermission = ::requestAccessibilityPermission,
                            onRequestWriteSettingsPermission = ::requestWriteSettingsPermission,
                            onRequestNotificationPolicyPermission = ::requestNotificationPolicyPermission,
                            onRequestNotificationsPermission = ::requestNotificationsPermission,
                            onRequestNotificationListenerPermission = ::requestNotificationListenerPermission,
                            onRequestBatteryOptimizationExclusion = ::requestBatteryOptimizationExclusion,
                            onReplayTutorial = { tutorialReplay = true },
                            initialTab = settingsTab
                        )
                        // Compose defers Dialog.show() a frame; if the activity is
                        // finishing or being recreated by then, addView hits a dead
                        // window token (BadTokenException). Only show while RESUMED.
                        val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
                        if (showWhatsNew && lifecycleState.isAtLeast(Lifecycle.State.RESUMED)) {
                            val releases = whatsNewReleases.filter {
                                it.versionCode in (seenAtDialogOpen + 1)..currentVersionCode
                            }
                            if (releases.isNotEmpty()) {
                                WhatsNewDialog(
                                    releases = releases,
                                    onDismiss = {
                                        showWhatsNew = false
                                        taskbarViewModel.markVersionSeen(currentVersionCode)
                                    }
                                )
                            } else {
                                // No changelog entry for this version range — don't wedge
                                // lastSeenVersionCode behind currentVersionCode forever.
                                taskbarViewModel.markVersionSeen(currentVersionCode)
                            }
                        }
                    }
                }
                if (showUpdatePrompt && !showTutorial) {
                    AlertDialog(
                        onDismissRequest = { showUpdatePrompt = false },
                        modifier = Modifier.dialogEdge(),
                        text = { Text(stringResource(R.string.update_downloaded_message)) },
                        confirmButton = {
                            GlassTextButton(onClick = {
                                showUpdatePrompt = false
                                appUpdateManager.completeUpdate()
                            }) { Text(stringResource(R.string.update_downloaded_action)) }
                        },
                        dismissButton = {
                            GlassTextButton(onClick = { showUpdatePrompt = false }) { Text(stringResource(android.R.string.cancel)) }
                        }
                    )
                }
              }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_TUTORIAL_REPLAY, tutorialReplay)
    }

    override fun onStart() {
        super.onStart()
        sendBroadcast(Intent(OverlayService.ACTION_SETTINGS_OPEN).setPackage(packageName))
    }

    override fun onResume() {
        super.onResume()
        hasOverlayPermission = Settings.canDrawOverlays(this)
        hasWriteSettingsPermission = Settings.System.canWrite(this)
        hasNotificationPolicyPermission = getNotificationPolicyAccess()
        hasNotificationsPermission = getNotificationsPermission()
        hasNotificationListenerPermission = getNotificationListenerPermission()
        hasBatteryOptimizationExcluded = getBatteryOptimizationExcluded()

        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.installStatus() == InstallStatus.DOWNLOADED) showUpdateDownloadedPrompt()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        appUpdateManager.unregisterListener(installStateListener)
    }

    private fun checkForUpdate() {
        appUpdateManager.registerListener(installStateListener)
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (isFinishing || isDestroyed) return@addOnSuccessListener
            if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) {
                lifecycleScope.launch {
                    if (isInTutorial()) return@launch
                    appUpdateManager.startUpdateFlowForResult(
                        info, updateFlowLauncher, AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build()
                    )
                }
            }
        }
    }

    // onCreate runs again on rotation and language changes, so the Play prompts check this each time.
    private suspend fun isInTutorial() = tutorialReplay ||
        !preferencesRepository.onboardingComplete.first() || preferencesRepository.tutorialPending.first()

    private fun maybeRequestReview() {
        lifecycleScope.launch {
            if (isInTutorial()) return@launch
            if (!preferencesRepository.registerAppOpenAndShouldPromptReview()) return@launch
            val reviewManager = ReviewManagerFactory.create(this@MainActivity)
            reviewManager.requestReviewFlow().addOnSuccessListener { reviewInfo ->
                if (!isFinishing && !tutorialReplay) reviewManager.launchReviewFlow(this@MainActivity, reviewInfo)
            }
        }
    }

    private fun showUpdateDownloadedPrompt() {
        if (isFinishing || isDestroyed) return
        showUpdatePrompt = true
    }

    private fun getNotificationPolicyAccess(): Boolean {
        val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
        return nm.isNotificationPolicyAccessGranted
    }

    private fun getNotificationsPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        else true
    }

    private fun requestNotificationsPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    override fun onStop() {
        super.onStop()
        sendBroadcast(Intent(OverlayService.ACTION_SETTINGS_CLOSE).setPackage(packageName))
    }

    private fun launchPermissionIntent(intent: Intent) {
        try {
            permissionLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Couldn't open settings", Toast.LENGTH_SHORT).show()
        }
    }

    private fun requestOverlayPermission() {
        launchPermissionIntent(Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        ))
    }

    private fun requestAccessibilityPermission() {
        launchPermissionIntent(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    private fun requestWriteSettingsPermission() {
        launchPermissionIntent(Intent(
            Settings.ACTION_MANAGE_WRITE_SETTINGS,
            Uri.parse("package:$packageName")
        ))
    }

    private fun requestNotificationPolicyPermission() {
        launchPermissionIntent(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
    }

    private fun getNotificationListenerPermission(): Boolean {
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
        val cn = ComponentName(this, com.alkisstam.taskbar.service.MediaListenerService::class.java)
        return flat.split(":").any { ComponentName.unflattenFromString(it.trim()) == cn }
    }

    private fun requestNotificationListenerPermission() {
        launchPermissionIntent(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    private companion object {
        const val KEY_TUTORIAL_REPLAY = "tutorial_replay"
    }

    private fun getAppVersionCode(): Int {
        return try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            PackageInfoCompat.getLongVersionCode(packageInfo).toInt()
        } catch (e: Exception) {
            0
        }
    }

    private fun getBatteryOptimizationExcluded(): Boolean {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        return pm.isIgnoringBatteryOptimizations(packageName)
    }

    private fun requestBatteryOptimizationExclusion() {
        // The list screen instead of the direct-request dialog: the dialog needs
        // REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, which Play policy restricts.
        launchPermissionIntent(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
}
