# Unlimited Research

## Current local foundation

- Structured research brief with question, context, objectives, and preferred source types.
- Input validation and bounded fields/lists.
- Prompt rendering that asks for facts, uncertainty, and interpretation to be distinguished.
- Versioned snapshot codec for all brief fields, including Unicode text.
- Persistence coordinator and file-backed storage with a 1 MiB limit, temporary-file replacement, rollback backup, and sync before replacement.
- Unit tests cover validation, prompt rendering, codec round-trip, malformed snapshots, persistence, and file storage.

## Boundaries

This module prepares a research request locally; it does not initiate web searches, Deep Research, or access private ChatGPT services. Server-side research limits remain controlled by the user's account. The file store writes only to a destination supplied by its caller; a future Android adapter must use app-private storage or a user-authorized document destination.

## Remaining for V1

- Android UI and lifecycle integration.
- A legitimate search/provider adapter or verified ChatGPT UI extension point.
- Morphe patch integration based on verified target APK fingerprints.
- Device-level testing in the target app environment.
