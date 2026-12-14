---
title: Split screen was dropped because some phones silently ignore it
author: Alkisstam
date: 2026-12-14
standing: true
id: l-5da9a518
scope: repo
status: active
src: init-review
---

## Tried and ruled out
- Split screen and floating window actions did nothing on a ColorOS phone without throwing an error. No public API detects the split screen problem, so the feature was removed, while floating windows are shown only where the system reports support.
- In the code: Do not re-add split screen (GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN / FLAG_ACTIVITY_LAUNCH_ADJACENT). Keep floating actions gated on FEATURE_FREEFORM_WINDOW_MANAGEMENT (AppRepository.freeformSupported).

_From PR #7 here, Jul 5._
