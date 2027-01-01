package com.alkisstam.taskbar.ui.tutorial

import com.alkisstam.taskbar.data.GestureAction
import com.alkisstam.taskbar.data.PillEdgePosition
import com.alkisstam.taskbar.data.PillSettings
import com.alkisstam.taskbar.service.DockState

enum class TutorialStep { OPEN_DOCK, OPEN_CONTROLS, CLOSE_PANEL, CLOSE_DOCK, FINISH }

internal enum class PillGesture { SWIPE_UP, SWIPE_DOWN, SWIPE_IN, DOUBLE_TAP }

// Mirrors TriggerPillView: swipe down and swipe in do nothing on a bottom pill.
internal fun PillSettings.showDockGesture(): PillGesture? {
    val side = edgePosition != PillEdgePosition.BOTTOM
    return when (GestureAction.SHOW_DOCK) {
        swipeUpAction -> PillGesture.SWIPE_UP
        swipeDownAction.takeIf { side } -> PillGesture.SWIPE_DOWN
        swipeInAction.takeIf { side } -> PillGesture.SWIPE_IN
        doubleTapAction -> PillGesture.DOUBLE_TAP
        else -> null
    }
}

// A pinned dock is already open and ignores taps outside it.
internal fun tutorialSteps(dockPinned: Boolean, controlsEnabled: Boolean, controlsIconShown: Boolean): List<TutorialStep> = buildList {
    if (!dockPinned) add(TutorialStep.OPEN_DOCK)
    if (controlsIconShown) add(TutorialStep.OPEN_CONTROLS)
    if (controlsEnabled) add(TutorialStep.CLOSE_PANEL)
    if (!dockPinned) add(TutorialStep.CLOSE_DOCK)
    add(TutorialStep.FINISH)
}

internal fun List<TutorialStep>.after(step: TutorialStep): TutorialStep = first { it > step }

internal fun advanceTutorial(step: TutorialStep, dock: DockState, steps: List<TutorialStep>): TutorialStep {
    if (step == TutorialStep.FINISH) return step
    if (step !in steps) return advanceTutorial(steps.after(step), dock, steps)
    if (!dock.running) return step
    // The App Menu closes the panel too, which isn't the swipe being taught.
    if (dock.menuOpen) return if (step == TutorialStep.CLOSE_PANEL && TutorialStep.OPEN_CONTROLS in steps) TutorialStep.OPEN_CONTROLS else step
    val done = when (step) {
        TutorialStep.OPEN_DOCK -> dock.visible
        TutorialStep.OPEN_CONTROLS -> dock.visible && dock.panelOpen
        TutorialStep.CLOSE_PANEL -> dock.visible && !dock.panelOpen
        TutorialStep.CLOSE_DOCK -> !dock.visible
        TutorialStep.FINISH -> false
    }
    return if (done) advanceTutorial(steps.after(step), dock, steps) else step
}
