---
version: 1
slug: "today"
primary_target: "today"
related_targets: []
---

# Surface Brief: Today View

- **Scope:** Primary daily hub screen (`Today`, including its inline `One thing` focus toggle and fast-capture entry)
- **Visitor Mode:** Operate
- **Audience & Job:** Adults and older teens with ADHD, autism, or both (and anyone seeking a calm tracker) checking what fits today, seeing concrete clock time, starting one tiny step, or deferring tasks without guilt.
- **Primary Actions:** Complete a step (`Done`), shrink or break down (`Shrink` / `I'm stuck`), defer without penalty (`Not today`), toggle `One thing` focus mode, and capture a new task in <=2 taps (`+ Add task` FAB).
- **Binding Constraints:** Native Android (Kotlin, Jetpack Compose, Material 3); offline-first; no shame copy ("overdue"/"missed"/"failed"); no red overdue walls; sound/haptics off by default; optional decoupled rewards; WCAG 2.2 AA target (untested hypothesis until verified).

## Direction contract

- **THESIS:** Make daily time and the single next tiny step concrete at a glance—through calm, station-timetable clarity and proportional horizontal time strips—refusing both cartoon-mascot gamification and cold monochrome checklists.
- **OWN-WORLD:** Warm Stone matte ground (`#F5F4EE` light / `#151918` dark), crisp tonal task cards (`#FCFBF7` / `#1D2321`), Deep Forest-Pine wayfinder primary (`#1E5A46` / `#8FD1B5`), Warm Ochre neutral time/duration markers (`#854D0E` / `#E8BA72`—never alarm red), Atkinson Hyperlegible Next with Roboto fallback, tabular numerals (`tnum`), and Material 3 native controls.
- **STORY:** Opening Today immediately anchors the current clock time, shows a humane capped set of tasks (optionally scoped by Low/OK/Good energy), highlights the first 2-minute step on the active card, and proves that shrinking or moving a task to "Not today" carries zero penalty.
- **FIRST VIEWPORT:** Material 3 Top App Bar (`Today · Tue` left, crisp Deep Forest-Pine clock-time anchor pill right), optional single-row energy chips (`Low / OK / Good`) paired with a `One thing` mode switch, a spacious vertical stack of 2–3 tonal task cards each carrying a proportional horizontal Time-Strip (`10:00 → 10:15 · 15 min`), explicit Next Step line, and `Done / Shrink / Not today` buttons on the active card, one Extended `+ Add task` FAB anchored bottom-right above a stable 4-destination Material 3 Bottom Navigation Bar (`Today`, `Routines`, `Progress`, `Settings`; Navigation Rail on expanded screens).
- **FORM:** Candidate 1 of 7 — Quiet Wayfinder Timetable (picked via `IMPECCABLE’S PICK`), `seed:7d140dabdfa376de`. Reference HTML sketch: `.impeccable/mocks/decision/model-pick.html`.
- **FINISH:** unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance

## Memorable Moment

Tapping `One thing` calmly narrows Today to the single active task card with its proportional Time-Strip and 2-minute first step—while marking `Done` or `Not today` gives quiet, immediate, undoable text confirmation without flashing, confetti, or lost progress.

## Unresolved Decisions

- Final app name (currently placeholder "AUDHD Gamified Task Tracker").
- Default Today task cap number (candidate: 3–5 tasks on OK energy, 1–2 on Low energy; validate with neurodivergent testers).
- Exact local database engine and Android `minSdk`/`targetSdk` versions at implementation start.
