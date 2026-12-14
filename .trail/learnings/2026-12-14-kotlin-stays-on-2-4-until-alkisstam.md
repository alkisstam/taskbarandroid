---
title: Kotlin stays on 2.4 until the dependency injection library supports 2.5
author: Alkisstam
date: 2026-12-14
standing: true
id: l-9c3411c8
scope: repo
status: active
src: init-review
---

## Tried and ruled out
- Upgrading to Kotlin 2.5.0 broke the build with Hilt 2.61, which can only read metadata up to 2.4.0.
- In the code: Keep Kotlin at 2.4.21. Retry 2.5 only with a Hilt release newer than 2.61; the failure shows in hiltJavaCompileDebug.

_From PR #18 here, Dec 8._
