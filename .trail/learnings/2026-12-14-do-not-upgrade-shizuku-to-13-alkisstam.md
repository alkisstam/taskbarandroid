---
title: "Do not upgrade Shizuku to 13: needs code changes, fixes nothing for us"
author: Alkisstam
date: 2026-12-14
standing: true
id: l-071960a2
scope: repo
status: active
src: init-sessions
touches:
  - "app/src/main/java/com/alkisstam/taskbar/data/AppRepository.kt#AppRepository.shell"
---

## Tried and ruled out
- Version 13 hides the call the app uses to run shell commands for floating windows. The team chose to stay on 12.1.0 unless it breaks on a new Android version.
- In the code: Keep Shizuku 12.1.0. `shell()` in AppRepository.kt uses `Shizuku.newProcess`, which is private in 13. Ignore the weekly report's 12 to 13 item.

_From past Claude sessions here, Dec 8._
