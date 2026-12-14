---
title: Folding to the lock screen sends no screen off or on signal
author: Alkisstam
date: 2026-12-14
standing: true
id: l-6ed4d2a5
scope: repo
status: active
src: init-review
---

## Watch out
- On foldables, folding to the swipe-up-to-continue screen left panels sitting on the lock screen, because the usual screen events never fire.
- In the code: Do not rely only on ACTION_SCREEN_OFF/ON to hide overlays. Keep the fold-to-keyguard path that runs the same hide and waits for unlock.

_From PR #13 here, Dec 4._
