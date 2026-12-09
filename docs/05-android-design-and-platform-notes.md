# Android design and platform notes

Status: native Android MVP alpha implemented in `app/` (2026-12-09), paired with design notes. Do not invent API levels or features; manual device/emulator visual and accessibility testing is still required before making any conformance claims. Sources for accessibility are in [accessibility doc](04-accessibility-and-sensory-design.md) and [research sources](01-research-sources.md). For visual tokens, adaptive layout, typography, and detailed screen blueprints, see [DESIGN.md](../DESIGN.md) and [design language and UI specification](09-design-language-and-ui-spec.md).

## Platform decision

- **Native Android app** (not web/PWA).
- **Kotlin `2.5.0`** + **Jetpack Compose (`compose-bom:2026.09.00`)** + **Material 3** (`material3`, `material3-window-size-class`, `material-icons-extended`), built with Gradle `9.9.3` and AGP `9.5.3`. Compose/Material components provide accessible defaults; custom components implement explicit semantics and `customActions`.
- **Android SDK:** `minSdk = 26` (Android 8.0, native Notification Channels, adaptive icons, `ValueAnimator.areAnimatorsEnabled()`), `compileSdk = 37`, `targetSdk = 37`.
- **Offline-first local storage:** atomic local JSON persistence (`LocalJsonAppStore` via `kotlinx.serialization.json`) behind `AppStateStore`, with export (preview, clipboard copy, save to file) and full local wipe (`android:allowBackup="false"`). Room migration remains optional behind `AppStateStore` post-MVP.
- **No network requirement or permission:** `AndroidManifest.xml` declares zero network permissions and only opt-in `POST_NOTIFICATIONS` (requested at runtime only when a user enables reminders).
- No clinical data collection in MVP.

## UI architecture

Task tracking stays strictly independent of rewards:

- **Domain (`domain/model/Models.kt`):** tasks, subtasks, routines, schedules, opt-in reminders, energy check-ins, effort events, sensory settings.
- **Data (`data/LocalAppStore.kt`):** atomic local persistence behind `AppStateStore`; sync optional post-MVP; no sensitive data unnecessary.
- **Reward layer (`rewards/RewardEngine.kt`):** read-only interpreter of `EffortEvent` history (`OFF` / `MINIMAL` / `LIGHT`), deduplicated per day/entity for harmless repeated toggling, never mutates tasks.
- **Notifications (`notifications/ReminderManager.kt`):** opt-in silent-by-default reminders on `task_reminders` and `routine_reminders` channels via `AlarmManager.setWindow` (~5-minute window), respecting Rest Days, Quiet Hours, DND, and lock-screen privacy.
- **UI & State (`ui/TaskTrackerViewModel.kt`, `ui/TaskTrackerApp.kt`, `ui/screens/`):** `ViewModel`-retained `TaskTrackerController` and 7 adaptive Compose screens honoring persisted sensory/accessibility settings plus Android system settings.

## Screens (design-level)

Detailed layouts, Material 3 component mappings, Proportional Time-Strip behavior, and state blueprints for these 7 screens live in [design language and UI specification](09-design-language-and-ui-spec.md).

### Capture

- One-tap/fast capture; no required fields; no setup; no diagnosis; no category required.
- Save first; details optional; no sensory overload; no "choose reward" before saving.
- Offline; no network; no ads; no notification trigger on capture unless user-set.

### Today

- Max small task count; one-thing-at-a-time view; no red wall; no "overdue shame".
- Show time/clock; next action; subtasks; optional energy; "not today"; "reschedule"; "rest".
- No clutter; no auto-advance; no forced timer; no surprise.

### Task detail

- Clear title; next step; optional subtasks; due time/date; duration; reminders; routine; plan B; notes; no required; no shame; undo.
- No required clinical fields.

### Routine

- Simple repeat; routine template; visual schedule; stable order; plan B; optional reminder; no punishment for missed routine; no harmful routines; no forced novelty.

### Rewards / progress

- Optional; simple; no shame; no streak loss; no social; no random; no monetary; can turn off; calm mode.
- Not clinical; no diagnosis inference; no time-in-app optimization.

### Settings

- Accessibility: reduced motion, sounds, haptics, contrast, theme, font scale, simple layout, calm mode, notification controls.
- Privacy: data storage, export, delete, no ads, no tracking, no diagnosis.
- Rewards: off, intensity, novelty, streaks.
- No requirement to choose ADHD/autism/AUDHD.

### Rest / pause

- Not today; pause routine; rest day; no penalty; no notification on missed day; no catch-up wall; no shame.

## Android accessibility implementation notes

Design-time checklist; verify current APIs at implementation.

### Jetpack Compose

- Use Material 3 components; semantics; `Modifier.semantics`, `contentDescription`, `Role`, `stateDescription`, `liveRegion`, custom actions; hide decorative; merge semantics where appropriate; testing.
- Text `sp`; no fixed heights; no truncation; reflow; no hardcoded locale; RTL; font scaling.
- Touch targets `48.dp` min; `Modifier.minimumInteractiveComponentSize` or `sizeIn(minWidth=48.dp,minHeight=48.dp)`; custom clickable target; no tiny.
- Focus order; `focusable`; no keyboard trap; visible focus; no auto focus stealing.
- No gesture-only; no swipe-only; no drag-only; custom accessibility actions; no motion actuation.
- Colors contrast; no color-only; `contentColor`; check both themes; `tint`; not image-of-text.
- Reduced motion; check `ValueAnimator.areAnimatorsEnabled()`; `ValueAnimator.getDurationScale()`; Android `Settings.Global.ANIMATOR_DURATION_SCALE`; `prefers` equivalent not CSS in native; in-app toggle; no infinite animations; no flashing; no confetti; no skeleton pulse; no shimmer.
- Sound/haptic optional; no auto sound; no required vibration; no sound-only.
- Notification channels; no spam; no shame; quiet hours; user control.
- No timeouts; no auto-advance; no data loss; no repeated entry; no shame.
- No screen-reader-only instructions; no sensory-only instructions.
- No clinical/medical claims in UI.
- No ads; no social tracking; no diagnosis; no unnecessary permissions.

### Android system settings

Respect system theme/dark mode; font scale; contrast; TalkBack; Switch Access; Voice Access; keyboard; reduce/remove animations; sound; haptics; notification channels; DND; battery saver; locale/RTL; orientation. Do not override. App-specific sensory settings can add stricter behavior but not require disabling system accessibility. 

**Remove animations:** Android sets animator duration scale 0; `ValueAnimator.areAnimatorsEnabled()` false; app should not show essential info only in animation. `Settings.Global.ANIMATOR_DURATION_SCALE` can be read not written. Source Android docs; verify current API.

### Permissions and privacy

Minimize permissions. Core tasks no network/account/location/contacts/camera/microphone. Notifications require user permission on modern Android; no forced. No medical permissions. No diagnostic inference. Local data; export/delete; no data sale. Verify current Android notification permission behavior at implementation time.

### Notifications

Use notification channels; separate channels for task reminders, routine reminders, no shame/streak channels; no spam; no repeated; no auto sound; no full-screen; no missed-day notifications; no "pay" notifications; no ads. No requirement to open app. No notifications if user disabled. No clinical claims. No `POST_NOTIFICATIONS` if not using. Verify current API. 

### Offline-first

Core task tracking should work offline; no task loss; no account requirement; no cloud requirement; local persistence; sync optional later; no sensitive data; no ads. Not a claim about Android specifics beyond app design.

### Reward implementation notes

Rewards should be local; no server needed; no randomness; no monetary; no social; no clinical inference; optional; no shame; no time-in-app; no notifications; no data harvesting; no hidden tracking. Reward events can be local logs if needed; can delete. No clinical dashboards.

## Non-clinical and safety

- App not medical device; no diagnosis; no treatment; no medication; no claims; no clinical advice; no replacing professional care; no crisis service replacement.
- No requirement to share data with caregivers; no social; no public profiles.
- No requirement to reveal diagnosis.
- No requirement to "fix" sensory profile; no forced stimming reduction; no forced novelty; no forced routine; no forced social; no forced stillness.

## Android testing checklist

- Automated headless visual & semantics pass: `./tools/render_screenshots.sh` (Robolectric `4.18.1` Native Graphics + Compose UI Test renders 18 promo & verification PNGs across Light, Dark, High-Contrast, Calm Mode, `1.5x`/`2.0x` font scales, RTL, bottom sheets, and Expanded tablet `NavigationRail`, while checking non-blank output, zero banned shame copy, and `>=48dp` touch targets).
- Manual device/emulator verification still required: TalkBack; Switch Access; keyboard; Voice Access; large fonts; contrast; dark mode; RTL; reduced motion; no animations; no sound; no haptics; offline; notification off; screen sizes; landscape; no crashes; no data loss; no shame.
- Android Accessibility Scanner; Compose tests; UI tests; screenshot; contrast; semantic inspection; user testing.
- No reliance solely on automated testing.
- Test reward system separately from task completion.

## Remaining technical validation & post-MVP items

See [open questions and validation](08-open-questions-and-validation.md) for locked MVP executive decisions. Still pending before public release or deferred post-MVP: on-device/emulator visual and accessibility verification (TalkBack, Switch Access, Voice Access, 200% font scale, Accessibility Scanner, Compose UI/semantics tests), boot-reschedule receiver polish, plain-language privacy policy, honest Accessibility Statement, store listing trademark verification for **Waymark**, optional Room/DataStore swap behind `AppStateStore`, optional sync/backup encryption, widgets, and localization/i18n breadth.
