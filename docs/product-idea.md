# Product Idea — Vibe Dashboard Android

## One-liner

A private, offline-first Android dashboard for developers to track AI-assisted, flow-state programming sessions, understand their productivity patterns, and stay focused.

## Background

The project started as a vibe-coding session tracker and has evolved into a comprehensive flow-state productivity tool. It now covers session timing, mood tagging, project/objective mapping, blocker logging, build event tracking, AI-generated insights, morning briefs, a knowledge vault, goals/streaks, and a home-screen widget.

## The problem

Developers working with AI coding assistants often lose track of time, context, and progress across sessions. Existing time trackers are either too generic (Toggl, Clockify) or too project-management focused (Jira, Linear). There is no tool that combines flow-state awareness, project intelligence, and privacy-first local storage for solo developers.

## Target user

Solo Android and full-stack developers who use AI assistants daily, value privacy, and want to understand their own coding rhythms without employer-controlled tooling.

## Proposed solution

A native Kotlin/Compose Android app that:

- Tracks coding sessions with vibe type, mood, project, and objective context.
- Surfaces insights, weekly trends, and a morning brief from local session history.
- Logs blockers and build events to correlate interruptions with productivity.
- Stores everything locally (Room) with optional offline sync stubs.
- Provides a Cyber-Zen OLED UI with haptics and a home-screen focus widget.

## Why you

The codebase already demonstrates deep Android expertise (Hilt, Room, Compose, WorkManager, ML Kit, Glance) and a consistent Cyber-Zen design language. The product is built by developers for developers.

## Candidates considered

| Candidate | Unfair advantage | Pain level | Audience reachability | MVP feasibility | Differentiation |
|-----------|------------------|------------|-----------------------|-----------------|-----------------|
| Vibe Dashboard Android | 🟢 Deep Android + UX expertise | 🟢 Real daily pain for AI-assisted devs | 🟢 Open-source/community distribution | 🟢 Existing advanced beta | 🟢 Privacy-first, offline, flow-state focused |
| Cloud-synced cross-platform tracker | 🟡 Requires backend infra | 🟢 Sync is a known pain | 🟡 Harder to reach without marketing budget | 🔴 Much larger scope | 🟡 Many competitors |
| Team/enterprise analytics | 🔴 No enterprise sales channel | 🟡 Nice-to-have for managers | 🔴 Unknown reach | 🔴 Compliance-heavy | 🔴 Saturated market |

## Risky assumptions

1. Solo developers want a dedicated flow-state tracker rather than using generic tools.
2. Privacy-first offline storage is a meaningful differentiator for this audience.
3. The existing advanced-beta feature set is not too broad for an MVP release.

## Next step

Pressure-test this idea with the Idea Validator skill, then refine the product specification and roadmap.
