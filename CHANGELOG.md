# Changelog

All notable changes to Floating Dock are documented here.

---

## [1.5.34] - 2027-01-01

A short hands-on tutorial shows new users how the dock works, and the glass look reaches the cards and sliders in the panels.

### Added
- **Hands-on tutorial** — after setup, you learn the basics on your real dock: open it with the pill, open and close Quick Controls, and close the dock. Each step moves on when you do it, and you can skip at any time. Replay it from Settings → General → About.

### Changed
- **Glass panels** — with Theme Style set to Transparent, clips, notes, to-dos, notifications and the volume and brightness sliders now match the glass look of the dock.
- **Completed to-dos** — they are crossed out without fading, so they stay readable.
- **Pill wording** — the welcome screens now say "pill" instead of "handle", like the rest of the app.

### Fixed
- **Dock after setup** — the dock now starts when you finish setup, if Draw over other apps is granted.
- **Right edge in setup** — if you kept the preselected Right edge without tapping it, swiping up on the pill did not open the dock. It now does.
- **Volume panel on short screens** — the top of the panel was cut off. The sliders are now shorter there, so everything fits.

---

## [1.5.33] - 2026-12-28

Settings are easier to find your way around, harder to change by accident, and work better with screen readers.

### Changed
- **Clearer General, Apps and Controls tabs** — related settings now sit together. The app menu's settings share one App Menu card, Enable Pin Dock moved to the General tab, and Reset moved into Backup & Restore.
- **Undo and confirmations** — removing a pinned app, a hidden app or an active control now offers Undo. Deleting a panel, restoring a backup or leaving a panel with unsaved changes asks first.
- **Opacity instead of Transparency** — the sliders showed 100% when the dock or pill was fully solid, so they are now called Opacity. Your values stay the same.
- **Hide Apps** — apps stay in place with a tick when you select them, so a second tap no longer hides the next app.
- **Panels** — a panel needs a name and at least one app before you can save it.
- **Opened cards** — a card you open, and the custom color picker, now scroll clear of the tab bar.
- **Battery steps** — the General tab shows only the steps for your phone's brand when it is known.
- **Translated color names** — color names and System Default now appear in your language.

### Fixed
- **Reordering Active Controls** — dragging did nothing until the order had been changed once. It now works right away.
- **Missing controls** — the list of all controls was cut off after 12. All of them now show.
- **Tint color check** — with the theme set to System, the check could appear on a light color when you had picked a dark one. It now shows on the color you picked and on its light or dark partner.
- **Pill preview** — the preview now matches the pill's real color and side, including in right-to-left languages.
- **Slider values** — sliders stop on whole steps, and percentages no longer read 1 too low.
- **Screen readers** — switches, sliders, menus, colors and remove buttons in settings now say what they are, and you can tap a switch's text to change it.

---

## [1.5.32] - 2026-12-25

The glass look reaches every control in settings, text is easier to read, and the Design tab is easier to find your way around.

### Changed
- **Clearer Design tab** — settings are regrouped into Theme, Dock Size & Appearance, App Icons, Pill Size & Appearance and Pill Gestures, and each section lists its main settings under its title. The Extras section is gone; its settings moved into these sections.
- **Easier-to-read text** — descriptions, app names, control labels and the dock's time, date and battery line are slightly larger, and setting names stand out from their descriptions.
- **Glass controls in settings** — with Theme Style set to Transparent, the buttons, switches, sliders, menus and dialogs in settings, the welcome screens and Quick Settings now match the glass look of the dock and panels. Solid keeps its plain controls.
- **Clearer dialog edges** — dialogs now have a thin outline in both the Transparent and Solid styles, so they stand out from the settings behind them in dark mode.
- **Selected option in menus** — drop-down menus in settings now highlight the option you have chosen.

### Fixed
- **Hard-to-read accent color** — with some wallpaper colors, such as the blue on Samsung phones, titles, values and buttons were too faint against their cards. The color is now darkened in light mode or lightened in dark mode just enough to read easily.
- **Sliders with a keyboard** — the slider you are on now shows a clear outline when you use a keyboard.
- **Switch pushed off screen** — with large text or a longer language, the switch for "Show control labels" could end up off screen. Long labels now wrap onto a second line.

---

## [1.5.31] - 2026-12-24

A new glass look for the dock, panels and settings.

### Changed
- **New glass look** — the dock, app menu, panels and tab bars now look like frosted glass, with light edges, softer corners and matching spacing throughout, in light and dark mode.
- **Transparent style on by default** — Theme Style is now Transparent, with Tint over blur on, unless you already chose these yourself. To go back to a solid look, choose Settings → Design → Theme Style → Solid.
- **Easier to read and navigate** — the dock's time, date and battery line has stronger contrast, and buttons show a clearer outline when you use a keyboard.

### Fixed
- **Missing Screenshot, Power and Lock buttons** — these quick controls could disappear from the dock after an app update even though they were turned on. They now come back as soon as the accessibility service connects.
- **App language** — every language in the language list now comes with the app, so your choice works even if your phone doesn't use that language.
- **Blur edge on Samsung phones** — the blur behind Quick Settings, Notes, Clipboard and Notification History now follows the panel's rounded shape instead of ending in a hard line below the status bar.
- **Notification History cards** — cards no longer show a red background unless you are swiping them away.
- **Quick Settings tabs** — the name of the selected tab is no longer cut off.

---

## [1.5.30] - 2026-12-21

The dock no longer slips down over the navigation buttons.

### Fixed
- **Dock covering the navigation buttons** — after using an app that hides the navigation bar, the dock could open lower than set and cover the navigation buttons until the service was restarted. It now always keeps the navigation bar's space below it.

---

## [1.5.29] - 2026-12-16

Hide the icon inside panels, plus security and privacy fixes for the lock screen, sharing and logs.

### Added
- **Hide icon in app panels** — a new "Hide icon in panel" option when you add or edit a panel in Settings → Apps removes the icon from the open panel. Its icon in the pill stays. Swipe down on the panel or tap outside to close it.
- **Hide icon in the Quick Controls panel** — the same option in Settings → Controls → Quick Controls.

### Fixed
- **Repeated Shizuku requests** — phones with built-in floating window support are no longer asked for Shizuku access each time an app opens in a floating window. You can still allow it in Shizuku's app list to have window sizes and positions remembered.
- **Quick Settings on the lock screen** — the Quick Settings panel no longer opens over a secure lock screen, like the clipboard, notes and notification history panels.
- **Shared items' source** — an app that shares an item into the clipboard can no longer make it look like it came from a different app.
- **Sharing the app's own files** — a share that points back at the app's own clipboard files is rejected in every form.
- **Private text in logs** — if a stored clipboard, notes or notification history file can't be read, the log no longer includes its contents.

---

## [1.5.28] - 2026-12-13

Hide the Quick Controls and Music icons, and choose floating windows separately for the dock and the drawer.

### Added
- **Hide Quick Controls icon** — with Auto Reveal Controls on, a new option removes the Quick Controls icon from the pill above the dock. The panel still opens with the dock.
- **Hide Music icon** — a new Music Panel option removes the Music icon from the pill. The music panel then opens on its own when media starts playing.

### Changed
- **Floating on tap, per place** — "Open apps floating on tap" is now two options: one for the dock (pinned apps and app groups) and one for the app drawer (app grid, recent apps and search). Your current choice carries over to both.
- **Music Panel settings** — Always Show Panel and Hide Music Icon only appear when Show Music Panel is on.

---

## [1.5.27] - 2026-12-11

Pick a color for the pill.

### Added
- **Pill color** — Settings › Design › Pill Size & Appearance has a new Color option with Default, White, Black, Blue, Green, Orange and Pink, or any custom color. Transparency still sets how see-through it is.

### Changed
- **Side pill width** — on the left and right edges the pill's width now goes up to 20dp. Wider pills are narrowed to 20dp. The bottom pill is unchanged.
- **No pill shadow** — the pill no longer draws a gray shadow beside it.

---

## [1.5.26] - 2026-12-06

Reliability fixes for the dock, notifications and calculator.

### Fixed
- **Dock after updates** — the dock starts again on its own after the app updates, even without the accessibility service.
- **Damaged data** — if the settings, clipboard or notification history file is damaged, it is reset instead of crashing the app on every save.
- **Dock launches count** — apps opened from the dock or an app group now show up in recent apps and the most-used sort.
- **Notification buttons** — action buttons that open an app now work on Android 14 and later.
- **Notification history** — an older copy of a notification arriving late no longer replaces the newer one.
- **Calculator** — an invalid function result shows Error instead of a wrong number, powers group right to left (2^3^2 = 512), and very small results show their digits instead of 0.
- **To-do hint** — the empty to-do placeholder is now translated.
- **Back swipe** — cancelling a back swipe while a dialog or screen is closing no longer crashes the app.

---

## [1.5.25] - 2026-12-04

Better on foldables, in landscape and in split-screen.

### Fixed
- **Settings keep their state** — open dialogs, typed text and expanded sections survive rotating, folding and resizing.
- **Setup in landscape** — onboarding pages scroll instead of cutting off their buttons.
- **Cutouts and nav bar** — Settings and setup stay clear of the camera cutout and navigation bar in landscape.
- **Narrow windows** — in split-screen or a pop-up window all four Settings tabs stay reachable, and the pill size sliders use the full screen, not the window.
- **Panels on foldables** — calculator, notes, clipboard edits and notification replies keep what you typed when you fold or unfold.
- **Pill position** — the pill stays on screen after rotating or folding, even with a large offset set on the bigger screen.
- **Lock screen on fold** — folding to the lock screen now hides the dock and open panels until you unlock.
- **Mouse on a pinned dock** — the scroll wheel and hover now work.

### Changed
- **Android 17** — opening a notification from history uses the newer background-launch opt-in.

---

## [1.5.24] - 2026-12-02

A smarter notification history panel.

### Added
- **App filter pill** — a floating pill at the top of Notification History shows every app with notifications; tap an icon to see only that app, tap again to see all. It hides as you scroll down and comes back when you scroll up.
- **Reply from the panel** — messaging notifications get a Reply button that opens a text field, so you can answer without leaving what you're doing.
- **Conversation history** — messaging notifications show the recent conversation, with earlier messages one tap away.

### Fixed
- **Opening notifications** — tapping a notification now opens what it's about (for example, that exact email) instead of the app's home screen.
- **Stale actions** — buttons like "Mark as read" or "Done" disappear once used, or once the notification is cleared, instead of staying forever.
- **Actions after restart** — notifications still in the shade keep their buttons and tap target after the app restarts.
- **Missing icons** — system notifications (such as screenshots) now show their app icon.

---

## [1.5.23] - 2026-11-28

A full Material 3 look across the app.

### Changed
- **Material 3 everywhere** — every screen, panel, button, tab bar, chip and pop-up now uses Material 3 components, including the app's window theme and the "update downloaded" prompt.
- **Clipboard filters** — the All, Text, Images, Files and Links filters are now Material 3 chips.
- **Pill tint** — the Light/Dark choice is now a segmented button.
- **Calculator, music and brightness controls** — the keys, play/pause button and auto-brightness toggle are now Material 3 buttons, with proper press feedback.

---

## [1.5.22] - 2026-11-27

Smoother panel animations.

### Changed
- **Panel animations** — the quick controls, app panels, music panel and app menu now fade and zoom in and out, like the icons pill, instead of sliding.

### Fixed
- **Music panel and app menu** — opening the app menu no longer makes the music panel fade out in the middle of the screen.

---

## [1.5.21] - 2026-11-26

Android 17 support, lock screen privacy, and a large round of reliability fixes.

### Changed
- **Android 17** — Floating Dock now targets Android 17 and is built with the latest Kotlin, build tools and libraries.

### Fixed
- **Private panels on the lock screen** — Clipboard, Notes and Notification History no longer open from the dock while a PIN, pattern or password lock is active.
- **Shares ignored** — text shared by apps that label it with a character set (such as some browsers) is now saved to the clipboard instead of being skipped.
- **New clips dropped** — with 100 or more pinned clips, a newly shared clip is no longer discarded right away.
- **Broken clips taking up space** — clips whose file is gone (for example after restoring a backup) are cleared out instead of quietly using history slots.
- **Notes and to-dos emptied** — editing a note or to-do to blank text is no longer saved, and edits are trimmed like new entries.
- **Notification History** — notifications that only carry expanded text are no longer saved blank, and a damaged history is kept instead of being overwritten.
- **App panels lost** — one damaged app panel no longer wipes out all your panels.
- **Backup restore** — sizes and transparency values from a backup are kept within the settings' ranges, and an error is shown if the backup file can't be opened or saved.
- **Caffeine** — your normal screen timeout is put back after Reset All Settings and in more situations when Caffeine is turned off.
- **Hidden apps** — apps you hide no longer appear in the Recent apps row.
- **Dock coming back** — a dock you unpinned while the keyboard or notification shade was open no longer reappears when they close.
- **Dock closing on the home screen** — closing a dock panel or the notification shade on the home screen no longer closes the dock.
- **Panels over the dock** — sheets no longer overlap the dock for a moment when first opened on phones with a tall navigation bar.
- **Do Not Disturb tile** — the dock's DND button updates when Do Not Disturb is changed from the system.
- **Quick Settings tile** — the Floating Dock tile shows whether the dock is really running.
- **Pin Dock** — turning off the Pin Dock button in settings also unpins the dock, so it doesn't pin itself again later.
- **Floating windows** — the alternate launch option opens apps normally when Floating Windows is turned off.
- **Icon packs** — an app that the icon pack doesn't cover keeps its own icon instead of borrowing one meant for another screen of the app.
- **Music panel** — a music panel you closed stays closed after the dock restarts.
- **Pill gestures** — an unrecognized saved gesture no longer turns on Show Dock by itself.

---

## [1.5.20] - 2026-11-23

Calculator and reliability fixes.

### Fixed
- **Calculator powers** — powers are now worked out before multiplication and division, so 2 × 3 ^ 2 gives 18 instead of 36.
- **Calculator after an error** — typing a number or operator after an Error result starts a new calculation instead of continuing from 0.
- **Uninstalled apps reappearing** — an app you uninstall while the app list is loading no longer shows up again in the dock or app menu.
- **Floating windows leaving a system setting on** — if Floating Dock is closed during a Shizuku floating launch, the device's freeform settings are put back the next time it starts.
- **Leftover shared files** — a file shared to the clipboard that fails to save no longer stays behind in storage.
- **Taps reaching the app behind the App Menu** — closing and quickly reopening the App Menu no longer lets taps pass through to the app underneath for a moment.
- **Backup restore crash** — restoring a damaged or hand-edited backup with an invalid App Menu column count no longer crashes the App Menu.
- **Dock stuck half-open** — swiping up on the pill and sliding back down before letting go no longer leaves the dock partly revealed, and a diagonal swipe no longer runs the swipe-in action and opens the dock at the same time.
- **Brightness range** — the brightness slider and the pill's hold & drag gesture use your phone's full brightness range on devices that use a wider scale.

---

## [1.5.19] - 2026-11-20

Material 3 Expressive shapes and controls, and a new way to edit app panels.

### Added
- **New icon shapes** — Arrow, Pixel Circle and Sunny join the Icon Shape options, each changing shape when pressed.
- **More app panels** — you can now create up to 5 app panels instead of 3.

### Changed
- **Material 3 shapes** — Cookie, Clover and the circle used in press animations now use the official Material 3 Expressive shapes.
- **App panel editor** — in Settings › Apps, Add Panel sits below your panels and opens a pop-up to set the panel's name, icon, apps and visibility, with Cancel and Save. Each saved panel shows as a preview of how it looks on the dock; tap it to edit or delete it.
- **Settings buttons** — choices with up to three options (theme style, hold & drag, dock edge padding, All Apps button side, app order) are now connected button groups. Longer lists (pill position, icon pack, icon shape, gestures, language) are split buttons that show the selected option's icon, such as the current icon shape.
- **App order** — reads "Sort by" with shorter Name, Install and Usage options.
- **Panel buttons fit the dock** — the buttons above the dock (Quick Controls, app panels, Music, Pin) shrink to fit when there are many of them.
- **Extras section** — Settings › Design has a new Extras section below Dock Size & Appearance. It holds the pill gestures (swipe in, swipe up, swipe down, double tap, hold & drag) and the dock appearance options (hide time & date, edge padding, All Apps button, icon pack, icon shape), so the Pill and Dock sections only keep size and position settings.
- **Matching button shapes** — the All Apps button and the quick control buttons now follow the selected icon shape, like your app icons. Default uses a circle and Square uses a squircle.
- **Open panel highlight** — the Volume, Brightness, Clipboard, Notes and Calculator buttons stay highlighted while their panel is open.

---

## [1.5.18] - 2026-11-20

Updated app framework, preparing for more icon shapes.

### Changed
- **Updated UI framework** — Floating Dock now runs on the latest Material 3 and Jetpack Compose, bringing rendering and stability fixes and laying the groundwork for new Material 3 Expressive icon shapes.

---

## [1.5.17] - 2026-11-14

New icon shapes with playful animations, and menus that stay out of your way.

### Added
- **New icon shapes** — Cookie, Clover and Pebble join the Icon Shape options, and Squircle now has smoother corners.
- **Shape animations** — dock and app grid icons change shape while you press them, and the All Apps button turns into a cookie when the App Menu opens.
- **Icons in settings menus** — the options in gesture, pill, hold-and-drag, All Apps button, theme style, app order and icon shape menus now show an icon; icon shapes show a preview of the shape.

### Changed
- **Long-press menus don't cover the icon** — the menu for dock and App Menu icons opens just above the icon, toward the side with more room, and is only as wide as its text.
- **Sort menu** — the App Menu sort menu opens above the search bar, next to the button, instead of in the bottom corner.
- **Settings menus open centered** — dropdowns in settings and the Quick Settings panel open in the middle of the screen with rounded corners, fit their text, and scroll when the list is long.
- **Panels sit closer to the dock** — the Quick Settings, notification, clipboard, notes, calculator, volume and brightness panels open just above the dock, with the same small gap as the icons pill. The music panel hides while the Quick Settings, notification, clipboard or notes panel is open and comes back when it closes.

### Fixed
- **Crash when a text field opens** — opening search, the note composer or a pill slider's value editor could crash the app on some devices if the field took focus before it was drawn.

---

## [1.5.16] - 2026-11-10

A new About section, plus calculator, caffeine, clipboard and privacy fixes.

### Added
- **About** — at the end of the General tab: the app version, the latest What's New, the Privacy Policy and the Terms of Service.

### Changed
- **Turning off notification history deletes it** — turning off the Notification history control, or all quick controls, now deletes the stored notifications instead of only stopping new ones.

### Fixed
- **Floating windows leaving a system setting on** — opening an app in a floating window through Shizuku always puts the device's freeform settings back, even when the launch fails.
- **Calculator wrong after a negative result** — continuing from a negative result, such as −3 × 2, now gives the right answer instead of 0.
- **Messages in English only** — the backup export and restore errors and the "No media playing" message are now translated.
- **Caffeine keeps the screen on after the dock stops** — stopping the dock while Caffeine is on now puts your normal screen timeout back right away, and a timeout you change later is no longer overwritten when the dock starts again.
- **Clipboard panel slow or crashing with large text files** — previews and copies read only the start of a shared text file instead of loading the whole file.
- **Empty clips after restoring a backup** — image, PDF and document clips whose file didn't come back with the backup are hidden instead of showing blank.
- **Safer sharing to the clipboard** — the share target only accepts files from other apps, so no app can make Floating Dock copy its own private data into a clip.
- **Less data in crash reports** — diagnostics no longer include the window names of other apps.

---

## [1.5.15] - 2026-11-01

Crash fix for older Android versions, a dock that fits its icons, privacy and backup fixes.

### Changed
- **Notes in your backup** — notes, to-dos and clipboard items are now included in Android's device backup and phone-to-phone transfer. Shared files themselves are not backed up, so restored file clips show without a preview.
- **Update prompt** — when an update has downloaded, a dialog with Restart and Cancel replaces the bar at the bottom of the screen.
- **Clipboard stays open after viewing a clip** — after you open an image, file or link from the clipboard or notes panel and go back, the panel and dock reopen where you left them. Going to the home screen or another app doesn't reopen them.
- **Dock fits its icons** — the dock, the quick controls panel and app group panels shrink to fit their icons and stay centered; the dock width setting is now the maximum. The icons pill lines up with the dock's edge and the music panel matches its width.
- **Center the icons pill** — new Behaviour option, Align Icons Pill Centered, shows the icons pill in the middle above the dock.

### Fixed
- **Crash on Android 8, 9 and 10** — the dock no longer crashes when it reads the status bar size on these versions.
- **Notification history only when you use it** — notifications are now saved only while Quick Controls and the Notification history control are turned on. Granting notification access just for the music panel no longer stores your notifications.
- **Shared text files use up storage** — removing a shared text file from the clipboard, or letting it drop off the 100-item limit, now deletes the file.
- **Shared images saved as JPG** — PNG, GIF, WebP and other images keep their original format, so apps you share them to get the right file type.
- **Restoring a backup stops the dock** — restoring a backup no longer changes whether the dock is running, so the settings screen and auto-start after reboot stay correct.
- **Quick Settings tile without permission** — if Floating Dock can't draw over other apps, the tile opens the app instead of turning on an invisible dock. The tile label is now translated.
- **Fuzzy search flicker** — the fuzzy search setting no longer shows as on for a moment before loading.
- **Battery use with the screen off** — the fullscreen check behind Auto-hide in fullscreen pauses while the screen is off.
- **Music panel gap** — above the icons pill or an open panel, the music panel no longer sits higher than it does above the dock alone.

---

## [1.5.14] - 2026-11-01

Stability fixes, tablet and landscape layouts, bigger dock icons, and a new custom color picker.

### Added
- **Hide App Menu** — a new toggle at the bottom of the Apps tab removes the App Menu button from the dock. A pill gesture can still open the menu.
- **Hide time, date & battery** — a new toggle under Corner Radius in Dock Size & Appearance hides the dock's info line, leaving equal space above and below the icons.

### Changed
- **Custom color picker** — the custom surface tint now uses a palette grid with a light-to-dark shade strip and a hex readout, replacing the R/G/B sliders.
- **Bigger dock icons** — Pinned App Icon Size and Quick Controls Size now go up to 120dp (was 60dp). The dock grows taller on its own when the icons no longer fit its Dock Height.
- **Tablets and landscape** — the All Apps menu, clipboard, notes, notifications, Quick Settings and calculator stop growing past a comfortable width and stay centered on tablets. In phone landscape they stay clear of a side navigation bar or camera cutout, the All Apps menu hides the recent apps row to make room for the grid, and the calculator shows its display and keypad side by side.
- **Calculator scientific keys** — the handle is easier to grab: swipe up from anywhere near it, or tap it, to show or hide the scientific keys.

### Fixed
- **Crash on launch on some devices** — devices that report Android 14 but are missing its system colors no longer crash when opening the app; they use the built-in color theme instead.
- **Freezes while music plays** — the dock no longer re-copies the album art on every play, pause, seek or buffering change, which could make the app stop responding.
- **Privacy in crash reports** — crash reports no longer include other apps' package names or on-screen text.
- **All Apps menu gaps on other screens** — on phones with a tall status bar or camera cutout, the top of the menu no longer slides under the status bar, and the top and bottom gaps stay equal when the dock runs without the accessibility service.
- **Panels under the status bar** — clipboard, notes, notifications and Quick Settings no longer start under the status bar.
- **Dock missing after unlock** — if the dock and pill stay hidden after unlocking, opening Floating Dock's settings brings them back.
- **See-through dock after battery saver** — turning battery saver off while the dock is showing no longer leaves it fully transparent without blur.
- **Blur settings on devices without blur** — Blur and blur tint settings are hidden on devices that can't blur, instead of doing nothing.

---

## [1.5.13] - 2026-10-28

Fullscreen All Apps menu with the search at the bottom, and an Icon Size setting for it.

### Changed
- **Fullscreen All Apps menu** — the menu is now a large rounded card filling the screen, with equal gaps at the top and bottom. Search is a pill at the bottom with the sort (three-dots) menu beside it. Opening it hides the dock and the icons pill and closes any open panel; tap outside the card or press Back to close it and the dock comes back.
- **Icon Size replaces Rows** — Settings → Apps → App Grid. The Rows slider did nothing once the menu filled the screen; Icon Size (32–120dp, default 48dp) sets the size of app icons in the menu and its recent apps row. Large sizes shrink to fit the column. Included in backup/restore.
- **Panels close from their own icon** — each app panel and the Quick Controls panel now shows its icon on the App Menu side, lined up with the App Menu button; tap it to close the panel.
- **Tapping outside closes the dock and the open panel together** — and the next time the dock opens, that panel comes back. Launching an app from a panel also brings it back next time; closing a panel with its icon or by swiping down doesn't.

### Fixed
- **Show App Menu and Search Apps pill actions revealing the dock** — closing the menu or search opened from the pill no longer brings up a dock that was hidden.
- **Auto-hide in Fullscreen** — now detects apps and games going fullscreen, and hides the pill as well as the dock, like Auto-hide in Landscape. Leaving fullscreen brings back a pinned dock.
- **Pill disappearing after a few seconds** — on some devices a system window was mistaken for the notification shade and kept the pill hidden until you switched apps. The pill now comes back within 15 seconds.
- **Pill swipes not registering on some devices (Pixel)** — swipe up and swipe down on the pill are now measured over the whole swipe, so slower swipes and high touch-rate screens trigger reliably. A swipe direction set to Disabled no longer blocks the others.
- **Back gesture over side pills** — with Swipe In Action set to Disabled, side pills no longer block the Back gesture.
- **Swipe Sensitivity** — Settings → Design → Pill Size & Appearance, under Trigger Area. Sets how far you swipe on the pill before a gesture triggers (4–40dp, default 8dp). Included in backup/restore.
- **Restrict Trigger to Pill is back** — Settings → Design → Pill Size & Appearance, under Trigger Area, for Left, Right and Both pills while Swipe In Action is Disabled. Turn it off to use the whole edge for pill gestures. On by default; a setting from before 1.5.12 is kept. Included in backup/restore.

---

## [1.5.12] - 2026-10-25

App panels in a pill above the dock, open apps in floating windows, swipe in on side pills without triggering Back, every pill gesture configurable, new App Menu and Search actions.

### Added
- **App panels** — Settings → Apps → Add Panel, under Pinned Apps - Main Dock. Up to 3 extra rows of apps, each with a name, an icon from 17 presets (tools, social, chat, productivity, work, media, music, photos, games, shopping, finance, travel, health, education, news, star, folder) and an on/off switch. Each enabled panel adds its icon to the pill above the dock; tap it and the panel slides in from that side, styled like the dock. Tapping an app works like a dock icon; long-press offers Remove from panel. Included in backup/restore.
- **Pinned apps picker** — the All Apps grid in Settings → Apps is gone. Tap + at the start of Pinned Apps - Main Dock (or a panel) to open a searchable app list; tap apps to add or remove them. The dock's Quick Settings panel shows the list inline.
- **Auto-hide Icons Pill** — Settings → General → Behaviour. Off by default. Hides the pill above the dock until you swipe up on the dock; swipe down to hide it again. It hides again whenever the dock hides. Included in backup/restore.
- **Floating windows** — Settings → General → Floating Windows. Off by default. Adds "Open in floating window" to the long-press menu of pinned apps, the app grid and search results. **Open apps floating on tap** (also off by default) makes a tap open the floating window, and the long-press menu offers "Open in fullscreen" instead. Works on devices with built-in floating window support; other devices need Shizuku installed and running. With Shizuku granted, each app's floating window size and position are remembered for the next launch. Both settings are included in backup/restore.
- **Swipe In Action** — Settings → Design → Pill Size & Appearance, for Left, Right and Both pills: swipe in from the pill to run an action. Off by default. Included in backup/restore.
- **Side pills block the Back gesture** — on gesture navigation, swiping in over a side pill no longer goes back; Back still works above and below the pill. Bottom pills keep the system home gesture as before.
- **Action dropdowns for every gesture** — side pills get Swipe In, Swipe Up, Swipe Down and Double-Tap dropdowns; bottom pills get Double-Tap and Swipe Up dropdowns in place of the old chips. Every dropdown offers the same actions.
- **Show App Menu and Search Apps actions** — new choices in every pill gesture dropdown: open the app menu or app search directly from the pill.

### Changed
- **Icons pill above the dock** — the dock no longer grows when you swipe up. A pill sits above the dock on the same side as the All Apps button, holding Quick Controls, your app panels, Music and Pin Dock, in that order. Tap Quick Controls and a panel styled like the dock (same width, height, corners, tint and glass) slides in from that side. Swipe the panel down or tap outside to close it.
- **Enable Quick Controls only hides its icon** — turning it off removes the Quick Controls icon from the pill; the pill stays while it holds any other icon.
- **Pin Dock moved to the pill** — the Pin Dock tile left the Quick Controls panel and is now the last icon in the pill. Enable Pin Dock no longer depends on Quick Controls.
- **Auto Reveal Controls** — renamed from Auto expand controls; opens the Quick Controls panel when the dock appears.
- **Music panel beside the pill** — with Music enabled, the Music button sits in the pill. The music panel matches the pill's height and rounded ends and slides in sideways from the pill's side. With 1–2 icons in the pill it sits beside it just above the dock; with more it sits above the pill. It returns to full width above an open panel.
- **Dock handle removed** — the strip with the drag handle at the top of the dock is gone, making the dock shorter.
- **Smaller gap between the dock and panels** — the App Menu, notes, clipboard, notifications, volume, brightness, calculator and music panels sit about half as far above the dock.
- **Only the pill responds to gestures** — Restrict Trigger to Pill is removed; the trigger area is now always the pill itself.
- **Side pill height capped at 200dp** — the most Android lets an app block from the Back gesture. Taller side pills are shortened to 200dp.
- **Actions kept when changing position** — switching the pill between bottom and sides no longer resets its gesture actions.
- **Swipe Up off by default** — Double-Tap shows the dock by default; Swipe Up starts disabled. Only affects settings never changed.
- **Hold and Drag hidden on bottom pill with gesture navigation** — it clashes with the system home and recents gesture, so it's hidden and turned off there. Still available on side pills and with button navigation.

### Fixed
- **Crash opening the pill's custom tint picker from the dock's Quick Settings panel** — the picker now opens inline instead of as a dialog, which the overlay can't host.
- **Dock and pill disappearing in Instagram, Camera, Maps and similar apps** — the camera, microphone or location indicator was mistaken for the notification shade, hiding the pill and the pinned dock until you switched apps.
- **Music panel jumping on open** — it no longer appears at the dock's row and drifts up into place, or moves while the dock slides in. When the dock appears it waits for the dock to settle before sliding out, and it hides straight away when the dock hides.
- **White flash when closing the All Apps menu** — with the transparent theme, the menu briefly showed a white background as it slid away. It now fades out cleanly.

---

## [1.5.11] - 2026-10-18

Pin the dock on screen from the controls strip, adjustable tint strength, dock and pill out of the way while typing.

### Added
- **Pin Dock quick control** — new tile, always first in the dock's controls strip: tap it to keep the dock on screen, tap again to unpin. While pinned, only the dock itself takes touches, so back gestures and the keyboard still reach the app underneath. Fullscreen, landscape and lock-screen auto-hide still apply when those options are on. Turn the tile off with Settings → Controls → Quick Controls → Enable Pin Dock (on by default). Included in backup/restore.
- **Tint strength slider** — Settings → Design, under Tint over blur (shown when it's on): sets how strongly the theme colour covers the glass (0–100%, default 80%). Included in backup/restore.
- **Hide under keyboard and notification shade** — while the keyboard is open the trigger pill hides and can't be touched, so the dock can't be pulled up by accident; it also hides while the notification shade is down. A pinned dock hides in both cases and comes back when they close. Needs the accessibility service.
- **Accessibility Service notice** — Settings → General → Overlay Status shows a highlighted notice when the accessibility service is off: the dock can block taps on sensitive screens in other apps, and the Floating Dock Quick Settings tile turns the dock off and on quickly when that happens. "I understand" hides it until the next launch, "Don't show again" hides it for good.
- **Trigger Area description** — the Trigger Area slider now explains what it does and that it's independent of the pill's width.

### Changed
- **New Design defaults** — Grain 2%, pill 4 × 100dp, Trigger Area 22dp. Only affects settings never changed (or after Reset).
- **Internal cleanup** — settings screen, backup/restore and dock code reorganised with no change in behaviour. Backup/restore now has automated tests checking that every setting survives an export and import.

---

## [1.5.10] - 2026-09-27

Frosted glass behind the dock and every panel, adjustable blur, foldable screen fix.

### Added
- **Dock-only background blur** — with Transparent on (Android 12+), the dock now frosts just the area behind it instead of the whole screen, clipped to the dock's rounded corners. The blur hides while the dock slides, expands, or collapses and fades back in once it settles. Devices or states without cross-window blur (battery saver, some OEMs) keep the plain translucent look.
- **Blur slider** — Settings → Design, next to Grain: sets blur strength (0–48dp, default 24dp) for the dock, search and full-screen panels; 0 turns it off. Included in backup/restore.
- **Samsung frosted glass** — One UI disables Android's standard window blur, so on Samsung phones the dock, app menu, search, volume, brightness, music, calculator, clipboard, notes, quick settings, notification history, long-press popups and dropdown menus now blur through Samsung's own API. The blur follows the dock frame-by-frame (no settle delay) and drops the theme tint for a cleaner look; inner backgrounds (quick control circles, cards, keys, sliders) go half-transparent to match.
- **Panel glass on other phones** — on Pixel, OnePlus/OPPO and other phones with Android's window blur, the app menu, volume, brightness, music and calculator panels now frost what's behind them too (needs the accessibility service). Like the dock, the blur hides while a panel moves and fades back in once it settles, and follows the Blur slider.
- **Tint over blur** — switch under the Blur slider that brings the theme colour back on top of the glass. Off by default, which leaves the dock and panels as pure glass on every phone with blur.

### Fixed
- **Black outer screen on foldables** — on fold/unfold the active display panel swaps; overlay windows left attached across the swap (especially accessibility overlays) could keep the outer screen black on Pixel Fold. Overlays now detach on the swap and re-attach once the display has settled.
- **Blur stuck on the lock screen** — locking the phone with clipboard, notes, quick settings or notification history open left the full-screen blur over the lock screen and always-on display until a panel was toggled again. Those panels now close when the screen turns off; unsent note text is kept.

---

## [1.5.9] - 2026-09-20

More pill gestures: new swipe-down actions, hold-and-drag for brightness and volume.

### Added
- **More swipe-down actions** — Settings → Design → Pill Size & Appearance's Swipe Down Action dropdown now also offers Take Screenshot, Toggle Flashlight, Lock Screen, and Disabled (turns the gesture off).
- **Hold and Drag pill gesture** — new "Hold and Drag" dropdown in the same section: hold the pill briefly, then drag up or down to change screen brightness or media volume. Off by default. Brightness needs the Write Settings permission (the app opens the grant screen if missing).
- **On-screen level indicator** — a small pill at the top of the screen shows brightness or volume while you drag, and fades out shortly after release.
- **Pill hides during screenshots** — the trigger pill fades out before the screenshot is taken and returns afterwards, for both the swipe-down screenshot action and the Screenshot quick control.

### Fixed
- **Swipe Down Action showing "Notification Panel" for other values** — a Disabled (or unset) action was labelled as Notification Panel in the dropdown.
- **Untranslated toast** — the "Requires accessibility service" toast shown by pill actions was hardcoded English; now localized in all 17 languages.

---

## [1.5.8] - 2026-09-04

Dock swipe-down action, richer glass look, dock auto-collapse fix.

### Added
- **Swipe Down Action dropdown** — Settings → Design → Pill Size & Appearance's "Notification Panel" on/off toggle is now a 3-way dropdown: Notification Panel, Quick Tiles Panel, or Power Menu.
- **Richer glass in translucent mode** — dock and all panels now get a light-catching top highlight, a subtle bottom shade, and a gradient rim light instead of the flat outline. No new setting; applies whenever Translucent is on.

### Fixed
- **Dock collapsing right after swipe-up on the home screen** — the accessibility service treated every window-state-changed event for the launcher as "user went home" and force-collapsed the dock, even while already sitting on the home screen (some launchers, e.g. OneUI, refire that event without an actual app switch). Swiping the pill up from the home screen could land right on one of these spurious events and the dock would immediately collapse itself, sometimes several times in a row. Now only dismisses on an actual transition into the launcher.
- **Rare ANR from notification history** — resolving an app's label for the notification panel did a blocking package-manager call on the main thread; moved off it.
- **Same `BadTokenException` dialog-close race as 1.5.7, in two more dialogs** — the Hide App picker and the pill's custom color picker could hit the same dead-window-token crash if the screen was closed or recreated the instant Compose showed the dialog. Both now gate on the RESUMED lifecycle state like the What's New dialog already did.
- **Missing translations** — `pill_swipe_down_action_*` and `quick_control_settings_label`, added earlier in this release, were never localized; all 16 non-English locales fell back to English for these 5 strings.

---

## [1.5.7] - 2026-08-24

Stability release.

### Added
- **Reorder hint in Settings → Controls → Active Controls** — a short description explaining you can touch and drag an icon to re-order it.

### Fixed
- **Rare crash when opening the app right as the What's New dialog appeared** — if the settings screen was closed (or recreated by the system, e.g. entering multi-window) in the same instant the dialog was about to show, the app could crash with a `BadTokenException`. The dialog now only shows while the screen is actively in the foreground.
- **Blank app icons in the app menu on high-RAM devices** (e.g. Pixel 7) — the low-memory guard's threshold was too aggressive and could keep skipping icon decode well past real memory pressure, so icons stayed blank after the retry window expired. Loosened the threshold and gave icon-skip retries their own longer recovery window. Decoded icons are now also cached per package, cutting redundant work on package updates and icon-pack switches.

---

## [1.5.6] - 2026-08-13

QR scanner fixed on most brands, clearer accessibility permission messaging.

### Fixed
- **QR scanner quick control did nothing on non-OPPO devices** — the launch intents used for Samsung, Xiaomi, Huawei, and stock Android didn't exist, so the tile silently failed everywhere except ColorOS. Replaced with verified per-manufacturer intents (Samsung One UI camera QR mode, MIUI scanner, Huawei HiVision) and added a universal fallback to the Google Play services QR scanner — the same one the Pixel Quick Settings tile opens — so the control now works on any device with Play services.
- **Unresponsive taps on sensitive screens in other apps** (e.g. Play Store "Manage apps", Google Wallet "Add loyalty card") when the Accessibility Service permission was skipped or disabled — without it, the overlay draws as an untrusted window type that Android flags as "obscuring" other apps, and tapjacking-protected screens reject input through it. The permission is still optional, but onboarding and Settings now explain this consequence directly so users know why granting it matters. Updated strings translated into all 16 supported languages.

---

## [1.5.5] - 2026-08-07

App sort order, Quick Settings panel.

### Added
- **App order setting** — Settings → Apps → App order lets you sort the app menu's app grid by Name, Install time (newest first), or Usage (most-launched first). Also available via a new sort button (⋮) next to the search bar inside the app menu panel itself.
- **App battery usage guide** — Settings → General → Permissions now has an expandable "App battery usage" section with per-manufacturer steps (Samsung, MIUI, OnePlus, Redmi, OPPO, vivo/iQOO, realme, Motorola, Pixel, HUAWEI/HONOR) for exempting Floating Dock from aggressive battery optimization. Translated into all 16 supported languages.
- **Quick Settings dock panel** — new optional quick control (enable via Settings → Controls → Quick Controls → "Enable Quick Settings") that puts a Settings tile right after the Music tile in the dock's quick controls strip. Tapping it opens a 4-tab panel with a focused subset of Settings: General (Behaviour, Music Panel, Search), Apps (Pinned Apps, App order, App Grid), Controls (Quick Controls), and the full Design tab — so you can tweak the dock without leaving the current app.

### Changed
- **Permissions section is now collapsible** — Settings → General → Permissions is now an expandable section (collapsed by default), matching the App battery usage guide beneath it.
- **Quick Controls settings now explain themselves** — "Keep controls expanded" renamed to "Auto expand controls" with a new description; "Enable Quick Settings" gained a description and now defaults to on; Settings → Apps → App order also gained a description. New/changed strings translated into all 16 supported languages.

### Removed
- **Mobile Data quick control** — dropped; its status/toggle behavior wasn't reliably actionable across OEMs.

### Fixed
- **Janky app-menu close animation** — sorting/filtering the app grid and reading launch-count history ran on the main thread on every app launch, stealing frame time right as the menu's close animation played. Moved off the main thread.

---

## [1.5.4] - 2026-08-02

In-app language support.

### Added
- **In-app language override** — Settings → General → Language lets you pick the app's language directly, independent of your device's system language. New installs are also asked to pick a language on the very first onboarding screen.
- **Full UI translation in 16 languages** — Arabic, German, Spanish (Spain and Latin America), French, Hindi, Indonesian, Italian, Hebrew, Japanese, Dutch, Portuguese (Brazil), Russian, Thai, Turkish, and Chinese (Simplified). Previously only the Play Store listing was translated; the app's own screens (Settings, onboarding, dock, panels) were always English regardless of device language.
- **Pin apps during onboarding** — a new final onboarding step shows the full app grid so you can pin your favorites before ever reaching the dock. Skippable.

### Fixed
- **App showing English even on non-English devices** — root cause was that the app had no translated string resources at all, so there was nothing for the system or Play Store to switch to. Fixed by extracting every UI string to translatable resources.

---

## [1.5.3] - 2026-07-25

Stability release.

### Added
- **Stepper buttons and tap-to-edit on settings sliders** — every slider in Settings (Design tab and App Grid) now has -/+ buttons for fine adjustment and a tappable value that opens a numeric keyboard for typing an exact number.

### Fixed
- **Native crash while loading app icons** — concurrent app-list reloads could render the same vector icon from two threads at once, crashing the process in the system renderer. Reloads are now serialized and each icon gets its own drawable copy.
- **Freeze/kill from icon cleanup pressure** — the same overlapping reloads doubled native drawable churn, which could stall finalization long enough for the system to kill the app. Fixed by the same reload serialization.
- **Crash while loading icons on devices under heavy memory pressure** — icon loading now backs off earlier when the device is running low on memory (filling the missing icons in once it recovers) and allocates half as much memory per icon, avoiding an unrecoverable out-of-memory kill.

---

## [1.5.2] - 2026-07-24

Keep controls expanded setting.

### Added
- **Keep controls expanded** — Settings → Controls → Quick Controls → Keep controls expanded. When on, the dock opens with quick controls already showing instead of collapsed; swipe up/down still expands/collapses it manually.
- **Always Show Panel** — Settings → General → Music Panel → Always Show Panel. When on, tapping the Music quick control opens the panel even with no active media session, instead of showing "No Media Playing".

### Changed
- **Target API level raised to Android 16 (API 36)** — compileSdk/targetSdk bumped from 35 to 36 per Play Console requirement.

### Fixed
- **Music panel getting stuck half-open and faded after swiping up the dock** — the panel now follows the swipe smoothly and springs fully open when the finger lifts, instead of freezing at the last drag position.
- **Background blur lingering for a moment after closing the Clipboard, Notes, or Notification panels** — the blur now disappears together with the panel.

---

## [1.5.1] - 2026-07-20

Icon shape setting.

### Added
- **Icon Shape** — Settings → Design → Dock Size & Appearance → Icon Shape lets you choose Default, Square, Squircle, or Circle for app icons across the dock, app menu, search, recent apps, notifications, and the pinned/hidden app pickers.

### Fixed
- **Rare native crash loading app icons under memory pressure** — the low-memory check now runs before every icon decode instead of every 8th, closing a gap where the process could still be killed by the OS before the check caught up.

---

## [1.5.0] - 2026-07-18

Icon packs and a dedicated Notes panel.

### Added
- **Icon pack support** — Settings → Design → Dock Size & Appearance → Icon Pack lists installed icon packs (ADW/Nova/GO format) and applies the selected pack to app icons across the dock, app menu, search, and pickers. Apps missing from the pack keep their default icon; icons re-theme live without a restart, and the selection is included in backup/restore.
- **Notes panel** — Notes and To-Dos moved out of the Clipboard panel into their own full-screen panel with the same design, opened by a new "Notes" quick control in Controls. The Clipboard panel now has just the Clips and Favorites tabs.
- **Permissions overview** — Settings → General → Permissions now lists every permission the app uses (required and optional) with its granted status; tap a row to open the matching grant screen.

### Changed
- **Favorites tab shows clips only** — notes no longer appear in the Clipboard panel's Favorites tab, and the favorite star was removed from note cards (pinning notes remains).
- **Notes and Clipboard tab bars redesigned** — the selected tab now shows its icon and label side by side in a pill, matching the Settings tab bar.
- **Refreshed default settings** — new installs start with tuned defaults: theme transparency 90% and grain 8%; taller slimmer side pill (4×90dp, 30% opacity, 16dp trigger area, restricted to the pill); bottom pill preset 140×12dp at 2dp from the bottom edge; dock with 42dp icons, 8dp icon spacing, 44dp quick controls, and 22dp corners; 4×5 app grid; vibrate feedback and fuzzy search off. Existing installs keep their saved settings.

### Fixed
- **Dock now follows the system theme while running** — with the System theme selected, switching the device between light and dark mode updates the dock and panels immediately; previously they kept the old colors until restarted. Color presets adapt too: each preset swaps to its counterpart shade (e.g. Sky ↔ Slate) when the device theme flips. Custom colors and fixed Light/Dark themes are unaffected.
- **Crash loading app icons when the device is low on memory** — icon loading now pauses while the system reports low memory (apps briefly show a placeholder icon) and fills the icons in once memory recovers, instead of the dock being killed mid-load.

---

## [1.4.4] - 2026-07-15

Quick actions for notifications, easier app hiding, in-app updates and reviews, and a lock screen option.

### Added
- **Notification quick actions** — notifications in the Notification History panel now show their action buttons (Mark as read, Archive, Like…) where the app provides them; tap to trigger the action without opening the app. Actions that need typed input (inline reply) aren't shown. Available for notifications received since the dock last started.
- **Add App button in Hidden Apps** — Settings → Apps → Hidden Apps now always shows, with a + button that opens a searchable list of installed apps; tap an app to hide it from the App Menu and search.
- **In-app updates** — when a new version is available on Google Play, the app downloads it in the background and shows a restart prompt, no Play Store visit needed.
- **In-app review prompt** — after a few opens, the app may ask for a Play Store rating without leaving the app.
- **Disable on Lock Screen** — new toggle in Settings → General. When on, the dock and its trigger stay completely off while the lock screen is showing (previously the hidden trigger could still open the dock there), and come back as soon as you unlock.

### Fixed
- **New note/to-do card now opens right above the keyboard** — it previously jumped to the top of the screen when the keyboard opened. The composer card also gained a subtle outline.
- **Dock now sits above the navigation bar** — with 3-button navigation the dock and its floating panels no longer overlap the nav bar.
- **App menu no longer gets stuck open over Settings** — tapping outside the menu now always closes it, even while the Settings screen is open.
- **Crash loading app icons on Xiaomi (MIUI) devices** — icons now load directly from each app's resources, bypassing the MIUI icon theming hook that could kill the app under memory pressure. Trade-off: MIUI theme icon masks no longer apply to dock icons.

---

## [1.4.3] - 2026-07-09

Design update — the Theme section in Design has been redesigned — plus two new quick controls.

### Added
- **Notification History panel** — a new "Notifs" quick control opens a panel listing recent notifications (up to 100): app icon and name, title, message, and relative time. Notifications from the same app are grouped under an expandable arrow when there's more than one. Tap an entry to open the app, swipe left or right to remove it, or Clear all. Uses the Notification Access permission already granted for the Music Panel; ongoing, media, and silent housekeeping notifications are filtered out. History starts from when this version is installed.
- **Telegram button in General settings** — a circular Telegram button (t.me/floatingdock) now sits next to Contact & Feedback.
- **Pinned Icon Padding slider** — Design → Dock Size & Appearance now has a slider (2-12dp) controlling the gap between pinned app icons independently of icon size.
- **Mobile Data quick control** — shows whether mobile data is on; tapping opens the system Internet panel to toggle Wi-Fi or mobile data (Android 10+; older versions open network settings).
- **Light and Dark color preset tabs** — surface tint presets are now grouped into Light and Dark tabs, each a 3×3 grid of swatch cards with a check badge on the active one. Two new presets per side: Lavender and Pearl (light), Forest and Espresso (dark).
- **Auto preset** — the first cell in each tab. It follows your theme: switch between Light, Dark, or System and the dock and panels adapt automatically. Picking a Light/Dark/System theme mode also resets a mismatched preset (e.g. a dark preset while switching to Light) back to Auto; custom colors are always kept.
- **Theme Style** — a new button under the color presets opens a Solid / Transparent chooser, replacing the old "Translucent panels" toggle. Solid shows the Panel Outline toggle; Transparent shows the Transparency and Grain sliders.
- **Grain slider** — control the film-grain texture on transparent surfaces from 0% (off) to 30%; previously fixed at 10%. Grain now also covers the Brightness panel and the search bar, which were missing it.
- **Frosted backdrop for Clipboard and Search** — with Transparent style on Android 12+, the screen behind the Clipboard panel and the app search blurs while they're open (respects the system's cross-window blur setting; falls back to the regular translucent look where unavailable).
- **Dropdown pickers in Design** — Theme Style, Pill Position, and Dock Edge Padding now open as a dropdown menu from a single gradient pill, replacing the old popup dialog and button rows.
- **Segmented Light/Dark/System toggle** — the three theme buttons are now one connected pill with the active option highlighted.
- **Recent apps row in the App Menu** — new "Show Recent Apps in All Apps Panel" toggle in Settings → Apps adds a row of recently-opened apps under the search bar, separated by a divider and aligned to the App Grid's column count.
- **All Apps preview resized** — the All Apps list in Settings → Apps now shows a 4-row view instead of a taller fixed height.
- **Telegram button in General settings** — a circular Telegram button (t.me/floatingdock) now sits next to Contact & Feedback.
- **Pinned Icon Padding slider** — Design → Dock Size & Appearance now has a slider (2-12dp) controlling the gap between pinned app icons independently of icon size.
- **Notification History grouping and swipe-to-dismiss** — notifications from the same app are grouped under an expandable arrow when there's more than one; swipe a notification left or right to remove it.
- **All Apps button side** — Design → Dock Size & Appearance now has a Left/Right dropdown for where the all-apps button sits in the dock row.
- **Pill position along the bottom edge** — when the trigger pill is set to the Bottom edge position, a new "Position along edge" slider moves it left-to-right instead of always centering it.
- **Hide App** — long-press an app in the App Menu for a new "Hide App" option; hidden apps disappear from the app grid and search, and can be unhidden from a new "Hidden Apps" list in Settings → Apps.
- **Scrollable clip text cards** — clip and note cards in the Clipboard panel and Clips tab now scroll internally instead of truncating when the text is longer than the card.
- **To-do overflow menu** — each to-do now has a three-dot menu (Edit, Pin, Delete) instead of separate icon buttons; pinned to-dos sort to the top of the list.

### Fixed
- **Expanded calculator no longer extends past the top of the screen** — buttons had grown with screen width, so revealing the scientific rows pushed the panel off-screen; keys now use a compact fixed height.
- **Clipboard frosted backdrop no longer blurs the dock** — the blur now sits behind the dock and pill, so they stay crisp while the screen behind the Clipboard panel frosts. The blur layer is also fully released while idle instead of staying on screen invisibly.
- **Open panels no longer vanish when the Accessibility Service toggles** — turning the Accessibility Service on or off while the Clipboard, Volume, Brightness, or Calculator panel was open made it disappear until reopened, and could hide the Music Panel permanently. All panels now come back exactly as they were.
- **Stray icon glyph in Notification History text** — some notifications (weather, sports scores) embed inline icons that left behind a leftover placeholder character rendered as a stray icon over the title/text; it's now stripped.
- **Removed the overlapping delete icon in Notification History** — a delete icon was rendering on top of the notification text at rest instead of only during a swipe; swiping still shows a red background as feedback.
- Silenced an `OnBackInvokedCallback` warning surfaced in Firebase Test Lab logs by enabling predictive back in the manifest.

---

## [1.4.2] - 2026-07-08

Stability release — a full crash/ANR audit of the app, with every finding fixed.

### Fixed
- **Permission buttons crashed on some devices** — tapping a "Grant Permission" button in onboarding or Settings crashed the app on devices missing the corresponding system settings screen (seen with battery optimization and write-settings on some OEM builds). All permission requests now fail gracefully with a message instead.
- **Ghost dock after unlocking** — stopping the dock right after unlocking the screen could leave untouchable dock windows stuck on screen until the app was force-closed.
- **Music Panel could crash when the playing app closed** — reading the media session at the exact moment the music app died could crash the whole dock; it now just clears the panel. Also fixed a race in the session-retry logic that could leave stale playback state.
- **"Permission not granted" loops on some OEMs** — Notification Access and Accessibility Service could show as not granted even after granting, because some devices store the setting in a shortened format. Affected onboarding, the Music Panel settings card, and the media listener itself.
- **Caffeine could permanently change your screen timeout** — if the system killed the app while Caffeine was active, your original screen timeout was never restored. It's now saved and restored on the next start.
- **Clipboard panel stuttered while scrolling** — image thumbnails and file previews were loaded on the UI thread; they now load in the background.
- **Backup didn't include Translucent Mode and Transparency** — both are now exported and restored.
- **Drag-to-reorder could snap back** — reordering pinned apps or active controls quickly could occasionally save a stale order; the order is now saved once, when you drop.
- **Dock stopped dismissing on home press after switching launchers** — the list of launcher apps was only read once; it now refreshes periodically.

### Changed
- **Battery optimization step now opens the system list** — instead of the direct request dialog (restricted by Play policy), onboarding opens the battery optimization list; find Floating Dock and choose "Don't optimize".
- **Shared files are capped at 50 MB and shared text at 100,000 characters** — prevents a mislabeled huge share from silently filling storage.
- **Lower memory use** — app icons are now stored at a fixed size instead of whatever size the system provides (some themed icons were 1024px+).
- **Reset Settings no longer shows the dock as stopped while it's still running.**

---

## [1.4.1] - 2026-07-07

### Added
- **Calculator panel** — a new quick control opens a floating calculator above the dock. Shows a running expression with a live preview total; swipe up on the handle to reveal scientific functions (sin, cos, tan, ln, log, ^, π). Follows the same auto-hide rules as the other panels (dismisses on Wifi/Bluetooth/Share, mutually exclusive with Volume/Brightness/Music/Clipboard, tap-outside to dismiss).
- **Edit clips and notes in the Clipboard panel** — text and link clips, and notes, can now be edited in place instead of only copied, shared, or deleted.
- **Music Panel matches the dock's design settings** — the floating Music Panel now follows the Corner Radius and Edge Padding settings from Design instead of using fixed values; tapping the album art opens the currently playing app.
- **Wifi, Bluetooth, and Share now auto-hide the dock** — tapping these quick controls hides the dock and Music Panel, matching the existing behavior for QR, Power, Screenshot, and Lock Screen.
- **New Search section in General settings** — toggle Fuzzy Search on/off, and toggle Show Recent Apps to see your 5 most recently opened apps when you tap the search bar with nothing typed.
- **New To-Dos tab in the Clipboard panel** — add to-do items with the same "+" composer as Notes; checking an item off moves it into a collapsed "Completed (N)" section below the open ones.
- **Haptic feedback on slider drags** — dragging any slider (Corner Radius, Transparency, Pill/Dock sizing, App Grid, Volume, Brightness) now gives a tick per step when Vibrate Feedback is on; previously only long-press and drag-reorder triggered it.

### Changed
- **Reordering pinned apps moved to Settings** — drag-to-reorder on the dock was replaced by the existing drag-to-reorder in Settings → Apps → Pinned Apps.
- **Music Panel now hides while the Calculator panel is open** and reappears once it's closed, matching how it already behaves around Volume and Brightness.
- **Tapping the album art** now also hides the dock and Music Panel (it already opened the now-playing app), consistent with every other "launch and get out of the way" action.
- **Long notes in the Clipboard panel scroll instead of getting cut off** — the note card stays the same size, but you can now scroll within it to read the rest.
- **Surface Tint Color now also applies to Search, Volume/Brightness, and Calculator panels** — previously only the Dock, App Menu, and Clipboard panel picked up the tint.
- **New note/to-do composer docks above the keyboard** — starting a new note or to-do now opens the keyboard automatically and shows the composer just above it, instead of an inline card at the top of the list you had to scroll to and tap into. Saving still puts the new item at the top of the list as before.
- **Onboarding: Accessibility Service moved to optional permissions** — the dock works without it; it's only needed to draw the pill above the system navigation bar. A confirmation dialog still explains what it's for before requesting it. Added an info dialog when disabling battery optimization (some devices still throttle background activity and may need manual exclusion) and when selecting the bottom pill position (needs Accessibility Service to sit above the nav bar).

### Fixed
- **Media volume slider did nothing on Oppo, OnePlus and Realme phones** — on ColorOS-based ROMs the system blocks apps from setting the media stream volume directly, so the Media slider moved but the volume never changed (the Ring, Notification and Alarm sliders were unaffected). The slider now adjusts media volume the same way the hardware volume keys do, which these devices allow.
- **Tapping "Music" with nothing playing silently did nothing** — it now shows a "No Media Playing" toast instead of opening an empty panel.
- **Music Panel sometimes never appeared even with media playing and notification access granted** (seen on Samsung One UI) — the app could fail to detect the current media session right after the listener connects and never retry. It now retries with backoff and asks the system to reconnect the listener if needed.
- **Clipboard panel's tab labels wrapped to two lines** once a 4th tab (To-Dos) was added — the selected tab's icon and label now stack vertically instead of side by side so all four tabs fit on one line; the pill is also now a fixed size across all four tabs instead of resizing with the label.
- **The app menu couldn't be dismissed by tapping its icon again or tapping outside it** — only the back gesture closed it. The dock's own window stayed touchable after the menu opened, and the Volume/Brightness/Calculator panel windows stayed touchable even while hidden — both silently absorbed the tap meant to dismiss the menu.

---

## [1.3.10] - 2026-07-04

### Fixed
- **Sharing to Floating Dock crashed the app and stopped the accessibility service** — sharing anything (text, link, image, document) to the dock's clipboard crashed the whole app, which also turned off the accessibility service until it was re-enabled manually. The share now saves silently as intended.
- **Not all installed apps appeared in the all-apps menu** — on some devices an app whose icon failed to load was dropped from the list entirely; such apps now show with a placeholder icon instead of going missing.
- **Side trigger pill went off-screen in landscape** — a left/right pill positioned by percentage (e.g. 50%) stayed at its portrait position after rotating, pushing it off or partly off the screen; the pill now repositions correctly when the orientation changes.

---

## [1.3.9] - 2026-07-04

### Added
- **Dock corner radius** — a new slider in Design → Dock Size & Appearance adjusts how rounded the dock's corners are (0–32dp).
- **Dock edge padding** — a Default / Small / Large preset insets the dock from the screen edges so its corners clear the rounded display corners on phones like the Pixel 10; the floating panels move up with it.

### Fixed
- **Crash while loading apps on some devices** — an out-of-memory error thrown by the system while rendering an app icon (seen on certain MIUI builds) no longer crashes the app-list load; the offending app is skipped instead.
- **Dock appeared on its own when opening the app** — the dock no longer pops up and persists just from launching Floating Dock; it stays hidden until you trigger it.
- **Dock wouldn't hide while the app was open** — a dock triggered manually while the settings screen is foreground now hides normally instead of lingering.

---

## [1.3.8] - 2026-07-03

### Fixed
- **Tapping a saved clip could crash** — opening or sharing a clip (document, PDF, image, or link) with no app installed to handle it now shows a brief message instead of crashing.
- **App drawer silently stopped refreshing after toggling the dock off and on** — the installed-app list and the live state of the ringer/rotate/brightness tiles stopped updating once the dock was turned off and back on within the same session; they now keep working.
- **Backup export/restore no longer runs on the main thread** — writing or reading a backup file (especially to cloud storage like Drive) could freeze the UI; the file work now happens off the main thread.
- **Crash hardening** — foreground-service starts, Quick Share / QR-scanner / email launches, and capturing shared content into the clipboard are now guarded so a missing app or denied permission can no longer crash Floating Dock.

---

## [1.3.7] - 2026-07-02

### Added
- **Wifi, Bluetooth, and Quick Share quick controls** — Wifi opens the system Wi-Fi panel, Bluetooth opens Bluetooth settings, Share launches Quick Share directly for sending files to nearby devices.

### Changed
- **Design tab reordered** — Theme section now appears first, above Pill Size & Appearance and Dock Size & Appearance.
- **Filled-pill slider style** — every slider in the app (Design tab, App Grid rows/columns, RGB color picker) now matches the Volume/Brightness panel look: rounded track with a distinct empty-track tone and subtle outline, primary-colored fill, no visible thumb.

---

## [1.3.6] - 2026-07-02

### Added
- **Bottom pill gesture picker** — Design > Pill Size & Appearance, when edge position is Bottom: choose whether Double Tap or Swipe Up activates the pill (default Double Tap), with a note that Swipe Up works better on 3-button navigation devices.
- **Position from bottom slider** — Bottom pill can now be lifted off the very bottom edge instead of sitting flush against it.
- **Restrict Trigger to Pill** — Pill Size & Appearance: confine the touch-trigger area to the pill's own bounds instead of the full screen edge.
- **Share-hint card in Clips tab** — pinned card explaining that any app's Share sheet can save content into the clipboard panel; dismissible, shown until tapped away.
- **Contact & Feedback button** — General settings: opens an email draft for support/feedback without displaying the address in the UI.
- **What's New now shows skipped releases** — updating across multiple versions (e.g. straight from 1.3.4) shows the changelog for every version in between, not just the latest.

### Changed
- **Clipboard panel now floats above the dock** — instead of hiding the dock while open, the panel renders as a card above it (like the all-apps panel); dock stays visible throughout.
- **Clipboard panel appearance** — all four corners now rounded (previously only the top), panel fills available height between the status bar (4dp gap) and the dock instead of a fixed 85% fraction, 2dp side margins.
- **Clipboard panel narrow-screen fixes** — action-button rows (clip cards, notes) and the Clips/Favorites/Notes tab bar now wrap/distribute instead of risking clipping on narrow phones.
- **Clipboard external-open autohide** — opening a file, image, or link, or tapping Share, now temporarily hides the dock and music panel (if open), matching the existing behavior when launching an app from the all-apps menu.
- **Bottom pill defaults** — width 220dp, height 20dp, position-from-bottom 12dp (previously 130×8dp, flush at bottom).

### Fixed
- **Pill height slider clamped at ~18dp** — the bottom pill's touch window height was hardcoded to the Trigger Area size, silently clipping any Height value above it; the window now grows to fit the configured height.
- **"Window type can not be changed after the window is added" crash** — toggling the accessibility service could change a window's type while other flag/position updates were mid-flight, applying the new type via `updateViewLayout` instead of a fresh add; this is now blocked so only a full remove-and-re-add can change a window's type.

---

## [1.3.5] - 2026-07-01

### Added
- **Transparency slider** — Design > Theme: when Translucent Panels is enabled, a slider (30–100%) controls panel opacity across the dock, app menu, volume, brightness, music, and clipboard panels. Defaults to 80% to match prior behavior.
- **Clipboard / Notes panel** — new Quick Controls tile opens a floating panel (Clips, Favorites, Notes) reachable from the dock.
- **Share sheet capture** — any app's share sheet shows "TaskBar Clipboard" as a target; saves text, URLs, images, PDFs, text files (`.txt`, `.md`, `.csv`, `.html`, etc.), and now Word/Excel/PowerPoint documents (`.docx`, `.doc`, `.xlsx`, `.xls`, `.pptx`, `.ppt`).
- **Clips tab** — card per saved item with type icon, source app label, timestamp, and (for PDFs, text files, and documents) the original filename. Supports copy, share, pin, favorite, and delete actions.
- **Category filter** — scrollable All/Text/Images/Files/Links strip at the top of the Clips tab.
- **Favorites tab** — combined, timestamp-sorted view of starred clips and starred notes.
- **Notes tab** — multiple note cards with copy, share, pin, favorite, edit, and delete actions; "+" FAB to compose a new note inline.
- **URL clips** — tapping a URL clip opens it in the default browser.
- **Image clips** — thumbnail preview; tap to open in the default image viewer.
- **PDF, document, and text file clips** — filename shown on the card; tap to open in the associated app.
- **Share from panel** — every clip and note card has a share icon that forwards content to the Android share sheet.
- **Dock sync** — the dock hides while the clipboard panel is open and reappears when the panel is dismissed (back gesture or tap-outside). Opening a link, file, image, or the share sheet keeps the dock hidden instead of flashing it back in.
- **Clipboard tile in Controls settings** — the Clipboard tile now appears in the Controls tab so it can be reordered and toggled like other quick controls.

### Changed
- **Panel Outline** — now hides entirely (instead of graying out) while Translucent Panels is enabled, since the two modes are mutually exclusive.

---

## [1.3.4] - 2026-06-30

### Changed
- **Translucent panels** — dock, app menu, volume, brightness, and music panels now render a grain/noise texture when Translucent Panels is enabled, giving a frosted-glass appearance.

---

## [1.3.3] - 2026-06-28

### Added
- **Translucent panels** — General > Theme: toggle semi-transparent dock, app menu, volume, brightness, music, and search panels. On Android 12+, volume, brightness, and music panels also apply window-level blur behind them for a frosted-glass look.
- **Glassmorphism border** — when Translucent Panels is enabled, all panels show a subtle 1dp outline border to simulate the glass edge.

### Changed
- **Panel Outline** — border reduced from 2dp to 1dp. The toggle is automatically disabled and cleared when Translucent Panels is enabled (the two modes are mutually exclusive).

### Fixed
- **Accessibility service reconnect** — re-enabling the accessibility service no longer leaves orphaned duplicate overlay views, which previously caused overlapping dock bars and required a manual stop/start cycle to recover.

---

## [1.3.2] - 2026-06-27

### Added
- **Panel Outline toggle** — General > Theme: enable/disable the green border on the dock, app menu, volume, brightness, and music panels.
- **App Grid configuration** — Apps tab: "App Grid" card with Columns and Rows sliders (3–6) to customise the floating all-apps grid layout.
- **Music panel auto-hide** — music panel now hides automatically when the volume or brightness panel is triggered.

### Changed
- **Icon size slider range** — Pinned App Icon Size and Quick Controls Size sliders in Design > Dock Size & Appearance now go up to 60 dp (was 50 dp).
- **App menu button size** — the grid icon button in the dock now matches the Pinned App Icon Size setting instead of being fixed at 48 dp.

---

## [1.3.1] - 2026-06-15

### Changed
- **Brightness slider** — now horizontal (drag right to increase); removed "Bright" label.
- **Quick Controls description** — updated to explain swipe-up/swipe-down gestures.
- **Surface Tint Color description** — shortened to "Applies to the dock and app menu".

### Fixed
- **Quick Controls toggle text overflow** — description text no longer clips into the switch on narrow screens.

---

## [1.3.0] - 2026-06-14

### Added
- **Dock status bar** — slim strip at the bottom of the dock showing current time & date (left) and battery level with icon (right). Time updates every minute; battery icon reflects charge level and charging state.
- **Apps tab hint** — instructional text at the top of the Apps settings tab explaining how to pin and reorder apps.
- **Pill hint for side positions** — "Swipe Up in Trigger Area to Activate the Dock" hint shown below the preview graphic when Left, Right, or Both is selected (matches the existing Bottom hint).

### Changed
- **App menu — quick controls removed** — the quick controls column is no longer shown in the all-apps panel. The app grid now fills the full panel width.
- **App grid size** — increased from 320 dp to 340 dp tall, reliably showing 4 rows of app icons.
- **Dock item spacing** — pinned apps and quick controls rows now use `spacedBy(4 dp, CenterHorizontally)`: items are centred with consistent 4 dp gaps when few, and scroll with 4 dp gaps when many.
- **Circle icons across the app** — AppMenuButton (grid icon in dock), app icons in the Apps settings tab and Pinned Apps manager, and control icons in the Controls settings tab (Active Controls and All Controls) are now displayed as circles.
- **Brightness panel outline** — updated to match the Volume panel: 2 dp `TaskbarOutlineGreen` border instead of the 1 dp `outlineVariant` border.
- **Pill position defaults** — switching to Bottom now sets 130 × 8 dp (wider bar); switching to Left/Right/Both now sets 4 × 60 dp (taller, narrower pill).

### Fixed
- **Dock visibility persists across service restarts** — the dock's hidden/visible state is now written to DataStore on every `show`/`hide` call and read back when the service starts. Stopping and restarting the service no longer forces the dock visible if it was dismissed.

---

## [1.2.8] - 2026-06-12

### Fixed
- **Touch blocking in third-party apps** — the overlay window is now removed from the input dispatcher when the menu is closed, fixing unresponsive taps in apps like Play Store and Google.
- **Back gesture dismissal** — the taskbar window is now focusable while the dock is visible, so the back gesture correctly dismisses it when an app is in the foreground.

### Changed
- **App menu opens above the taskbar** — the all-apps panel now slides up above the taskbar strip instead of replacing it; the dock remains visible and interactive while the menu is open.

---

## [1.2.6] - 2026-06-09

### Fixed
- **Overlay visible on lockscreen** — the overlay now hides automatically when the device is locked and reappears on unlock.

---

## [1.2.5] - 2026-06-09

### Changed
- **Circle app icons** — app icons in the all-apps panel, pinned apps, and recent apps now display as circles instead of squares.
- **Dynamic icon sizing** — taskbar app icons scale with the taskbar height (clamped 24–48dp).

### Fixed
- **Pinned row clipping** — when Recent Apps was disabled but the controls strip was visible, pinned app icons were cut off on the right. The pinned row now expands to match the controls strip width.

---

## [1.2.4] - 2026-06-04

### Fixed
- **Crash on Android 8/9** — checking Usage Stats permission used an API-29-only method (`unsafeCheckOpNoThrow`), causing a crash on devices running Android 8 or 9. Now falls back to the compatible method on older API levels.
- **Crash with duplicate app entries** — apps with multiple launcher activities appeared twice in the app grid, triggering a duplicate key crash in the UI. Deduplicated by package name on load.

---

## [1.2.3] - 2026-06-02

### Fixed
- **Bottom pill position** — selecting Bottom in Pill Size & Appearance now persists correctly across restarts (was loading as Right due to a missing case in the preference parser).

---

## [1.2.2] - 2026-06-02

### Added
- **Accessibility Service as required permission** — moved from the optional permissions page to the required permissions page in onboarding, alongside "Draw over other apps". Heading updated to "Two permissions required".

### Changed
- **Default pill position** — changed from Bottom to Right on fresh installs.
- **Default control labels** — "Show Control Labels" now defaults to off on fresh installs.

### Fixed
- **Transparent navigation bar** — Settings and Onboarding screens now draw content behind the system navigation bar (edge-to-edge). The floating nav pill and onboarding buttons row are inset above the nav bar; tab scroll content gains matching bottom padding so nothing is obscured.

---

## [1.2.1] - 2026-05-31

### Added
- **Welcome onboarding flow** — first install now shows a 3-page onboarding: a welcome screen with a phone-and-dock graphic, a required-permissions screen with a pill-positions graphic, and an optional-permissions screen. Navigation via page-dot indicators and Next / Get Started buttons.
- **Battery optimisation exclusion** — new optional permission card in onboarding (and Settings) to exclude the app from battery optimisation, preventing the system from killing the dock in the background.

### Fixed
- **Landscape auto-hide** — the auto-hide-in-landscape setting now works correctly; previously the preference value was never loaded in the overlay service so the setting had no effect.
- **Recents full-width when no pinned apps** — when Recent Apps is enabled and no apps are pinned, the recent apps section now expands to fill the full dock width instead of being constrained to 40 %.

---

## [1.2.0] - 2026-05-27

### Added
- **Pill edge positions** — trigger pill can now be placed on the Left, Right, Both sides, or the Bottom of the screen. Left/Right/Both positions are vertically centred 2 dp from the edge; Bottom is fixed at the bottom centre.
- **Position along edge slider** — when a side position is selected, a slider (0–100%, default 50% = centre) controls the vertical placement of the pill along the edge. The phone-frame preview updates live.
- **Position defaults on switch** — switching to Bottom auto-sets the pill to 180 × 20 dp (horizontal bar); switching to a side auto-sets it to 12 × 120 dp (vertical bar).
- **Device-dependent slider maxes** — Width and Height slider maximums now scale with the device's screen dimensions (width max = screen width dp; height max = half screen height dp).
- **Floating bottom pill navigation in Settings** — tabs moved from a top tab bar to a floating pill at the bottom of the screen, with icons for each section (General, Apps, Controls, Design).

### Changed
- **Controls row centred in dock** — quick controls are now centred horizontally when fewer controls are shown than the full dock width.
- **Pinned / Recent split** — when Recent Apps are enabled the dock expands to full width and allocates 60 % of the available space to pinned apps and 40 % to recent apps.

### Fixed
- **Panel toggles no longer hide the taskbar** — tapping an icon (app menu, volume, brightness, music) a second time now closes only that panel; the main dock stays visible. The dismiss chain is: app menu → volume → brightness → music → hide taskbar.
- **App icon rounded corners** — restored adaptive icon so the launcher applies the correct squircle mask; added per-density foreground layers and updated the background colour to match the new icon.

---

## [1.1.9] - 2026-05-26

### Added
- **Gesture "Disable" option** — each trigger gesture (swipe up, swipe down, double tap) can now be set to "Disabled" so it performs no action.
- **Notification Listener permission card** — added to the onboarding screen; required for the music panel to show media controls.
- **Usage Access permission card** — added to the onboarding screen; required for the Recent Apps section in the taskbar.

### Changed
- **Controls strip merged into dock** — the floating quick controls strip is removed as a separate window. When "Show Controls in Dock" is enabled, controls appear as a row directly inside the taskbar surface above the pinned apps, separated by a subtle divider. The taskbar height adapts automatically.
- **Gesture actions are now independent** — each of the three trigger gestures (swipe up, swipe down, double tap) is independently configurable to: Show Dock, Notifications, Quick Settings, or Disabled. The "Swipe In" gesture has been removed.
- **"Enable Controls Strip" renamed to "Show Controls in Dock"** — label and description updated to match the new behaviour.

### Fixed
- **Auto-hide in Landscape** — taskbar and pill are now correctly hidden when the setting is enabled and the device is already in landscape when the service refreshes its views.

---

## [1.1.8] - 2026-05-25

### Fixed
- **Edge-to-edge (Android 15)** — removed deprecated `setStatusBarColor`, `setNavigationBarColor`, and `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` calls by switching the XML theme from MDC `Theme.Material3.DayNight.NoActionBar` to `Theme.AppCompat.DayNight.NoActionBar` and dropping the `com.google.android.material` library.

---

## [1.1.7] - 2026-05-23

### Added
- **Caffeine control** — new quick control that cycles screen timeout through 3 min → 5 min → 10 min → device default. Label shows the active duration when on. Requires Write Settings permission (same as Brightness).
- **Recent Apps taskbar section** — optional second section in the taskbar showing recently used apps. Pinned apps are excluded from recents to avoid duplicates. Enable in General settings (requires Usage Access permission). Pinned section is capped at ~3 visible icons and scrolls independently.

### Changed
- **Controls tab** — Active Controls list is now a horizontal scrollable row (icon + label tiles), matching the Pinned Apps style.

---

## [1.1.6] - 2026-05-20

### Changed
- **Taskbar icons** — long press now drags to reorder directly. The long-press popup (shortcuts + unpin) has been removed; use the apps panel to pin or unpin apps.

---

## [1.1.5] - 2026-05-20

### Changed
- **Taskbar width** — now auto-sizes to fit pinned apps (capped at 95% of screen width). The manual width slider has been removed from Design settings.
- **Long-press popup** — narrowed to 140dp. When the controls strip and/or music panel are visible, the popup positions itself above them.
- **Volume/brightness sliders** — now draw on top of the music panel instead of behind it.
- **Music panel** — disabled by default on fresh installs.

### Added
- **Notifications permission** — added to the onboarding screen alongside the other permission cards (required on Android 13+ for music panel media session access).

---

## [1.1.4] - 2026-05-20

### Changed
- **Music Panel** — no longer auto-shows when media plays. A Music toggle icon now appears first in the controls strip (or in the apps panel controls column when the strip is off), visible whenever the Music Panel is enabled in settings. Tap it to show or hide the panel.
- **Music Panel position** — dynamically repositions: floats above the controls strip when strip is on, above the taskbar when strip is off, and above the apps panel when the apps panel is open. Hides automatically when search is triggered.
- **Screenshot / Lock Screen from apps panel** — tapping either control now dismisses the apps panel and hides the taskbar automatically (previously only worked from the strip).

### Added
- **Swipe to change Settings tabs** — swipe horizontally across the Settings screen to switch between General, Pinned Apps, Controls, and Design tabs.

---

## [1.1.3] - 2026-05-19

### Added
- **Music Panel** — a pill-shaped floating card that appears above the taskbar when media is playing or paused. Shows album art, track title, artist, and previous/play-pause/next transport controls. Visible whenever a media session is active in the system notifications (persists while paused, hides when the notification is cleared). Appears only when the taskbar is triggered and dismisses with it on outside tap. Requires Notification Access (one-time grant). Enable/disable toggle and permission button available in General settings.

### Fixed
- **Screenshot and Lock Screen controls missing from Controls tab** — both controls appeared in the quick strip but were not listed in the Controls tab in Taskbar Settings, making them impossible to reorder or disable.

---

## [1.1.2] - 2026-05-19

### Added
- **Search Enter-to-Launch** — Press the Enter/Go key while searching to instantly launch the top search result app.
- **Screenshot quick control** — New control tile to take a screenshot via Accessibility Service (Android 9+). Only shown when Accessibility Service is enabled.
- **Lock Screen quick control** — New control tile to lock the device screen via Accessibility Service (Android 9+). Only shown when Accessibility Service is enabled.

### Changed
- **Enhanced onboarding permissions** — Added optional permission requests for "Modify System Settings" (required for brightness and auto-rotate controls) and "Do Not Disturb Access" (required for DND control) during first-time setup.
- **Accessibility Service description updated** — Now mentions screenshot and lock screen capabilities.

---

## [1.1.1] - 2026-05-19

### Fixed
- **Lockscreen unlock not showing taskbar** — simplified `ACTION_SCREEN_OFF` / `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` handling to match sidebar project approach. Previously setting `visibility = GONE` during screen off caused WindowManager to remove views on some Android versions; now just ensures views exist on screen-on and lets insets listener manage visibility.
- **Quick strip not closing on outside tap** — `observeOverlayInteractivity()` and `attachInsetsListener()` now correctly include quick strip visibility in interactivity calculations.
- **Volume/Brightness scrim race condition** — combined separate `observeVolumePanelVisibility()` and `observeBrightnessPanelVisibility()` into single atomic `observeVolumeAndBrightnessPanels()` using `combine()` to prevent conflicting scrim visibility updates.
- **Overlay tile rapid-toggle race condition** — added `Mutex` to `OverlayTileService.onClick()` to prevent state corruption on rapid tile taps.
- **Repository resource leak** — `AppRepository` and `QuickControlsRepository` cleanup now called in `OverlayService.onDestroy()`.

---

## [1.1.0] - 2026-05-18

### Changed
- **App renamed to Floating Dock** — rebranded from "TaskBar" to "Floating Dock" for better distinction on app stores.
- **Package name changed** — new package name is `com.alkisstam.taskbar` (previously `com.taskbar.app`).

---

## [1.0.9] - 2026-05-17

### Changed
- **Brightness tile merged with Auto-Brightness** — the separate *Auto-Bright* tile is removed. The brightness slider panel now has a tappable icon at the top of the slider that toggles auto-brightness on/off. The icon shows `BrightnessAuto` (primary-tinted, highlighted) when auto is on and `BrightnessHigh` (muted) when manual; the slider track dims to 40 % opacity while auto-brightness is active. Dragging the slider while auto is on automatically switches the device to manual mode.

### Fixed
- **Brightness slider stutters on drag** — `localCurrent` state was keyed on `brightnessLevel`, so every `onBrightnessChange` callback triggered a `remember` re-evaluation that snapped `localCurrent` back mid-drag. Fixed by using a stable key (no key), matching the `VolumeSliderColumn` pattern.
- **`userPresentReceiver` registered on every `onStartCommand` call** — with `START_STICKY` the service can be restarted, calling `onStartCommand` again and adding a second registration of the same receiver with no guard. The receiver was also redundant: `lockscreenReceiver` already handles `ACTION_USER_PRESENT` via `showOverlay()`. Removed `userPresentReceiver` entirely.
- **`setBrightness` triggered brightness-mode content observer on every drag tick** — the method unconditionally wrote `SCREEN_BRIGHTNESS_MODE_MANUAL` before each brightness write. When the device was already in manual mode this was a no-op value-wise, but some Android builds still notify observers on the write. Fixed by only writing the mode when transitioning from auto.
- **`finalize()` used for resource cleanup in `@Singleton` classes** — `AppRepository` and `QuickControlsRepository` defined `finalize()` as a fallback to call `cleanup()`. Hilt keeps a strong reference to `@Singleton` objects for the entire process lifetime, so `finalize()` is never invoked in practice. Removed; `cleanup()` must be called from an explicit lifecycle hook.

---

## [1.0.8] - 2026-05-17

### Added
- **Controls tab** — new fourth tab in Settings replacing the old Controls section in General. Contains the Quick Controls master toggle, the Controls Strip sub-toggle, a reorderable *Active Controls* list (long-press to drag), and per-control enable/disable switches for all nine controls (Torch, Ringer, Rotate, Auto-Brightness, Brightness, DND, QR, Power, Volume). Order configured here is shared by both the strip and the app-menu column.
- **Quick Controls master toggle** — single switch that disables the strip and the app-menu column simultaneously and greys out all Controls sub-settings when off. Toggle immediately applies without needing to reopen the panel.
- **Volume panel** — separate `WindowManager` overlay window containing four vertical pill-sliders (Media, Ring, Notification, Alarm). Opens above the quick-controls strip when the Volume tile is tapped; dismissed by tapping anywhere outside. Ring slider is always shown regardless of ringer mode.
- **Brightness panel** — separate `WindowManager` overlay window with a single vertical brightness pill-slider (0–255). Opens when the *Brightness* tile is tapped; dismissed by tapping anywhere outside. Automatically switches the device to manual brightness mode on first drag.
- **Custom color picker** — a *Custom…* swatch at the end of the Surface Tint preset row opens a dialog with R, G, B sliders (0–255 each) and a live preview swatch, letting the user set any arbitrary color as the surface tint.

### Changed
- **Quick Controls Strip layout** — fixed 70 dp height (was dynamic), flexible min-width that shrinks when fewer controls are active, 2 dp spacing between icon tiles.
- **Volume slider width** — narrowed from 44 dp to 40 dp (corner radius 22 dp → 20 dp).
- **Controls Strip toggle** — moved from the General tab to the Controls tab.
- **Auto-Brightness tile label** — renamed from *Bright* to *Auto-Bright* to distinguish it from the new Brightness slider tile.
- **Surface Tint preset "Forest" removed** — replaced with *Sand* (`#FFF3E0`, a warm light tone).

### Fixed
- **Volume slider locks mid-drag** — `SideEffect` that synced `localCurrent` from the ViewModel fired during active drag gestures; if `AudioManager.getStreamVolume` returned the pre-write value (async flush), it reset `localCurrent` and froze the slider. Fixed by guarding the sync with an `isDragging` flag set in `onDragStarted` / `onDragStopped`.
- **Volume slider stale current on rapid drag** — drag lambda read `stream.current` from the last recompose instead of a locally-tracked value, causing incorrect target values on fast swipes. Fixed by introducing `localCurrent` state updated synchronously in the drag lambda.
- **Volume slider accumulator leaks between gestures** — `dragAccumulator` was never reset between separate drag sessions; leftover sub-step fraction caused an unexpected immediate step at the start of the next drag. Fixed by resetting to `0f` in `onDragStarted`.
- **Volume panel corner transparency** — `ComposeView` hosting the panel lacked an explicit transparent background; set `setBackgroundColor(Color.TRANSPARENT)` on the view.
- **Master Quick Controls toggle did not immediately hide strip** — the strip's visibility observer checked `quickControlsEnabled` but the toggle wrote a new value that required the strip state to also be re-evaluated; fixed by ensuring the strip observer combines both flags correctly.

---

## [1.0.7] - 2026-05-16

### Added
- **Drag-to-reorder on taskbar** — long-press any pinned app icon in the taskbar to drag and reorder it in place. Order is persisted immediately.
- **Show App Labels toggle** — new toggle in *Design → Taskbar Size & Appearance*; when enabled, the app name is shown below each icon in the taskbar row.
- **App Shortcuts on long-press** — long-pressing a pinned app now shows its static launcher shortcuts (up to 4) above the *Unpin* option. Tapping a shortcut launches it directly.
- **Quick Controls auto-refresh** — the quick controls strip and app menu panel now update automatically when ringer mode, auto-rotate, or brightness mode changes at the system level (no manual refresh needed).
- **Surface Tint Color picker** — a new color swatch row in *General → Theme* applies a uniform background tint to all three UI surfaces simultaneously: taskbar, app menu panel, and quick controls strip. Nine presets including Default (theme color), Navy, Deep Purple, Forest, Slate, Charcoal, Rose, and Midnight.

### Fixed
- **Long-press popup covered by quick controls strip** — the popup menu that opens on long-press of a pinned app is now shifted upward by an extra `taskbarHeight + 4 dp` when the quick controls strip is enabled, so it always clears the strip.
- **Icon thread safety** — app icons are now stored as `Bitmap` instead of `Drawable`, loaded once on `Dispatchers.IO`, and rendered synchronously in the UI thread with no conversion step.
- **App list stale after install/uninstall** — `AppRepository` now registers a `BroadcastReceiver` for `PACKAGE_ADDED`, `PACKAGE_REMOVED`, and `PACKAGE_REPLACED` and reloads the app list automatically.
- **BootReceiver coroutine leak** — `BootReceiver.onReceive` now uses `goAsync()` with a dedicated coroutine scope, ensuring `PendingResult.finish()` is always called.
- **Accessibility service starts unconditionally** — `TaskBarAccessibilityService.onServiceConnected` now reads the `overlayEnabled` preference before starting `OverlayService`; the service is no longer started if the user had disabled the overlay.
- **Unused CAMERA permission** — removed from `AndroidManifest.xml`.
- **`pinnedPackages` recomputed on every recomposition** — wrapped in `remember(pinnedApps)` to avoid allocating a new `Set` on every frame.

---

## [1.0.6] - 2026-05-15

### Added
- **Quick Controls Strip** — a new always-visible panel that appears directly above the taskbar, showing the same quick controls (torch, ringer, rotate, brightness, DND, QR, power) in a horizontal scrollable row. Enable via the new *Quick Controls Strip* toggle in Behaviour settings. The strip is hidden automatically when the app menu or search is open. When enabled, the quick controls column inside the app menu is removed to avoid duplication.
- **Pinned Apps horizontal row in Settings** — the Pinned Apps card now shows icons in a horizontal scrollable row matching the taskbar layout; long-press and drag any icon to reorder, tap the ✕ badge to unpin.

### Fixed
- **Broadcast receiver crash on Android 13+** — `registerReceiver` for custom `ACTION_SETTINGS_OPEN` / `ACTION_SETTINGS_CLOSE` actions was missing the required `RECEIVER_NOT_EXPORTED` flag, causing a `SecurityException` on API 33+.
- **Quick Controls Strip touch passthrough** — strip overlay window now uses `WRAP_CONTENT` height with dynamic `FLAG_NOT_TOUCHABLE` toggling; when hidden the window passes all touches through to the taskbar and pill below.

---

## [1.0.5] - 2026-05-15

### Added
- **All Apps grid in Pinned Apps settings** — a 4-column scrollable `LazyVerticalGrid` of all installed apps inside the Pinned Apps tab; each icon has a badge overlay (✓ pinned / + unpinned) to toggle pinning directly from settings.
- **Auto-hide in Landscape** — new "Behaviour" toggle; hides the overlay and pill when the device rotates to landscape and restores them on portrait.
- **Taskbar always visible in settings** — the taskbar is force-shown while the TaskBar settings activity is in the foreground; tapping outside it no longer closes it, and it is restored to normal behaviour when leaving settings.

### Fixed
- **Lockscreen: search overlay not hidden** — `searchView` was missing from the `ACTION_SCREEN_OFF` hide logic; it is now hidden alongside the overlay and pill.
- **App menu close animation** — exit was a short upward-quarter slide + fade, making it look like a fade-out; changed to a full slide-down matching the open animation.

### Changed
- **Pill width maximum** — increased from 120 dp to 220 dp.

---

## [1.0.4] - 2026-05-15

### Fixed
- **Fullscreen auto-hide never restored taskbar** — the insets observer only hid the taskbar when fullscreen was detected but never showed it again on exit; added `showTaskbar()` in the non-fullscreen branch.
- **`ACTION_SCREEN_ON` callback stacking** — rapid screen-on events could queue multiple deferred "show" callbacks; fixed by calling `removeCallbacksAndMessages` before re-posting the delayed runnable.
- **Search keyboard shown on every layout pass** — `onPlaced` fires on every recomposition, causing `keyboardController.show()` to spam on every keystroke; moved the call into `LaunchedEffect(isSearching)` so it fires once per search open.
- **`observersStarted` flag not reset on destroy** — flag is now cleared in `onDestroy()` for correctness on service restart.
- **Unused `DpOffset` import in `PinnedAppItem`** — dead import leftover from the old `DropdownMenu` removed.

---

## [1.0.3] - 2026-05-14

### Fixed
- **Fullscreen auto-hide observer never attached** — `observeFullscreenAutoHide()` was called before `overlayView` existed, causing immediate return. Fixed by attaching via `addOverlayView()` using `OnApplyWindowInsetsListener` (API 30+).
- **Keyboard showing used arbitrary delay** — replaced `delay(100)` magic number with `.onPlaced { keyboardController?.show() }` for reliable keyboard display once the field is laid out.
- **Context menu offset hardcoded in pixels** — changed from `IntOffset(0, -160/-180)` to density-aware `with(LocalDensity.current) { 56.dp/64.dp.roundToPx() }` for consistent positioning across screen densities.
- **Lockscreen flicker race condition** — added 300ms Handler delay for `ACTION_SCREEN_ON` to let keyguard state stabilize, with proper callback cleanup on other events to prevent flicker.

---

## [1.0.2] - 2026-05-14

### Added
- **Auto-hide in Fullscreen** — new "Behaviour" toggle in General settings; hides the taskbar when the foreground app goes fullscreen (status bar insets disappear, API 31+).
- **Hide on lockscreen** — overlay and pill are automatically hidden on screen-off / lockscreen and restored on unlock via `ACTION_SCREEN_OFF`, `ACTION_SCREEN_ON`, and `ACTION_USER_PRESENT` broadcasts.
- **Hide taskbar on search launch** — launching an app from the floating search bar now also collapses the taskbar, consistent with launching from the pinned row or app grid.

### Fixed
- **App menu opens above taskbar** — `AppMenuPanel` was an independent full-screen overlay; restructured as an inline `Column` child so it slides in from directly above the taskbar with a 4 dp gap.
- **Taskbar closes when opening app menu** — removed the `|| menuVisible` condition; taskbar now stays visible while the menu is open and only hides when a pinned app is tapped.
- **Background tap behaviour** — tapping outside the app menu now dismisses the menu (without hiding the taskbar); tapping outside the taskbar (when menu is closed) still hides it.
- **App panel slide animation** — panel now slides in from ¼ of its own height with a fade, appearing to emerge from just above the taskbar instead of sliding up from the screen bottom.
- **Search keyboard not re-opening** — `LaunchedEffect(Unit)` only fired once per composition; changed to `LaunchedEffect(isSearching)` + explicit `SoftwareKeyboardController.show()` with a short delay so the keyboard reliably appears on every search open.
- **Long-press context menu** — replaced `DropdownMenu` with a custom `Popup` + `Surface(RoundedCornerShape(12.dp))`; menu is now compact, rounded, and positioned above the icon (taskbar: −160 px offset; app grid: −180 px offset).

### Optimised
- **Observer leak on service restart** — `OverlayService.onStartCommand` was re-registering all flow observers on every `START_STICKY` restart; guarded with `observersStarted` flag.
- **Swipe trigger fires once per gesture** — `SwipePill` was calling `onExpand()` on every drag frame past the threshold; now uses a `firedThisGesture` flag reset on `onDragStart`.
- **DataStore write storm from sliders** — settings sliders were persisting to DataStore on every pixel of drag; now use local `mutableFloatStateOf` for preview and only write on `onValueChangeFinished`.
- **`combine()` unsafe cast** — replaced array-based `combine { values -> values[0] as Boolean }` with the typed 3-argument lambda overload.
- **Dead DataStore keys removed** — `TORCH_ENABLED_KEY`, `RING_MODE_ENABLED_KEY`, `AUTO_ROTATE_ENABLED_KEY`, `AUTO_BRIGHTNESS_ENABLED_KEY` were declared but never read or written.
- **Removed redundant `isAccessibilityServiceEnabled()`** — was a wrapper around the existing `isAccessibilityEnabled` `StateFlow`.
- **Wrong icon for Swipe In gesture** — was showing `SwipeUp`; now correctly shows `SwipeRight`.

---

## [1.0.1] - 2026-05-13

### Added
- **Accessibility Service overlay** — `TaskBarAccessibilityService` uses `TYPE_ACCESSIBILITY_OVERLAY` so the taskbar and pill draw above the system navigation bar. Enable via *Settings → Accessibility → TaskBar Overlay*.
- **Design tab** — replaced the flat "Pill" tab with three collapsible drop-down sections:
  - *Trigger Gesture* — choose swipe-up, swipe-down, swipe-in, or double-tap
  - *Pill Size & Appearance* — width, height, opacity, position Y/X sliders + live preview
  - *Taskbar Size & Appearance* — position from bottom, width (%), height sliders
- **Taskbar settings persistence** — `TaskbarSettings` data class stored in DataStore; `TaskbarView` reacts live to width, height, and vertical position changes.
- **Auto-close taskbar on app launch** — tapping a pinned app or any app in the all-apps grid now hides the taskbar immediately after launching.
- **Quick Controls — DND** — toggle Do Not Disturb (Priority ↔ All). Tapping without permission opens the system DND access settings.
- **Quick Controls — QR Scanner** — opens the device's built-in QR/barcode scanner (Oppo/ColorOS `coloros.intent.action.CAMERA_SCANNER`, ZXing, and camera as fallbacks).
- **Quick Controls — Power menu** — shows the system power dialog via `GLOBAL_ACTION_POWER_DIALOG` (requires Accessibility Service to be active).
- **`ACCESS_NOTIFICATION_POLICY` permission** — declared for DND control.
- **Gradle & dependency upgrades** — Gradle wrapper 8 → 9.4.1, Hilt 2.54 → 2.57, Compose BOM 2024.12 → 2025.05 to support Kotlin 2.2.

### Fixed
- **Overlay not visible** — `OverlayService` was creating `TYPE_ACCESSIBILITY_OVERLAY` windows with the wrong `WindowManager` token. Fixed by routing all `addView` / `updateViewLayout` calls through `TaskBarAccessibilityService.accessibilityWindowManager`.
- **Crash on overlay start** — missing `ViewTreeLifecycleOwner` on the search overlay wrapper `FrameLayout`; fixed by setting lifecycle, `ViewModelStore`, and `SavedStateRegistry` owners on the wrapper view.
- **QR scanner not opening** — generic ZXing/GMS intents don't resolve on Oppo devices; now tries `coloros.intent.action.CAMERA_SCANNER` first.
