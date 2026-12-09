# Accessibility and sensory design

Target: **WCAG 2.2 Level AA** and Android accessibility best practices, plus extra sensory-friendly design for neurodivergent users. WCAG says it does not address every user need; include cognitive/sensory testing. Do not claim conformance without testing. Sources in [research sources](01-research-sources.md).

## Accessibility targets

- Support TalkBack (Android screen reader), Switch Access, Voice Access, keyboard/external input, system font scaling, dark mode, high contrast, reduced motion/remove animations, Android Accessibility Scanner, and user testing.
- Use Material Design accessible components; custom components must implement semantics.
- Use Jetpack Compose semantics in Android implementation; not part of this doc's implementation yet.

## Visual design

### Contrast

Official Android guidance:

- Text smaller than 18sp, or bold smaller than 14sp: **4.5:1** contrast with background.
- Other text: **3:1**.
- Non-text/surfaces/UI components: **3:1**.
- Android design guide says body text 4.5:1; surfaces/non-text 3:1; body min 12sp; use Material accessible color.
- WCAG 1.4.3/1.4.11.

Actions:

- Check contrast in light and dark themes; use Android Accessibility Scanner/online checker.
- Don't rely on color alone; use text, icons, shape, state, pattern.
- No neon/flashing; no low-contrast gray; no colored-only error/success.
- Support high contrast; user theme selection.
- Avoid pure black on pure white glare: the **Quiet Wayfinder Timetable** design language specifies matte Warm Stone light (`#F5F4EE`) and Deep Pine-Slate dark (`#151918`) grounds plus High-Contrast and Calm Mode overrides; see [DESIGN.md](../DESIGN.md) and [design language and UI specification](09-design-language-and-ui-spec.md). Token contrast ratios are calculated hypotheses and must still be tested on device.

### Font scaling and text

Android:

- Use **sp** for text sizes; don't set text in dp.
- Body min **12sp** per Android; prefer 14-16sp body; large touch.
- Support system font scaling; no truncation; no fixed heights; reflow.
- WCAG 1.4.4 Resize Text; 1.4.10 Reflow; 1.4.12 Text Spacing.
- Support large fonts; no overlapping; no horizontal scrolling for body; labels wrap.
- No images of text; no icons-only without text/accessibility label.
- Support readable fonts; no excessive all-caps. Planned primary UI typeface is **Atkinson Hyperlegible Next** with system **Roboto** fallback and tabular numerals (`tnum`) for times and durations; see [design language and UI specification](09-design-language-and-ui-spec.md). Validate readability across `1.0x`–`2.0x` Android font scaling.
- Let users choose app font scale in addition to system? Nice; not required.
- Support RTL and language; not necessarily MVP but don't block.

### Layout and predictability

- Stable layout; no sudden shifts; no auto-rotate relayout; no surprise dialogs.
- Consistent navigation; same order; same icons; same labels.
- Single-column simple mode optional; no crowding; whitespace.
- No flashing; no blinking; no auto-scroll; no parallax; no moving backgrounds; no autoplay.
- No more than 3 flashes/sec (WCAG 2.3.1); app should avoid flashing entirely.
- No hidden hover-only; no keyboard trap; no orientation lock unless essential (not).
- Keep focus visible; focus not obscured; focus order matches reading order.
- Don't change content on focus/input without warning (WCAG 3.2.1/3.2.2); no surprise navigation.
- Provide clear headings; section labels; progress semantics.
- No nested scrolling complexity; no fixed overlays covering focus.

## Touch, input, and motor accessibility

Android official:

- Touch targets at least **48dp x 48dp**; larger better; visual can be smaller but target not.
- Material components enforce; custom components set min size.
- No gesture-only actions; provide buttons; custom accessibility actions; no swipe-only complete/delete.
- Pointer cancellation; no accidental activation; undo.
- No dragging-only; provide alternatives.
- No motion actuation requirement; no shake-to-act.
- No tiny timing; no auto-advance; no required fast reaction.
- Switch Access; keyboard; Voice Access; TalkBack.
- No CAPTCHA requiring visual puzzle/memory; accessible auth not MVP.
- Haptic optional; not only feedback.

## Screen reader support

Android official:

- Provide `contentDescription`/semantics for each UI element; purpose/result not visual details; no redundancy; unique labels in lists; role; state; value.
- Don't describe visual-only details; no "button" suffix needed; no "image" if decorative; hide decorative elements.
- Use Role Button/Switch; expose selected/checked; progress; live regions for status; content descriptions for icons/images.
- Visible label should match accessible name; no label only color/shape.
- No TalkBack-only instructions; no gesture-only; no sound-only.
- Custom accessibility actions for gesture-only actions.
- Announce important state changes non-intrusively; no spam.
- Test TalkBack.

## Motion, sound, haptics, and sensory settings

### Reduced motion / remove animations

Android:

- `Settings.Global.ANIMATOR_DURATION_SCALE` scaling factor for Animator animations; affects start delay and duration; **0.0f ends animations immediately**; default 1.0f; apps can read, not write. Source Android `Settings.Global`.
- `ValueAnimator.areAnimatorsEnabled()` returns system-wide animators enabled; can change when animator duration scale 0 or battery saver disables; API 26+; app can show different experience. `getDurationScale()` API 33+.
- Android 9+ Remove animations; Android setting `animator_duration_scale=0`.
- WCAG 2.3.3 Animation from Interactions (AAA) but good practice; no requirement at AA. WCAG 2.2.2 Pause/Stop/Hide; no auto motion.
- App should not merely rely on OS setting; provide in-app reduced motion/quiet mode override.

Recommended:

- Disable nonessential animations when Android remove animations or app reduced motion; no reward animation; no confetti; no bounce; no shimmer; no auto transitions; no parallax; no infinite loops; no skeleton pulsing; no moving reward.
- Keep essential motion minimal; don't convey info only via motion; no flashing.
- Provide animation duration control; default reduced; no forced celebration.
- Honor `ValueAnimator.areAnimatorsEnabled()` and duration scale; test with animations disabled.

### Sound

- No autoplay; no required sound; optional completion sound; no loud sound; no alarm-like repeated reminder; no surprise noise.
- Sound and visual/haptic equivalent; visible feedback; not sound-only.
- Android Audio Control: auto audio >3s can pause/stop or volume control; app should avoid auto audio.
- Separate notification sound control; Android channels; quiet mode.

### Haptics

- Optional haptic feedback; not required; no strong vibration; no repeated vibration; no haptic-only; no haptic on every tiny event; can disable.
- Android says consider haptic feedback; accessibility not rely on it.

### Sensory settings (app-specific)

User settings should persist:

- Calm mode / quiet mode.
- Reduced motion / no animations.
- Sound off / completion sounds off / notification sounds off.
- Haptics off.
- Simple layout.
- High contrast / dark theme / light theme.
- Reward intensity off.
- Celebration off.
- Notifications off / quiet hours / max reminders.
- No flashing; no shake.
- Text size; spacing.
- No need to choose diagnosis.

**AUTISM SENSORY:** hyper-sensitive, hypo-sensitive, mixed/varying; triggers include bright/fluorescent light, crowding, patterns, unexpected noise, background noise, textures, smells, temperature. App can't control device lighting/sound environment, but can reduce its own contribution. No forced sensory exposure. No "sensory integration" therapy claims. Safe space/rest.

**ADHD:** distractibility; reduce clutter; no notification spam; no random popups; no overstimulating rewards; optional simple layout; no forced novelty; no shame.

## Novelty vs calm

AUDHD users can need both structure and novelty. Default calm/predictable; optional customization/new light rewards user-requested; no random changes. No need to choose "AUDHD mode" if user doesn't want. 

## No sensory-only instructions

Don't say "tap the red button", "the item on the right", "listen for chime", "see below", "press green". Use text + role + label; don't rely on shape/color/location/sound. WCAG 1.3.3. 

## Error handling

- Clear error; no shame; no red-only; specific fix; no hidden; no auto-clear user input; no timeout losing data; no forced re-entry; no repeated entry; no punishment.
- WCAG 3.3.1/3.3.2/3.3.3; 3.3.7 redundant entry; 2.2.1 timing adjustable; no session timeout for task data.
- No "are you sure" loops; simple undo.

## Timing

- No required fast response; no auto-advance; no time pressure for reward; no countdown shame; optional timer for task duration separate from access; no timeout on app screens; no reminder requires immediate action.
- WCAG 2.2.1/2.2.2; 2.3.1; optional Pomodoro/timer should be optional and pausable/adjustable.
- If task timer exists, not required for completion; no reward punishment for pause; no shame.

## Notifications

- Optional; no spam; no shame; no sensory-trigger sound; no full-screen; no repeated; no duplicate; no notification for missed streak/day; no "you failed"; no auto-opening; no notification sound if sounds off; Android channels; DND; quiet mode; no app usage nagging.
- No notification if no user opt-in. No ads. No clinical claims.

## Offline and reliability

- Task tracker should not require network for core tasks; no lost data; sync conflicts visible; no forced account; no clinical data. Not a specific Android guarantee; product requirement.

## Accessibility testing checklist

**Manual:**

- TalkBack; swipe/reading order; labels; roles; states; custom actions.
- Switch Access; keyboard; no trap; focus visible; no hidden.
- Voice Access; visible label matches.
- Font scale max; text spacing; no truncation; reflow; landscape/portrait; small screen.
- Dark/light/high contrast; color-blind safe; not color-only.
- Remove animations; reduced motion; no flashing; no autoplay; sound off; haptics off.
- Touch target 48dp; no gesture-only; no drag-only; no tiny; no accidental; undo.
- Timeouts; no data loss; no shame; no notification spam.
- Simple layout; quiet mode; no clutter.
- Neurodivergent user testing; not only accessibility scanner.

**Automated:**

- Android Accessibility Scanner; Android lint; Compose tests; contrast checker; screenshot; UI tests; no reliance only automated. 

## Source notes

- Android official: contrast 4.5:1/3:1; 48dp; sp; TalkBack; Switch Access; custom accessibility actions; no gesture-only; haptics; remove animations.
- Android `Settings.Global.ANIMATOR_DURATION_SCALE`; `ValueAnimator.areAnimatorsEnabled`; `getDurationScale`.
- Material 3 48x48dp touch targets; roles/states.
- WCAG 2.2 W3C Recommendation; AA target; exact criteria in `docs/01-research-sources.md`.
- Autism sources: sensory hyper/hypo/mixed; no trigger exposure; safe space; no stimming suppression; no forced novelty; no sensory-only instructions.
- ADHD sources: reduce overwhelm; no shame; no streak loss; no punitive notifications; immediate feedback; no addictive mechanics.
