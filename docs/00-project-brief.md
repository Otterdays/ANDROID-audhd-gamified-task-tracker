# Project brief

Status: native Android MVP alpha implemented alongside design docs (initial brief 2026-12-03; updated 2026-12-09). Provisional MVP brand/launcher name: **Waymark** (pending trademark/Play Store check). All requirements remain untested hypotheses until user research and accessibility testing are completed.

## Problem

Neurodivergent people, especially people with ADHD, autism, or both, often face executive-function challenges: difficulty initiating tasks, remembering tasks, breaking tasks into steps, estimating time, maintaining working memory, regulating attention, and sustaining routines. Many existing task apps add friction, visual noise, shame for missed streaks, punitive notifications, or reward systems that feel manipulative or distracting.

This app should be a **slightly gamified task tracker** that supports daily tasks without becoming another source of pressure.

## Target users

Primary audience:

- Adults and older teens with ADHD.
- Autistic adults and older teens.
- People with both ADHD and autism (AUDHD).
- Users with sensory sensitivities, variable executive function, time blindness, routine preferences, special interests, stimming, and/or novelty needs.

Secondary audience:

- Neurotypical users who want a calm, low-friction task tracker.
- Caregivers, coaches, or therapists who may help configure routines, but only if the neurodivergent user stays in control. (No caregiver mode is in MVP.)

Do **not** assume all AUDHD users share the same symptoms, sensory profile, reward preferences, routine preferences, or communication style. AUDHD is an informal term for co-occurring autism and ADHD; autism and ADHD are separate conditions that can co-occur. See [research sources](01-research-sources.md).

## Product thesis

**If a task app reduces cognitive load and sensory overload, supports tiny next actions, and rewards effort without shame, neurodivergent users are more likely to return and complete tasks.** This is a design hypothesis to validate, not a clinical claim. Existing research on digital interventions for ADHD and gamified digital health interventions for autism shows promise but often has low or uncertain evidence quality. See [research sources](01-research-sources.md).

## Slightly gamified

"Slightly gamified" means:

- Task completion remains the primary purpose.
- Rewards are lightweight, optional, predictable, and emotionally safe.
- Progress is visible but not overstimulating.
- Missed tasks do not erase progress or cause punishment.
- No competitive leaderboards, social shame, monetary rewards, loot boxes, random rewards, or pressure loops.
- Reward system can be turned down or off.
- The app does not optimize for time-in-app; it optimizes for task completion and wellbeing.

## Non-goals

- Not a clinical treatment for ADHD or autism.
- Not a diagnostic tool.
- Not a replacement for medication, therapy, occupational therapy, coaching, school accommodations, or workplace accommodations.
- Not a social network by default.
- Not a productivity app that shames missed days.
- Not a game that competes with task completion.
- Not a data-harvesting app.
- Not a "cure" or "fix" for neurodivergence.
- Not requiring users to reveal diagnosis.

## Core user needs

| Need | Design response |
|---|---|
| Capture fleeting thoughts quickly | One-tap/fast capture; minimal required fields; no setup gate. |
| Reduce working-memory load | Persistent task list; clear next action; no need to remember. |
| Start tasks | Tiny first step; optional "start now"; no giant vague tasks. |
| Break down tasks | Optional subtasks; "too big" path; step ordering. |
| Know time | Visible duration, estimated time, time blocks; no vague "soon". |
| Handle variable energy | Optional energy/mood check-in; suggest smaller tasks on low-energy days; "not today" without penalty. |
| Avoid overwhelm | One thing at a time view; max small task count; no red wall; quiet mode. |
| Keep routines | Repeatable routines; stable layout; templates; optional reminders; plan B. |
| Support novelty | Optional customization; new light rewards; not forcing constant novelty. |
| Avoid sensory overload | Sensory settings; reduced motion; no flashing; sound/haptic controls; contrast; font scaling. |
| Avoid shame | No "overdue" shame; no streak loss; no guilt wording; easy reset; reward effort. |
| Preserve privacy | Local-first where possible; no diagnosis requirement; no ads; no data sale. |

## MVP scope

MVP should be small. Candidate MVP:

1. Fast task capture.
2. Today view with max small task count and one-thing-at-a-time view.
3. Task breakdown into subtasks.
4. Due time/date and simple time block.
5. Optional reminders with user control; no spam.
6. Complete / not today / reschedule / delete.
7. Simple routine templates.
8. Light reward system: immediate feedback, points, progress, optional badges, optional customization; no loss.
9. Sensory/accessibility settings: reduced motion, sounds off, haptics off, high contrast, font scale support, calm mode.
10. Privacy-safe local data storage; export.
11. No ads, no social features, no monetary rewards.

Not MVP: caregiver sharing, social accountability, AI task breakdown, wearables, voice-only interface, clinical dashboards, medication tracking, external integrations.

## Success measures

Do not measure only tasks completed. Measure whether the app reduces burden and preserves wellbeing.

Potential metrics:

- Task capture time.
- Percentage of tasks started.
- Percentage of small tasks completed.
- Return rate after a gap without penalty.
- Self-reported reduced overwhelm.
- Self-reported notification burden.
- Time spent in app vs tasks completed (avoid optimizing time-in-app).
- Accessibility test results (TalkBack, Switch Access, font scaling, contrast, reduced motion).
- Qualitative feedback from neurodivergent testers.
- Retention not tied to streaks.

Avoid metrics that punish users or infer diagnosis.

## Design principles summary

See [neurodivergent design principles](02-neurodivergent-design-principles.md).

1. Reduce cognitive load.
2. Make the next action obvious.
3. Be predictable; allow routine.
4. Support variable energy.
5. Make time visible.
6. Break tasks down.
7. No shame, no punishment, no lost progress.
8. Reward effort and small steps.
9. Sensory-friendly by default; user-controlled.
10. Accessible by default.
11. Privacy-preserving.
12. Not clinical.
