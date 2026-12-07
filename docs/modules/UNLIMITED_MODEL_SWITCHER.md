# Unlimited Model Switcher

## Current local foundation

- Selection helper exposes only enabled model options explicitly supplied by the installed client/account.
- Disabled, blank, and duplicate identifiers are filtered.
- A versioned preference snapshot stores the user's selected model identifier.
- File-backed preference storage uses a bounded file, temporary replacement, backup rollback, and sync.
- Restore checks the saved identifier against the current account-provided catalog. If the model is no longer visible or enabled, restoration returns no selection.
- Unit tests cover catalog filtering, codec validation, persistence, file storage, and revoked/removed options.

## Boundaries

This module remembers a user preference; it does not discover hidden models, bypass subscriptions, or grant access to models unavailable to the account. The server and installed client remain authoritative for model availability.

## Remaining for V1

- Android UI and lifecycle integration.
- A verified, supported model-picker integration point in the target app.
- Morphe patch integration based on verified target APK fingerprints.
- Device-level testing with accounts that expose different model sets.
