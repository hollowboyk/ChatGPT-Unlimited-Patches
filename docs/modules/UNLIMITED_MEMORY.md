# Unlimited Memory

## Implemented local foundation
- In-memory collection for notes explicitly created by the user.
- Add, update, delete, search, and tag operations.
- Input validation and defensive copies of tag sets.
- Versioned snapshot codec for user-created notes, including Unicode text and tags.
- Snapshot restore validates the complete payload before replacing the collection.
- File-backed persistence with an 8 MiB limit and temporary/backup-file replacement.
- Unit tests cover round-trip, malformed/duplicate data, atomic restore, file persistence, and size limits.

## Not yet complete
- The file store requires a caller-provided app-private or user-selected path; Android storage/UI wiring is not present.
- No sync or integration with ChatGPT's private/server-side memory.
- No Android UI or device verification.
