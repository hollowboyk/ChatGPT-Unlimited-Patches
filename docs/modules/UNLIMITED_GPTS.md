# Unlimited GPTs

## Current local foundation

- Local directory for GPT entries supplied by the user or an authorized source.
- Search, favorites, removal, and HTTPS source URL validation.
- Versioned snapshot codec for directory entries and favorites.
- Validated, atomic in-memory restore: malformed snapshots do not partially replace the current directory.
- File-backed persistence with UTF-8 support, an 8 MiB limit, temporary-file replacement, rollback backup, and sync before replacement.
- Unit tests cover search/favorites, URL rejection, Unicode round-trip, invalid versions, duplicate IDs, unknown favorites, atomic restore, and file persistence.

## Boundaries

This module does not enumerate private GPTs, unlock restricted GPTs, or bypass account permissions. Entries must be supplied by the user or an authorized source. The file store only writes to the destination supplied by its caller; a future Android adapter must choose app-private storage or a user-authorized document destination.

## Remaining for V1

- Android UI and lifecycle integration.
- Android storage adapter / document picker.
- A verified Morphe integration point in the target ChatGPT APK.
- Device-level tests in the target app environment.
