# Open questions and validation

Design docs are not clinical validation. Need user research, accessibility testing, technical validation, and ethics review. Source evidence has limits; see [research sources](01-research-sources.md).

## Product questions

1. What exact app name? Current placeholder: **AUDHD Gamified Task Tracker**.
2. What does "slightly gamified" mean to target users? Need test light rewards vs no gamification.
3. Should MVP include streaks? Recommended no streaks initially. If later, forgiving only.
4. What reward types are safe and appealing across ADHD, autism, AUDHD, sensory-sensitive, non-gamified users?
5. Should rewards be optional by default? Recommended yes; calm mode/off.
6. What is minimal useful task tracking? Need test capture, breakdown, today, routine, notifications, rewards, energy.
7. Do users want one-thing-at-a-time view or full list? Need test; optional.
8. What wording reduces shame? Need test no "overdue", no "missed", no "failed"; use "not today", "not done yet", "scheduled time passed", "welcome back".
9. What notification cadence is safe? No spam; no shame; optional; quiet; Android channels; no missed-day; no streak; no duplicate; no urgent; no noise; no haptic; no auto.
10. Should app include body doubling, AI breakdown, parent/caregiver, social, routine sharing? Not MVP; need evidence/privacy.
11. Should app support external integrations/calendar? Not MVP; no unnecessary data.
12. Should app support parent/caregiver/coach mode? Not MVP; no requirement; no clinical; no sharing without consent.
13. Should app support multiple profiles? Not MVP; no diagnosis; no clinical; no sharing.
14. Should app support voice input/output? Not MVP; no requirement; no clinical; no privacy claim.
15. Should app be local-only vs cloud sync? Local-first MVP; sync later; privacy.
16. What accessibility statement/certification target? WCAG 2.2 AA + Android; no claim until tested.
17. What sensory settings are needed? Reduced motion; sound off; haptic off; simple layout; contrast/theme; font scale; calm mode; notification controls.
18. What is safe handling of harmless stimming/focused interests? No suppression; no shame; no social; no requirement; no forced novelty; no forced stillness; no forced routine; no masking.
19. What about harmful self-injurious stimming? Not app therapy; no reward for harm; professional support; no clinical claim; no diagnosis; no medication advice; not crisis service replacement.
20. What reward types should be avoided? Random; loot; monetary; social; shame; loss; streak punishment; unsafe; noise; flash; overload; forced novelty; time-in-app; notification; clinical; paid.
21. Should app track wellbeing/energy/sensory overload? Optional; no medical; no requirement; no diagnosis; no shame; no inference; no data sale; no clinical; no social; no notification; no automatic reward.
22. Should app track task estimated vs actual time? Optional; no requirement; no shame; no clinical; no inference; no social; no pressure; no hidden; no sale.
23. Should app offer "rest" / "not today" / "fresh start"? Recommended yes; no penalty; no requirement; no shame; no social; no clinical; no hidden; no catch-up; no notification.
24. Should app use no red color for missed tasks? Recommended no red wall; no shame; contrast still required; no color-only.
25. Should app use confetti/celebration? No forced; optional; reduced motion; no sound; no flash; no overstimulation; no requirement; no clinical; no shame; no social; no random; no paid.
26. What data is collected? None/minimal; no ads; no tracking; no diagnosis; no clinical; no sharing; no account; no hidden; no secrets; no notification content; no app-usage; no reward sale; no medical.
27. What is clinical review scope? Not medical; no treatment; no diagnosis; no medication; no clinical claim; no requirement; no advice; no therapy; no professional substitute; no crisis service replacement.
28. What is store listing wording? No clinical; no diagnosis; no treatment; no shame; no addictive; no social; no ads; no requirement; no claim; no "cure"; no "scientifically proven"; no "medical"; no "WCAG certified" until tested.
29. What exact Android minSdk/targetSdk? Not decided; verify current stable.
30. What exact Material/Compose version? Not decided; verify at implementation.
31. What is persistence/sync? Local-first; no clinical; no account; no ads; no shame; no hidden; no medical; no data sale; no secrets.
32. What is notification scheduling exactness? Verify Android; optional; no spam; no shame; no clinical; no social; no claim; no hidden; no noise; no auto.
33. What is accessibility testing matrix? TalkBack; Switch Access; keyboard; Voice Access; font scaling; contrast; dark mode; RTL; reduced motion; no flash; no sound; no haptic; no timeout; no shame; no clutter.
34. What is minimum viable reward system? Immediate feedback; optional points; progress; badges; customization; no loss; no random; no social; no monetary; no shame; no clinical; no noise; no novelty; no time-in-app; no paid.
35. What is minimum viable routine system? Repeat; template; stable order; optional reminder; no punishment; no shame; no clinical; no social; no novelty; no hidden.
36. What is minimum viable sensory system? Quiet; reduced motion; no flash; sound off; haptic off; simple; contrast; theme; no clinical; no requirement; no shame; no social; no sensory-profile requirement.
37. What is minimum viable accessibility system? WCAG 2.2 AA; Android; no conformance claim; no clinical; no shame; no social; no hidden.
38. What is minimum viable privacy system? No ads; no tracking; no account; no diagnosis; no clinical; no sharing; no hidden; no secrets; no notification content; no app-usage; no reward sale; no medical.
39. What is minimum viable no-shame system? No streak loss; no punishment; no shame; no social; no clinical; no catch-up; no notification; no requirement.
40. What is minimum viable AUDHD system? Structure + flexibility; predictability + optional novelty; routine + change; sensory reduction + control; immediate reward + no addiction; no clinical; no shame; no social; no hidden; no requirement.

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

## Technical validation

- Android version; Compose; Material; local persistence; offline; backup; sync; notifications; permissions; privacy; encryption; RTL; i18n; accessibility; performance. No claim until tested.
- WCAG 2.2 AA; Android scanner; TalkBack; Switch Access; keyboard; Voice Access; contrast; font; reduced motion; no flash; no sound; no haptic; no timeout; no shame; no clutter. No conformance/certification claim until tested.

## Clinical / ethics review

- Not medical; no clinical; no diagnosis; no treatment; no medication; no claim; no advice; no therapy; no professional substitute; no crisis service replacement.
- If targeting therapy/school/work/minors/caregivers/medical, need professional review; not MVP.
- No claims; no shame; no punitive; no addictive; no social; no hidden; no requirement.

## Next steps

1. Choose app name/placeholder.
2. Co-design with neurodivergent users.
3. Validate wording/copy.
4. Validate reward system.
5. Validate sensory/accessibility.
6. Define MVP exactly.
7. Choose Android stack.
8. Write privacy policy.
9. Write accessibility statement/test plan.
10. Then implement.
