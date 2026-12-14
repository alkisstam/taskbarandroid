---
title: Blurring only behind the dock needs its own separate window
author: Alkisstam
date: 2026-12-14
standing: true
id: l-21fdddba
scope: repo
status: active
src: init-review
---

## Decided
- The existing blur-behind flag always blurs the whole screen. Blur limited to a window's bounds is only available on a Window, so a separate dock-sized one was added.
- In the code: For dock-only blur use DockBlurWindow (Window.setBackgroundBlurRadius, Android 12+), not FLAG_BLUR_BEHIND, which is for full-screen blur such as Clipboard and search.

_From PR #11 here, Sep 27._
