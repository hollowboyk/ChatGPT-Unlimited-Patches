# Local template backup

`LocalTemplateBackup` exports and reads a versioned ZIP archive containing only
the `LocalTemplate` records explicitly passed by the caller.

## API

- `export(templates, destination)` writes a ZIP backup.
- `read(backup)` validates and returns templates for the caller to restore.

The caller controls which templates are included and must decide how to merge the
returned records into `LocalTemplateStore`. This helper does not access ChatGPT
conversations, account data, credentials, session tokens, or server-side storage.

The archive is limited to 10 MiB and 2,000 records. It rejects unsupported format
versions, duplicate IDs, unexpected ZIP entries, malformed fields, and oversized
content. The module is a reusable local foundation; a UI and device-level restore
test are still required before calling it a finished backup feature.
