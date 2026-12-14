---
title: "Screen-reading test tools close the dock menus, faking an app bug"
author: Alkisstam
date: 2026-12-14
standing: true
id: l-a6c7e2dc
scope: repo
status: active
src: init-sessions
---

## Watch out
- The app menu seemed to close by itself during emulator testing. The cause was the UI dump tool triggering the app's accessibility service, and time went into a wrong keyboard explanation.
- In the code: Do not run `uiautomator dump` while a dock panel or app menu is open; it closes all overlays. Use screenshots and tap by position.

_From past Claude sessions here, Dec 4._
