---
name: "AUDHD Gamified Task Tracker"
description: "Quiet Wayfinder Timetable — a calm, high-legibility Material 3 Android design language that makes time and tiny next steps concrete without shame or sensory noise."
---

<!-- SEED: established with the user before implementation; re-run /impeccable document once there's code to capture the actual tokens and components. -->

# Design System: AUDHD Gamified Task Tracker

## Overview

**Creative North Star: "The Quiet Wayfinder"**

This design language draws its discipline from Japanese public transit wayfinding and calm station timetables, translated strictly into native Android Material 3 patterns. People navigating ADHD, autism, or both often arrive at a task list under variable executive energy, time blindness, or sensory fatigue. The Quiet Wayfinder behaves like clear civic signage in a quiet station: it tells you what time it is right now, shows how long the next small step takes, keeps controls in the exact same place every day, and lets you switch platforms ("Not today" or "Plan B") with zero scolding.

Because this is an Operate-mode native Android utility, Material 3 owns navigation, gestures, and standard controls while the Quiet Wayfinder world governs four exact dimensions: a low-glare matte stone-and-pine palette, high-distinction humanist typography with tabular numerals, spacious single-column density, and one reusable signature pattern—the **Proportional Time-Strip**, which renders task duration and clock windows spatially without ticking countdown anxiety. Imagery and decoration stay deliberately minimal: no cartoon mascots, no arcade badges competing with tasks, and no bright glossy chrome. Motion is quiet, purposeful, and strictly secondary to state—defaulting to calm 150–200 ms Material transitions and collapsing cleanly to instant cuts under Android Remove Animations or in-app Reduced Motion.

This system explicitly rejects two category ruts: infantilizing pastel-mascot gamification (streaks, hearts, confetti, loot boxes) and sterile pure-white monochrome checklists that strip away warmth, time cues, and gentle effort acknowledgement.

**Key Characteristics:**
- **Matte, low-glare tonal calm:** Warm Stone grounds replace stark `#FFFFFF` and `#000000` extremes across both Light and Dark themes.
- **Concrete spatial time:** Tabular clock anchors (`10:00 → 10:15 · 15 min`) and Proportional Time-Strips make durations legible at a glance.
- **Zero-shame state vocabulary:** Warm Ochre signals "scheduled time passed" neutrally; red is banished from task status and deferred work.
- **Decoupled, quiet rewards:** Optional effort and progress indicators sit cleanly in their own tonal lane and can be muted or removed without leaving layout holes.
- **Adult dignity & assistive parity:** Plain literal labels, >=48dp touch targets, and non-truncating reflow up to 200% Android font scale.

## Colors

A **Restrained, committed tonal palette** rooted in matte warm mineral stone, deep forest-pine wayfinding ink, and muted honey-ochre time markers—engineered so every text pair exceeds 4.5:1 contrast (most exceeding 7:1) in both Light and Dark modes without harsh glare. Final Compose `ColorScheme` tokens will be locked during implementation; the established seed targets are below.

### Primary
- **Wayfinder Pine** (`#1E5A46` Light / `#8FD1B5` Dark; container `#CFE5D9` Light / `#1C4939` Dark): Primary actions (`Done`, `+ Add task` FAB), current clock anchor pill, active navigation pill, and the active task card's left wayfinder rail.
- **Pine Ink / On-Primary** (`#F8FAF8` Light / `#0B291E` Dark; on-container `#123C2D` Light / `#D6F0E4` Dark): High-contrast labels on primary surfaces.

### Secondary
- **Timetable Ochre** (`#854D0E` Light / `#E8BA72` Dark; container `#F4E4CB` Light / `#4D3310` Dark): Concrete duration badges (`15 min`), calm time-strip highlights, and neutral "Scheduled time passed" indicators. Never used as an alarm or guilt signal.
- **Ochre Ink / On-Secondary** (`#5C3408` Light / `#F7DFB8` Dark): High-contrast text inside duration and time-passed containers.

### Tertiary
- **Quiet Slate** (`#2F5168` Light / `#9AC4DE` Dark; container `#D7E6F0` Light / `#234054` Dark): Reserved exclusively for the optional, decoupled reward and progress layer (effort badges, milestone progress, and optional rest acknowledgements) so rewards stay visually distinct from task urgency.

### Neutral
- **Warm Stone Ground** (`#F5F4EE` Light / `#151918` Dark): Primary app canvas—warmed and matte to reduce fluorescent glare.
- **Paper Card Surface** (`#FCFBF7` Light / `#1D2321` Dark): Elevated task cards and focus panels (`surfaceContainerLowest` / `surfaceContainerLow`).
- **Station Rail Surface** (`#E9E8DF` Light / `#232927` Dark): Bottom navigation bar, navigation rail, secondary tonal buttons, and chip backgrounds (`surfaceContainer`).
- **Deep Mineral Ink** (`#1B211F` Light / `#E8ECE9` Dark): Primary titles, task names, and body copy.
- **Muted Slate Ink** (`#47524D` Light / `#B2BCB7` Dark): Supporting metadata, secondary labels, and next-step prompts.
- **Calm Hairline** (`#6B7570` Light / `#7F8B86` Dark for interactive outlines >=3:1; softer divider tint `#DCDCD1` Light / `#2E3633` Dark for non-essential structural rules): Borders and section dividers.
- **Muted Clay Error** (`#9E3B2E` Light / `#F09A8E` Dark): Restricted strictly to irreversible destructive confirmations (such as "Delete all local data") and genuine input validation errors—never task states.

### Theme & Sensory Modes
- **Dark Theme:** First-class Deep Pine-Slate palette (`#151918` ground), not an automated light-theme invert.
- **High-Contrast Mode:** Boosted ink/ground separation (`#0F1412` on `#FAF9F5` Light; `#F5F7F6` on `#0D100F` Dark) with >=1.5dp structural outlines on all interactive containers (`#3D4742` Light / `#A3B0AA` Dark).
- **Calm / Quiet Mode:** Lowers chromatic saturation across secondary/tertiary surfaces, hides optional reward accents, and softens active-card fills to pure neutral tonal stepping while keeping contrast >=4.5:1.
- **Android Dynamic Color (Material You):** Opt-in only (off by default so neurodivergent users get predictable, sensory-tested hues on first launch; available in Settings for users who prefer wallpaper harmony, always clamped to WCAG contrast targets).

### Named Rules
**The Zero-Red-Shame Rule.** Red and saturated warning hues are banned from task lists, missed routines, deferred work, and past-due timestamps. A task whose scheduled time has passed uses Timetable Ochre with neutral wording ("Scheduled time passed") and an icon—never red, never color alone.

**The 10% Wayfinder Ink Rule.** Wayfinder Pine occupies at most ~10% of any resting screen (clock anchor, primary CTA, active indicator, and current-task accent bar). Its restraint is what makes the next action unmistakable.

**The No-Color-Alone Rule.** Every semantic state—done, in progress, scheduled time passed, rest day, low energy—must pair color with an explicit literal label and a distinct shape or icon.

## Typography

**Primary UI Font:** Atkinson Hyperlegible Next (bundled TTF/OTF) with Android system `Roboto` as fallback.
**Numerals:** Tabular lining figures (`fontFeatureSettings = "tnum"`) enforced on all clock times, durations, step counts, and optional timers.

**Character:** Open counters, unambiguous letterforms (`I / l / 1`, `0 / O`), calm humanist proportions, and steady vertical rhythm designed for low-effort scanning under executive fatigue or low vision. All roles map strictly to Material 3's `sp` type scale so Android system font scaling applies uniformly; exact Compose `Typography` tokens will be finalized during implementation.

### Hierarchy
- **Display / Screen Anchor** (Bold `700`, ~`28–32sp`, `1.2` line-height): Reserved for One-Thing-at-a-Time focus titles and optional timer readouts; never used as marketing decoration.
- **Headline / Top Bar Title** (Bold `700`, `22–24sp`, `1.25` line-height): Screen titles (`Today · Tue`, `Routines`, `Settings`).
- **Title / Task Name** (SemiBold/Bold `600–700`, `16–18sp`, `1.3` line-height): Task card titles and sheet headers. Wraps freely across lines—never truncated with ellipses on primary task titles.
- **Body / Next Step & Notes** (Regular `400` / Medium `500`, `14–16sp`, `1.45` line-height): Next-step prompts, subtask text, and settings descriptions (preferred body minimum `14sp`, never below Android's `12sp` floor; prose line length capped around `60–70ch` on tablets).
- **Label / Time Anchors & Actions** (SemiBold `600`–`700`, `12–14sp`, `1.2` line-height, sentence case): Clock ranges (`10:00 → 10:15`), duration chips (`15 min`), buttons (`Done`, `Shrink`, `Not today`), and navigation labels.

### Named Rules
**The Sentence-Case Clarity Rule.** Never use all-caps for buttons, section headers, chips, or task metadata. Sentence case preserves word shapes for faster reading and better screen-reader pronunciation.

**The Zero-Truncation Reflow Rule.** Every text container expands vertically to accommodate up to `200%` Android system font scale and user text-spacing adjustments. Fixed-height rows and single-line `maxLines = 1` clipping are forbidden on task titles, next steps, and action buttons.

## Layout

Built on native Android Material 3 adaptive scaffolds using an `8dp` base rhythm (`4dp` micro-adjustments) and full edge-to-edge window inset handling (status bar, gesture navigation bar, display cutouts, and IME keyboard insets). Exact breakpoint measurements and Compose padding constants will be finalized during implementation.

- **Compact screens (phones, `<600dp`):** Single-column calm feed with generous outer margins (`16dp`), `12–16dp` vertical breathing room between task cards, Material 3 Top App Bar, one Extended FAB (`+ Add task`) anchored bottom-right above a stable 4-destination Bottom Navigation Bar (`Today`, `Routines`, `Progress`, `Settings`). When rewards are turned off, `Progress` cleanly removes or yields to a 3-destination bar without shifting the remaining tabs' order.
- **Medium & Expanded screens (tablets/foldables, `>=600dp`):** Bottom Navigation Bar promotes to a persistent Material 3 Navigation Rail on the leading edge; content constrains to a calm readable reading measure (max ~`640–720dp` centered single column, or a quiet list-detail two-pane layout for Today + Task Detail) rather than stretching cards across wide screens.
- **One-Thing-at-a-Time Focus Mode:** Collapses Today's list to the single active task card with expanded whitespace, its Proportional Time-Strip, its concrete first 2-minute step, and full-width `Done` / `Shrink` / `Not today` controls—preserving the Top App Bar exit control and system Back gesture.
- **Touch & Motor Geometry:** Every interactive element meets or exceeds `48×48dp` minimum touch area with at least `8dp` separation between adjacent targets. All actions use explicit buttons and custom Compose accessibility actions—never swipe-only or drag-only gestures.

### Named Rules
**The Stable-Landmarks Rule.** Primary navigation destinations, Top App Bar controls, and core task actions stay in the same spatial order across every session and energy mode. Never rearrange navigation or surprise-inject promo banners or popups.

**The Humane-Cap Rule.** Today displays a small, user-adjustable visible set of tasks (paired optionally with Low / OK / Good energy scoping) so the viewport stays spacious and scannable; remaining items live calmly in `Later` without red counters.

## Elevation & Depth

**Tonal layering over drop shadows.** Depth in The Quiet Wayfinder comes from calm surface stepping between Warm Stone Ground (`#F5F4EE` / `#151918`), Station Rail Surface (`#E9E8DF` / `#232927`), and Paper Card Surface (`#FCFBF7` / `#1D2321`), reinforced by crisp `1dp` hairline borders (`1.5dp` in High-Contrast Mode).

- **At-rest cards & chips:** Zero elevation shadow (`0dp`). Separation relies on tonal contrast and subtle `1dp` outlines.
- **Active focus card:** Distinguished by a `4–5dp` leading vertical accent bar in Wayfinder Pine and higher surface contrast (`#FFFFFF` Light / `#222926` Dark), not heavy glowing halos or lifted shadows.
- **Floating surfaces (FAB, Snackbars, Modal Bottom Sheets):** Minimal Material 3 elevation (`1–3dp` soft shadow + scrim on modal sheets) strictly to clarify foreground separation.

### Named Rules
**The Matte-Surface Rule.** Surfaces remain matte, flat, and glare-free at rest. Never use frosted glass blur, neon outer glows, animated gradient borders, or deep drop shadows.

## Shapes

Approachable, steady geometry that balances adult precision with softness—avoiding both harsh `0dp` brutalist corners and bubbly `28dp` toy-like pill cards.

- **Cards & Focus Containers:** Gently rounded corners (`14–16dp` radius), with the active Today task carrying a crisp `4–5dp` left-edge Wayfinder Pine indicator bar inside its clipped shape.
- **Buttons & Inputs:** Sturdy rounded rectangles (`10–12dp` radius for inline card actions; standard Material 3 shapes for Extended FAB `16dp` and Bottom Sheets `24dp` top corners).
- **Chips & Time Anchors:** Soft rounded badges (`8–10dp` for concrete clock/duration tags to visually distinguish time data from `16–20dp` pill filter chips like `Low / OK / Good`).
- **Proportional Time-Strip (Signature Shape):** A clean, flat `8dp`-tall horizontal track (`4dp` rounded ends) inside timed task cards whose filled segment represents the task's duration proportionally against a 60-minute reference scale (clamped with clear minimum width and always paired with exact text `10:00 → 10:15 · 15 min`).

### Named Rules
**The Geometry-Means-Role Rule.** Rectangular rounded badges (`8–10dp`) always signal concrete time/state facts; full pill shapes (`16–20dp`) always signal interactive filter or navigation selection. Never mix the two arbitrarily.

## Do's and Don'ts

### Do:
- **Do** keep task completion first: every screen shows one obvious next action with explicit text labels matching its TalkBack accessible name.
- **Do** pair every clock time and duration with tabular numerals (`tnum`) and a concrete end time or minute count (`10:00 → 10:15 · 15 min`), never vague words like "soon".
- **Do** honor Android `ANIMATOR_DURATION_SCALE = 0`, `ValueAnimator.areAnimatorsEnabled()`, and in-app Reduced Motion by replacing all non-essential transitions with instant cuts or gentle crossfades.
- **Do** keep sound and haptic feedback strictly off by default, and ensure every completion, undo, or state change is completely clear visually and via assistive semantics without sound or vibration.
- **Do** provide non-punitive, visible escape hatches (`Shrink`, `I'm stuck`, `Not today`, `Rest day`, `Undo`) at the same level of visual clarity and dignity as `Done`.
- **Do** allow the entire reward and progress layer to be dialed down or switched completely off without leaving empty placeholders or degrading core task tracking.

### Don't:
- **Don't** use red, flashing badges, exclamation marks, or shaming copy ("overdue", "missed", "failed", "behind", "catch up", "just"/"simply") anywhere in the UI.
- **Don't** use flashing animations, skeleton pulse/shimmer loaders, confetti bursts, auto-playing motion, parallax, or infinite decorative loops.
- **Don't** rely on color, icon shape, sound, haptics, or spatial position alone ("tap the green button on the right") to communicate instructions or state.
- **Don't** ship swipe-only or drag-only interactions; every action must be reachable via explicit >=48dp buttons, Switch Access, keyboard, and Voice Access.
- **Don't** add punitive streaks, lost progress, randomized rewards, loot boxes, leaderboards, social prompts, ads, or diagnostic/clinical questions or claims.
- **Don't** claim WCAG 2.2 AA conformance or clinical efficacy in UI copy or documentation; treat this system as a testable hypothesis until manual and assistive-tech verification is completed.
