# Open questions, executive decisions, and validation

Design docs and executive decisions are **not clinical validation** and **not accessibility certification**. All product decisions below establish a concrete, build-ready MVP baseline that remains an untested hypothesis until validated through neurodivergent user research, manual accessibility testing, technical verification, and ethics review. Source evidence has limits; see [research sources](01-research-sources.md).

## Product questions — executive decisions (MVP baseline)

1. **What exact app name?** *(Current placeholder: AUDHD Gamified Task Tracker)*
   - **Decision:** Adopt **Waymark** as the provisional MVP brand and launcher name (pending final trademark and Google Play availability check).
   - **Rationale:** Aligns directly with the locked **Quiet Wayfinder Timetable** design language ([DESIGN.md](../DESIGN.md)), keeps the home screen privacy-safe by never disclosing a diagnosis (`PR-1`, `NC-2`), welcomes undiagnosed and neurotypical users, reads cleanly with Voice Access ("Open Waymark"), and avoids launcher truncation.
2. **What does "slightly gamified" mean to target users?**
   - **Decision:** Predictable, deterministic micro-acknowledgements tied directly to real task effort: calm inline confirmation copy, optional non-decreasing **Effort Points**, subtask/routine progress fills, and calm **Effort Milestones** (badges for starting, shrinking, resting, and returning). No arcade chrome, no loops, no timers-for-points. Validate against a rewards-off baseline in user testing.
3. **Should MVP include streaks?**
   - **Decision:** **No streaks in MVP.** Resetting streaks are permanently banned. Post-MVP, if user research requests continuity feedback, limit it strictly to a non-resetting **"Days shown up"** cumulative count (never a breakable consecutive-day chain).
4. **What reward types are safe and appealing across ADHD, autism, AUDHD, sensory-sensitive, and non-gamified users?**
   - **Decision:** Lock deterministic, sensory-safe reward types in MVP: (a) literal immediate acknowledgement copy, (b) optional flat **Effort Points** (implemented in `RewardEngine`: capture/honest reschedule `+1`, start/tiny step/subtask/routine step/Plan B `+2`, task done/rest day/return after gap `+3`), and (c) 5 non-competitive **Effort Badges** (`Started small`, `Honest adjustment`, `Rest counts`, `Step by step`, `Returned without rush`). Optional earned calm palette accents remain a post-validation enhancement—never gating core features or accessibility.
5. **Should rewards be optional by default?**
   - **Decision:** **Yes — strictly optional and decoupled.** Default first-launch intensity to **Light** (inline confirmation + Quiet Slate Effort Points and badges on the Progress tab; zero popups, zero sound, zero haptics, zero confetti) with a 3-tier selector (**Off / Minimal [text confirmation only] / Light [points + badges]**) plus a 1-tap **Calm Mode** toggle that hides reward UI completely without leaving layout holes. Never require reward selection during task capture.
6. **What is minimal useful task tracking?**
   - **Decision:** Lock the 6-part MVP core loop: (1) ≤2-tap fast capture (title only required), (2) Today view with humane visible cap + optional Low/OK/Good energy scoping, (3) task breakdown (subtasks, "First 2-minute step", "I'm stuck" path), (4) concrete time cues (clock anchors, **Proportional Time-Strip**, optional pausable timer), (5) repeatable Routines with Plan B, and (6) no-penalty state actions (`Done`, `Undo`, `Restore`, `Not today`, `Reschedule`, `Fresh start`, `Rest day`) alongside decoupled rewards, opt-in silent reminders, and sensory settings.
7. **Do users want one-thing-at-a-time view or full list?**
   - **Decision:** **Ship both.** Default Today to a capped calm list (default 4 visible tasks at OK/Good energy, 2 at Low energy; user-adjustable `2 / 3 / 4 / 5 / No cap` in Settings) with a persistent 1-tap **One thing** toggle and explicit non-auto-advancing completion screen.
8. **What wording reduces shame?**
   - **Decision:** Lock the **Literal Neutral Copy Lexicon** (see [design spec](09-design-language-and-ui-spec.md)): ban `"overdue"`, `"missed"`, `"failed"`, `"behind"`, `"catch up"`, `"just"`/`"simply"`, and `"streak broken"`. Use `"Scheduled time passed"`, `"Not done yet"`, `"Not today"`, `"Move to later"`, `"Shrink"`, `"I'm stuck"`, `"Rest day"`, `"Welcome back. No catch-up needed."`, `"Saved."`, `"Small step done."`, and `"Nice adjustment."` Validate with testers.
9. **What notification cadence is safe?**
   - **Decision:** **Zero notifications until explicit opt-in.** At most one calm reminder per user-scheduled task or routine time—never nag loops, never missed-day or streak reminders, never marketing/re-engagement pings. Use silent, non-vibrating Android Notification Channels by default (`task_reminders`, `routine_reminders`), honor Android DND + optional in-app Quiet Hours, and offer generic lock-screen-safe text.
10. **Should app include body doubling, AI breakdown, parent/caregiver, social, or routine sharing?**
    - **Decision:** **All excluded from MVP.** Re-evaluate post-MVP only with dedicated privacy and ethics review (specifically: AI breakdown must never transmit private tasks without explicit opt-in; social/caregiver features must never introduce shame or non-consensual monitoring).
11. **Should app support external integrations/calendar?**
    - **Decision:** **Excluded from MVP** to preserve zero-permission offline simplicity. Post-MVP candidate: read-only local Android calendar view (user-selected calendars, no cloud upload).
12. **Should app support parent/caregiver/coach mode?**
    - **Decision:** **Excluded from MVP** and never a requirement. Adults and older teens hold sole control of their local data.
13. **Should app support multiple profiles?**
    - **Decision:** **Excluded from MVP.** Single local space; never create diagnostic or condition-labeled profiles.
14. **Should app support voice input/output?**
    - **Decision:** **No custom voice engine in MVP.** Rely on native Android **Voice Access** and system keyboard dictation (`AR-4`), enforcing matching visible and semantic labels on all interactive controls.
15. **Should app be local-only vs cloud sync?**
    - **Decision:** **100% local-first, offline-only MVP** (zero `INTERNET` permission in `AndroidManifest.xml`), with user-initiated local JSON export/import and full deletion (`PR-2`, `NR-4`). Optional user-controlled sync is post-MVP.
16. **What accessibility statement/certification target?**
    - **Decision:** Target **WCAG 2.2 Level AA** and Android Accessibility Guidelines. Publish an honest Accessibility Statement in the repo and in-app About screen documenting target standards, manual tests performed, known gaps, and feedback channels—**never claiming WCAG certification or full conformance until audited**.
17. **What sensory settings are needed?**
    - **Decision:** Lock persisted, low-motor-effort controls in Settings (strictly honoring and never weakening Android system settings): (1) **Calm / Quiet Mode**, (2) **Reduced Motion** (inherits system Remove Animations; can enforce stricter), (3) **Simple Layout**, (4) **Sounds** (off by default), (5) **Haptics** (off by default), (6) **Daily Energy Check-In visibility**, (7) **System Font toggle** (Atkinson Hyperlegible Next vs Roboto), (8) **Theme & Contrast** (Follow System / Light / Dark / High-Contrast Light / High-Contrast Dark) + **Wallpaper Colors** (off by default), (9) **Today visible cap**, (10) **Reward Level** (`Off` / `Minimal` / `Light`), and (11) **Optional Reminders, Quiet Hours, and Lock-Screen Privacy**.
18. **What is safe handling of harmless stimming/focused interests?**
    - **Decision:** **Zero suppression, zero tracking, zero pathologizing.** Reward event accrual is deduplicated per `(type, sourceKey, epochDay)` so harmless repetitive toggling neither triggers warnings nor inflates/spams events; never label user tasks/categories as "special interests"; allow optional calm customization without forcing novelty or stillness.
19. **What about harmful self-injurious stimming?**
    - **Decision:** **Explicitly out of app scope.** The app is not a medical, clinical, or crisis tool (`NC-1`), never attempts behavioral detection or suppression, never rewards harm, and clearly directs users to qualified professional support outside the app where appropriate.
20. **What reward types should be avoided?**
    - **Decision:** Permanently ban at architecture and code-review level: variable-ratio/random rewards, loot boxes, resetting/punitive streaks, HP or point loss, monetary/paid mechanics, ads, leaderboards/social comparison, time-in-app rewards, push-notification lures, loud/flashing celebrations, forced novelty, and clinical scoring.
21. **Should app track wellbeing/energy/sensory overload?**
    - **Decision:** **Optional, non-clinical daily `Low / OK / Good` energy check-in only**, used solely to adjust Today's visible task cap (default Low = 2 tasks, OK/Good = 4 tasks, user-adjustable in Settings) and surface a `Rest day` option on Low-energy days. Not stored as a medical mood log, never inferred automatically, never required, and toggleable off in Settings.
22. **Should app track task estimated vs actual time?**
    - **Decision:** **Optional estimated duration** (drives the Proportional Time-Strip) plus an **optional pausable timer**—with **zero accuracy scoring, zero overrun shame warnings, and zero variance analytics**. Users can neutrally edit an estimate anytime.
23. **Should app offer "rest" / "not today" / "fresh start"?**
    - **Decision:** **Yes — first-class MVP actions.** Every task card supports 1-tap `Not today` (moves to Later with zero penalty); Today offers `Rest day` (replaces the active list with a calm rest card, suppresses scheduled reminders for that day, and optionally acknowledges rest); returning after any multi-day gap shows `Welcome back. No catch-up needed.` with a 1-tap `Fresh start (move all to Later)` action; and a collapsible `Done` section lets users restore completed tasks anytime.
24. **Should app use no red color for missed tasks?**
    - **Decision:** **Locked.** Red (`Muted Clay Error`) is banned from task lists, past-due states, and routines (`DESIGN.md` Zero-Red-Shame Rule). Past-scheduled tasks use **Timetable Ochre** paired with an icon and literal `Scheduled time passed` copy. Validate comfort and clarity with testers.
25. **Should app use confetti/celebration?**
    - **Decision:** **No confetti, no flashing, no auto-playing celebratory modals.** Completion feedback uses calm, brief state transitions (instant under Reduced Motion / Android Remove Animations) plus literal inline confirmation copy (`Done. Progress kept.` / `Done.`) and an actionable `Undo` snackbar.
26. **What data is collected?**
    - **Decision:** **Zero remote collection, zero telemetry, zero analytics, zero ads, zero third-party SDK trackers in MVP.** All data lives exclusively in on-device private storage (`android:allowBackup="false"`), with full local JSON export and 1-tap delete-all.
27. **What is clinical review scope?**
    - **Decision:** **Non-clinical consumer utility scope.** With zero diagnostic, therapeutic, or medication features and an adult/older-teen self-directed audience, the MVP stays strictly outside medical-device/clinical claims (`NC-1`). Any future clinical, school, caregiver, or minor-targeted scope requires prior clinical and ethics review.
28. **What is store listing wording?**
    - **Decision:** Lock plain, honest, non-clinical copy: *"Waymark is a calm, offline-first Android task tracker with optional light rewards, sensory-safe defaults, and zero punishing streaks. Built for concrete time cues, tiny next steps, and shame-free routines—whether or not you identify with ADHD or autism. Not a medical, diagnostic, or therapeutic tool."* Ban all prohibited claims listed in [safety/privacy/ethics](07-safety-privacy-ethics.md).
29. **What exact Android `minSdk`/`targetSdk`?**
    - **Decision:** **Locked to `minSdk = 26` (Android 8.0), `compileSdk = 37`, `targetSdk = 37`** (implemented in `app/build.gradle.kts`). API 26 provides native Notification Channels, adaptive icons, `ValueAnimator.areAnimatorsEnabled()`, and clean Compose/accessibility parity.
30. **What exact Material/Compose version?**
    - **Decision:** **Locked to Jetpack Compose BOM `2026.09.00`, Material 3 (`material3`, `material3-window-size-class`, `material-icons-extended`), Gradle `9.9.3`, AGP `9.5.3`, and Kotlin `2.5.0`** (implemented in `gradle/libs.versions.toml`).
31. **What is persistence/sync?**
    - **Decision:** **Local-first offline-only MVP using atomic local JSON persistence (`LocalJsonAppStore` via `kotlinx.serialization.json`) behind the `AppStateStore` interface**, supporting full JSON export (preview, copy, save to file) and 1-tap local wipe (`PR-2`, `NR-4`). Room/DataStore remains a clean optional swap behind `AppStateStore` if future scale requires SQLite indexing. No cloud sync or accounts in MVP.
32. **What is notification scheduling exactness?**
    - **Decision:** **Implemented with inexact window scheduling (`AlarmManager.setWindow`, ~5-minute window)** in `AndroidReminderScheduler` + `ReminderReceiver`, paired with on-demand `POST_NOTIFICATIONS` opt-in (requested only when a user enables reminders in Settings, on a task, or on a routine—never on cold launch). Avoids `SCHEDULE_EXACT_ALARM` special-permission friction, respects Rest Days, Quiet Hours, and DND, hides lock-screen task text by default, and uses silent-by-default channels (`task_reminders`, `routine_reminders`).
33. **What is accessibility testing matrix?**
    - **Decision:** Lock a mandatory 12-item pre-beta gate: (1) TalkBack end-to-end flows, (2) Switch Access linear navigation, (3) external keyboard navigation (zero traps, visible focus), (4) Voice Access label parity, (5) `1.0x`/`1.5x`/`2.0x` font scaling reflow, (6) Light/Dark/High-Contrast/Calm contrast verification (`>=4.5:1` text / `>=3:1` UI), (7) Android Remove Animations + in-app Reduced Motion, (8) sound/haptics-off default audit, (9) RTL pseudo-locale layout check, (10) Compact (`<600dp`), Medium/Expanded (`>=600dp`), and landscape layouts, (11) Android Accessibility Scanner (0 critical findings), and (12) automated Compose semantic + `>=48dp` touch-target UI tests.
34. **What is minimum viable reward system?**
    - **Decision:** Implemented as a decoupled, strictly read-only `RewardEngine` interpreting immutable `EffortEvent` history (`TASK_CAPTURED`, `TASK_STARTED`, `TINY_STEP_ADDED`, `SUBTASK_DONE`, `ROUTINE_STEP_DONE`, `TASK_DONE`, `HONEST_RESCHEDULE`, `PLAN_B_USED`, `REST_DAY_CHOSEN`, `RETURNED_AFTER_GAP`) without mutating tasks. Supports `OFF`, `MINIMAL` (text confirmation only), and `LIGHT` (points + 5 calm Effort Badges), cleanly hidden under `OFF`, `MINIMAL`, or `Calm Mode`.
35. **What is minimum viable routine system?**
    - **Decision:** Repeatable ordered routine templates (weekday schedule or manual launch), stable step order, optional Plan B shortened version, single opt-in reminder, per-run visual progress bar, and zero missed-day punishment or streak reset.
36. **What is minimum viable sensory system?**
    - **Decision:** Warm Stone matte palette (no pure `#FFFFFF`/`#000000` glare), zero flashing/shimmer/parallax/confetti, sounds off by default, haptics off by default, system Remove Animations honored, 1-tap Calm Mode, High-Contrast Mode, and Atkinson Hyperlegible Next typography.
37. **What is minimum viable accessibility system?**
    - **Decision:** Material 3 Compose components with complete semantics, `>=48dp` touch targets (`>=8dp` spacing), explicit buttons + custom accessibility actions (no gesture/drag-only paths), zero-truncation reflow at 200% font scale, tabular numerals (`tnum`), sentence case, RTL readiness, and zero screen timeouts.
38. **What is minimum viable privacy system?**
    - **Decision:** Zero `INTERNET` permission, zero accounts, zero analytics/ads/third-party trackers, `android:allowBackup="false"`, zero task text in logs or default lock-screen notifications, full JSON export, and 1-tap local delete-all with clear confirmation.
39. **What is minimum viable no-shame system?**
    - **Decision:** Architectural ban on red task states, banned shaming vocabulary guarded via string resources and automated tests, non-resetting progress, first-class `Not today` / `Shrink` / `I'm stuck` / `Rest day` / `Undo`, and quiet `Welcome back. No catch-up needed.` re-entry after gaps.
40. **What is minimum viable AUDHD system?**
    - **Decision:** Pairs **predictable structure** (stable 4-destination navigation, repeatable routines, concrete clock anchors + Proportional Time-Strip, matte sensory-safe UI) with **low-friction flexibility** (≤2-tap capture, One-Thing focus mode, Plan B routines, Low/OK/Good day cap, `I'm stuck` / `Shrink`, optional decoupled rewards, and user-chosen calm customization)—without ever asking for or inferring a diagnosis.

## Research validation plan

### Participant groups

- Adults/older teens with ADHD.
- Autistic adults/older teens.
- AUDHD users.
- Sensory-sensitive users.
- Users who dislike gamification.
- Users with no diagnosis.
- Users with low vision/color blindness; blind/TalkBack; Switch Access; keyboard; motor differences; cognitive differences; reduced motion; sound/haptic preferences.
- Not only children; no clinical-only sample; no requirement to reveal diagnosis.
- Non-speaking/autistic users where appropriate; alternative input; no requirement to speak.
- No requirement to participate. Paying participants ethically is a research practice, not an app feature.

### Methods

- Co-design workshops with neurodivergent users; participatory design.
- Usability testing on Android device; task scenarios; think-aloud optional.
- Accessibility testing: TalkBack; Switch Access; keyboard; Voice Access; font scaling; contrast; dark mode; reduced motion; no flash; no sound; no haptic; no timeout; no shame; no clutter.
- Compare slightly gamified vs calm no-reward version; test reward system on/off.
- Measure task capture time; start; small step; completion; return; self-reported overwhelm; notification burden; time spent in app vs tasks completed. Do not optimize time-in-app.
- Qualitative questions about stimming/focused interests/sensory preferences; no requirement; no shame.
- Test no-shame copy; no streak loss; no punishment; no social; no clinical.
- Test reduced motion; no flashing; no sound; no haptic; no overstimulation; no clutter.
- Test privacy; no data; no ads; no tracking; no diagnosis; no sharing.
- Test reward no addictiveness; no random; no loss; no social; no monetary; no shame; no clinical; no noise; no novelty; no time-in-app; no notification.
- No claim based on small test; no clinical; no requirement.

### Research questions

- Does light gamification improve task start/completion without shame/addiction? Need test.
- Which reward types help ADHD vs autism vs AUDHD vs no-gamification users? Need test.
- Are immediate rewards helpful but not overwhelming? Need test.
- Is no-streak-loss sufficient? Need test.
- Does one-thing-at-a-time reduce overwhelm? Need test.
- Does task breakdown help? Need test.
- Does visible time help? Need test.
- Do routines help ADHD/autism without rigidity? Need test.
- Does sensory/quiet mode help? Need test.
- Does no notification spam help? Need test.
- Does no shame reduce abandonment? Need test.
- Does accessibility/sensory support increase retention? Need test.
- Does optional reward-off preserve task tracking? Need test.
- Does app avoid harmful stimming suppression? Need test.
- Does app avoid forced novelty/routine conflicts? Need test.
- Does the **Quiet Wayfinder Timetable** palette (Warm Stone, Wayfinder Pine, Timetable Ochre) and Calm Mode feel supportive across sensory-sensitive and novelty-seeking AUDHD testers? Need test.
- Does the **Proportional Time-Strip** make duration concrete without inducing countdown anxiety? Need test.
- Is **Atkinson Hyperlegible Next** preferred over system **Roboto** across `1.0x`–`2.0x` Android font scales? Need test.

## Technical validation

- Android version; Compose; Material; local persistence; offline; backup; sync; notifications; permissions; privacy; encryption; RTL; i18n; accessibility; performance. No claim until tested.
- WCAG 2.2 AA; Android scanner; TalkBack; Switch Access; keyboard; Voice Access; contrast; font; reduced motion; no flash; no sound; no haptic; no timeout; no shame; no clutter. No conformance/certification claim until tested.

## Clinical / ethics review

- Not medical; no clinical; no diagnosis; no treatment; no medication; no claim; no advice; no therapy; no professional substitute; no crisis service replacement.
- If targeting therapy/school/work/minors/caregivers/medical, need professional review; not MVP.
- No claims; no shame; no punitive; no addictive; no social; no hidden; no requirement.

## Next steps

1. ~~Choose app name/placeholder.~~ Provisional MVP name **Waymark** chosen (`app_name` updated in `strings.xml`); verify trademark/Google Play availability before public launch.
2. ~~Define MVP baseline & implement native Android MVP.~~ Core Android MVP implemented (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`, Compose BOM `2026.09.00` / Material 3, ViewModel-backed controller, `LocalJsonAppStore`, decoupled `RewardEngine`, Quiet Wayfinder theme, 7 screens, opt-in silent `AlarmManager.setWindow` reminders, and passing JUnit unit tests).
3. ~~Build headless visual & promotion screenshot renderer.~~ Implemented in `tools/render_screenshots.sh` + `WaymarkScreenshotRendererTest.kt` (Robolectric Native Graphics + Compose UI Test, rendering 18 promo & verification PNGs including Light/Dark/High-Contrast/Calm, 1.5x/2.0x font scale, RTL, bottom sheets, and tablet NavigationRail, plus automated shame-copy and touch-target checks). Follow up with emulator/physical-device verification and refresh `DESIGN.md` from seed mode to scan mode.
4. Write the plain-language privacy policy and honest Accessibility Statement / test plan.
5. Run the 12-item accessibility testing matrix (TalkBack, Switch Access, keyboard, Voice Access, 200% font scale, contrast, Remove Animations, RTL, Accessibility Scanner, Compose UI/semantics tests).
6. Co-design and validate wording/copy, reward system (Light vs Minimal vs Off), Proportional Time-Strip, and sensory settings with neurodivergent users before making public claims or expanding post-MVP scope.
