---
title: Folding a phone can lock it without telling the app to hide overlays
author: Alkisstam
date: 2026-12-14
standing: true
id: l-325c9fb4
scope: repo
status: active
src: init-sessions
touches:
  - "app/src/main/java/com/alkisstam/taskbar/service/OverlayService.kt#OverlayService.hideForLockscreen"
---

## Watch out
- On the foldable emulator, folding went straight to the lock screen with no screen-off event, and the refresh after a fold put open panels back on top of it.
- In the code: In OverlayService.kt, any path that re-adds overlay windows must check the keyguard first and call `hideForLockscreen()`; do not rely on SCREEN_OFF/SCREEN_ON.

_From past Claude sessions here, Dec 4._
