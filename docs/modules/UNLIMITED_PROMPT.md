# Unlimited Prompt

## Implemented local foundation

- Built-in Portuguese prompt catalog with stable IDs and categories.
- Search and category filtering.
- Placeholder discovery, required-field validation, and safe rendering.
- User-created templates, editing, deletion, and favorites.
- Versioned snapshot encoding/decoding with validation.
- Platform-neutral persistence coordinator.
- File-backed snapshot store with UTF-8 handling, size limits, temporary writes, and rollback protection.
- Unit tests for catalog behavior, validation, snapshot round trips, persistence, and file storage.

## Storage integration contract

The file-backed store accepts a destination supplied by its caller. An Android integration must pass an app-private file path (for example, a file below Context.filesDir). The store does not select shared storage, request permissions, access ChatGPT's private database, or upload prompt content.

## Not yet complete

- No ChatGPT UI integration or Morphe patch entry point is connected to this library.
- No on-device test against a documented ChatGPT Android version has been completed.
- The module must remain IN_DEVELOPMENT until the user interface, patch integration, and target-device behavior are verified.
