# AUDHD Gamified Task Tracker

A planned Android task tracker with light, shame-free gamification, for people with ADHD, autism, or both (often called AUDHD).

- **Goal:** lower cognitive load, help with starting and finishing tasks, and stay sensory-friendly and accessible.
- **Name:** a working placeholder.
- **Not medical:** not a medical device, diagnostic tool, treatment, or replacement for professional care.

## Planned features

None of these are built yet. They are the candidate MVP.

- **Fast capture** with no required fields, account, or setup.
- **Today view** with a small task limit and a one-thing-at-a-time mode.
- **Task breakdown** into subtasks and a tiny first step.
- **Time support:** due times, simple time blocks, and optional reminders.
- **No-penalty choices:** done, undo, not today, reschedule, rest.
- **Simple routines** from templates.
- **Light rewards:** feedback, points, progress, and optional badges and customization. Can be turned off.
- **Sensory settings:** calm mode, reduced motion, sound and haptics off, contrast, font scaling.
- **Privacy:** local-first offline storage with export and delete. No ads or social features.

Deliberately excluded: punitive streaks, lost progress, random rewards, loot boxes, leaderboards, and monetary rewards.

## Current status

- **Stage:** design documents only (drafted 2026-12-03).
- **Code:** none. There is no app, build, or test suite.
- **Validation:** no user research or accessibility testing yet. Requirements are hypotheses.

## Install and usage

There is nothing to install or run yet. Using the project means reading the design docs.

### Prerequisites

- Git, with access to this private repository.
- A Markdown viewer, or GitHub in a browser.

### Setup

```bash
git clone <repository-url>
```

```bash
cd audhd-gamified-task-tracker
```

### Reading order

1. [Project brief](docs/00-project-brief.md): problem, users, MVP scope, success measures.
2. [Research sources](docs/01-research-sources.md): what each source supports and its limits.
3. [Design principles](docs/02-neurodivergent-design-principles.md)
4. [Gamification and rewards](docs/03-gamification-and-reward-system.md): includes copy, streak, and notification rules.
5. [Accessibility and sensory design](docs/04-accessibility-and-sensory-design.md)
6. [Android design and platform notes](docs/05-android-design-and-platform-notes.md)
7. [Product requirements](docs/06-product-requirements.md): numbered requirements and MVP acceptance criteria.
8. [Safety, privacy, and ethics](docs/07-safety-privacy-ethics.md)
9. [Open questions and validation](docs/08-open-questions-and-validation.md)

### Next steps

- Choose an app name.
- Co-design with neurodivergent users; validate wording, rewards, and sensory settings.
- Fix the MVP scope and choose the Android stack.
- Write a privacy policy and an accessibility test plan.
- Then start implementation.

## Technical details

### Intended stack

Recommended in the design notes, not locked in. Versions and `minSdk` are undecided.

- **Platform:** native Android.
- **Language and UI:** Kotlin, Jetpack Compose, Material 3.
- **Storage:** local-first; database not chosen (Room is one option).
- **Network:** none required for core task tracking.

### Planned architecture

- **Domain:** tasks, subtasks, routines, schedules, reminders, energy check-ins, reward events, settings.
- **Data:** local persistence; optional sync possibly later, outside the MVP.
- **Reward layer:** reads completion events, never changes tasks, and can be disabled.
- **Notifications:** user-controlled reminders on Android notification channels.
- **Settings:** persisted accessibility and sensory options that respect Android system settings.

### Quality targets

- WCAG 2.2 AA and Android accessibility practices (not tested, so no conformance claim).
- TalkBack, Switch Access, keyboard, font scaling, and reduced-motion support.
- No clinical claims. Research on this kind of intervention is mixed and often low-certainty.

### File layout

```text
.
├── README.md
├── .gitignore
└── docs/
    ├── 00-project-brief.md
    ├── 01-research-sources.md
    ├── 02-neurodivergent-design-principles.md
    ├── 03-gamification-and-reward-system.md
    ├── 04-accessibility-and-sensory-design.md
    ├── 05-android-design-and-platform-notes.md
    ├── 06-product-requirements.md
    ├── 07-safety-privacy-ethics.md
    └── 08-open-questions-and-validation.md
```
