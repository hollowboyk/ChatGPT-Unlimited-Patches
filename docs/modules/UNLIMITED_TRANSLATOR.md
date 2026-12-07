# Unlimited Translator

## Current local foundation

- Conservative BCP-47-like language-tag validation.
- Translation request validation, including non-empty text and distinct source/target tags.
- Lossless text chunking for providers with input-size limits; paragraph, sentence, and whitespace boundaries are preferred.
- UTF-16 surrogate pairs are kept intact and chunks can be reassembled exactly.
- Local preferences for source language, target language, automatic source detection, and favorite languages.
- Versioned snapshot codec with validation for preference data.
- File-backed persistence with a bounded file, temporary replacement, backup rollback, and sync.
- Unit tests cover language tags, invalid requests, chunk limits, Unicode boundaries, preference validation, codec rejection, and persistence.

## Boundaries

No translation engine or offline language model is bundled, and no external API is configured. The module prepares requests and remembers preferences; it does not translate text by itself. A future provider must be explicitly selected, authorized, privacy-documented, and tested. ChatGPT account/service limits remain authoritative.

## Remaining for V1

- Translation engine/provider adapter, ideally a user-selectable offline option where feasible.
- Android UI and lifecycle integration.
- Morphe patch integration based on verified target APK fingerprints.
- Device-level verification.
