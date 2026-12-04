# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Current state

Design documents only: no code, build, lint or test commands yet. When an app is scaffolded, add the build, test and single-test commands here, and update the status and file layout sections of `README.md`.

The project is a planned Android task tracker with light, optional gamification for people with ADHD, autism or both. The app name is a placeholder.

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

- `docs/06-product-requirements.md`: numbered requirements (`FR-*`, `RR-*`, `SR-*`, `AR-*`, `PR-*`, `NR-*`, `NC-*`), MVP acceptance criteria and the out-of-MVP list. Cite these IDs in plans, tests and commits.
- `docs/03-gamification-and-reward-system.md`: reward, copy, streak and notification rules.
- `docs/04-accessibility-and-sensory-design.md`: sensory settings and the accessibility test checklist.
- `docs/05-android-design-and-platform-notes.md`: screens, layering and Compose accessibility notes.
- `docs/07-safety-privacy-ethics.md`: privacy rules and wording to avoid in UI, store listing and docs.
- `docs/01-research-sources.md`: what each source supports and its limits.
- `docs/08-open-questions-and-validation.md`: undecided items.

The same constraints are repeated across several docs. When one changes, search all of `docs/` and `README.md` for it.

## Working with the docs

- Requirements are untested hypotheses. No user research or accessibility testing has been done.
- Do not invent citations, statistics, API levels or Android features. A new research claim goes in `docs/01-research-sources.md` with its URL, access date and limits.

## Intended architecture

Recommended in the design notes, not locked in: native Android, Kotlin, Jetpack Compose, Material 3, local persistence (database not chosen). `minSdk` and library versions are undecided; verify current ones at implementation time.

- **Domain:** tasks, subtasks, routines, schedules, reminders, energy check-ins, reward events, settings.
- **Reward layer:** reads completion events and never changes tasks. Task tracking must work fully with it disabled.
- **Notifications:** user-controlled reminders on Android notification channels.
- **Settings:** persisted sensory and accessibility options. They may be stricter than Android system settings but never override them.
