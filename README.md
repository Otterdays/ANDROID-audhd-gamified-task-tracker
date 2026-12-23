<div align="center">

<img src="./assets/hero-banner.svg" alt="Waymark — Quiet Wayfinder Timetable hero banner" width="100%" />

# Waymark

**An offline-first, shame-free Android task tracker with light, optional gamification — designed for ADHD, autism, and AUDHD brains.**

<p align="center">
  <a href="https://github.com/Otterdays/ANDROID-audhd-gamified-task-tracker/releases"><img src="https://img.shields.io/badge/Version-0.1.0--alpha-1E5A46?style=for-the-badge&labelColor=151918" alt="Version 0.1.0-alpha" /></a>
  <a href="#tech-stack"><img src="https://img.shields.io/badge/Android-API_26+-2F5168?style=for-the-badge&labelColor=151918&logo=android&logoColor=white" alt="Android API 26+" /></a>
  <a href="#tech-stack"><img src="https://img.shields.io/badge/Kotlin-2.5.0-1E5A46?style=for-the-badge&labelColor=151918&logo=kotlin&logoColor=white" alt="Kotlin 2.5.0" /></a>
  <a href="#tech-stack"><img src="https://img.shields.io/badge/Compose-Material_3-854D0E?style=for-the-badge&labelColor=151918&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose Material 3" /></a>
  <a href="#privacy-and-guardrails"><img src="https://img.shields.io/badge/Network-Offline--First-2F5168?style=for-the-badge&labelColor=151918" alt="Offline-First" /></a>
  <a href="https://github.com/Otterdays/ANDROID-audhd-gamified-task-tracker/stargazers"><img src="https://img.shields.io/github/stars/Otterdays/ANDROID-audhd-gamified-task-tracker?style=for-the-badge&labelColor=151918&color=854D0E&logo=github&logoColor=white" alt="GitHub Stars" /></a>
</p>

<p align="center">
  <a href="#highlights">Highlights</a> &nbsp;·&nbsp;
  <a href="#preview">Preview</a> &nbsp;·&nbsp;
  <a href="#architecture">Architecture</a> &nbsp;·&nbsp;
  <a href="#quick-start">Quick Start</a> &nbsp;·&nbsp;
  <a href="#project-structure">Structure</a> &nbsp;·&nbsp;
  <a href="#documentation">Docs</a>
</p>

</div>

---

> [!NOTE]
> **Provisional name & non-medical scope:** **Waymark** is a provisional MVP brand and launcher name (pending trademark and Google Play availability verification). It is **not** a medical device, diagnostic tool, treatment, or substitute for professional care.

## Highlights

Built around the **Quiet Wayfinder Timetable** design system — calm civic signage translated into native Android Material 3 patterns — with zero accounts, zero network permissions, and zero guilt.

| Capability | What It Does |
| :--- | :--- |
| **Fast, Low-Friction Capture** | Add a task in at most 2 actions with no required metadata beyond a title, no account, and no setup gate. |
| **Humane Today & Focus Mode** | Visible task cap, optional `Low` / `OK` / `Good` energy check-in, **One thing** focus mode, collapsible `Later` / `Done` with `Restore`, and 1-tap `Fresh start` after gaps. |
| **Task Breakdown & Stuck Escape** | Ordered subtasks with explicit up/down/remove buttons, a concrete **First 2-minute step**, Plan B fallbacks, and an **I'm stuck** sheet. |
| **Concrete Spatial Time** | Clock anchor pill, **Proportional Time-Strip**, custom `TimePicker`, and opt-in silent Android notifications (`AlarmManager.setWindow`) respecting Quiet Hours and lock-screen privacy. |
| **No-Penalty Choices** | `Done`, `Undo`, `Restore`, `Not today`, `Reschedule`, `Fresh start`, and `Rest day` — red is banned from task status and deferred work. |
| **Optional, Decoupled Rewards** | Read-only `RewardEngine` (`Off` / `Minimal` text-only / `Light` points + 5 calm Effort Badges) with idempotent step accrual and 1-tap **Calm Mode**. |
| **Sensory & Accessibility Controls** | Light, Dark, High-Contrast, and Calm Mode themes; optional Dynamic Color (off by default); Reduced Motion honoring system settings; sound & haptics off by default; bundled **Atkinson Hyperlegible Next** font with `Roboto` toggle. |
| **Offline-First Privacy** | Atomic local JSON storage with preview, clipboard copy, save-to-file export, and 1-tap local wipe. Zero network permissions, zero ads, and zero social features. |

**Deliberately excluded:** punitive streaks, lost progress, random rewards, loot boxes, leaderboards, ads, and monetary rewards.

## Preview

Headlessly rendered via Robolectric + Compose (`18/18` passing screens in [screenshots/REPORT.md](./screenshots/REPORT.md) — zero emulator required):

| Today (Quiet Light) | Today (Deep Pine-Slate Dark) | One-Thing Focus | Task Detail & Breakdown |
| :---: | :---: | :---: | :---: |
| <img src="./screenshots/promo/promo_01_today_light.png" alt="Today screen in Quiet Wayfinder Light theme" width="210" /> | <img src="./screenshots/promo/promo_02_today_dark.png" alt="Today screen in Deep Pine-Slate Dark theme" width="210" /> | <img src="./screenshots/promo/promo_03_one_thing_focus.png" alt="One-Thing-at-a-Time focus mode" width="210" /> | <img src="./screenshots/promo/promo_04_task_detail.png" alt="Task detail and subtask breakdown screen" width="210" /> |

<details>
<summary><strong>More screens (Routines, Effort Progress, Rest Day, Sensory Settings)</strong></summary>

<br />

| Routines & Plan B | Optional Effort & Progress | Shame-Free Rest Day | Sensory & Accessibility Settings |
| :---: | :---: | :---: | :---: |
| <img src="./screenshots/promo/promo_05_routines_plan_b.png" alt="Repeatable routines and Plan B screen" width="210" /> | <img src="./screenshots/promo/promo_06_progress_effort.png" alt="Optional effort and progress screen" width="210" /> | <img src="./screenshots/promo/promo_07_rest_day.png" alt="Shame-free rest day screen" width="210" /> | <img src="./screenshots/promo/promo_08_settings_sensory.png" alt="Sensory and accessibility settings screen" width="210" /> |

Verification captures (High-Contrast Light/Dark, Calm Mode 3-tab bar, 1.5x/2.0x font scale, RTL, Welcome Back low-energy cap, Quick Capture sheet, I'm Stuck sheet, and tablet `NavigationRail`) live in [`screenshots/verify/`](./screenshots/verify/).

</details>

## Architecture

Core task tracking works cleanly with rewards turned completely off. `RewardEngine` only reads immutable `EffortEvent` history and never mutates tasks.

```mermaid
flowchart LR
    UI["Compose UI (7 Screens)"] --> VM["TaskTrackerViewModel"]
    VM --> CTRL["TaskTrackerController"]
    CTRL --> MODEL["Domain Models (Models.kt)"]
    CTRL --> STORE["LocalJsonAppStore (Atomic JSON)"]
    CTRL --> REM["AndroidReminderScheduler"]
    MODEL --> REWARD["RewardEngine (Read-Only)"]
    REWARD --> UI
```

| Layer | Key File(s) | Responsibility |
| :--- | :--- | :--- |
| **Domain** | `domain/model/Models.kt` | Tasks, subtasks, routines, schedules, energy check-ins, effort events, and sensory settings |
| **Data** | `data/LocalAppStore.kt` | Offline atomic JSON persistence behind `AppStateStore`, with export and full local delete |
| **Rewards** | `rewards/RewardEngine.kt` | Read-only interpreter of `EffortEvent` history (`OFF` / `MINIMAL` / `LIGHT`), idempotent per day/entity |
| **Notifications** | `notifications/ReminderManager.kt` | Opt-in silent notification channels (`task_reminders`, `routine_reminders`) honoring Quiet Hours & Rest Days |
| **UI & Theme** | `ui/TaskTrackerApp.kt`, `ui/screens/`, `ui/theme/` | 7 adaptive Material 3 screens, **Proportional Time-Strip**, Quiet Wayfinder tokens, and `Atkinson Hyperlegible Next` |

## Tech Stack

| Component | Version / Detail |
| :--- | :--- |
| **Platform** | Native Android (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`) |
| **Language** | Kotlin `2.5.0` |
| **Build System** | Gradle `9.9.3`, Android Gradle Plugin `9.5.3` |
| **UI Toolkit** | Jetpack Compose (`compose-bom:2026.09.00`), Material 3, Window Size Classes |
| **Typography** | Bundled `Atkinson Hyperlegible Next` (Regular/Medium/SemiBold/Bold) + system `Roboto` toggle |
| **Persistence** | Local atomic JSON via `kotlinx.serialization` `1.11.0` |
| **Testing** | JUnit `4.13.2`, Robolectric `4.18.1`, `kotlinx-coroutines-test` `1.11.0` |

## Quick Start

### Prerequisites

- **Git**, **JDK 21**, and **Android SDK** (platform `android-37.0` and build tools).
- Set `sdk.dir` in `local.properties` (kept gitignored) or export `ANDROID_HOME`.

### Clone, Test & Build

```bash
git clone https://github.com/Otterdays/ANDROID-audhd-gamified-task-tracker.git
cd ANDROID-audhd-gamified-task-tracker
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

### Common Commands

| Task | Command |
| :--- | :--- |
| **Run unit tests** | `./gradlew testDebugUnitTest` |
| **Run reward engine tests only** | `./gradlew testDebugUnitTest --tests "app.audhd.tasktracker.rewards.RewardEngineTest"` |
| **Build debug APK** | `./gradlew assembleDebug` |
| **Render all 18 headless screenshots** | `./tools/render_screenshots.sh` |
| **Render promo suite only** | `./tools/render_screenshots.sh --suite promo` |
| **Filter verification screenshots** | `./tools/render_screenshots.sh --suite verify --filter font_scale` |

Generated PNGs, an offline visual review gallery ([screenshots/index.html](./screenshots/index.html)), and a Markdown report ([screenshots/REPORT.md](./screenshots/REPORT.md)) are written to `screenshots/` (see [tools/README.md](./tools/README.md)).

## Privacy and Guardrails

- **Zero network permissions:** `app/src/main/AndroidManifest.xml` declares only `POST_NOTIFICATIONS` (requested at runtime solely when you opt into reminders) and sets `android:allowBackup="false"`.
- **No shaming copy:** avoids words like `"overdue"`, `"missed"`, `"failed"`, `"behind"`, or `"catch up"` in favor of literal, neutral language (`"Scheduled time passed"`, `"Not today"`, `"Welcome back. No catch-up needed."`).
- **Accessibility targets:** designed toward WCAG 2.2 AA and Android accessibility best practices (TalkBack `customActions`, Switch Access, Voice Access, keyboard navigation, `>=48dp` targets, non-truncating 200% font scaling, RTL). Note: **not yet validated** on physical devices or with neurodivergent users, so no formal conformance claim is made.

## Project Structure

```text
ANDROID-audhd-gamified-task-tracker/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/app/audhd/tasktracker/
│   │   │   │   ├── data/LocalAppStore.kt                # Atomic offline JSON store & export
│   │   │   │   ├── domain/model/Models.kt               # Core domain & sensory settings models
│   │   │   │   ├── notifications/ReminderManager.kt     # Silent opt-in AlarmManager reminders
│   │   │   │   ├── rewards/RewardEngine.kt              # Decoupled read-only reward interpreter
│   │   │   │   ├── ui/
│   │   │   │   │   ├── components/TimeStrip.kt          # Proportional Time-Strip component
│   │   │   │   │   ├── screens/                         # 7 Compose screens & sheets
│   │   │   │   │   ├── theme/                           # Quiet Wayfinder Color/Type/Shape/Theme
│   │   │   │   │   ├── TaskTrackerApp.kt                # Root adaptive scaffold & navigation
│   │   │   │   │   └── TaskTrackerViewModel.kt          # State holder & controller
│   │   │   │   └── MainActivity.kt                      # Edge-to-edge launcher activity
│   │   │   ├── res/                                     # Bundled fonts, launcher icons, strings
│   │   │   └── AndroidManifest.xml                      # Offline-first manifest (no network perms)
│   │   └── test/java/app/audhd/tasktracker/
│   │       ├── rewards/RewardEngineTest.kt              # Reward idempotency & mode tests
│   │       ├── screenshots/WaymarkScreenshotRendererTest.kt # Headless screenshot renderer
│   │       └── ui/TaskTrackerControllerTest.kt          # Controller & state transition tests
│   ├── build.gradle.kts                                 # App module Gradle configuration
│   └── proguard-rules.pro                               # Release shrinking rules
├── assets/
│   └── hero-banner.svg                                  # GitHub-safe Quiet Wayfinder hero banner
├── docs/                                                # Research, specs, ethics & UI design docs
├── gradle/
│   ├── wrapper/                                         # Gradle wrapper jar & properties
│   └── libs.versions.toml                               # Dependency version catalog
├── screenshots/
│   ├── promo/                                           # 8 promotional screen captures
│   ├── verify/                                          # 10 accessibility & layout checks
│   ├── index.html                                       # Offline review gallery
│   ├── manifest.json                                    # Capture metadata manifest
│   └── REPORT.md                                        # Pass/warn/fail screenshot summary
├── tools/
│   ├── build_gallery.py                                 # HTML & Markdown gallery builder
│   ├── README.md                                        # Screenshot tool documentation
│   └── render_screenshots.sh                            # Headless capture runner
├── build.gradle.kts                                     # Root Gradle build script
├── CLAUDE.md                                            # Repository working rules & doc guide
├── DESIGN.md                                            # Quiet Wayfinder design system seed
├── gradle.properties                                    # Gradle daemon & AndroidX settings
├── gradlew                                              # Unix Gradle wrapper script
├── gradlew.bat                                          # Windows Gradle wrapper script
├── PRODUCT.md                                           # Locked product scope & guardrails
├── README.md                                            # This document
└── settings.gradle.kts                                  # Gradle project & module settings
```

## Documentation

Recommended reading order for contributors and reviewers:

1. [PRODUCT.md](./PRODUCT.md) — locked platform/stack, target users, positioning, and hard guardrails.
2. [DESIGN.md](./DESIGN.md) — **Quiet Wayfinder Timetable** visual world, color rules, typography, and layout.
3. [docs/00-project-brief.md](./docs/00-project-brief.md) — problem, users, MVP scope, and success measures.
4. [docs/01-research-sources.md](./docs/01-research-sources.md) — cited sources and their evidence limits.
5. [docs/02-neurodivergent-design-principles.md](./docs/02-neurodivergent-design-principles.md) — core design principles.
6. [docs/03-gamification-and-reward-system.md](./docs/03-gamification-and-reward-system.md) — copy, streak, and notification rules.
7. [docs/04-accessibility-and-sensory-design.md](./docs/04-accessibility-and-sensory-design.md) — sensory floor and assistive tech targets.
8. [docs/05-android-design-and-platform-notes.md](./docs/05-android-design-and-platform-notes.md) — Material 3 and Android platform notes.
9. [docs/06-product-requirements.md](./docs/06-product-requirements.md) — numbered requirements and MVP acceptance criteria.
10. [docs/07-safety-privacy-ethics.md](./docs/07-safety-privacy-ethics.md) — safety, privacy, and ethical boundaries.
11. [docs/08-open-questions-and-validation.md](./docs/08-open-questions-and-validation.md) — open questions and MVP validation plan.
12. [docs/09-design-language-and-ui-spec.md](./docs/09-design-language-and-ui-spec.md) — tokens, Proportional Time-Strip, and screen blueprints.

---

<div align="center">

<sub>Built for calm, dignified daily task tracking &nbsp;·&nbsp; <a href="#waymark">Back to top ↑</a></sub>

</div>
