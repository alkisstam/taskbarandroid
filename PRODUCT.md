# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Phone multitaskers: people who move between apps all day on an Android phone and want their pinned apps and controls at hand without going to the home screen first.

Tablets are supported, but large-screen users are not the primary audience.

## Product Purpose

Floating Dock is a system overlay dock that renders above every other app. A gesture on a small pill at the screen edge brings up pinned apps, an app menu, search, quick controls and panels, so the user can launch, adjust or look something up and return to what they were doing.

It succeeds when the user finishes the detour without leaving the app they were in.

## Positioning

Everything in one overlay: apps, search, controls, clipboard, notes, calculator, notification history and music are all reachable above any app, without leaving it.

## Operating Context

- The dock appears over unknown content: any app, any wallpaper, light or dark.
- Use is brief and interrupts another task. The dock is summoned, used and dismissed, unless the user turns on Pin Dock.
- It shares the screen with the navigation bar or gestures, keyboard, notification shade and lock screen, and hides or yields around them.
- The app's own screens are onboarding and a four-tab settings screen: General, Apps, Controls, Design.
- Behavior differs by manufacturer, notably for background blur, floating windows and battery limits.

## Capabilities and Constraints

- Android 8.0 (API 26) and up. Dynamic color and background blur need Android 12+; older versions get a fallback.
- "Draw over other apps" is the only required permission. All others are optional and unlock specific features.
- The optional accessibility service lets the dock draw above the navigation bar, detect the keyboard, shade and home, and run system actions. Without it, the dock can block taps on sensitive screens in other apps.
- Floating windows need built-in device support or the free Shizuku app.
- Split screen was removed because some phones silently ignore it. Do not add it back.
- Clipboard, notes and settings stay on the device. Crash and diagnostic reports go to Firebase Crashlytics.
- Settings can be backed up and restored.

Terminology: dock, pill (trigger pill; "handle" in onboarding), icons pill, app panels, App Menu, Quick Controls, Pin Dock, Hold and Drag.

## Brand Commitments

- App name: Floating Dock. Play Store title: "Floating Dock - Taskbar".
- Sold as a one-time purchase on Google Play, with no ads, subscriptions or in-app purchases. Never describe it as free.
- App icon: `app/src/main/ic_launcher_store-playstore.png`.

## Evidence on Hand

- Store listing in `fastlane/metadata/android/`, release history in `CHANGELOG.md`, feature list in `README.md`.
- Legal pages: `docs/privacy-policy.html`, `docs/terms.html`.
- Contrast tests: `app/src/test/java/com/alkisstam/taskbar/ui/theme/GlassContrastTest.kt`.
- The repository has no store screenshots, testimonials, press, user counts or benchmarks. Do not invent them.

## Product Principles

1. Keep the user in their app: every feature should be reachable, usable and dismissible from the overlay.
2. Give the screen back: get out of the way as soon as the task is done, and never block the app underneath longer than needed.
3. One place, not many: new tools join the existing dock and panels instead of becoming separate destinations.
4. Readable and operable by everyone, over any background, in every supported language.

## Accessibility & Inclusion

Required for all future design work:

- WCAG AA text contrast (4.5:1 for normal text), including over glass and with wallpaper-derived accents.
- TalkBack, keyboard focus and large font sizes. TalkBack has not been tested yet, so treat support as a requirement, not a verified fact.
- All 17 languages: translate every new string, and keep layouts working right to left in Arabic and Hebrew.
