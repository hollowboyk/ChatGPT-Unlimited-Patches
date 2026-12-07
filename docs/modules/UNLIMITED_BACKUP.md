# Unlimited Backup

## Implemented local foundation

- Versioned ZIP archive format for explicitly supplied user-owned data.
- SHA-256 integrity checks for every item.
- Validation of archive schema, IDs, media types, duplicate entries, and sizes.
- ZIP path allowlisting to reject unexpected files and traversal paths.
- Bounded compressed and uncompressed data to reduce archive-bomb risk.
- Prompt-library export/restore adapter for custom templates and favorites.
- File-backed archive store with atomic replacement and recovery of the previous archive on failed replacement.
- Unit tests for round trips, malformed/oversized inputs, and prompt-library restoration.

## Integration contract

The archive codec only serializes data explicitly passed by a caller. It does not scan app storage, read ChatGPT databases, access credentials, or upload anything. A future UI must show exactly what will be exported, request an explicit user action, and write the resulting archive to a user-selected destination.

## Not yet complete

- No Android file-picker or share-sheet integration.
- No automatic backup scheduling.
- No adapters for ChatGPT app settings, files, or other modules beyond this project's prompt library.
- No Android document picker or share-sheet UI; the caller must supply a private or user-selected file destination.
- No on-device test against ChatGPT or Morphe.

The module remains IN_DEVELOPMENT until those integration and device-validation steps are complete.
