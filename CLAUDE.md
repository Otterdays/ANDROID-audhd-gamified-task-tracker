# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Current state

Native Android MVP alpha implemented (`app/`, Gradle 9.9.3, Kotlin 2.5.0, Jetpack Compose + Material 3) alongside the design docs and executive decisions. Unit tests (11/11) pass and `app-debug.apk` builds cleanly, but no user research, device/emulator visual verification, or manual accessibility testing has been done yet.

The project is an offline-first Android task tracker with light, optional gamification for people with ADHD, autism, or both. Provisional MVP brand/launcher name: **Waymark** (pending trademark and Google Play availability check; repo placeholder: AUDHD Gamified Task Tracker).

## Build and test commands

Requires JDK 21 (`JAVA_HOME`) and Android SDK (`ANDROID_HOME` / `local.properties`) with `android-37.0` installed:

- **Build debug APK:** `./gradlew assembleDebug`
- **Run all unit tests:** `./gradlew testDebugUnitTest`
- **Run a single unit test class:** `./gradlew testDebugUnitTest --tests "app.audhd.tasktracker.rewards.RewardEngineTest"`
- **Run a single unit test method:** `./gradlew testDebugUnitTest --tests "app.audhd.tasktracker.ui.TaskTrackerControllerTest.fastCaptureDoneUndoAndNotTodayWorkWithRewardsOff"`
- **Render headless promo & visual-verification screenshots (JVM / Robolectric Native Graphics, no emulator):** `./tools/render_screenshots.sh` (supports `--suite all|promo|verify`, `--filter <name>`, `--out <dir>`; writes PNGs + `index.html` + `REPORT.md` to `screenshots/`).

## Hard rules

- Do not add punitive streaks, lost progress, random rewards, loot boxes, leaderboards, or monetary rewards.
- Make no clinical claims about the app or its effects.
- Do not claim the app is clinically validated.
- Do not claim WCAG conformance without accessibility testing. WCAG 2.2 AA is a target.
- No ads, social features, account requirement, diagnosis question or diagnosis inference. Core task tracking works offline.
- Sound and haptics are off by default. Rewards can be turned down or off.
- No notifications for missed days or streaks, and none without opt-in.
- In UI copy, avoid "overdue", "missed" and "failed". Use wording such as "not done yet", "scheduled time passed" or "Not today".

Streaks are recommended out of the MVP. If added later, they never reset or remove progress.

## Where things are decided

- `PRODUCT.md`: durable product truth, locked platform/stack, audience, and constraints.
- `DESIGN.md`: canonical visual design language seed (**Quiet Wayfinder Timetable**) — palette rules, typography, layout, matte elevation, shapes, and visual Do's/Don'ts.
- `.impeccable/surfaces/today.md`: surface brief and Direction Contract anchoring the Today screen.
- `docs/09-design-language-and-ui-spec.md`: detailed Material 3 `ColorScheme` tokens (Light, Dark, High-Contrast, Calm Mode), type scale, Proportional Time-Strip signature, Compose component specs, 7 screen blueprints, and microcopy matrix.
- `docs/06-product-requirements.md`: numbered requirements (`FR-*`, `RR-*`, `SR-*`, `AR-*`, `PR-*`, `NR-*`, `NC-*`), MVP acceptance criteria and the out-of-MVP list. Cite these IDs in plans, tests and commits.
- `docs/03-gamification-and-reward-system.md`: reward, copy, streak and notification rules.
- `docs/04-accessibility-and-sensory-design.md`: sensory settings and the accessibility test checklist.
- `docs/05-android-design-and-platform-notes.md`: screens, layering and Compose accessibility notes.
- `docs/07-safety-privacy-ethics.md`: privacy rules and wording to avoid in UI, store listing and docs.
- `docs/01-research-sources.md`: what each source supports and its limits.
- `docs/08-open-questions-and-validation.md`: executive MVP baseline decisions, open validation questions, and testing matrix.

The same constraints are repeated across several docs. When one changes, search all of `docs/`, `PRODUCT.md`, `DESIGN.md`, and `README.md` for it.

## Working with the docs

- Requirements are untested hypotheses. No user research or accessibility testing has been done.
- Do not invent citations, statistics, API levels or Android features. A new research claim goes in `docs/01-research-sources.md` with its URL, access date and limits.

## Architecture

Implemented with native Android, Kotlin `2.5.0`, AGP `9.5.3`, Jetpack Compose (`compose-bom:2026.09.00`), Material 3, `minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`, ViewModel-backed state (`TaskTrackerViewModel`), and offline-first atomic local JSON persistence (`LocalJsonAppStore` via `kotlinx.serialization`, swappable behind `AppStateStore`). `AndroidManifest.xml` declares zero network permissions and only `POST_NOTIFICATIONS` (requested on-demand when the user explicitly opts into reminders).

- **Domain:** `Models.kt` — tasks, subtasks, routines, schedules, opt-in reminders, energy check-ins, effort events, settings.
- **Reward layer:** `RewardEngine` — reads completion/effort events (`OFF` / `MINIMAL` / `LIGHT`), deduplicates harmless repeated toggling per day/entity, and never changes tasks. Task tracking works fully with it disabled.
- **Notifications:** `AndroidReminderScheduler` + `ReminderReceiver` — silent-by-default opt-in reminders on `task_reminders` and `routine_reminders` channels via `AlarmManager.setWindow`, honoring Rest Days, Quiet Hours, DND, and lock-screen privacy.
- **Settings:** persisted sensory and accessibility options. They may be stricter than Android system settings but never override them.
