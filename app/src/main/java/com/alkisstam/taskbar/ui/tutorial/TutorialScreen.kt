package com.alkisstam.taskbar.ui.tutorial

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.East
import androidx.compose.material.icons.filled.South
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.West
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.alkisstam.taskbar.R
import com.alkisstam.taskbar.data.PillEdgePosition
import com.alkisstam.taskbar.data.PillSettings
import com.alkisstam.taskbar.service.DockStatus
import com.alkisstam.taskbar.service.OverlayService
import com.alkisstam.taskbar.ui.common.GlassButton
import com.alkisstam.taskbar.ui.common.GlassOutlinedButton
import com.alkisstam.taskbar.ui.common.GlassTextButton
import com.alkisstam.taskbar.ui.onboarding.PageDots
import com.alkisstam.taskbar.ui.taskbar.boundsOnScreen
import com.alkisstam.taskbar.ui.theme.Spacing
import com.alkisstam.taskbar.viewmodel.TaskbarViewModel
import kotlinx.coroutines.delay

private const val APPS_TAB = 1
private const val DESIGN_TAB = 3
private const val DOCK_START_GRACE_MS = 4000L

@Composable
fun TutorialScreen(
    viewModel: TaskbarViewModel,
    dockStatus: DockStatus,
    hasAccessibilityPermission: Boolean,
    onEnd: (settingsTab: Int) -> Unit
) {
    val dock by dockStatus.state.collectAsState()
    val pill by viewModel.pillSettings.collectAsState()
    val overlayEnabled by viewModel.overlayEnabled.collectAsState()
    val dockPinned by viewModel.isDockPinned.collectAsState()
    val controlsEnabled by viewModel.quickControlsEnabled.collectAsState()
    val controlsIconShown by viewModel.showQuickControlsIcon.collectAsState()
    val panelButtonHidden by viewModel.quickControlsPanelIconHidden.collectAsState()
    val autoHideInLandscape by viewModel.autoHideInLandscape.collectAsState()
    val configuration = LocalConfiguration.current
    val context = LocalContext.current
    val view = LocalView.current
    val short = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } < 480.dp

    val steps = remember(dockPinned, controlsEnabled, controlsIconShown) {
        tutorialSteps(dockPinned, controlsEnabled, controlsIconShown)
    }
    var savedStep by rememberSaveable { mutableStateOf(TutorialStep.OPEN_DOCK) }
    val step = advanceTutorial(savedStep, dock, steps)
    SideEffect { savedStep = step }

    // The service needs a moment to come up after onboarding or a tap on Start.
    var dockStopped by remember { mutableStateOf(false) }
    LaunchedEffect(dock.running, overlayEnabled) {
        dockStopped = !dock.running && !overlayEnabled
        if (!dock.running && overlayEnabled) {
            delay(DOCK_START_GRACE_MS)
            dockStopped = true
        }
    }

    // An open dock takes every touch outside it, so a tap on Skip only reaches the dock.
    var skipBounds by remember { mutableStateOf<IntRect?>(null) }
    val currentOnEnd by rememberUpdatedState(onEnd)
    LaunchedEffect(Unit) {
        dockStatus.touches.collect { if (savedStep != TutorialStep.FINISH && skipBounds?.contains(it) == true) currentOnEnd(0) }
    }

    val finished = step == TutorialStep.FINISH
    val stopped = !finished && dockStopped
    val hiddenInLandscape = !finished && !stopped && autoHideInLandscape &&
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val opening = !finished && !stopped && !hiddenInLandscape && !dock.visible

    val title: String
    val body: String?
    when {
        finished -> {
            title = stringResource(R.string.tutorial_finish_title)
            body = stringResource(R.string.tutorial_finish_desc)
        }
        stopped -> {
            title = stringResource(R.string.settings_overlay_status_stopped)
            body = stringResource(R.string.settings_overlay_status_stopped_desc)
        }
        hiddenInLandscape -> {
            title = stringResource(R.string.tutorial_rotate_title)
            body = stringResource(R.string.tutorial_rotate_desc)
        }
        opening -> {
            val gesture = pill.showDockGesture()
            title = stringResource(when (gesture) {
                PillGesture.SWIPE_UP -> R.string.tutorial_open_swipe_up
                PillGesture.SWIPE_DOWN -> R.string.tutorial_open_swipe_down
                PillGesture.SWIPE_IN -> R.string.tutorial_open_swipe_in
                PillGesture.DOUBLE_TAP -> R.string.tutorial_open_double_tap
                null -> R.string.tutorial_open_no_gesture_title
            })
            body = stringResource(when {
                gesture == null -> R.string.tutorial_open_no_gesture_desc
                pill.edgePosition == PillEdgePosition.LEFT -> R.string.tutorial_pill_left
                pill.edgePosition == PillEdgePosition.RIGHT -> R.string.tutorial_pill_right
                pill.edgePosition == PillEdgePosition.BOTH -> R.string.tutorial_pill_both
                hasAccessibilityPermission -> R.string.tutorial_pill_bottom
                else -> R.string.tutorial_pill_bottom_covered
            })
        }
        step == TutorialStep.CLOSE_PANEL -> {
            title = stringResource(R.string.tutorial_close_panel_title)
            body = if (panelButtonHidden) null else stringResource(R.string.tutorial_close_panel_desc)
        }
        step == TutorialStep.CLOSE_DOCK -> {
            title = stringResource(R.string.tutorial_close_dock_title)
            body = stringResource(R.string.tutorial_close_dock_desc)
        }
        dock.iconsPillVisible -> {
            title = stringResource(R.string.tutorial_controls_title)
            body = stringResource(R.string.tutorial_controls_desc)
        }
        else -> {
            title = stringResource(R.string.tutorial_reveal_title)
            body = stringResource(R.string.tutorial_reveal_desc)
        }
    }

    val showControlsIcon = step == TutorialStep.OPEN_CONTROLS && !stopped && !hiddenInLandscape && !opening &&
        dock.iconsPillVisible

    // The open dock's window covers this one, so TalkBack can't reach the text on its own.
    LaunchedEffect(title, body) {
        @Suppress("DEPRECATION")
        view.announceForAccessibility(listOfNotNull(title, body).joinToString(" "))
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (opening && pill.showDockGesture() != null) PillPointers(pill)
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xl, vertical = if (short) 0.dp else Spacing.lg)
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val position = (steps.indexOf(step) + 1).coerceAtLeast(1)
                val progress = stringResource(R.string.tutorial_progress, position, steps.size)
                PageDots(
                    currentPage = position - 1,
                    totalPages = steps.size,
                    modifier = Modifier.clearAndSetSemantics { contentDescription = progress }
                )
                Spacer(modifier = Modifier.weight(1f))
                if (!finished) {
                    Box(modifier = Modifier.onGloballyPositioned { skipBounds = it.boundsOnScreen(view) }) {
                        GlassTextButton(onClick = { onEnd(0) }) { Text(stringResource(R.string.onboarding_skip)) }
                    }
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .weight(1f)
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (opening) 56.dp else 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (short) Spacing.xs else Spacing.md)
            ) {
                if (!short) Spacer(modifier = Modifier.height(Spacing.xl))
                if (showControlsIcon) Icon(
                    Icons.Filled.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    style = if (short) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                body?.let {
                    Text(
                        text = it,
                        style = if (short) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(Spacing.xs))
                when {
                    finished -> {
                        GlassOutlinedButton(onClick = { onEnd(DESIGN_TAB) }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.tutorial_customize_pill))
                        }
                        GlassOutlinedButton(onClick = { onEnd(APPS_TAB) }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.tutorial_add_panels))
                        }
                        GlassButton(onClick = { onEnd(0) }, modifier = Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.settings_hide_apps_done_button))
                        }
                    }
                    stopped -> GlassButton(onClick = viewModel::startOverlay) {
                        Text(stringResource(R.string.settings_start_button))
                    }
                    opening -> {
                        GlassOutlinedButton(onClick = {
                            context.sendBroadcast(Intent(OverlayService.ACTION_SHOW_DOCK).setPackage(context.packageName))
                        }) { Text(stringResource(R.string.tutorial_open_for_me), textAlign = TextAlign.Center) }
                        if (step != TutorialStep.OPEN_DOCK) GlassTextButton(onClick = {
                            savedStep = steps.after(step)
                        }) { Text(stringResource(R.string.tutorial_skip_step), textAlign = TextAlign.Center) }
                    }
                }
            }
        }
    }
}

// Arrows at the pill itself. Left and right are physical edges, so they don't flip in RTL.
@Composable
private fun PillPointers(pill: PillSettings) {
    val nudge by rememberInfiniteTransition(label = "pillPointer").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pillPointerNudge"
    )
    val size = 32.dp
    val travel = 8.dp * nudge
    BoxWithConstraints(modifier = Modifier.fillMaxSize().clearAndSetSemantics {}) {
        // The pill's window is offset from the system bars, but measured against the whole screen.
        val bars = WindowInsets.systemBars.asPaddingValues()
        val y = bars.calculateTopPadding() + (maxHeight - pill.heightDp.dp) * (pill.sidePositionPct / 100f) + (pill.heightDp.dp - size) / 2
        val inset = pill.triggerAreaDp.dp
        if (pill.edgePosition == PillEdgePosition.LEFT || pill.edgePosition == PillEdgePosition.BOTH) {
            Icon(
                Icons.Filled.West, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(AbsoluteAlignment.TopLeft).absoluteOffset(x = bars.calculateLeftPadding(LayoutDirection.Ltr) + inset + 8.dp - travel, y = y).size(size)
            )
        }
        if (pill.edgePosition == PillEdgePosition.RIGHT || pill.edgePosition == PillEdgePosition.BOTH) {
            Icon(
                Icons.Filled.East, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(AbsoluteAlignment.TopRight).absoluteOffset(x = travel - bars.calculateRightPadding(LayoutDirection.Ltr) - inset - 8.dp, y = y).size(size)
            )
        }
        if (pill.edgePosition == PillEdgePosition.BOTTOM) {
            val x = (maxWidth - pill.widthDp.dp) * ((pill.positionXPct - 50f) / 100f)
            Icon(
                Icons.Filled.South, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .absoluteOffset(x = x, y = travel - bars.calculateBottomPadding() - maxOf(inset, pill.heightDp.dp) - pill.positionYDp.dp - 40.dp)
                    .size(size)
            )
        }
    }
}
