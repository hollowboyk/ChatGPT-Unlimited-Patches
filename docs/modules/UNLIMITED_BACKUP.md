# Unlimited Backup

## Implemented local foundation

- Versioned ZIP archive format for explicitly supplied user-owned data.
- SHA-256 integrity checks for every item.
- Validation of archive schema, IDs, media types, duplicate entries, and sizes.
- ZIP path allowlisting to reject unexpected files and traversal paths.
- Bounded compressed and uncompressed data to reduce archive-bomb risk.
- Unit tests for round trips and malformed/oversized inputs.

## Integration contract

The archive codec only serializes data explicitly passed by a caller. It does not scan app storage, read ChatGPT databases, access credentials, or upload anything. A future UI must show exactly what will be exported, request an explicit user action, and write the resulting archive to a user-selected destination.

## Not yet complete

- No Android file-picker or share-sheet integration.
- No automatic backup scheduling.
- No app-specific restore adapter.
- No on-device test against ChatGPT or Morphe.

The module remains IN_DEVELOPMENT until those integration and device-validation steps are complete.
