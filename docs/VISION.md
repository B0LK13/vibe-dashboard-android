# Product Vision — Vibe Dashboard Android

## 1. About You

**Name / background:** The Vibe Dashboard team — Android engineers with deep expertise in Kotlin, Jetpack Compose, Room, Hilt, and on-device AI.

**Expertise:** Native Android development, offline-first architecture, flow-state productivity systems, and privacy-respecting design.

## 2. Your Purpose

**Who you help:** Solo Android and full-stack developers who use AI coding assistants daily and want to understand their own coding rhythms.

**The problem they face:** Developers lose track of time, context, and progress across AI-assisted sessions. Existing tools are either too generic or employer-controlled/cloud-first.

**Desired transformation:** From scattered awareness to a clear, private, offline record of flow, mood, productivity, goals, and project health.

**Why you:** Deep Android expertise, a polished Cyber-Zen design language, and a working advanced-beta codebase already demonstrate the product.

## 3. Your Product

**Name:** Vibe Dashboard Android

**One-liner:** A private, offline-first Android dashboard for tracking AI-assisted, flow-state programming sessions.

**How it works:** Users start a session with a vibe type and optional mood tag. The app tracks elapsed time using a monotonic clock, survives process death, and lets users log blockers and build events. After the session, the app generates insights, updates goals/streaks, and surfaces trends on a dashboard. A morning brief and home-screen widget provide ambient awareness.

**Key capabilities:**
- Session tracker with pause/resume and lifecycle safety.
- Mood tagging and session notes.
- Project/objective mapping.
- Blocker and build-event logging.
- AI-generated insights and session reviews (on-device via ML Kit Gemini Nano, with cloud fallback stubs).
- Goals, streaks, and achievements.
- 90-day activity heatmap and productivity charts.
- Knowledge vault for prompts and notes.
- Data export.
- Home-screen focus widget.

**Platform:** Native Android (Kotlin + Jetpack Compose), minSdk 26, targetSdk 35.

**Differentiation:** Privacy-first, offline-first, flow-state aware, Cyber-Zen OLED design, local AI insights.

**Magic moment:** Finishing a session and immediately seeing a personalized insight that connects today's flow to weekly goals and trends.

## 4. Your Audience

**Primary user:** Solo developers and indie hackers who use AI assistants and value privacy.

**Secondary users:** Small-team Android developers looking for a personal productivity tool.

**Current alternatives:** Toggl, Clockify, GitHub activity graph, spreadsheets, nothing.

**Frustrations with alternatives:** Cloud-first privacy concerns, generic time tracking without flow context, employer-controlled data, no offline support.

## 5. Business Intent

**Revenue model:** Free and open-source MVP; future optional paid cloud sync or team features.

**90-day goal:** Ship a stable MVP release, get 50 beta installs, and collect feedback.

**6-month vision:** Refine core loop based on beta feedback; optionally launch cloud sync as a paid feature.

**Constraints:** No telemetry by default, offline-first, zero network required for core features.

**Go-to-market:** Open-source release on GitHub, posts in r/androiddev, r/SideProject, Kotlin Slack, and #buildinpublic on X.

## 6. Brand Voice

**Brand personality:** Calm, focused, precise, developer-centric, privacy-respecting.

**Tone of voice:** Direct and helpful; no corporate jargon; no hype. Use developer language when appropriate but keep UI copy accessible.

**DO:** Say "Your data stays on your device." Use clear action verbs. Celebrate small wins.

**DON'T:** Use buzzwords like "synergy" or "leverage." Don't nag. Don't imply cloud dependency.

## 7. Tech Stack

**Frontend:** Jetpack Compose (Material 3).

**Backend:** None for MVP; all data local.

**Database:** Room (SQLite) with DataStore for preferences.

**Auth:** None for MVP.

**Payments:** None for MVP.

**Supporting services:** ML Kit GenAI Prompt API for on-device insights (cloud fallback stubs present but not activated). WorkManager for scheduled tasks. Glance for home-screen widget.

## 8. Tooling

**Coding agent:** Kimi Code with Superpowers plugin.
