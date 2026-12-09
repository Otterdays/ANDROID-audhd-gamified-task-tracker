# Product requirements

Status: native Android MVP alpha implemented in `app/` (2026-12-09); requirements remain testable hypotheses until validated with neurodivergent users and manual accessibility testing. MVP scope in [project brief](00-project-brief.md) and executive decisions in [open questions and validation](08-open-questions-and-validation.md). No clinical claims.

## Requirement categories

- **FR:** functional requirement.
- **AR:** accessibility requirement.
- **SR:** sensory requirement.
- **PR:** privacy requirement.
- **RR:** reward requirement.
- **NR:** non-functional requirement.
- **NC:** non-clinical/safety constraint.

## Core task requirements

### Capture

- **FR-CAP-1:** User can capture a task in <=2 taps/actions from main screen; no required fields; no setup gate; no category/priority/duration/reward requirement. (ADHD working memory; reduce friction.)
- **FR-CAP-2:** User can save task offline; no account/network required for core.
- **FR-CAP-3:** Capture should not trigger notification unless user-set.
- **FR-CAP-4:** No requirement to reveal diagnosis.
- **FR-CAP-5:** No requirement to choose reward.
- **FR-CAP-6:** No requirement to break down task before saving.
- **FR-CAP-7:** Fast capture input accessible by TalkBack/keyboard/Switch/Voice; label clear.

### Task details

- **FR-TASK-1:** Task has title; optional notes; optional due date/time; optional duration; optional reminder; optional next step; optional subtasks; optional routine; optional plan B; no required.
- **FR-TASK-2:** User can mark done; undo; reschedule; move to today/later; not today; pause; rest; delete; restore; no shame.
- **FR-TASK-3:** No automatic task completion; no auto-delete; no auto-rollover without clear message; no penalty.
- **FR-TASK-4:** No red "overdue" wall; wording "scheduled time passed" not shame; no "missed".
- **FR-TASK-5:** User can add smaller step; break down; optional order; no requirement.
- **FR-TASK-6:** User can adjust estimated duration; optional visible clock time; no requirement; no shame for inaccurate estimate.
- **FR-TASK-7:** User can hide/edit/clear reward; no requirement.

### Breakdown

- **FR-BD-1:** Optional "break down" produces small steps; user can edit/remove/reorder; no auto requirement; no clinical claim.
- **FR-BD-2:** Optional "first 2-minute step"; "I'm stuck" path: break down, shrink, defer, delete, plan B; no shame.
- **FR-BD-3:** One-thing-at-a-time view available; no requirement; no pressure.

### Scheduling / time

- **FR-TIME-1:** Today view; optional time blocks; clock times; estimated duration; countdown optional; no vague "soon"; no requirement.
- **FR-TIME-2:** Notifications optional; user-set time; no spam; no shame; no missed-day; no duplicate; no sensory-trigger sound; Android channels; quiet hours; DND; can disable.
- **FR-TIME-3:** Optional task timer; pausable/adjustable; not required for completion; no reward punishment; no shame; no sleep disruption.
- **FR-TIME-4:** No timeout on app screens; no data loss; no auto-advance; no required fast response; no session timeout for task data. (WCAG 2.2.1/2.2.2.)
- **FR-TIME-5:** "Not today" / reschedule / pause no penalty; no catch-up wall.

### Routines

- **FR-RTN-1:** Repeatable routines; templates; stable order; optional reminders; no requirement; no shame for missed routine; no punishment; no harmful routines; plan B/plan C optional.
- **FR-RTN-2:** Optional simple visual schedule; no sensory-only; no forced novelty; no requirement to change routine; no OCD/clinical claim.
- **FR-RTN-3:** Routine progress visible; no streak loss; no punishment; no social; optional.

### Energy / capacity

- **FR-EN-1:** Optional energy check-in Low/OK/Good; no requirement; no diagnosis; no tracking medical data; no shame.
- **FR-EN-2:** Small-day mode; max small task count; suggest smaller tasks; no pressure to catch up; no requirement; no claim app measures capacity.
- **FR-EN-3:** Optional rest/break; reward rest; no requirement; no shame; no tracking sleep/health unless separately designed with consent (not MVP).

### Reward requirements

- **RR-1:** Reward system optional; can turn down/off; calm mode.
- **RR-2:** No punishment; no negative rewards; no lost progress; no shame; no social pressure; no random rewards; no loot boxes; no monetary rewards; no ads; no streak loss; no paid engagement.
- **RR-3:** Immediate non-shaming feedback for save/start/small step/done/adjust/rest/return; no requirement; no sound/haptic-only.
- **RR-4:** Optional points/XP/progress/badges/levels/customization; no blocked core features; no social; no randomness; no time-in-app; no hyperfocus exploitation; no unsafe rewards.
- **RR-5:** Reward effort not just outcome; no pressure; no clinical claim; no requirement; no streak punishment; no "catch up".
- **RR-6:** Optional forgiving streaks or avoid streaks; no reset; no penalty; no notifications; no social; no requirement; MVP can skip.
- **RR-7:** No notifications for rewards/missed day/streak; no spam; no guilt; no ads.
- **RR-8:** Reward rules clear; stable; no hidden changes; no requirement to share; no diagnosis inference; no data harvesting; local only.
- **RR-9:** Sensory-safe celebrations; no flashing; no loud; no forced animation; reduced motion; optional; no auto; no overstimulation; no sound-only.
- **RR-10:** Reward system shouldn't add cognitive load; simple; optional; no choice overload; no random; no complexity.

### Sensory-safe requirements

- **SR-1:** No flashing; no >3 flashes/sec; no blinking; no strobe; no auto-play; no moving backgrounds; no parallax; no shimmer; no infinite animation; no confetti forced. (WCAG 2.3.1.)
- **SR-2:** No required sound; optional completion sound; no loud; no surprise noise; no alarm-like; no repeated; no auto; no sound-only; visual+text; optional; Android audio control; no autoplay; notification controls.
- **SR-3:** No required haptic; optional; no strong/repeated vibration; no haptic-only; can disable.
- **SR-4:** Reduced motion/remove animations honored; in-app reduced motion; no essential motion-only; no auto transitions; no reward animation; no skeleton pulse; no auto-scroll; no surprise layout shift. Android `ANIMATOR_DURATION_SCALE=0`; `ValueAnimator.areAnimatorsEnabled`; verify APIs.
- **SR-5:** Calm/quiet mode; simple layout; no clutter; no crowding; no popups; no random changes; no notification spam; no forced novelty; no sensory triggers; no flashing; no sound; no haptics; no reward intensity; no shame.
- **SR-6:** User can adjust sensory settings without fine motor; settings persist; no diagnosis; no requirement; no hidden; reset.
- **SR-7:** No sensory-only instructions; no color-only; no sound-only; no shape-only; no location-only. (WCAG 1.3.3/1.4.1.)
- **SR-8:** No forced stimming reduction; no punishing repetitive behavior; no harmless stimming block; no forced stillness; no social; no masking. Not therapy.
- **SR-9:** No requirement to process external sensory triggers; no full-screen forced; no exposure; no time pressure; no noise.
- **SR-10:** No ads; no notification spam; no "urgent"; no social shaming; no reward noise.

### Accessibility requirements

- **AR-1:** Target WCAG 2.2 AA + Android accessibility; no claim conformance without testing; supplemental cognitive; test users.
- **AR-2:** TalkBack; contentDescription/semantics; role; state; unique; visible label match; no redundant; decorative hidden; custom accessibility actions; no gesture-only; no sound-only; no sensory-only. Android docs.
- **AR-3:** Switch Access; keyboard; no trap; focus order; focus visible; no focus obscured; no auto focus steal; no hidden; no gesture-only; no drag-only; no tiny. Android/WCAG.
- **AR-4:** Voice Access; visible label; no speech-only; no puzzle CAPTCHA; no accessible auth requirement in MVP; no repeated entry; no hidden. 
- **AR-5:** Touch target >=48dp x48dp; larger better; no precise; no tiny; no accidental; undo; no drag-only; no gesture-only; no hover-only; no motion actuation. Android/Material/WCAG.
- **AR-6:** Text sp for text; support system font scaling; body min12sp Android; no truncation; reflow; no fixed heights; no horizontal scrolling body; no images of text; no all-caps; spacing; no overlap. WCAG/Android.
- **AR-7:** Contrast 4.5:1 normal text /3:1 large & non-text; no color-only; light/dark; high contrast; no low contrast; no flashing. Android/WCAG.
- **AR-8:** No timeout; no auto-advance; no data loss; no shame; no re-entry; no timing pressure; optional timer separate; no session timeout. WCAG.
- **AR-9:** No keyboard trap; no reliance on gesture; no reliance on sound; no reliance on color; no reliance on orientation; no orientation lock unless essential (not); no motion; no sensory-only. WCAG.
- **AR-10:** RTL; language; scalable; no hardcoded; no need translation MVP but don't block; no overflow.
- **AR-11:** No medical/diagnostic requirement; no shame; no clutter; no unclear labels; no hidden changes; no surprise; no noise; no ads; no social pressure; no notification spam.
- **AR-12:** No use of `contentDescription` visual details; no "button"; no duplicate; no empty; no image-only; no inaccessible custom; no inaccessible reward; no inaccessible settings.

### Privacy / safety requirements

- **PR-1:** No ads; no sale; no social sharing default; no tracking; no diagnosis; no unnecessary permissions; no network required core; no account required; no clinical data.
- **PR-2:** Data minimization; local-first; optional cloud later; export/delete; no secrets in logs; no medical inference; no notification content sensitive by default; no sharing with caregivers without consent.
- **PR-3:** Clear privacy; no hidden; no harvesting rewards; no time-in-app tracking; no ads; no third-party tracking; no clinical claims; no data sale; no requirement.
- **NC-1:** Not medical device; no diagnosis; no treatment; no medication; no clinical advice; no replacement for professional care; no claim app reduces symptoms; no claim gamification proves effectiveness; no crisis service replacement.
- **NC-2:** No requirement to reveal diagnosis; no labeling; no shame; no punitive; no social; no harmful rewards; no harmful tasks; no stimming suppression; no forced novelty; no forced routine; no forced social; no forced stillness; no masking.
- **NC-3:** No screen-time addiction; no indefinite; no hyperfocus; no app addiction; no notification spam; no random; no loot; no monetary; no social pressure; no time-in-app; no rewards for unsafe; no rewards for not resting.
- **NC-4:** Not clinical validation; evidence humility; user testing; no overstatement.

### Non-functional requirements

- **NR-1:** Offline core; no data loss; reliable; no cloud requirement; no secrets; no ads; no tracking; no notification spam; no forced sync; no account; no sensitive data unnecessary.
- **NR-2:** Simple performance; no jank; no flashing; no heavy animations; no heavy clutter; no background work unnecessary; no notification duplication; no battery drain; no data harvesting; no clinical inference.
- **NR-3:** Android accessibility tested; WCAG 2.2 AA target; no claim certification; TalkBack; Switch; keyboard; contrast; font; reduced motion; no flashing; no sound-only; no shame; no clutter; no timeouts; no notification spam.
- **NR-4:** Local persistence; export; delete; no secrets in logs; no medical claims; no clinical data; no ads; no social; no shame; no punitive; no hidden changes; no random; no streak loss.
- **NR-5:** No requirement to choose ADHD/autism/AUDHD; no diagnostic inference; no clinical dashboards; no medication; no social; no caregiver in MVP.

## MVP acceptance criteria

A minimal MVP is acceptable if:

1. User can capture a task with no required fields and no account.
2. User can see today's tasks and one-thing-at-a-time view.
3. User can add/edit/remove subtasks and choose a smaller first step.
4. User can mark done, undo, reschedule, not today, rest, and not lose progress.
5. User can set optional due time/reminder; notifications can be disabled; no shame notifications.
6. Basic routines repeat without punishment.
7. Light optional rewards: immediate feedback; optional points/progress/badge; no loss; no random; no social; no monetary; no shame; can turn off; calm mode.
8. Sensory/accessibility settings: reduced motion; sounds off; haptics off; simple layout; contrast/theme; font scaling support; no flashing; no auto sound; no spam.
9. Core tasks work offline; no data loss; no ads; no social; no diagnosis requirement.
10. No clinical claims.
11. TalkBack/font-scale/reduced-motion smoke tests pass; not only automated; accessibility scanner no critical issues; no 48dp violation; no contrast violation; no sensory-only; no shame; no timeout; no hidden gesture.
12. No open requirement contradictions; no unmet "must" in MVP; no requirement to implement non-MVP.

## Out of MVP

- Caregiver/team sharing; social; leaderboards; public profiles; accountability; social rewards; AI task breakdown; AI assistant; wearables; voice-only; medical dashboards; medication tracking; clinical reminders; therapy; diagnosis; integrations; sync; subscriptions; paid features; ads; monetary rewards; loot boxes; random rewards; streak punishment; gambling-like; non-essential features; novelty-only; calendar complexity; multiple reward systems. 

## Traceability

- Executive function: FR-CAP, FR-BD, FR-TIME, FR-RTN, FR-EN.
- ADHD reward sensitivity/no shame: RR, NC, FR-TASK.
- Autism predictability/sensory/no stimming suppression: SR, FR-RTN, NC.
- AUDHD structure+flexibility: FR, RR, SR; no assumption.
- Accessibility: AR, Android, WCAG; `docs/04`.
- Evidence limits: `docs/01`, `docs/07`, `docs/08`.
- Android: `docs/05`.
- Visual design language & UI spec: `DESIGN.md`, `docs/09`.
