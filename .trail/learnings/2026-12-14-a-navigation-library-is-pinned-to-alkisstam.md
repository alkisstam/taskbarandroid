---
title: A navigation library is pinned to stop a crash on cancelled back swipes
author: Alkisstam
date: 2026-12-14
standing: true
id: l-8b46b070
scope: repo
status: active
src: init-review
touches:
  - app/build.gradle.kts
---

## Watch out
- Crashlytics showed a crash when a dialog or screen closed during a predictive back gesture. The latest activity library and Compose still pulled in the broken version.
- In the code: Keep the androidx.navigationevent:navigationevent 1.2.0 pin (version catalog and app/build.gradle.kts) until activity and the Compose BOM bring 1.2.0+ transitively. Check with dependencyInsight after bumps.

_From PRs #18, #17 here, Dec 8._
