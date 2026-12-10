# Local template storage foundation

## Scope

`LocalTemplateStore` is the first executable local foundation for the Unlimited Prompt and Unlimited Code modules. It provides file-backed create/read/update/delete operations for user-authored templates.

## API

- `list()` returns templates ordered by category and title.
- `find(id)` looks up one template.
- `save(template)` creates or replaces a template by stable ID.
- `delete(id)` removes a template and reports whether it existed.

The caller supplies an absolute file path in an app-controlled directory. The store does not discover ChatGPT's private directories and does not access credentials, cookies, session tokens, account data, or server-side memory.

## Validation and storage

- IDs are limited to letters, digits, dot, underscore, and hyphen.
- Titles, categories, and content have explicit size limits.
- Values are UTF-8 encoded and Base64-wrapped before being stored in a Java Properties file.
- Writes use a temporary file and sync before replacement.
- Corrupt individual records are skipped when reading; malformed Base64 in a record is not silently treated as valid data.

## Current limitation

This is a reusable local persistence component, not a user interface and not yet wired into a verified ChatGPT screen. It does not change subscription status, service quotas, account entitlements, or upload limits. Integration remains gated on verified client hooks and device testing.
