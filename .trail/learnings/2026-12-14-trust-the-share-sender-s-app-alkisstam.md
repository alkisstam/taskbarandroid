---
title: "Trust the share sender's app only when it did not name itself"
author: Alkisstam
date: 2026-12-14
branch: fix/security-lows
cost: { minutes: 13, tokens: 64636 }
id: l-2122f39d
scope: repo
status: active
src: agent
touches:
  - app/src/test/java/com/alkisstam/taskbar/service/DockBlurWindowTest.kt
  - app/src/main/java/com/alkisstam/taskbar/data/ClipboardRepository.kt
  - app/src/main/java/com/alkisstam/taskbar/data/NotificationHistoryRepository.kt
  - app/src/main/java/com/alkisstam/taskbar/service/ClipboardShareActivity.kt
  - app/src/main/java/com/alkisstam/taskbar/viewmodel/AppMenuViewModel.kt
  - app/src/test/java/com/alkisstam/taskbar/service/ClipboardShareActivityTest.kt
  - app/src/test/java/com/alkisstam/taskbar/viewmodel/AppMenuViewModelTest.kt
  - analysis/taskbar/SECURITY_FINDINGS.md
  - analysis/taskbar/security_remediation.patch
---

## Decided
The clipboard's "from <app>" label uses the system-recorded caller, and falls back to "System" whenever the sending app put its own referrer on the share intent. A sender-supplied referrer is returned as-is by the platform, so any app could pose as a bank or browser.

## Tried and ruled out
- Using the platform-verified launching package (Android 14+): it is only filled in when the sender opts in to sharing its identity, which almost no app does, so nearly every clip would lose its real source label.

## Watch out
- Not yet checked on a device whether the system share sheet adds a referrer itself when it forwards a share. If it does, every share would read "System"; check with a share from Chrome before release.
- Android's JSON parse errors quote the input text, so logging the exception object dumps stored clips and notifications into logcat. Log the exception class only.

In the code:
- ClipboardShareActivity.trustedReferrerHost (checks Intent.EXTRA_REFERRER and EXTRA_REFERRER_NAME), used by callerPackageLabel
- ClipboardShareActivity.isAllowedStream strips a "userId@" authority prefix before comparing with <package>.fileprovider
- ClipboardRepository / NotificationHistoryRepository parse failures: Log.w(..., "...: ${e.javaClass.simpleName}")
