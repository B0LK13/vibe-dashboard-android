# Product Vision — Vibe Dashboard Android

## Vision & Mission

**Vision:** Every developer who codes with AI has a clear, private understanding of their own flow.

**Mission:** Build the definitive offline-first Android companion for tracking, understanding, and improving AI-assisted coding sessions.

**Founder's why:** Developers deserve tools that respect their privacy while helping them do better work. Existing trackers are either cloud-first and employer-controlled or too generic to capture the nuances of flow-state programming.

**Core values:**
- **Privacy by default:** User data stays on the device unless explicitly exported.
- **Offline first:** Core features work without network access.
- **Developer respect:** No dark patterns, no nagging, no hype.
- **Flow awareness:** Measure what matters for deep work, not just clock time.
- **Simplicity:** Ruthlessly cut scope until the MVP is shippable.

## User Research

**Primary persona:** Alex, a solo Android developer who uses Cursor/Claude/Copilot daily. They work from a home office, juggle multiple side projects, and want to protect focus time. They distrust employer-controlled tools and prefer open-source or privacy-first alternatives.

**Jobs to be done:**
- Quickly start a focused coding session and capture the context.
- See how much deep work happened today/this week.
- Understand which projects/objectives are getting attention.
- Identify blockers and interruptions.
- Set personal goals and maintain streaks.

**Pain points:**
- Forgetting how long they worked on what.
- Losing context between sessions.
- Not knowing if they are making progress on goals.
- Worrying about cloud tools logging sensitive project data.

**Current alternatives:**
- Toggl / Clockify — generic, cloud-first.
- GitHub activity graph — incomplete picture.
- Spreadsheets — manual, fragile.
- Nothing — most common.

**Key assumptions to validate:**
1. Solo developers want a dedicated flow-state tracker.
2. Privacy-first offline storage is a meaningful differentiator.
3. The current feature set is not too broad for an MVP.

**User journey map:**
1. Open app → see tracker.
2. Select vibe + mood → start session.
3. Code with AI → log blockers/build events if needed.
4. Stop session → review insights and streaks.
5. Later → check dashboard for trends and morning brief.

## Product Strategy

**Product principles:**
- One tap to start a session.
- Every screen provides value; no placeholders.
- Local data is source of truth.
- Insights must be actionable or not shown.

**Market differentiation:**
- Offline-first local storage.
- Flow-state and mood context.
- On-device AI insights.
- Cyber-Zen OLED design language.

**Magic moment:** Finishing a session and seeing a personalized insight that connects the session to weekly goals and trends.

**MVP definition:**
- **In scope:** tracker, journal, vault, dashboard, goals/streaks, objectives/projects, insights, morning brief, export, widget.
- **Out of scope:** WearOS release, cloud sync activation, team features, advanced AI coaching.

**Feature priority (MoSCoW):**
- **Must:** tracker, session persistence, dashboard, goals.
- **Should:** journal, vault, insights, export.
- **Could:** widget, morning brief, objectives/projects.
- **Won't:** cloud sync, team features, WearOS release.

**Core user flows:**
1. Start → pause/resume → stop session.
2. Review dashboard and insights.
3. Create and track goals.
4. Export data.

**Success metrics:**
- `./gradlew assembleRelease` succeeds.
- `./gradlew test` passes.
- 50 beta installs in 90 days.
- 50% of beta users track 5+ sessions.

**Risks:**
- Distribution without a marketing budget.
- Habit displacement from generic trackers.
- Scope creep from advanced-beta feature set.

## Brand Strategy

**Positioning statement:** For solo developers who code with AI, Vibe Dashboard is the offline-first Android tracker that captures flow, mood, and progress without sending sensitive data to the cloud.

**Brand personality:** Calm, focused, precise, developer-centric, privacy-respecting.

**Voice & tone:**
- DO: "Your data stays on your device." Use clear action verbs. Celebrate small wins.
- DON'T: Use buzzwords like "synergy" or "leverage." Don't nag. Don't imply cloud dependency.

**Messaging framework:**
- **Headline:** Track your flow. Keep your data.
- **Subhead:** The privacy-first Android dashboard for AI-assisted coding sessions.
- **Proof point:** 100% offline. On-device insights. Cyber-Zen design.

**Elevator pitches:**
- **5s:** Offline Android tracker for AI coding flow.
- **30s:** Vibe Dashboard helps solo developers track AI-assisted coding sessions, understand productivity patterns, and hit goals — all without sending data to the cloud.
- **2min:** (expand with feature list and privacy angle)

**Competitive differentiation narrative:** Generic time trackers measure hours. Vibe Dashboard measures flow, context, and progress — and keeps everything on your device.

**Visual design:** See `docs/design.md` (generated by Design System skill). Cyber-Zen OLED true-black theme with neon purple/blue/mint accents and glassmorphism.
