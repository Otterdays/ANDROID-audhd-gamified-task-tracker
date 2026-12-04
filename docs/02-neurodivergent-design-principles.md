# Neurodivergent design principles

This app is for people with ADHD, autism, both (AUDHD), sensory sensitivities, executive-function variability, and neurotypical users. Design principles are informed by official sources and peer-reviewed research; see [research sources](01-research-sources.md). They are design heuristics, not clinical requirements.

## 1. Task completion first; game second

The app's primary job is to help users capture, understand, start, do, and finish tasks. Gamification should support that, not distract from it. If a reward is more interesting than the task, it has failed.

## 2. Reduce cognitive load

People with ADHD/autism can have working-memory, attention, planning, and language-processing challenges. Reduce load by:

- one clear next action;
- short text;
- no clutter;
- no unnecessary choices;
- no setup gate;
- no hidden menus;
- no forced tutorials;
- no remembered gestures;
- no requirement to categorize tasks before saving;
- no need to set priorities/durations/rewards for every task;
- no duplicate steps;
- no forced jumping between apps;
- stable labels and layout;
- progressive disclosure.

ADHD symptoms vary; not every user has every challenge. NIMH lists inattention, hyperactivity, impulsivity, organization, time management, working memory, task initiation/completion; autism sources list communication, routine, sensory, transition needs. Do not overfit.

## 3. Make the next action obvious

Large vague tasks cause avoidance. Provide:

- "Next step" field;
- optional breakdown into 3-7 tiny steps where appropriate; no hard requirement;
- "Start small" / "first 2-minute step";
- one-thing-at-a-time view;
- clear button labels ("Done", "Not today", "Add smaller step");
- no ambiguous icons without labels;
- no hidden gestures;
- no required precise time estimates.

Research says task breakdown supports executive function; NIMH says break large tasks into smaller manageable steps. Do not require users to become project managers.

## 4. Support task initiation

Task initiation is a common difficulty. Reduce barriers:

- quick capture;
- reminders at point of performance;
- "start now" button;
- optional timer;
- "I'm stuck" help: break down, shrink, defer, delete, add plan B;
- optional body-doubling-like mode? Only if no social requirement. Not MVP.
- no need to explain why a task wasn't started;
- no shame.

NIMH says Barkley-style point-of-performance supports; research says if-then plans and breakdown have evidence. Do not claim app-specific proof.

## 5. Make time visible and concrete

ADHD time perception differences and time blindness are common; autistic users can need precise schedules. Use:

- clock times ("ends 2:04 PM", "done around 3:45 PM");
- estimated duration;
- time blocks;
- visible countdown;
- optional calendar;
- "how much time do you have?";
- simple time adjustments;
- no vague "soon";
- no hidden auto-rollover without clear message;
- no automatic task completion.

Research notes atypical time perception, need clear duration/available time, visual time strips, real-time visual timer, notifications before end, estimated pace. Not all users want timers; make optional.

## 6. Support variable energy and capacity

ADHD and autism can involve variable energy, sensory load, emotional regulation, sleep, focus, and capacity. Support:

- optional daily energy check-in: Low / OK / Good;
- small-day mode;
- one-thing view;
- task size adjustment;
- "not today" no penalty;
- reschedule without guilt;
- rest day;
- optional pause;
- no assumptions about current state;
- no pressure to catch up.

Autistic sources note sensory triggers can be worse when tired, stressed, masking, not eating, or not resting. ADHD symptoms vary. No claim app measures capacity.

## 7. Be predictable, but allow routine and novelty

Autism sources emphasize order, predictability, routines, preparation, no sudden changes, plan B/plan C. ADHD can involve novelty-seeking. Do not assume which side a user needs.

Design:

- stable navigation and controls;
- same icons/labels for same actions;
- no surprise layout changes;
- no auto-rotate layout changes;
- no sudden popups;
- no auto-play;
- clear confirmation before destructive changes;
- undo;
- routine templates;
- repeat tasks;
- plan B/plan C optional;
- optional user-requested customization;
- optional new light rewards, not forced novelty;
- no random surprise rewards;
- no changing reward rules.

## 8. Communication clarity

Autistic and ADHD users may need literal, concise, precise wording. Use:

- plain language;
- short sentences;
- concrete verbs;
- no idioms/sarcasm;
- no pressure language;
- no shame;
- no "just" or "simply" implying ease;
- no "you failed";
- no "overdue" as shame; use "not done yet" or "scheduled time passed";
- no "missed streak";
- no red walls;
- no all-caps;
- accessible labels matching visible labels;
- clear error messages with correction;
- consistent terminology.

## 9. No shame, no punishment

ADHD/autism sources note emotional-regulation challenges, anxiety, and distress; shame-punitive design can worsen app abandonment and discomfort. Design:

- no punishing streak loss;
- no negative rewards;
- no lost progress;
- no guilt notifications;
- no public failure;
- no social comparison;
- no red overdue tasks;
- no auto-delete;
- no shame for not completing;
- no required "reason" for missing;
- reward effort and returning;
- reward rest;
- easy reset;
- "Not today" / "Fresh start" / "Reschedule" / "Pause";
- no notification on missed day;
- no pressure language.

## 10. Reward effort, not only outcome

ADHD research suggests altered reward sensitivity and delay aversion in some people; autism research warns not to pathologize natural behavior. Design rewards to:

- reward starting, not just finishing;
- reward breaking down tasks;
- reward tiny steps;
- reward adjusting plans;
- reward taking a break;
- reward returning after a gap;
- reward honest tracking;
- reward chosen customization;
- not require a specific outcome;
- not punish missed tasks;
- not pressure social sharing;
- not require performance.

Do not claim reward schedules prove effectiveness.

## 11. Sensory-friendly by default

Autistic sources say sensory sensitivity can vary by sense, situation, time, stress; hyper/hypo/mixed; harmless stimming supports regulation; safe space; no known triggers. ADHD sources note distraction risk. Design:

- no flashing;
- no autoplay;
- no loud sounds;
- sounds optional;
- haptics optional;
- no forced animation;
- reduced motion;
- quiet mode;
- simple layout;
- no crowding;
- no sudden popups;
- no sensory-only instructions;
- user-controlled theme/contrast;
- no requirement to "stim" or not stim;
- no punishing repetitive behavior.

Android requires no flashing >3/sec; app should be stricter.

## 12. Support stimming and focused interests

Autistic people may stim to regulate or express emotion; harmless stimming shouldn't be stopped. Autistic people may have intense interests. Design:

- app doesn't block stimming;
- no "stay still" requirement;
- no forced stillness;
- no full-screen celebration that can't be skipped;
- no social pressure around stimming;
- no need to hide stimming;
- no app usage requirement tied to special interest;
- optional customization/themes;
- no forced novelty;
- no sharing of interests;
- no requirement to explain.

Do not claim stimming is always harmless; harmful self-injurious stimming needs professional support. App not therapy.

## 13. Accessibility is not optional

Target WCAG 2.2 AA and Android accessibility. See [accessibility doc](04-accessibility-and-sensory-design.md). No accessibility setting should be buried; no requirement to choose diagnosis; no sensory settings requiring fine motor control; settings persistent; clear reset.

## 14. User control and reversibility

Every default should be changeable. Destructive actions confirm; undo where possible; no hidden data changes; no forced social; no forced sharing; no ads; no monetary rewards; no notifications without opt-in; no tracking without consent. See [safety/privacy](07-safety-privacy-ethics.md).

## 15. Privacy and dignity

Do not require diagnosis. Do not label users. Do not sell data. Do not infer medical condition. Minimize data. Local-first if possible. Transparent storage. Export/delete. No clinical claims.

## 16. Co-design and evidence humility

Design docs are hypotheses. Need user research with neurodivergent users, including AUDHD, sensory-sensitive, non-speaking/autistic users where appropriate, users with low vision, motor differences, and users who don't want gamification. See [open questions](08-open-questions-and-validation.md). WHO says interventions should be designed/delivered with participation of people living with conditions. National Autistic Society says autistic person should be central to decision-making.

## Applying ADHD-specific principles

ADHD is not just "can't focus". It includes inattention, hyperactivity, impulsivity, organization, time management, working memory, task initiation/completion, variable symptom severity, co-occurring conditions. Support:

- externalizing memory;
- reducing choices;
- making time visible;
- breaking tasks;
- immediate feedback;
- novelty optional;
- no shame;
- no punitive streaks;
- no addictive rewards;
- no overwhelming notifications;
- support rest/breaks;
- support hyperfocus? Avoid blocking; no app addiction; no required completion;
- support impulsivity with undo/confirm;
- support emotional regulation with kind wording;
- no medication advice.

## Applying autism-specific principles

Autism is not just "needs routine". It includes social communication differences, restricted/repetitive behaviors/interests, sensory differences, transitions, predictability, strengths. Support:

- predictable layout;
- preparation for changes;
- no surprise;
- plan B/plan C;
- no forced social;
- no forced novelty;
- no shaming repetitive behavior;
- no shaming stimming;
- no masking requirement;
- clear literal language;
- sensory settings;
- optional routines;
- no hidden changes;
- no forced eye contact/face requirements;
- no child-only assumptions.

## Applying AUDHD combined principles

Do not treat AUDHD as simply "ADHD + autism" in every user. Combined profile can create tension: need for structure vs need for novelty; routine vs change; sensory sensitivity vs sensory seeking; low energy vs restlessness; focused interests vs executive difficulty. Design should:

- provide structure **and** flexibility;
- predictability **and** optional novelty;
- routines **and** easy change;
- sensory reduction **and** optional sensory control;
- calm mode **and** user-chosen stimulation;
- immediate rewards **and** no addictive pressure;
- novelty **and** no surprise;
- simplicity **and** customization;
- no shame **and** clear feedback.

Evidence for combined AUDHD app design is limited; validate.
