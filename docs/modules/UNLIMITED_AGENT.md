# Unlimited Agent

## Current local foundation

- Bounded agent-plan model with a required goal and 1–30 user-authored steps.
- Checklist rendering only; it does not execute steps or call tools.
- Versioned Properties snapshot codec with validation and Unicode-safe round trips.
- Storage interface and persistence coordinator for explicit caller-provided storage.
- JUnit coverage for round-trip, invalid versions, malformed plans, and restore behavior.

## Safety and integration boundary

The module does not run arbitrary code, access private ChatGPT state, bypass account permissions, or autonomously perform external actions. A future Android adapter must use app-private storage or a user-approved document destination. Tool execution requires separately reviewed, permission-scoped integrations and explicit user approval.

## Remaining for V1

- Android UI and lifecycle integration.
- Android storage adapter / document picker.
- Morphe integration only if a verified supported extension point exists.
- Device-level tests in the target app environment.
