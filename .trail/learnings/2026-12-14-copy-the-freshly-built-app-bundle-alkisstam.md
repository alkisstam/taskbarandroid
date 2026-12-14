---
title: Copy the freshly built app bundle before uploading to the Play Store
author: Alkisstam
date: 2026-12-14
standing: true
id: l-86478ba0
scope: repo
status: active
src: init-sessions
touches:
  - app/release/app-release.aab
---

## Watch out
- The release build does not update the file at the upload path, so an upload without copying would use an old bundle.
- In the code: After `./gradlew bundleRelease`, copy the output over `app/release/app-release.aab`, confirm its version, then run `fastlane android deploy`.

_From past Claude sessions here, Dec 13._
