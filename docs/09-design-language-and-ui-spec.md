# Design language and UI specification

Status: implemented in the native Android MVP alpha (`app/`, 2026-12-09). This document expands on the visual seed in [DESIGN.md](../DESIGN.md), product truth in [PRODUCT.md](../PRODUCT.md), and requirements in [product requirements](06-product-requirements.md). All visual and interaction choices remain design hypotheses until verified on Android devices/emulators with neurodivergent users and manual accessibility testing. Do not claim WCAG 2.2 AA conformance or clinical efficacy until tested (`NC-1`, `NC-4`, `AR-1`).

## 1. Design language overview

- **Visual world:** **Quiet Wayfinder Timetable** (anchored in [Today surface brief](../.impeccable/surfaces/today.md)).
- **Platform & UI foundation:** Native Android using Kotlin `2.5.0`, Jetpack Compose (`compose-bom:2026.09.00`), and Material 3 (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`; see `docs/05-android-design-and-platform-notes.md`).
- **Operating principle:** On a daily utility (Operate mode), Material 3 governs navigation, gestures, and standard controls so fluent Android users trust every screen immediately. The Quiet Wayfinder world governs four exact dimensions:
  1. **Palette:** Matte Warm Stone grounds, Deep Forest-Pine wayfinder ink, Timetable Ochre neutral time markers, and Quiet Slate optional reward accents.
  2. **Typography:** High-distinction humanist UI type (**Atkinson Hyperlegible Next** with system `Roboto` fallback) using Material 3 `sp` roles and tabular numerals (`tnum`).
  3. **Density:** Calm, single-column breathing room with a humane visible task cap and zero visual crowding.
  4. **Signature pattern:** The **Proportional Time-Strip**, paired with concrete clock anchors (`10:00 → 10:15 · 15 min`), making time spatial and legible without countdown pressure.

### Why this language fits ADHD, autism, and AUDHD

| Need (`docs/02`) | Design-language response |
|---|---|
| Reduce cognitive & working-memory load | One primary accent (~10% screen budget), stable navigation order, visible Next Step block, progressive disclosure (`FR-CAP-1`, `FR-BD-3`). |
| Time blindness & schedule clarity | Top-bar current clock pill, concrete start/end clock times, tabular numerals, and Proportional Time-Strips (`FR-TIME-1`). |
| Variable energy & task initiation | Optional `Low / OK / Good` energy chips, `One thing` focus switch, and first-class `Shrink` / `I'm stuck` / `Not today` actions (`FR-EN-1`, `FR-BD-2`). |
| Sensory sensitivity | Matte non-glare stone surfaces, zero flashing/shimmer/confetti, sound and haptics off by default, and dedicated Calm Mode + Reduced Motion (`SR-1`–`SR-6`). |
| No shame, no punishment | Red banished from task states; Warm Ochre + neutral copy ("Scheduled time passed") replaces overdue alarms; rewards never subtract or reset (`FR-TASK-4`, `RR-2`). |
| Structure + user-chosen flexibility | Fixed Material 3 landmarks and routine ordering paired with optional light rewards, optional theme/contrast choices, and Plan B switches (`FR-RTN-1`, `RR-1`). |

---

## 2. Color system and Material 3 `ColorScheme` mapping

Every color role is specified for **Light**, **Dark** (first-class, not inverted), **High-Contrast Light/Dark**, and **Calm Mode**. Contrast ratios below are mathematical token calculations against WCAG 2.2 formulas—manual testing with Android Accessibility Scanner and real devices is still required (`AR-7`, `NR-3`).

### Standard Light and Dark `ColorScheme` tokens

| Material 3 role | Descriptive name | Light hex | Dark hex | Intended UI usage |
|---|---|---|---|---|
| `background` / `surface` | Warm Stone Ground | `#F5F4EE` | `#151918` | Primary screen canvas (`SR-5` low-glare matte) |
| `surfaceContainerLowest` | Active Card Paper | `#FFFFFF` | `#222926` | Active Today task card & One-Thing focus surface |
| `surfaceContainerLow` | Paper Card Surface | `#FCFBF7` | `#1D2321` | Queued task cards, routine cards, settings groups |
| `surfaceContainer` | Station Rail Surface | `#E9E8DF` | `#232927` | Bottom Navigation Bar, Navigation Rail, tonal buttons, chips |
| `surfaceContainerHigh` | Recessed Track / Inset | `#E6E6DD` | `#2B3330` | Time-Strip empty track, Next-Step inset callout |
| `onSurface` | Deep Mineral Ink | `#1B211F` | `#E8ECE9` | Task titles, headings, primary body copy |
| `onSurfaceVariant` | Muted Slate Ink | `#47524D` | `#B2BCB7` | Metadata, helper copy, inactive nav labels |
| `outline` | Interactive Border | `#6B7570` | `#7F8B86` | Input borders, checkboxes, toggle outlines (>=3:1) |
| `outlineVariant` | Structural Hairline | `#DCDCD1` | `#2E3633` | Subtle card borders and horizontal section dividers |
| `primary` | Wayfinder Pine | `#1E5A46` | `#8FD1B5` | `Done` CTA, `+ Add task` FAB, clock pill, active card left bar |
| `onPrimary` | Pine Ink | `#F8FAF8` | `#0B291E` | Text/icons on `primary` |
| `primaryContainer` | Soft Pine Container | `#CFE5D9` | `#1C4939` | Selected navigation pill, selected energy chip, active state fill |
| `onPrimaryContainer` | Deep Pine Ink | `#123C2D` | `#D6F0E4` | Text/icons on `primaryContainer` |
| `secondary` | Timetable Ochre | `#854D0E` | `#E8BA72` | Time-passed Time-Strip fill, concrete duration emphasis |
| `onSecondary` | Ochre Ink (Solid) | `#FFFBF5` | `#2B1803` | Text on solid `secondary` (rare) |
| `secondaryContainer` | Warm Ochre Container | `#F4E4CB` | `#4D3310` | Duration badges (`15 min`), "Scheduled time passed" neutral badge |
| `onSecondaryContainer` | Deep Ochre Ink | `#5C3408` | `#F7DFB8` | Text/icons inside `secondaryContainer` |
| `tertiary` | Quiet Slate | `#2F5168` | `#9AC4DE` | Decoupled optional reward/progress bar & effort badge accent |
| `tertiaryContainer` | Mist Slate Container | `#D7E6F0` | `#234054` | Optional progress chips, rest-day badge container (`RR-4`) |
| `onTertiaryContainer` | Deep Slate Ink | `#1C3547` | `#D8ECF7` | Text/icons inside `tertiaryContainer` |
| `error` | Muted Clay Error | `#9E3B2E` | `#F09A8E` | **Destructive confirmation & form validation errors only**—never task status |
| `onError` | Clay Ink | `#FFF9F8` | `#3D110B` | Text/icons on `error` |

### Verified mathematical token contrast targets

| Foreground / Background pair | Light ratio | Dark ratio | WCAG 2.2 AA target |
|---|---|---|---|
| `onSurface` on `surface` | `14.84:1` | `14.87:1` | >= 4.5:1 |
| `onSurfaceVariant` on `surface` | `7.38:1` | `9.10:1` | >= 4.5:1 |
| `onSurface` on `surfaceContainerLow` (card) | `15.80:1` | `13.39:1` | >= 4.5:1 |
| `primary` on `surface` | `7.31:1` | `10.10:1` | >= 4.5:1 |
| `onPrimary` on `primary` | `7.68:1` | `8.85:1` | >= 4.5:1 |
| `onPrimaryContainer` on `primaryContainer` | `9.28:1` | `8.46:1` | >= 4.5:1 |
| `secondary` on `surface` | `6.22:1` | `9.88:1` | >= 4.5:1 |
| `onSecondaryContainer` on `secondaryContainer` | `8.62:1` | `9.02:1` | >= 4.5:1 |
| `tertiary` on `surface` | `7.63:1` | `9.56:1` | >= 4.5:1 |
| `onTertiaryContainer` on `tertiaryContainer` | `9.98:1` | `8.93:1` | >= 4.5:1 |
| `outline` on `surface` (non-text UI) | `4.33:1` | `5.02:1` | >= 3.0:1 |
| `error` on `surface` (destructive only) | `6.11:1` | `8.21:1` | >= 4.5:1 |

### High-Contrast, Calm Mode, and Dynamic Color policies

- **High-Contrast Light / Dark (`AR-7`, `SR-6`):**
  - High-Contrast Light: Ground `#FAF9F5`, Ink `#0F1412` (`17.65:1`), Primary `#114232` (`10.78:1`), Ochre `#693B06` (`8.94:1`), Outline `#3D4742` (`9.15:1`) at `1.5dp` stroke width on all cards, buttons, and chips.
  - High-Contrast Dark: Ground `#0D100F`, Ink `#F5F7F6` (`17.77:1`), Primary `#A8E5CA` (`13.41:1`), Ochre `#F5CE8A` (`12.82:1`), Outline `#A3B0AA` (`8.51:1`) at `1.5dp` stroke width.
  - Honors Android's system contrast preferences when available and provides an explicit in-app High Contrast toggle in Settings.
- **Calm / Quiet Mode (`SR-5`, `RR-1`):**
  - Desaturates secondary/tertiary containers toward neutral stone (`surfaceContainer`) so only primary actions retain muted Wayfinder Pine distinction.
  - Hides optional reward badges/strips and collapses animations to instant cuts.
  - Forces sound and haptics off regardless of per-event preferences until Calm Mode is turned off.
- **Material You Dynamic Color (Android 12+):**
  - **Off by default** so first-run users receive predictable, sensory-checked hues rather than unexpectedly neon wallpaper accents.
  - Optional toggle in Settings (`Use wallpaper colors`), with non-shame semantic mapping preserved (never mapping `error` to past-due tasks).

---

## 3. Typography and information rhythm

- **Typeface:** **Atkinson Hyperlegible Next** (weights `400 Regular`, `500 Medium`, `600 SemiBold`, `700 Bold`) bundled locally; falls back cleanly to Android system **Roboto** when unavailable or if a user preference selects System Font.
- **Tabular figures:** Apply `fontFeatureSettings = "tnum"` on all clock times (`09:40 AM`, `10:00 → 10:15`), durations (`15 min`), subtask counts (`Step 2 of 4`), and optional timers so digits align cleanly and never jitter.
- **Units:** Every font size and line height uses `sp` (`AR-6`). Never specify text in `dp` or `px`.

### Material 3 type scale mapping

| Compose `Typography` role | Weight | Size (`sp`) | Line height (`sp`) | Tracking | Usage |
|---|---|---|---|---|---|
| `displaySmall` | Bold (`700`) | `30sp` | `36sp` | `-0.01em` | Optional pausable timer readout & One-Thing hero title |
| `headlineSmall` | Bold (`700`) | `24sp` | `30sp` | `-0.01em` | Screen titles (`Today · Tue`, `Routines`, `Settings`) |
| `titleLarge` | Bold (`700`) | `20sp` | `26sp` | `0em` | Modal Bottom Sheet headers (`Add task`, `I'm stuck`) |
| `titleMedium` | Bold (`700`) | `17sp` | `23sp` | `0em` | Task card title, Routine name |
| `titleSmall` | SemiBold (`600`) | `15sp` | `21sp` | `0em` | Section headers (`Up next today`, `Plan B steps`) |
| `bodyLarge` | Regular (`400`) | `16sp` | `24sp` | `0em` | Task notes, text input values, explanatory copy |
| `bodyMedium` | Regular/Medium (`400`/`500`) | `14sp` | `21sp` | `0em` | Next-step prompt (`Next step: Put mugs by the sink`), settings subtitles |
| `labelLarge` | SemiBold (`600`) | `14sp` | `18sp` | `0em` | Button labels (`Done`, `Shrink`, `Not today`), FAB label, clock pill |
| `labelMedium` | SemiBold (`600`) | `13sp` | `17sp` | `0em` | Energy chips, duration badges (`15 min`), Time-Strip timestamps |
| `labelSmall` | Medium (`500`) | `12sp` | `16sp` | `0.01em` | Bottom navigation labels, quiet status hints (Android `12sp` floor) |

### Readability and font-scaling invariants (`AR-6`)

1. **No all-caps:** Every label, button, chip, and section title uses plain sentence case.
2. **No ellipsis on primary content:** Task titles, next-step prompts, and action button labels wrap across lines rather than truncating with `...`.
3. **Font-scale reflow (up to 200%):**
   - Horizontal button rows (`Done`, `Shrink`, `Not today`) automatically switch from a single `Row` to a wrapped `FlowRow` or stacked `Column` when font scale exceeds `1.3x` or available width narrows.
   - Top App Bar clock pill wraps cleanly beneath the date title at extreme font scales rather than colliding or clipping.
   - Cards never declare fixed `height(...)`; use `heightIn(min = ...)` and natural content wrapping.
4. **RTL & localization readiness (`AR-10`):** Use `Start`/`End` alignment and directional arrows (`→` mirrored or Compose `AutoMirrored` icons) with string resources—no hardcoded layout directions.

---

## 4. Layout, spacing, and adaptive Android shell

- **Spatial unit:** `8dp` base grid (`4dp` half-step for tight icon/label coupling).
- **Margins & rhythm:**
  - Compact phone outer horizontal margin: `16dp`.
  - Vertical gap between task cards: `12dp` (standard) / `16dp` (Simple Layout or Low Energy).
  - Card internal padding: `16dp` all around; `10dp` vertical stack spacing between card zones.
  - Section gap above a new heading: `24dp`; below heading to content: `8–12dp`.
- **Edge-to-edge & WindowInsets:** Full edge-to-edge rendering with Compose `Scaffold` / `windowInsetsPadding` applied for status bars, gesture navigation bar, display cutouts, and IME keyboard so capture inputs and primary buttons are never obscured.
- **System Back & Predictive Back:** Standard Android Back behavior on every screen, sheet, and One-Thing focus mode; never trap Back or hijack gesture edges.

### Adaptive navigation topology

| Window width class | Navigation chrome | Primary content layout |
|---|---|---|
| **Compact** (`<600dp`, phones portrait) | Material 3 `NavigationBar` at bottom (`80dp` height, icon + visible label always shown) + single Extended `FloatingActionButton` (`+ Add task`) bottom-end above bar | Single-column scrolling `LazyColumn` (`16dp` side padding) |
| **Medium** (`600–839dp`, small tablets / foldables) | Persistent Material 3 `NavigationRail` on leading edge (`80dp` wide) with FAB anchored at rail top | Centered single column capped at `600dp` max width |
| **Expanded** (`>=840dp`, tablets / landscape) | Persistent `NavigationRail` (or `PermanentNavigationDrawer` if user prefers expanded labels) | Calm two-pane layout (`Today` list `380–420dp` leading pane + `Task Detail` or `One Thing` focus pane trailing), preserving `60–70ch` prose measure |

### Stable navigation destinations (`FR-RTN-1`, `RR-1`, `docs/02` §7)

| Slot | Label | Purpose | Notes |
|---|---|---|---|
| 1 | `Today` | Daily hub, energy check-in, One-Thing focus mode | Always Slot 1 |
| 2 | `Routines` | Repeatable routine templates & Plan B paths | Always Slot 2 |
| 3 | `Progress` | Optional light rewards, effort totals, rest acknowledgements | Hidden cleanly when user disables rewards completely; remaining 3 tabs stay in fixed order (`Today`, `Routines`, `Settings`) |
| 4 | `Settings` | Sensory & Accessibility settings (top), Rewards control, Privacy/Export/Delete | Always final slot |

### Touch and motor floor (`AR-5`)

- Every tappable control (buttons, chips, checkboxes, overflow menus, routine step checks, close icons) has a minimum touch target of **`48dp × 48dp`** (`Modifier.minimumInteractiveComponentSize()` or `sizeIn(minWidth = 48.dp, minHeight = 48.dp)`).
- Minimum **`8dp`** gap between adjacent touch targets to prevent accidental taps.
- Zero swipe-only, drag-only, double-tap-only, or shake-to-undo interactions; reordering subtasks or routines provides explicit `Move up` / `Move down` buttons alongside Compose custom accessibility actions (`AR-2`, `AR-3`).

---

## 5. Signature pattern: The Proportional Time-Strip

The **Proportional Time-Strip** is the single visual signature of the Quiet Wayfinder world. It externalizes time perception (`FR-TIME-1`, `docs/02` §5) without ticking anxiety or red urgency.

### Visual anatomy (inside a timed Task Card)

```text
10:00 → 10:15                                     [ 15 min ]
[███████████████░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░]  (8dp track, 4dp radius)
```

1. **Clock-Anchor Row (above strip):**
   - Leading text (`labelMedium`, Bold, `tnum`, `primary` color—or `secondary` if scheduled time passed): `10:00 → 10:15` (if both start time and duration exist), `10:00` (if start time only), or `Flexible time` (if duration exists without a clock slot).
   - Trailing badge (`secondaryContainer` fill, `onSecondaryContainer` text, `8dp` corner radius): concrete duration (`15 min`, `2 min`, `45 min`).
2. **Proportional Horizontal Track (`8dp` height, `4dp` rounded ends):**
   - Track background: `surfaceContainerHigh` (`#E6E6DD` Light / `#2B3330` Dark), with `1dp` `outline` border in High-Contrast Mode.
   - Fill width: proportional to duration against a **60-minute visual reference** (`fillFraction = clamp(minutes / 60f, 0.12f, 1.0f)`), so a `5 min` tiny step visibly looks short and approachable while a `45 min` task visibly signals "consider breaking this down".
   - Fill color:
     - Upcoming / Active task: `primary` (Wayfinder Pine).
     - Scheduled time passed: `secondary` (Timetable Ochre), paired with an explicit neutral status line (`Scheduled time passed · Move or start anytime`). Never red.
     - Completed task: full calm checkmark row (`Done · Progress kept`).
3. **Untimed tasks (no duration and no clock time):**
   - Do **not** render an empty or fake Time-Strip; omit the strip cleanly so zero synthetic estimates are invented (`FR-CAP-1`, `FR-TASK-6`). Offer a gentle optional `+ Add time` link only inside Task Detail.
4. **Optional live timer state (`FR-TIME-3`):**
   - Only appears when the user explicitly taps `Start timer` inside One-Thing mode or Task Detail.
   - Replaces the static duration fill with a calm, slow-stepping elapsed progress fill (updated smoothly only when animations are enabled, or stepped calmly once per minute under Reduced Motion) plus explicit `Pause`, `+5 min`, and `Stop timer` controls. Pausing or exceeding the estimate triggers zero penalty or alarm.
5. **Accessibility semantics (`AR-2`, `SR-7`):**
   - The visual bar itself is marked decorative (`clearAndSetSemantics {}` / `invisibleToUser`) because the merged header row already exposes the complete literal text: `"Scheduled 10:00 to 10:15, 15 minutes"` (or `"Scheduled time passed, 10 minutes"`).

---

## 6. Component specifications (Material 3 + Compose)

Every interactive component must implement explicit visual states for **default**, **focused** (keyboard/Switch Access `2–3dp` high-contrast focus ring in `primary` or `onSurface`, never obscured), **pressed** (subtle Material ripple or tonal darken under Reduced Motion), **selected/active**, and **disabled** (clearly legible, never ghosted below readability).

### 6.1 Top App Bar & Concrete Clock Anchor
- **Structure:** Standard Material 3 `TopAppBar` on `surface` with `1dp` `outlineVariant` bottom divider.
- **Leading:** Screen title (`Today · Tue` in `headlineSmall`).
- **Trailing:** Concrete current-time anchor pill (`09:40 AM` in `labelLarge`, `tnum`, `primary` fill with `onPrimary` ink, `10dp` radius). Non-interactive informational landmark (`contentDescription = "Current time 9:40 AM"`), grounding time-blind users on arrival without needing to scan tiny Android status bars.

### 6.2 Optional Energy Check-In & Mode Strip
- **Placement:** Single horizontal row directly beneath the Top App Bar on `Today` (can be hidden in Settings if unused, `FR-EN-1`).
- **Leading:** Three Material 3 `FilterChip` items (`Low`, `OK`, `Good`; `16dp` pill shape, `48dp` touch height). Selected chip uses `primaryContainer` + `1.5dp` `primary` border + leading checkmark icon (never color alone).
  - Selecting `Low` gently narrows Today's suggested visible cap (e.g., 1–2 tiny tasks) and surfaces a calm `Rest day` option without deleting or hiding other tasks behind guilt.
- **Trailing:** Explicit text-button switch `One thing` (with clear single-card icon, `48dp` touch target) toggling One-Thing-at-a-Time Focus Mode (`FR-BD-3`).

### 6.3 Task Card (Today & Routines)
- **Container:** `surfaceContainerLow` (`surfaceContainerLowest` for the active/top focus task), `14dp` rounded corners, `1dp` `outlineVariant` border (`1.5dp` `outline` in High-Contrast Mode).
- **Active indicator:** The currently focused/top task carries a `5dp` leading vertical bar in `primary` (Wayfinder Pine) along its start edge (`5dp` inside clipped card shape).
- **Internal vertical order (strictly predictable across all cards):**
  1. **Proportional Time-Strip** (only if task has a time or duration).
  2. **Task Title** (`titleMedium`, full wrap, no truncation).
  3. **Next Step / Status Line** (`bodyMedium`, `onSurfaceVariant`): either `Next step: Put mugs by the sink (2 min)` or neutral state `Scheduled time passed · Move or start anytime` (with calm clock icon + `secondary` ink).
  4. **Inline Action Row** (always visible on the active card; revealed on tap or expansion for queued cards to prevent button fatigue):
     - `Done` — Material 3 Filled Button (`primary`, `10dp` radius, min `48dp` height).
     - `Shrink` (or `I'm stuck`) — Material 3 Filled Tonal Button (`surfaceContainer`, opens quick 2-minute step / breakdown / Plan B sheet).
     - `Not today` — Material 3 Filled Tonal Button (`surfaceContainer`, moves task calmly to Later with undoable snackbar).
- **Compose semantics (`AR-2`):** Card title, time, and status group logically for TalkBack reading order, while explicit action buttons remain distinct focusable nodes with unique accessible labels (`"Mark Clear kitchen counter done"`, `"Shrink Clear kitchen counter"`, `"Move Clear kitchen counter to not today"`).

### 6.4 Extended Fast-Capture FAB & Quick-Capture Sheet (`FR-CAP-1`–`7`)
- **FAB:** Single Material 3 `ExtendedFloatingActionButton` (`+ Add task`, `primary` fill, `onPrimary` label/icon, `16dp` corner radius) anchored bottom-end above the Navigation Bar (`16dp` inset). Never stack multiple FABs.
- **Quick-Capture Modal Bottom Sheet (2-tap complete path):**
  - Opens with keyboard focus directly in a single clearly labeled `OutlinedTextField` (`Task name`, placeholder `"e.g. Put mugs by the sink"`).
  - Single prominent Filled Button **`Save`** (enabled as soon as any non-blank text exists; **zero required fields** beyond a title, no forced category, priority, duration, or reward choice).
  - Below `Save`, optional collapsed disclosure chips (`+ Next tiny step`, `+ Time / duration`, `+ Reminder`, `+ Routine`) that expand inline only if the user taps them.
  - Dismissing with unsaved text prompts cleanly or keeps a local draft rather than silently discarding user input (`AR-8`).

### 6.5 Actionable Undo Snackbar (`FR-TASK-2`, `RR-3`)
- Anchored above the Bottom Navigation Bar / FAB without overlapping touch targets.
- Carries concise, literal confirmation copy (`"Saved."`, `"Small step done."`, `"Not today. Moved, no penalty."`) plus an explicit **`Undo`** action button (`48dp` touch height).
- Persists long enough for assistive-tech users to reach `Undo` (respecting Android Accessibility timeout settings, never vanishing in 1.5s; dismissible manually, `AR-8`).

### 6.6 Optional Decoupled Reward Strip (`RR-1`–`10`)
- **Architectural rule:** Reads completion/effort events only; never mutates tasks; zero layout shift or broken placeholders when turned off.
- **Visual design when enabled (Default: Light):**
  - Subtle, collapsible quiet card at the bottom of Today or inside the `Progress` tab using `tertiaryContainer` (Quiet Slate) so it never mimics urgency or competes with `primary` task buttons.
  - Shows non-resetting lifetime/today effort marks (e.g., `"3 effort steps today · Progress kept"` with clean flat segmented markers—no flashing stars, no fireworks, no streak countdowns).
  - Rewards starting a task, writing a smaller step, finishing a step, rescheduling honestly, choosing rest, and returning after a gap (`docs/03`).
- **When set to Off or Calm Mode:** Completely absent from `Today`, and `Progress` hides from the Bottom Navigation Bar.

### 6.7 Routine Step Row & Plan B Toggle (`FR-RTN-1`–`3`)
- Predictable numbered vertical list (`1`, `2`, `3`, `4` in tabular numerals) inside a single routine card—order never shuffles automatically.
- Top-of-routine segmented switch: **`Standard plan`** vs **`Plan B (low energy)`** (optional user-defined shorter version, e.g., 2 steps instead of 5).
- Checking a step gives immediate tonal fill + checkmark icon + literal `"Done"` state; unchecked steps from yesterday simply reset cleanly for the new day with zero "missed" count.

### 6.8 Sensory & Accessibility Controls (`SR-6`, `AR-5`)
- Built with large full-width Material 3 `ListItem` rows + standard `Switch` or discrete segmented buttons (`Off` / `Quiet` / `Standard`)—never requiring precise dragging on thin continuous sliders.
- Every sensory setting takes effect immediately with a clear, non-destructive `Reset sensory defaults` button at the bottom of the section.

---

## 7. Screen-by-screen blueprints

Covers all 7 design-level screens from [Android design notes](05-android-design-and-platform-notes.md):

### Screen 1: Today (Anchor Surface)
- **Default List View:**
  1. Top App Bar (`Today · Tue` + `09:40 AM` clock pill).
  2. Optional Energy Chip Row (`Low` / `OK` / `Good`) + `One thing` switch.
  3. Calm Today list capped to user's humane limit (candidate default: 3–5 items on `OK`, 1–2 on `Low`, configurable in Settings). Active top card expanded with `Done` / `Shrink` / `Not today`; remaining cards compact until tapped.
  4. Quiet expandable disclosure row at bottom of list: `Later (4 tasks)` — opens deferred/overflow tasks without guilt or red counts.
  5. Optional Quiet Slate effort summary chip (only if rewards enabled and Calm Mode off).
  6. `+ Add task` Extended FAB + Bottom Navigation Bar.
- **One-Thing-at-a-Time Focus View (`FR-BD-3`):**
  - Hides the energy bar, queued cards, and reward strip; keeps Top App Bar (`One thing` + `Back to list` button) and system Back.
  - Centers the single active task card with generous whitespace, its Proportional Time-Strip, highlighted `First 2-minute step` callout box, optional `Start timer` toggle, and full-width `Done`, `I'm stuck`, and `Not today` buttons.
  - On `Done`, displays a quiet inline transition card (`"Small step done. Ready for the next task or a break?"`) with explicit buttons **`Show next task`** and **`Take a break`**—never auto-advancing without user consent (`FR-TIME-4`, `SR-4`).
- **Key states:**
  - *First-run / Empty Today:* Calm welcoming card with zero setup gate (`"Nothing planned for today yet. Add one small task when ready, or start from a routine template."`) + `+ Add task` button and `Browse routine templates` tonal button.
  - *All done for today:* `"Today's list is clear. Progress kept."` with options to `Rest` or `Pull one from Later`.
  - *Welcome back after a gap (2+ days):* One calm dismissible inline banner above Today: `"Welcome back. No catch-up needed."` with a single `Review earlier tasks` tonal action—zero red overdue wall (`docs/03`).

### Screen 2: Fast Capture (Bottom Sheet & Full-Screen Expand)
- Triggered in 1 tap from `+ Add task` FAB on `Today` or `Routines`; typing title + tapping `Save` completes capture in <=2 actions (`FR-CAP-1`).
- Offline-safe immediate write to local storage; zero network call, zero account prompt, zero automatic notification (`FR-CAP-2`, `FR-CAP-3`).
- Optional `More details` link opens full **Task Detail** only when the user wants it.

### Screen 3: Task Detail & "I'm Stuck" Breakdown
- **Top App Bar:** Back arrow + `Task details` + overflow menu (`Duplicate`, `Delete task` with clear confirmation and undo).
- **Ordered sections (all optional except Title):**
  1. Editable Task Title (`OutlinedTextField`).
  2. **First 2-minute step** (`OutlinedTextField` with helper `"Smallest physical start—e.g. open the document"`).
  3. **Subtasks** (`FR-BD-1`): simple checklist with `+ Add step`, inline text editing, explicit `Move up` / `Move down` / `Remove` buttons (`AR-3`).
  4. **Time & Optional Reminder** (`FR-TIME-1`–`2`): Start clock time, duration chips (`2m`, `5m`, `10m`, `15m`, `25m`, `45m`, `Custom`), and opt-in reminder toggle (shows which Android Notification Channel it uses).
  5. **Plan B** (`FR-TASK-1`): optional smaller fallback version of this task for low-energy days.
  6. **Notes:** plain multiline text field.
- **"I'm Stuck" Bottom Sheet (`FR-BD-2`, triggered from Today or Detail):**
  - Presents five concrete, shame-free paths as large `48dp+` tonal action rows:
    1. `Make a 2-minute first step` (inline input pre-focused)
    2. `Break into 3 small steps` (opens quick step-entry rows)
    3. `Switch to Plan B` (if set, or lets user write one)
    4. `Move to Not today` (no penalty)
    5. `Take a rest break` (counts as effort if rewards on)

### Screen 4: Routines
- Lists user's repeatable routine templates (e.g., `Morning start`, `Evening wind-down`) in stable user-chosen order.
- Each card shows routine name, step completion progress (`2 of 4 steps`), `Standard / Plan B` switch, and optional opt-in reminder badge.
- Includes starter templates (`Gentle morning`, `Desk reset`, `Evening shutdown`) that users can copy, edit, or ignore—never forced (`FR-RTN-1`).

### Screen 5: Progress (Optional Light Rewards)
- Only appears when Rewards are set to `Light` or `Standard`; completely hidden when Rewards are `Off` (`RR-1`).
- Displays:
  - Cumulative non-decreasing effort totals (`Tasks started`, `Small steps done`, `Rest choices`, `Plans adjusted`).
  - Optional calm earned badges in Quiet Slate cards (e.g., `Started small`, `Honest reschedule`, `Took a break`, `Returned without rush`).
  - Optional earned calm customization unlocks (e.g., additional matte mineral palette accents like *Deep Moss*, *Warm Cedar*, *Slate Mist*)—never locking core functionality, never randomized (`RR-4`, `RR-8`).
  - Zero streaks in MVP (`RR-6`, `CLAUDE.md`), zero leaderboards, zero daily quota pressure.

### Screen 6: Settings
- **Sensory & Accessibility** placed first at the top—never buried (`docs/02` §13, `SR-6`):
  - `Calm / Quiet mode` (master toggle)
  - `Reduced motion` (mirrors or tightens Android Remove Animations; never weakens OS setting)
  - `Sounds` (Off by default; separate completion vs reminder controls)
  - `Haptics` (Off by default)
  - `Theme & Contrast` (`Follow system`, `Light`, `Dark`, `High contrast light`, `High contrast dark`, optional `Wallpaper colors` off by default)
  - `Simple layout` (extra card spacing, hides optional metadata chips)
  - `Today task cap` (discrete buttons: `2`, `3`, `4`, `5`, `No cap`)
- **Rewards:** `Off` / `Minimal text only` / `Light (points + badges)`.
- **Notifications:** Explicit opt-in status, links to Android Notification Channels (`Task reminders`, `Routine reminders`), quiet hours, max daily reminders cap.
- **Privacy & Your Data (`PR-1`–`3`):** Plain statement (`"Stored locally on this device. No account, no ads, no tracking."`), **`Export my data`** (JSON/CSV local file), and **`Delete all local data`** (with explicit confirmation).
- **About & Non-Medical Notice (`NC-1`):** Clear non-clinical statement explaining the app is a personal task tool, not medical/diagnostic software or therapy.

### Screen 7: Rest / Pause Flow
- Reachable from Today's `Low` energy chip, `"I'm stuck"` sheet, or Top App Bar overflow (`Take a rest day`).
- Shows a calm single-screen confirmation: `"Today is set as a rest day. Scheduled tasks stay safe for later, and progress is kept."`
- Pauses optional reminders for the rest of the day (`SR-10`), suppresses missed-day notices, and offers a single `Resume tasks anytime` button.

---

## 8. Motion, sound, and haptic grammar (`SR-1`–`SR-4`)

### Motion rules
- **Standard mode (when system animators enabled AND in-app Reduced Motion off):**
  - Material 3 standard easing (`FastOutSlowInEasing`), short durations **`150–200 ms`** for state shifts (card expansion, chip selection, bottom-sheet slide, fade-through tab switch).
  - Motion strictly conveys state change—never decoration or orchestrated page-load choreography.
- **Reduced Motion / System Remove Animations (`ValueAnimator.areAnimatorsEnabled() == false` or `ANIMATOR_DURATION_SCALE == 0f` or in-app Reduced Motion ON):**
  - Replace all spatial movement (slides, expands, shared-axis shifts) with **instant state updates** or gentle **`100 ms` opacity crossfades** where helpful.
  - Zero motion-dependent meaning.
- **Strictly banned motion (`SR-1`, `SR-4`):**
  - Zero flashing or blinking (stricter than WCAG 2.3.1's 3 flashes/sec ceiling).
  - Zero confetti, fireworks, bouncing mascots, pulsing skeletons, shimmer loaders, parallax scrolling, auto-advancing carousels, or infinite decorative loops.
  - Loading states (if ever needed for local export/import) use a static plain-text label (`"Exporting local data..."`) or flat non-pulsing progress bar.

### Sound and haptic rules (`SR-2`, `SR-3`, `CLAUDE.md`)
- **Both sound and haptics are OFF by default** on first launch.
- When opted in by the user:
  - Completion sound is a single soft, low-volume matte chime (<300 ms, never alarm-like, never auto-playing, respects Android media/DND volume).
  - Haptics use subtle single-tick Android standard feedback (`HapticFeedbackType.TextHandleMove` / gentle confirmation), never repeated vibrations or buzzing on every tap.
- Every feedback event has full visual + TalkBack text parity so disabling sound and haptics loses zero information.

---

## 9. UX microcopy and literal language matrix

Aligned directly with [gamification and reward system](03-gamification-and-reward-system.md), [safety, privacy, and ethics](07-safety-privacy-ethics.md), and [CLAUDE.md](../CLAUDE.md).

| Situation | Approved Quiet Wayfinder copy | Banned wording |
|---|---|---|
| Task saved | `Saved.` | `Awesome! You're crushing it!` |
| Task started / tiny step done | `You started.` / `Small step done.` | `Only 4 left! Keep going!` |
| Past scheduled clock time | `Scheduled time passed` / `Not done yet` | `Overdue`, `Missed`, `Late`, `Failed` |
| Deferring a task | `Not today. Moved, no penalty.` | `Snooze`, `Push back again`, `You're behind` |
| Adjusting a plan / shrinking | `Nice adjustment.` / `Made smaller.` | `Just do it`, `Simply finish this` |
| Rest day selected | `Today is a good day to rest.` / `Rest day counts.` | `Freeze your streak`, `Skip day` |
| Returning after a multi-day gap | `Welcome back. No catch-up needed.` | `You missed 4 days!`, `Streak lost`, `Catch up now` |
| Validation error (empty title) | `Add a short task name before saving.` | `Invalid input!`, `Error: field required` |
| Product / Settings disclosure | `Helps track tasks with optional light rewards. Not medical advice or treatment.` | `Treats ADHD`, `Fixes executive dysfunction`, `WCAG certified`, `Scientifically proven` |

---

## 10. Requirement traceability and pre-implementation verification

### Traceability to `docs/06-product-requirements.md`

- **Fast capture (`FR-CAP-1`–`7`):** Single Extended FAB -> pre-focused Quick-Capture Sheet with zero required metadata (`§6.4`, `§7 Screen 2`).
- **Task actions & no shame (`FR-TASK-1`–`7`, `FR-TIME-5`):** Explicit `Done`, `Shrink`, `Not today`, `Undo` snackbar, Timetable Ochre neutral `Scheduled time passed` (`§2`, `§6.3`, `§6.5`, `§9`).
- **Breakdown & focus (`FR-BD-1`–`3`):** Highlighted `First 2-minute step`, `"I'm stuck"` sheet, and `One thing` focus mode (`§6.3`, `§7 Screens 1 & 3`).
- **Concrete time (`FR-TIME-1`–`4`):** Top-bar clock pill, tabular numerals, Proportional Time-Strip, opt-in pausable timer, no auto-advance or screen timeouts (`§3`, `§5`, `§7 Screen 1`).
- **Routines & variable energy (`FR-RTN-1`–`3`, `FR-EN-1`–`3`):** Stable numbered routines with `Standard / Plan B` switch, optional `Low / OK / Good` chips, `Rest day` flow (`§6.2`, `§6.7`, `§7 Screens 4 & 7`).
- **Decoupled light rewards (`RR-1`–`10`):** Isolated Quiet Slate `tertiary` visual lane, effort-based non-resetting acknowledgements, full removal when off (`§2`, `§6.6`, `§7 Screen 5`).
- **Sensory & accessibility (`SR-1`–`10`, `AR-1`–`12`):** Matte palette with verified contrast targets, `Atkinson Hyperlegible Next` in `sp`, 200% font-scale reflow, `48dp` targets + `8dp` spacing, no color/sound/gesture-only interactions, Reduced Motion + Calm Mode (`§2`–`§4`, `§8`).
- **Privacy & non-clinical safety (`PR-1`–`3`, `NR-1`–`5`, `NC-1`–`4`):** Offline-first local storage, export/delete in Settings, no diagnosis questions, no ads/social/clinical claims (`§7 Screen 6`, `§9`).

### Validation needed before locking implementation (`docs/08-open-questions-and-validation.md`)

Because all specs above are untested hypotheses, co-design and usability checks with neurodivergent Android users should test:
1. Whether **Warm Stone + Wayfinder Pine + Timetable Ochre** feels calming across both sensory-sensitive and novelty-seeking AUDHD testers (and whether Calm Mode softens it enough).
2. Whether the **Proportional Time-Strip** clarifies duration without triggering time-pressure anxiety.
3. Whether **Atkinson Hyperlegible Next** vs system **Roboto** is preferred at `1.0x`, `1.3x`, and `2.0x` Android font scales.
4. Whether default Today task caps (`3–5` on OK, `1–2` on Low) and `One thing` focus mode reduce overwhelm.
5. Full manual + automated accessibility pass (TalkBack, Switch Access, Voice Access, external keyboard, Android Accessibility Scanner, Dark/High-Contrast modes, and Android Remove Animations) before making any accessibility claims.
