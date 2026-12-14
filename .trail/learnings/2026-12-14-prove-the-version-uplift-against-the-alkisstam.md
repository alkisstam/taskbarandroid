---
title: "Prove the version uplift against the commit that ended it, not against later feature work"
author: Alkisstam
date: 2026-12-14
branch: main
cost: { minutes: 1, tokens: 1555 }
id: l-0da13c4a
scope: repo
status: active
src: agent
touches:
  - app/build.gradle.kts
  - gradle/libs.versions.toml
---

## Decided
The version uplift (Gradle, AGP, Kotlin, targetSdk bumps in app/build.gradle.kts and gradle/libs.versions.toml) was done in place in the real repo, so there is no separate old and new copy to compare. The owner chose to verify only the uplift: old = the commit the test baseline was recorded on, new = the commit that ended the last uplift phase. Feature work merged after the uplift is out of scope for that proof.

## Tried and ruled out
- Comparing the baseline against current main: it also brings in feature work, so new and changed tests show up as differences a person has to sort out, and they say nothing about the uplift.
- Pointing the "legacy" link at the repo itself: then old and new are the same tree and the comparison proves nothing.

## Watch out
- The verify tooling counts the old copy as "changed since the analysis began" because the baseline commit is newer than the preflight date. That gap comes from the in-place edits, not from a broken setup.
- The uplift's defect-fix phase changed or added test files under app/src/test, which the proof flags for a person to review.

In the code:
- old = b9738f4, extracted with `git archive` into legacy/taskbar (gitignored /legacy/)
- new = 69f74ce, extracted into modernized/taskbar-uplifted (gitignored /modernized/); app/google-services.json and local.properties must be copied in for it to build
- suite: `./gradlew testDebugUnitTest --rerun-tasks`, compared with analysis/taskbar/BASELINE.md
