---
name: Floating Dock
description: Frosted Material panels that float over any Android app
colors:
  primary: "#6650A4"
  on-primary: "#FFFFFF"
  primary-container: "#EADDFF"
  on-primary-container: "#21005D"
  secondary-container: "#E8DEF8"
  on-secondary-container: "#1D192B"
  tertiary-container: "#FFD8E4"
  on-tertiary-container: "#31111D"
  surface: "#FEF7FF"
  on-surface: "#1D1B20"
  surface-variant: "#E7E0EC"
  on-surface-variant: "#49454F"
  surface-container: "#F3EDF7"
  surface-container-high: "#ECE6F0"
  outline: "#79747E"
  outline-variant: "#CAC4D0"
  error: "#B3261E"
  primary-dark: "#D0BCFF"
  on-primary-dark: "#381E72"
  primary-container-dark: "#4F378B"
  on-primary-container-dark: "#EADDFF"
  secondary-container-dark: "#4A4458"
  on-secondary-container-dark: "#E8DEF8"
  tertiary-container-dark: "#633B48"
  on-tertiary-container-dark: "#FFD8E4"
  surface-dark: "#141218"
  on-surface-dark: "#E6E0E9"
  surface-variant-dark: "#49454F"
  on-surface-variant-dark: "#CAC4D0"
  surface-container-dark: "#211F26"
  surface-container-high-dark: "#2B2930"
  outline-dark: "#938F99"
  outline-variant-dark: "#49454F"
  error-dark: "#F2B8B5"
  glass-control: "rgba(255, 255, 255, 0.70)"
  glass-control-dark: "rgba(0, 0, 0, 0.25)"
typography:
  display:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "36px"
    fontWeight: 400
    lineHeight: "44px"
    letterSpacing: "0px"
  headline:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "28px"
    fontWeight: 400
    lineHeight: "36px"
    letterSpacing: "0px"
  title-large:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "22px"
    fontWeight: 600
    lineHeight: "28px"
    letterSpacing: "0px"
  title-medium:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "16px"
    fontWeight: 600
    lineHeight: "24px"
    letterSpacing: "0.2px"
  title-small:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 600
    lineHeight: "20px"
    letterSpacing: "0.1px"
  body-large:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "16px"
    fontWeight: 400
    lineHeight: "24px"
    letterSpacing: "0.15px"
  body-medium:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: "20px"
    letterSpacing: "0.2px"
  body-small:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "13px"
    fontWeight: 400
    lineHeight: "18px"
    letterSpacing: "0.2px"
  label-large:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 500
    lineHeight: "20px"
    letterSpacing: "0.1px"
  label-medium:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "13px"
    fontWeight: 600
    lineHeight: "18px"
    letterSpacing: "0.2px"
  label-small:
    fontFamily: "Roboto, system-ui, sans-serif"
    fontSize: "12px"
    fontWeight: 500
    lineHeight: "16px"
    letterSpacing: "0.1px"
rounded:
  extra-small: "8px"
  small: "12px"
  medium: "16px"
  large: "22px"
  large-increased: "24px"
  extra-large: "28px"
  extra-large-increased: "34px"
  extra-extra-large: "48px"
  full: "9999px"
spacing:
  xs: "4px"
  sm: "8px"
  md: "12px"
  lg: "16px"
  xl: "24px"
components:
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    typography: "{typography.label-large}"
    rounded: "{rounded.full}"
    padding: "8px 24px"
    height: "48px"
  button-clear:
    backgroundColor: "{colors.glass-control}"
    textColor: "{colors.primary}"
    typography: "{typography.label-large}"
    rounded: "{rounded.full}"
    padding: "8px 24px"
    height: "48px"
  button-clear-destructive:
    backgroundColor: "{colors.glass-control}"
    textColor: "{colors.error}"
    rounded: "{rounded.full}"
    height: "48px"
  switch-on:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    rounded: "{rounded.full}"
    width: "56px"
    height: "32px"
  switch-off:
    backgroundColor: "{colors.glass-control}"
    textColor: "{colors.on-surface-variant}"
    rounded: "{rounded.full}"
    width: "56px"
    height: "32px"
  slider:
    backgroundColor: "{colors.glass-control}"
    textColor: "{colors.primary}"
    rounded: "{rounded.full}"
    height: "40px"
  settings-card:
    backgroundColor: "{colors.surface-variant}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.large}"
    padding: "16px"
  dialog:
    backgroundColor: "{colors.surface-container-high}"
    textColor: "{colors.on-surface-variant}"
    rounded: "{rounded.extra-large}"
  dock:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface-variant}"
    rounded: "{rounded.large}"
    padding: "8px 0px"
    height: "60px"
  quick-control:
    backgroundColor: "{colors.surface-variant}"
    textColor: "{colors.on-surface-variant}"
    rounded: "{rounded.full}"
    size: "44px"
  quick-control-active:
    backgroundColor: "{colors.primary-container}"
    textColor: "{colors.on-primary-container}"
    rounded: "{rounded.full}"
    size: "44px"
  tab-selected:
    backgroundColor: "{colors.primary-container}"
    textColor: "{colors.on-primary-container}"
    typography: "{typography.label-medium}"
    rounded: "{rounded.full}"
    padding: "10px 16px"
    height: "48px"
  search-field:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.body-large}"
    rounded: "{rounded.large}"
---

# Design System: Floating Dock

## Overview

**Creative North Star: "The Pane of Glass"**

Floating Dock is a clear sheet laid over whatever app is open. You see what is underneath, use what is on the glass, and lift it away. Every surface follows from that: panels are frosted, not opaque, their edges are drawn by light, and nothing on them competes with the app behind.

The structure is Material 3 throughout: color roles, type roles, shapes and components. Glass is a finish on top of Material, not a replacement for it. Color comes from the user's wallpaper, so the dock looks like part of their phone.

There are two theme styles, and both are first-class. **Transparent** (the default) uses blur, tint and a bright rim. **Solid** uses plain Material surfaces separated by tone and shadow. Every component is designed and checked in both, in light and dark.

The system rejects three things: decorative glass, dense utility-app layouts, and a loud brand color.

Values below are in Android units. In the frontmatter, 1px means 1dp, or 1sp for type.

**Key Characteristics:**
- Frosted panels with a one-dp light rim, floating over unknown content
- Wallpaper-derived color, corrected until it is readable
- Capsule-shaped controls inside softly rounded panels
- One leading accent, used for state and action
- A springy arrival and a quick, plain exit

## Colors

The palette belongs to the user: neutral surfaces and one leading accent, both taken from their wallpaper.

On Android 12 and up, colors come from Material dynamic color. The hex values in the frontmatter are the fallback scheme, used on older versions and when dynamic color fails to load. Code always names the role (`colorScheme.primary`), never the hex. Tokens ending in `-dark` are the same role in the dark scheme.

### Primary
- **Wallpaper Accent** (fallback #6650A4 light, #D0BCFF dark): filled buttons, switch and slider fills, the selected segment, card titles, and editable values.
- **Soft Accent** (`primary-container`, fallback #EADDFF light, #4F378B dark): the "on" or "current" state of tiles, tabs, chips and menu items.

### Secondary
- **Muted Accent** (`secondary-container`): calculator operator keys, the round type badge on clips and notes, and the selected app in notification history.

### Tertiary
- **Companion Accent** (`tertiary-container`): scientific calculator keys only. Rare on purpose.

### Neutral
- **Pane** (`surface`): the tint of the dock and every floating panel. In Transparent it is laid over the blur at 80% opacity.
- **Card** (`surface-variant`): settings cards and the resting fill of tiles. On a glass panel, tiles and chips drop to 50% opacity; list cards use Glass Card instead.
- **Raised Neutral** (`surface-container-high`): dialogs, dropdown menus and the Solid tab bar.
- **Glass Card** (`surface-container-high` at 70%): the list cards inside clipboard, notes and notification history in Transparent. Denser than other fills because it carries accent and error text.
- **Ink** (`on-surface`) and **Quiet Ink** (`on-surface-variant`): main text, and secondary text, icons and unselected states.
- **Outline** and **Outline Variant**: Solid edges, the ring of an off switch, and dividers.
- **Clear Control** (`glass-control`, white at 70% in light, black at 25% in dark): the fill of untinted buttons, tracks and dropdowns on glass.

### User choices
Users can tint the dock and panels with a preset (Cream, Sand, Blush, Sky, Mint, Lavender and Pearl in light; Midnight, Navy, Deep Purple, Slate, Charcoal, Forest and Espresso in dark) or a custom color, and can recolor the pill. These replace the pane color only. They are preferences, not brand colors.

### Fixed colors
- `TelegramBlue` (#26A5E4) appears only on the Telegram contact button.
- `TaskbarOutlineGreen` (#00FF00) is the optional panel outline, off by default. It replaces the glass rim when on. Never use it for anything else.

### Named Rules
**The Borrowed Color Rule.** The accent comes from the user's wallpaper. If a screen needs a fixed hue to look right, the design is wrong.

**The Readable Accent Rule.** Accent and error text reach at least 4.5:1 on cards. `withReadableAccents()` shifts them toward black or white until they reach 4.8:1. Never bypass it.

**The Two Accents Rule.** Solid accent marks an action, an amount, or the chosen segment of a setting. Soft accent marks what is on or current: tiles, tabs, chips and menu items. Never swap them.

## Typography

**Display, Body and Label Font:** the system font (Roboto on most phones, or the manufacturer's own).

Text uses the Material 3 type scale with two changes. Titles and medium labels are SemiBold, because regular weights wash out on glass. Small text runs a step larger than Material's (13 and 12sp instead of 12 and 11), with tighter tracking so labels in narrow tiles stay about as wide.

### Hierarchy
- **Display** (400, 36sp, 44sp line): the calculator's running total only.
- **Headline** (400, 28sp, 36sp line): onboarding page titles.
- **Title Large** (600, 22sp, 28sp line): the settings top bar, onboarding dialog titles and calculator keys.
- **Title Medium** (600, 16sp, 24sp line): settings card titles, in the accent color.
- **Title Small** (600, 14sp, 20sp line): sub-headings inside cards, permission names, and the track name in the music panel.
- **Body Large** (400, 16sp, 24sp line): row labels, search text and dropdown values.
- **Body Medium** (400, 14sp, 20sp line): slider labels and values, and standard text.
- **Body Small** (400, 13sp, 18sp line): descriptions and supporting text, in Quiet Ink. Breaks lines by paragraph, not greedily.
- **Label Large** (500, 14sp, 20sp line): button text.
- **Label Medium** (600, 13sp, 18sp line): the selected tab and connected option labels.
- **Label Small** (500, 12sp, 16sp line): the dock's time, date and battery line, tile labels and timestamps.

### Named Rules
**The Firm Title Rule.** Title Large, Title Medium, Title Small and Label Medium stay SemiBold. Never lighten them; they sit on glass.

**The Role, Not Size Rule.** Pick a type role; never set a size on a screen. The only exception is `TileBadgeTextStyle` (10sp), the small badge on a tile.

**The Ink Then Quiet Ink Rule.** A setting's name is Ink and its description is Quiet Ink. Never give both the same color.

**The Sentence Case Rule.** Button and option labels use sentence or title case. Never transform text to capitals in code.

## Layout

Spacing uses five steps: 4, 8, 12, 16 and 24dp. Sixteen is the padding of cards and panels, eight is the gap between related items, and four is the gap between parts of one item.

- **Dock:** centered at the bottom. It wraps its content up to 98%, 94% or 88% of the screen width, with a bottom gap of at least 20, 28 or 40dp, depending on the Dock Padding setting. It never sits on the navigation bar.
- **Dock row:** 60dp tall by default, with 42dp app icons and 8dp between them. It grows when larger icons or controls need the room.
- **Wide panels:** clipboard, notes, notification history, quick settings and calculator stop growing at 720dp wide, so tablets don't get edge-to-edge sheets.
- **Settings:** a single column of cards 16dp apart, with 88dp plus the navigation bar left clear at the bottom for the floating tab bar.
- **General tab:** cards come in groups, 8dp apart inside a group and 24dp between groups: dock status, dock behavior, phone setup, then backup and app info.
- **Narrow windows:** below 360dp wide, the tab bar drops its text label and tightens its padding.
- **Short landscape:** below 600dp tall, the app menu hides its recent apps row. Below 480dp, the volume sliders shorten from 140 to 80dp and drop their text labels.

## Elevation & Depth

Depth depends on the theme style.

**Transparent** has no shadow under the dock and panels. They separate from the app behind through four layers, from back to front:
1. **Blur** of what is behind (24dp by default, adjustable from 0 to 48dp).
2. **Tint** of the pane color at 80%.
3. **Wash**: a faint light at the top (white at 6% in dark, 40% in light) that fades out by 40% of the height, and a faint shade below 80% (black at 12% in dark, 4% in light).
4. **Rim**: a 1dp edge lit from the top left (white at 50% in dark, 90% in light), nearly gone in the middle, and soft again at the bottom right.

A 2% grain sits over the glass by default. When blur is unavailable, the tint rises to 90% by default.

**Solid** has no blur, wash or rim. It uses Material tone and shadow.

### Shadow Vocabulary
- **Raised** (`Elevation.raised`, 3dp, tonal): Solid docks, panels and search surfaces.
- **Panel** (`Elevation.panel`, 8dp, shadow): Solid docks, panels and search surfaces, except volume and brightness, which use tone only. In both styles, dropdown menus and long-press menus.
- **Floating** (`Elevation.floating`, 16dp, shadow): Solid tab bars, in settings and in panels.

The Transparent tab bar is the one glass bar with a shadow (8dp). It floats over the app's own content, so it uses a lens effect: a 6dp blur, a 62% tint, and content that bends within 18dp of the edge on Android 13 and up.

### Named Rules
**The Light Draws the Edge Rule.** A glass dock or panel is separated by rim and blur, never by shadow. Only menus and bars that float over the app's own content cast one.

**The 80 Percent Rule.** The default tint stays at 80%. It keeps secondary text at 4.5:1 over pure black or pure white. `GlassContrastTest` checks it, along with panel cards and sliders over every tint preset.

**The One Blur Rule.** Never blur a surface that already sits on a blurred screen. Items inside a panel use translucent fills, not their own blur.

## Shapes

Large surfaces have soft corners, and controls are capsules or circles. Corners grow with the size of the surface.

- **8dp** (`extra-small`): badges and source labels.
- **12dp** (`small`): compact toggles, such as auto-brightness.
- **16dp** (`medium`): clip and note cards, and long-press menus.
- **22dp** (`large`): settings cards, filter chips, search surfaces, and the dock by default.
- **24dp** (`large-increased`): the volume and brightness panels.
- **28dp** (`extra-large`): dialogs, dropdown menus and full-screen panels.
- **34dp** (`extra-large-increased`): the app menu.
- **48dp** (`extra-extra-large`): defined in the scale, not used by a component yet.
- **Full**: buttons, switches, sliders, segments, the tab bar, the music panel, the icons pill and the trigger pill.

The dock's corner radius and the shape of app icons are user settings. Icons can be square, squircle, circle, cookie, clover, pebble, arrow, pixel circle or sunny.

### Named Rules
**The Press Morph Rule.** Shaped icons and tiles change shape while pressed: a circle becomes a cookie, a cookie becomes a circle. That is their press feedback, along with the ripple. Unmasked app icons keep the ripple only.

## Components

Shared controls check `LocalGlassSurface` and draw themselves as glass or as standard Material. Use `GlassButton`, `GlassOutlinedButton`, `GlassTextButton`, `GlassSwitch` and `SettingsSlider` instead of the raw Material versions.

### Buttons
Smooth glass capsules with a lit top edge.
- **Shape:** full capsule, at least 48dp tall.
- **Primary:** accent fill with on-accent text, 24dp side padding.
- **Clear:** Clear Control fill with accent text. In Solid it becomes a Material outlined or text button.
- **Destructive:** a clear button with error-colored text.
- **Gloss:** a highlight fading out by half the height (white at 12% in dark, 10% in light), plus the rim.
- **Focus:** Material's inset focus ring in the button's own shape. The default 10% overlay cannot be seen on glass.

### Switches
- **Track:** 56 by 32dp capsule. On is accent; off is Clear Control with a 1dp outline.
- **Thumb:** 30 by 24dp capsule, inset 4dp. It stretches 4dp while pressed.
- **Disabled:** the whole row dims; the switch has no separate look.

### Sliders
- **Settings slider:** a 40dp capsule track filled with accent from the start. On glass, a 4 by 20dp bar marks the end of the fill. There is no thumb, so the track carries the focus ring.
- **Stepper:** minus and plus buttons (32dp circles) either side of a value the user can tap and type. Icons fade to 38% at the end of the range.
- **Panel sliders:** volume (vertical) and brightness (horizontal, 40dp) use the same filled capsule and, on glass, the same rim, gloss and end bar. Brightness dims to 40% while automatic.

### Segments and Dropdowns
- **Two or three options:** a row of connected buttons.
- **Four or more:** a 56dp split button that opens a centered menu with 28dp corners.
- **Selected menu item:** Soft Accent capsule, with a check mark.
- **Segmented control on glass:** one capsule track, with only the selected segment filled.

### Chips
- **Filter chips:** 22dp corners, no border. Resting chips use the Card fill at 50% on glass; selected chips use Soft Accent.

### Cards
- **Settings card:** Card fill, 22dp corners, 16dp padding, 12dp between items, and an accent title at the top. It gets a rim in Transparent and no border in Solid.
- **Setting row:** the text column takes the free width and keeps 8dp from the switch, so long labels wrap instead of pushing it off screen.
- **Expandable card:** the same card with a chevron, opening vertically. On the Design tab a line under the title names the main settings inside, so people can find one without opening every card. Inside, settings sit 12dp apart and groups 24dp apart, and a setting that changes others comes before them.
- **Panel card** (`GlassCard`): clips, notes, to-dos, the composer and notifications. 16dp corners and the plain Card fill in Solid. On glass it is a lit pane: Glass Card fill, light falling from the top (white 4% to 0% in dark, 50% to 15% in light) under the content, and the rim. Labels and file previews inside get their own rim.
- **Completed to-do:** struck through at full contrast, never faded.

### Dialogs
- **Style:** Raised Neutral fill with 28dp corners.
- **Edge:** always visible: the glass rim in Transparent, a 1dp outline in Solid. Apply `dialogEdge()` to every dialog. Without it, dialogs merge with the cards behind them in dark mode.

### Inputs
- **Search field:** a Material outlined field on a 22dp pane, with a back arrow at the start and a clear button at the end. Results open in a second pane 4dp below, and the top match is highlighted.
- **App menu search:** a 52dp capsule at the bottom of the app menu, within thumb reach, beside a 52dp sort button.

### Navigation
- **Settings tab bar:** a capsule floating 16dp above the navigation bar. The selected tab shows icon and label on Soft Accent; the others show a 22dp icon only.
- **Panel tab bars:** the same pattern inside clipboard, notes and quick settings, on Raised Neutral at 50%.

### Dock (signature)
- **Surface:** one pane holding the app menu button, pinned apps, and a small line with time, date and battery.
- **App menu button:** Card fill at rest. When open, it turns Soft Accent, its shape morphs and its icon rotates 45 degrees.
- **Motion:** arrives on a medium-bouncy spring and leaves in 220ms, or 150ms when the app menu takes over.

### Icons Pill and Quick Controls (signature)
- **Icons pill:** a capsule 4dp above the dock, on the app menu side, that opens each panel.
- **Tile:** 44dp by default, with an icon at half its size. Off is Card fill at 50% on glass; on is Soft Accent.
- **Badge:** a small accent label at the bottom end, used for a running timer.

### Trigger Pill (signature)
- **Style:** a 4 by 100dp capsule on the right edge at 30% opacity, colored from the theme's text color.
- **Adjustable:** edge, position, size, opacity and color are user settings.

## Do's and Don'ts

### Do:
- **Do** design and check every new component in both Transparent and Solid, in light and dark.
- **Do** use color roles, type roles, and the `Spacing`, `Radius` and `Elevation` tokens.
- **Do** keep text at 4.5:1 and icons at 3:1 or better over any backdrop, and add new pairings to `GlassContrastTest`.
- **Do** use `.glass()` for neutral fills inside a panel, so they turn half transparent in Transparent only.
- **Do** give every dialog an edge with `dialogEdge()`.
- **Do** keep a visible focus ring that follows the component's shape.
- **Do** bring surfaces in with a spring or fade and take them out quickly (150 to 220ms).

### Don't:
- **Don't** add decorative glass: no glows, extra gradients or stacked blur that add no legibility or depth.
- **Don't** drift into a dense utility app: no crowded rows, tiny controls or several accent colors at once.
- **Don't** introduce a loud brand color that overrides the user's wallpaper colors.
- **Don't** put a shadow under a glass dock or panel; the rim and blur separate it.
- **Don't** use green (#00FF00) or Telegram blue (#26A5E4) outside their single uses.
- **Don't** hard-code a new corner radius or text size when a token fits.
- **Don't** treat Solid as a fallback. If it only works on glass, it isn't finished.
