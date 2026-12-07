# Unlimited Prompt

## First development milestone

The first milestone is a local Kotlin prompt catalog and in-memory library manager.

### Included

- 10 built-in Portuguese prompt templates.
- Categories for study, writing, programming, research, and daily tasks.
- Search by title, description, category, or prompt body.
- Stable IDs, placeholder discovery in first-appearance order, missing-value detection, and replacement using keys such as `{{topic}}`.
- In-memory favorites.
- Add, update, and delete user-created templates.
- Built-in templates are protected from deletion.
- Custom template IDs must use the `custom-` prefix.
- Export and restore of custom templates and favorites through a versioned snapshot.
- A dependency-free text codec based on Java Properties, rejecting unsupported versions, malformed fields, duplicate custom IDs, invalid custom IDs, blank required values, and duplicate/blank favorites.
- Atomic restore validation: unknown favorite references or collisions with built-in IDs are rejected without partially changing the current library.
- A platform-neutral `PromptSnapshotStore` contract and `PromptLibraryPersistence` coordinator, allowing a future app-private adapter to save and restore snapshots without coupling the core library to Android.

## Current capabilities

Use `PromptCatalog.all`, `findById`, `byCategory`, and `search` to access built-in templates. Use `PromptTemplate.placeholderKeys()` to discover the fields required by a template, `missingPlaceholderKeys(values)` to identify fields that are empty or absent, and `render(values)` to fill supplied placeholders. Use `renderIfComplete(values)` when the caller must not proceed until every required field has a non-blank value; it returns `null` until the template is complete.

Use `PromptLibrary` to combine built-in and custom templates, search the library, manage favorites, and perform custom-template CRUD operations. Call `snapshot()` to export its user data and `restoreSnapshot(snapshot)` to validate and restore it.

Use `PromptLibrarySnapshotCodec.encode(snapshot)` and `decode(text)` to convert snapshots to and from a versioned text representation. Unsupported versions and malformed data are rejected. `PromptLibraryPersistence` coordinates this codec with a `PromptSnapshotStore` implementation supplied by the host integration.

## Automated tests

The JUnit suite covers the 14-module catalog, prompt catalog IDs/search/category filtering/placeholder rendering, snapshot encode/decode round-trips, persistence-boundary save/restore, missing or invalid stored snapshots, unsupported schema versions, invalid custom entries, atomic restore rejection, successful restore, and favorite cleanup when deleting a custom prompt. The `buildAndroid` task is configured to run the unit tests before producing the patch bundle.

## Important limitation

This milestone defines the persistence boundary, but does not include a concrete disk adapter. The included test adapter stores data only in memory. A real app-private storage adapter remains pending verification of the host app's supported storage API and lifecycle.

## Not implemented yet

- No ChatGPT screen or button integration.
- No Android clipboard action or UI.
- No concrete Android app-private file adapter.
- No Morphe patch entry point.
- No APK-specific fingerprint or compatibility claim.

This module does not unlock paid features, increase quotas, or send prompt content to an external service.
