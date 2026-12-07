# Unlimited Files

## Implemented local foundation
- Validation policy for files explicitly selected by the user.
- Safe display-name normalization, media-type syntax checks, and configurable size limit.
- Local metadata catalog with add, update, remove, search, tags, notes, and bounded entry count.
- Versioned snapshot codec with schema validation and atomic catalog restore.
- File-backed snapshot store with UTF-8, size cap, temporary file, backup, and rollback behavior.
- Unit tests for catalog operations, invalid records, Unicode, snapshots, and file persistence.

## Scope and limitations
- The catalog stores metadata only; it does not copy, open, parse, or upload the selected file.
- No Android document picker, ContentResolver, persisted URI permission, or upload integration exists yet.
- A real Android adapter must enforce the byte limit while streaming because provider-reported sizes can be absent or inaccurate.
- The caller must supply an app-private or explicitly user-authorized storage destination.
- No target-device test has been performed.
