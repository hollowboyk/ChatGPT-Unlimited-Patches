# Unlimited Web

## Current local foundation

- HTTP/HTTPS URL validation; rejects credentials, malformed URLs, whitespace/control characters, and unsupported schemes.
- Source metadata: title, description, and tags.
- Canonical URL keys for duplicate detection, including case/default-port/fragment normalization.
- Local source catalog supports add, update, remove, search, and atomic replacement.
- Versioned snapshot codec preserves source metadata and Unicode.
- File-backed persistence with bounded storage, temporary-file replacement, backup rollback, and sync.
- Tests cover validation, canonical duplicate handling, search, updates, atomic replacement, codec validation, and persistence.

## Boundaries

This is a local source organizer. It does not perform web searches, bypass browsing availability, or access private ChatGPT services. It does not fetch URLs, so it is not a remote-content or SSRF proxy. The file store writes only to a destination supplied by its caller; Android integration must use app-private storage or a user-authorized document destination.

## Remaining for V1

- Android UI and lifecycle integration.
- A legitimate search/provider adapter or verified ChatGPT browsing extension point.
- Morphe patch integration based on verified target APK fingerprints.
- Device-level testing.
