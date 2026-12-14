---
title: Change media volume in steps because some phones block setting it directly
author: Alkisstam
date: 2026-12-14
standing: true
id: l-159ea607
scope: repo
status: active
src: init-review
---

## Watch out
- On Oppo, OnePlus and Realme phones the media slider moved but system volume never changed, because these systems reject setting an exact media volume. The declared audio permission name was also wrong.
- In the code: Use adjustStreamVolume RAISE/LOWER toward the target, not setStreamVolume, for STREAM_MUSIC, and reflect the resulting volume in the UI. The manifest permission is MODIFY_AUDIO_SETTINGS.

_From PR #9 here, Jul 5._
