---
title: "The first-run tutorial runs in the app, with the real dock on top"
author: Alkisstam
date: 2027-01-01
branch: main
cost: { minutes: 43, tokens: 672027 }
id: l-dd757d9b
scope: repo
status: active
src: agent
touches:
  - PRODUCT.md
  - DESIGN.md
  - app/src/main/java/com/alkisstam/taskbar/MainActivity.kt
  - app/src/main/java/com/alkisstam/taskbar/ui/onboarding/OnboardingScreen.kt
  - app/src/main/java/com/alkisstam/taskbar/service/OverlayService.kt
  - app/src/main/java/com/alkisstam/taskbar/viewmodel/TaskbarViewModel.kt
  - app/src/main/java/com/alkisstam/taskbar/data/PreferencesRepository.kt
  - app/src/main/java/com/alkisstam/taskbar/ui/taskbar/TriggerPillView.kt
  - app/src/main/java/com/alkisstam/taskbar/ui/taskbar/TaskbarView.kt
  - app/src/main/java/com/alkisstam/taskbar/service/OverlayComposables.kt
---

## Decided
The tutorial is a normal screen in the app. New users practise on their real running dock, and a small shared object tells the screen what the dock is doing. Steps advance when the dock really opens or closes, never on a timer.

## Tried and ruled out
- A separate overlay window for the tutorial: more windows to keep in order above the dock, and not needed.
- Reading dock state from the app's own view model: the app and the dock service each have their own copy, so the app never sees the dock open.
- Waiting one second before saying the dock is stopped: slow phones need longer to start it, so the message flashed during first setup.

## Watch out
- An open, unpinned dock takes every touch outside it. A button under it needs two taps, so no step may depend on one while the dock must stay open. Skip works in one tap only because the dock reports where it was touched.
- The dock counts as open by default, so finishing setup has to save it as closed or the first step is already done.

In the code: `service/DockStatus.kt`, `ui/tutorial/`, `finishOnboarding` in `PreferencesRepository.kt`.
