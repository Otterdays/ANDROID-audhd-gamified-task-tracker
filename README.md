# Waymark (AUDHD Gamified Task Tracker)

An offline-first Android task tracker with light, optional, shame-free gamification, designed for people with ADHD, autism, or both (often called AUDHD)—and anyone who wants calm, low-friction task tracking.

- **Goal:** lower cognitive load, help with starting and finishing tasks, and stay sensory-friendly and accessible.
- **Name:** provisional MVP brand and launcher name **Waymark** (pending trademark and Google Play availability verification; repo placeholder: AUDHD Gamified Task Tracker).
- **Not medical:** not a medical device, diagnostic tool, treatment, or replacement for professional care.

## Implemented MVP features (alpha)

All core candidate MVP capabilities are implemented in the native Android alpha (`app/`) as untested design hypotheses:

- **Fast capture** in ≤2 actions with no required fields beyond title, no account, and no setup gate.
- **Today view** with a humane visible task cap, optional `Low / OK / Good` energy check-in, `One thing` focus mode (no auto-advance, optional pausable timer), collapsible `Later` and `Done` (with `Restore`), and 1-tap `Fresh start` on return after gaps.
- **Task breakdown** into ordered subtasks (explicit up/down/remove buttons), a "First 2-minute step", Plan B fallback, and an `I'm stuck` sheet.
- **Time support:** concrete clock anchor pill, **Proportional Time-Strip**, custom `TimePicker`, and opt-in silent Android notification channel reminders (`AlarmManager.setWindow`) with Quiet Hours and lock-screen privacy.
- **No-penalty choices:** Done, Undo, Restore, Not today, Reschedule, Fresh start, and Rest day.
- **Simple routines** with starter templates, custom routine creation/removal, Plan B toggle, and optional single daily reminder.
- **Light optional rewards:** decoupled read-only `RewardEngine` (`Off` / `Minimal` text-only / `Light` points + 5 calm Effort Badges), idempotent step accrual, and 1-tap Calm Mode.
- **Sensory settings:** Calm Mode, Reduced Motion (honoring Android Remove Animations), sound and haptics off by default, Light/Dark/High-Contrast themes, optional Dynamic Color (off by default), Simple layout, and Atkinson Hyperlegible Next / Roboto font toggle.
- **Privacy:** local-first offline atomic JSON storage with preview, clipboard copy, save-to-file export, and 1-tap local wipe. Zero network permissions, zero ads, and zero social features.

Deliberately excluded: punitive streaks, lost progress, random rewards, loot boxes, leaderboards, and monetary rewards.

## Current status

- **Stage:** native Android MVP alpha implemented alongside the design documents, visual design language, and executive product decisions (2026-12-09).
- **Code:** Kotlin + Jetpack Compose + Material 3 app in `app/` with `TaskTrackerViewModel`, Quiet Wayfinder theme (Light, Dark, High-Contrast, Calm Mode), bundled Atkinson Hyperlegible Next font, offline atomic JSON persistence (`LocalJsonAppStore`), decoupled `RewardEngine`, opt-in silent `AndroidReminderScheduler` + `ReminderReceiver`, TalkBack `customActions`, all 7 core screens, and 11 passing JUnit unit tests.
- **Validation:** no user research, device visual verification, or manual accessibility testing yet. Requirements and UI choices remain untested hypotheses.

## Install and usage

### Prerequisites

- Git, JDK 21, and Android SDK (platform `android-37.0` and build tools).
- Set `sdk.dir` in `local.properties` (or `ANDROID_HOME` in your environment).

### Setup, build, and test

```bash
git clone <repository-url>
cd audhd-gamified-task-tracker
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Run a single unit test class:

```bash
./gradlew testDebugUnitTest --tests "app.audhd.tasktracker.rewards.RewardEngineTest"
```

Render headless promotion and visual-verification screenshots (zero emulator required):

```bash
./tools/render_screenshots.sh
./tools/render_screenshots.sh --suite promo
./tools/render_screenshots.sh --suite verify --filter font_scale
```

Generated PNGs, an offline visual review gallery (`screenshots/index.html`), and a Markdown check table (`screenshots/REPORT.md`) are written to `screenshots/` (see [tools/README.md](tools/README.md)).

### Reading order

1. [Product record](PRODUCT.md): locked platform/stack, target users, positioning, and hard guardrails.
2. [Design system seed](DESIGN.md): **Quiet Wayfinder Timetable** visual world, color rules, typography, layout, elevation, and shapes.
3. [Project brief](docs/00-project-brief.md): problem, users, MVP scope, success measures.
4. [Research sources](docs/01-research-sources.md): what each source supports and its limits.
5. [Design principles](docs/02-neurodivergent-design-principles.md)
6. [Gamification and rewards](docs/03-gamification-and-reward-system.md): includes copy, streak, and notification rules.
7. [Accessibility and sensory design](docs/04-accessibility-and-sensory-design.md)
8. [Android design and platform notes](docs/05-android-design-and-platform-notes.md)
9. [Product requirements](docs/06-product-requirements.md): numbered requirements and MVP acceptance criteria.
10. [Safety, privacy, and ethics](docs/07-safety-privacy-ethics.md)
11. [Open questions and validation](docs/08-open-questions-and-validation.md)
12. [Design language and UI specification](docs/09-design-language-and-ui-spec.md): Material 3 tokens, Proportional Time-Strip, component specs, and screen blueprints.

### Next steps

- Verify trademark and Google Play availability for the provisional name **Waymark**.
- Run emulator/device visual checks (Light, Dark, High-Contrast, Calm Mode, `font_scale` 1.3x–2.0x) and refresh [DESIGN.md](DESIGN.md) from seed mode to scan mode.
- Write a plain-language privacy policy and an honest Accessibility Statement / test plan.
- Run the 12-item accessibility testing matrix (TalkBack, Switch Access, keyboard, Voice Access, 200% font scale, contrast, Remove Animations, RTL, Accessibility Scanner, Compose UI/semantics tests).
- Co-design and validate wording, rewards (`Light` vs `Minimal` vs `Off`), Proportional Time-Strip, and sensory settings with neurodivergent users.

## Technical details

### Stack

- **Platform:** native Android (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`).
- **Build:** Gradle `9.9.3`, Android Gradle Plugin `9.5.3`, Kotlin `2.5.0`.
- **UI:** Jetpack Compose (`compose-bom:2026.09.00`), Material 3, bundled `Atkinson Hyperlegible Next` font (with system `Roboto` toggle).
- **Storage:** local-first atomic JSON file (`LocalJsonAppStore` via `kotlinx.serialization`, behind `AppStateStore` interface; Room migration remains an option later).
- **Notifications:** opt-in silent-by-default Android Notification Channels (`task_reminders`, `routine_reminders`) scheduled via `AlarmManager.setWindow`, requesting `POST_NOTIFICATIONS` only when enabled by the user.
- **Network:** none (`AndroidManifest.xml` declares zero network permissions).

### Architecture

- **Domain:** `Models.kt` — tasks, subtasks, routines, schedules, opt-in reminder flags, energy check-ins, effort events, and sensory settings.
- **Data:** `LocalJsonAppStore` behind `AppStateStore` — atomic offline persistence with JSON export and full delete; optional sync remains post-MVP.
- **Reward layer:** `RewardEngine` — read-only interpreter of `EffortEvent` history (`OFF` / `MINIMAL` / `LIGHT`), never mutates tasks, idempotent per day/entity.
- **Notifications:** `AndroidReminderScheduler` + `ReminderReceiver` — silent-by-default opt-in reminders honoring Quiet Hours, Rest Days, DND, and lock-screen privacy.
- **UI & State:** `TaskTrackerViewModel` + `TaskTrackerController` + 7 adaptive Compose Material 3 screens.

### Quality targets

- WCAG 2.2 AA and Android accessibility practices (not tested, so no conformance claim).
- TalkBack, Switch Access, keyboard, font scaling, and reduced-motion support.
- No clinical claims. Research on this kind of intervention is mixed and often low-certainty.

### File layout

```text
.
├── README.md
├── CLAUDE.md
├── PRODUCT.md
├── DESIGN.md
├── .gitignore
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/app/audhd/tasktracker/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/LocalAppStore.kt
│       │   │   ├── domain/model/Models.kt
│       │   │   ├── notifications/ReminderManager.kt
│       │   │   ├── rewards/RewardEngine.kt
│       │   │   └── ui/
│       │   │       ├── TaskTrackerApp.kt
│       │   │       ├── TaskTrackerViewModel.kt
│       │   │       ├── components/TimeStrip.kt
│       │   │       ├── screens/
│       │   │       └── theme/
│       │   └── res/
│       └── test/java/app/audhd/tasktracker/
│           ├── rewards/RewardEngineTest.kt
│           ├── screenshots/WaymarkScreenshotRendererTest.kt
│           └── ui/TaskTrackerControllerTest.kt
├── tools/
│   ├── README.md
│   ├── render_screenshots.sh
│   └── build_gallery.py
├── screenshots/
│   ├── promo/
│   ├── verify/
│   ├── index.html
│   ├── manifest.json
│   └── REPORT.md
├── .impeccable/
│   └── surfaces/
│       └── today.md
└── docs/
    ├── 00-project-brief.md
    ├── 01-research-sources.md
    ├── 02-neurodivergent-design-principles.md
    ├── 03-gamification-and-reward-system.md
    ├── 04-accessibility-and-sensory-design.md
    ├── 05-android-design-and-platform-notes.md
    ├── 06-product-requirements.md
    ├── 07-safety-privacy-ethics.md
    ├── 08-open-questions-and-validation.md
    └── 09-design-language-and-ui-spec.md
```
