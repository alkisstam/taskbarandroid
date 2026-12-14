---
title: "Don't guess the keyboard is open from how much screen is covered"
author: Alkisstam
date: 2026-12-14
standing: true
id: l-a6723419
scope: repo
status: active
src: init-review
---

## Watch out
- During lock screen dismissal the system bars animate in and shrink the visible area, so the app mistook this for a keyboard and left the dock permanently hidden after unlock.
- In the code: Do not use getWindowVisibleDisplayFrame() with a size threshold in observeKeyboardVisibility(); use IME window insets.

_From PR #3 here, May 19._
