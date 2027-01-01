package com.alkisstam.taskbar.ui.tutorial

import com.alkisstam.taskbar.data.GestureAction
import com.alkisstam.taskbar.data.PillEdgePosition
import com.alkisstam.taskbar.data.PillSettings
import com.alkisstam.taskbar.data.forOnboardingEdge
import com.alkisstam.taskbar.service.DockState
import com.alkisstam.taskbar.ui.tutorial.TutorialStep.CLOSE_DOCK
import com.alkisstam.taskbar.ui.tutorial.TutorialStep.CLOSE_PANEL
import com.alkisstam.taskbar.ui.tutorial.TutorialStep.FINISH
import com.alkisstam.taskbar.ui.tutorial.TutorialStep.OPEN_CONTROLS
import com.alkisstam.taskbar.ui.tutorial.TutorialStep.OPEN_DOCK
import org.junit.Assert.assertEquals
import org.junit.Test

class TutorialStepsTest {

    private val closed = DockState(running = true)
    private val open = DockState(running = true, visible = true)
    private val panel = open.copy(panelOpen = true)
    private val menu = open.copy(menuOpen = true)

    private val allSteps = tutorialSteps(dockPinned = false, controlsEnabled = true, controlsIconShown = true)
    private val pinnedSteps = tutorialSteps(dockPinned = true, controlsEnabled = true, controlsIconShown = true)

    private fun run(steps: List<TutorialStep>, vararg states: DockState, from: TutorialStep = OPEN_DOCK) =
        states.runningFold(from) { step, dock -> advanceTutorial(step, dock, steps) }.drop(1)

    @Test
    fun `each real action moves one step on`() {
        assertEquals(
            listOf(OPEN_DOCK, OPEN_CONTROLS, CLOSE_PANEL, CLOSE_DOCK, FINISH),
            run(allSteps, closed, open, panel, open, closed)
        )
    }

    @Test
    fun `closing the dock early keeps the step until it is reopened`() {
        assertEquals(listOf(OPEN_CONTROLS, OPEN_CONTROLS, CLOSE_PANEL), run(allSteps, closed, open, panel, from = OPEN_CONTROLS))
        assertEquals(listOf(CLOSE_PANEL, CLOSE_PANEL, CLOSE_DOCK), run(allSteps, closed, panel, open, from = CLOSE_PANEL))
    }

    @Test
    fun `a panel that opens with the dock skips to closing it`() {
        assertEquals(listOf(OPEN_DOCK, CLOSE_PANEL), run(allSteps, closed, panel))
        val iconHidden = tutorialSteps(dockPinned = false, controlsEnabled = true, controlsIconShown = false)
        assertEquals(listOf(CLOSE_PANEL, CLOSE_DOCK, FINISH), run(iconHidden, panel, open, closed))
    }

    @Test
    fun `quick controls off leaves only opening and closing the dock`() {
        val steps = tutorialSteps(dockPinned = false, controlsEnabled = false, controlsIconShown = false)
        assertEquals(listOf(OPEN_DOCK, CLOSE_DOCK, FINISH), steps)
        assertEquals(listOf(CLOSE_DOCK, FINISH), run(steps, open, closed))
    }

    @Test
    fun `a pinned dock skips opening and closing it`() {
        assertEquals(listOf(OPEN_CONTROLS, CLOSE_PANEL, FINISH), pinnedSteps)
        assertEquals(listOf(OPEN_CONTROLS, CLOSE_PANEL, FINISH), run(pinnedSteps, open, panel, open))
    }

    @Test
    fun `pinning the dock during the last step finishes`() {
        assertEquals(FINISH, advanceTutorial(CLOSE_DOCK, open, pinnedSteps))
    }

    @Test
    fun `the app menu neither completes a step nor loses one`() {
        assertEquals(listOf(OPEN_CONTROLS, OPEN_CONTROLS, CLOSE_PANEL), run(allSteps, menu, open, panel, from = CLOSE_PANEL))
        assertEquals(OPEN_DOCK, advanceTutorial(OPEN_DOCK, menu, allSteps))
        assertEquals(CLOSE_DOCK, advanceTutorial(CLOSE_DOCK, menu, allSteps))
    }

    @Test
    fun `a stopped dock does not count as a closed one`() {
        assertEquals(CLOSE_DOCK, advanceTutorial(CLOSE_DOCK, DockState(), allSteps))
    }

    @Test
    fun `skipping a step while the dock is closed never gets stuck`() {
        val afterControls = allSteps.after(OPEN_CONTROLS)
        assertEquals(CLOSE_PANEL, advanceTutorial(afterControls, closed, allSteps))
        assertEquals(CLOSE_DOCK, advanceTutorial(afterControls, open, allSteps))
        assertEquals(FINISH, advanceTutorial(allSteps.after(CLOSE_PANEL), closed, allSteps))
    }

    @Test
    fun `names the gesture onboarding saves for each edge`() {
        val expected = mapOf(
            PillEdgePosition.LEFT to PillGesture.SWIPE_UP,
            PillEdgePosition.RIGHT to PillGesture.SWIPE_UP,
            PillEdgePosition.BOTH to PillGesture.SWIPE_UP,
            PillEdgePosition.BOTTOM to PillGesture.DOUBLE_TAP
        )
        expected.forEach { (edge, gesture) ->
            val saved = PillSettings().forOnboardingEdge(edge)
            assertEquals(edge, saved.edgePosition)
            assertEquals(gesture, saved.showDockGesture())
        }
    }

    @Test
    fun `the untouched right edge saves swipe up only, without changing the defaults`() {
        val defaults = PillSettings()
        val saved = defaults.forOnboardingEdge(defaults.edgePosition)
        assertEquals(PillEdgePosition.RIGHT, saved.edgePosition)
        assertEquals(GestureAction.SHOW_DOCK, saved.swipeUpAction)
        assertEquals(GestureAction.DISABLED, saved.swipeDownAction)
        assertEquals(GestureAction.DISABLED, saved.doubleTapAction)
        assertEquals(PillGesture.SWIPE_DOWN, defaults.showDockGesture())
    }

    @Test
    fun `gestures that do nothing on a bottom pill are not named`() {
        val none = PillSettings(
            swipeUpAction = GestureAction.DISABLED, swipeDownAction = GestureAction.SHOW_DOCK,
            swipeInAction = GestureAction.SHOW_DOCK, doubleTapAction = GestureAction.SHOW_APP_MENU
        )
        assertEquals(null, none.copy(edgePosition = PillEdgePosition.BOTTOM).showDockGesture())
        assertEquals(PillGesture.SWIPE_DOWN, none.showDockGesture())
        assertEquals(PillGesture.SWIPE_IN, none.copy(swipeDownAction = GestureAction.DISABLED).showDockGesture())
    }
}
