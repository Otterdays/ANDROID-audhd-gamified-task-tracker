# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Stack

Native Android with Kotlin `2.5.0`, AGP `9.5.3`, Jetpack Compose (`compose-bom:2026.09.00`), and Material 3 (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`). Core storage is local-first and offline via atomic JSON persistence (`LocalJsonAppStore` behind `AppStateStore`, swappable for Room later).

## Users

Primary audience:
- Adults and older teens with ADHD, autism, or both (informally called AUDHD) managing everyday tasks under variable executive function, working-memory load, time blindness, sensory sensitivity, routine needs, and shifting energy.
- Users who may simultaneously need predictability/structure and gentle, user-chosen novelty, without being asked to disclose a diagnosis or pick a diagnostic profile.

Secondary audience:
- Neurotypical users who want a calm, low-friction, shame-free task tracker.

## Product Purpose

Help users capture fleeting tasks quickly, see what fits today without overwhelm, break big tasks into tiny next actions, and finish or defer tasks without guilt. Success is measured by lower cognitive and sensory burden, task starts and small-step completions, and shame-free returns after gaps—never by time-in-app or unbroken streaks.

## Positioning

A slightly gamified Android task tracker where the reward layer is strictly optional, strictly non-punitive, and architecturally decoupled from core task tracking: tasks work completely with rewards off, effort and rest count as much as completion, progress never resets or decays, and there are no variable-ratio loops, loot boxes, leaderboards, ads, or accounts.

## Operating Context

Daily phone use across fluctuating energy and sensory environments—from morning routine checks and quick mid-thought captures to low-capacity evenings and returning after multi-day gaps. Used offline by default, alongside Android system accessibility settings (TalkBack, Switch Access, Voice Access, keyboard navigation, system font scaling, dark theme, high contrast, Remove Animations, DND, and notification channels).

## Capabilities and Constraints

Confirmed MVP capabilities (from `docs/06-product-requirements.md`):
- Fast capture in at most 2 taps/actions with no required fields, no setup gate, and no account (`FR-CAP-1`–`7`).
- Today view with a small visible task cap, optional one-thing-at-a-time focus mode, concrete clock times/durations, and optional Low / OK / Good energy check-in (`FR-TIME-1`, `FR-BD-3`, `FR-EN-1`–`2`).
- Task breakdown into subtasks, tiny first step ("first 2-minute step"), and an "I'm stuck" path (`FR-BD-1`–`2`, `FR-TASK-5`).
- No-penalty actions: Done, Undo, Not today, Reschedule, Pause, Rest, Delete/Restore (`FR-TASK-2`–`3`, `FR-TIME-5`, `FR-EN-3`).
- Repeatable routine templates with stable order and optional Plan B/Plan C (`FR-RTN-1`–`3`).
- Optional light rewards: immediate non-shaming feedback, optional points/progress/badges, and optional earned customization; zero randomness, zero loss, toggleable down or completely off (`RR-1`–`10`).
- Persisted sensory and accessibility settings: Calm/Quiet mode, reduced motion, sounds off by default, haptics off by default, simple layout, theme/contrast, font scaling support, and granular notification controls (`SR-1`–`10`, `AR-1`–`12`).
- Local-first offline persistence with user data export and deletion (`PR-1`–`3`, `NR-1`, `NR-4`).

Hard constraints:
- Never add punitive streaks, lost progress, negative rewards, random rewards, loot boxes, leaderboards, social features, ads, paid retention, or monetary rewards.
- Never make clinical, diagnostic, or therapeutic claims; never ask for or infer a diagnosis; never track medication or act as a crisis tool (`NC-1`–`4`).
- Never send notifications without user opt-in, and never send missed-day or streak-loss notifications.
- Never suppress or penalize harmless stimming or repetitive actions.
- UI copy must avoid shaming words ("overdue", "missed", "failed", "behind", "catch up", "just"/"simply") and prefer literal, neutral phrases ("not done yet", "scheduled time passed", "Not today", "Welcome back. No catch-up needed.").
- App settings may be stricter than Android system settings, never override or weaken them.

Explicitly open / post-MVP product facts (see `docs/08-open-questions-and-validation.md` for executive MVP decisions):
- Final public brand sign-off: provisional MVP brand and launcher name is **Waymark** (pending trademark and Google Play availability verification; repo placeholder: AUDHD Gamified Task Tracker).
- Whether forgiving, non-resetting continuity counters ("Days shown up") appear post-MVP (streaks are excluded from MVP).
- Post-MVP scope (optional Room/SQLite migration behind `AppStateStore`, optional user-owned sync, widgets, localization/i18n breadth).

## Brand Commitments

- Provisional MVP brand and launcher name: **Waymark** (pending trademark/Play Store verification; privacy-safe launcher label with no diagnostic terms).
- Voice: plain, literal, concise, kind, and non-infantilizing (appropriate for adults and older teens; no idioms, sarcasm, urgency theater, or cheerleader hype).

## Evidence on Hand

- Product, visual, and research documentation in `docs/00-project-brief.md` through `docs/09-design-language-and-ui-spec.md`, grounded in cited public guidance and literature (`docs/01-research-sources.md`).
- Native Android MVP alpha is implemented in `app/` (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`, Compose BOM `2026.09.00`, Material 3, `LocalJsonAppStore`, decoupled `RewardEngine`, opt-in silent reminders, 7 screens, and passing JUnit unit tests).
- No user-research transcripts, device/emulator visual audits, or manual accessibility test results exist yet. All requirements remain untested hypotheses; future work must never fabricate user quotes, clinical efficacy stats, or WCAG conformance claims.

## Product Principles

1. **Task completion first; game second.** Gamification lowers friction and acknowledges effort; it must never compete with the real task or optimize for time-in-app.
2. **Low cognitive load by default.** One clear next action, progressive disclosure, stable controls, and zero mandatory metadata before saving.
3. **Structure and flexibility together.** Predictable layouts, repeatable routines, and concrete time coexist with effortless rescheduling, Plan B paths, and user-chosen customization.
4. **Dignity and emotional safety.** No shame, no lost progress, no forced disclosure, and explicit permission to shrink a day or rest.
5. **Sensory-safe and accessible from the ground up.** Quiet defaults (sound and haptics off, no flashing or involuntary motion), high readability, and full assistive-technology parity.

## Accessibility & Inclusion

- **Standard target:** WCAG 2.2 Level AA and Android accessibility best practices (target only—never claim conformance until manually and automatically tested).
- **Assistive tech & input parity:** TalkBack, Switch Access, Voice Access, external keyboard, system font scaling without truncation or fixed heights, RTL readiness, >=48dp touch targets, and zero gesture-only, drag-only, color-only, sound-only, or motion-only interactions.
- **Sensory floor:** Zero flashing, strobing, parallax, skeleton pulsing, shimmer, or auto-playing audio/motion; honor Android Remove Animations (`ANIMATOR_DURATION_SCALE` / `ValueAnimator.areAnimatorsEnabled()`) plus stricter in-app Calm Mode and Reduced Motion overrides.
