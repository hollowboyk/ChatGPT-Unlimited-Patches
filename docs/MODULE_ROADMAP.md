# Module roadmap

This document defines the intended scope of the 14 planned modules. A roadmap entry is not a claim of working functionality.

## Shared rules

- Never bypass subscriptions, quotas, model entitlements, authentication, or server-side access controls.
- Never extract, log, transmit, or expose session cookies, bearer tokens, passwords, or other secrets.
- Prefer local processing when it can provide the feature safely.
- Any network integration must use an authorized API or an existing user-authorized capability.
- Every module must document supported ChatGPT Android versions, Morphe compatibility, privacy behavior, and test evidence.
- A module is not considered complete until it is built and tested against a documented app version.

## Modules

| ID | Module | Initial scope | Important boundary |
|---|---|---|---|
| unlimited-research | Unlimited Research | Organize research workflows and prompts. | Cannot remove server-side research limits. |
| unlimited-images | Unlimited Images | Improve image prompt/workflow organization. | Cannot grant extra image generations. |
| unlimited-voice | Unlimited Voice | Voice workflow and accessibility helpers. | Cannot unlock unavailable voice tiers. |
| unlimited-code | Unlimited Code | Code prompt templates and formatting helpers. | Cannot grant paid model access. |
| unlimited-files | Unlimited Files | Local file workflow helpers. | Must respect Android and app file permissions. |
| unlimited-memory | Unlimited Memory | User-controlled organization/export helpers. | Cannot read private server memory without authorization. |
| unlimited-agent | Unlimited Agent | Organize supported agent workflows. | Cannot bypass tool or account permissions. |
| unlimited-gpts | Unlimited GPTs | Discover and organize accessible GPTs. | Cannot unlock restricted GPTs. |
| unlimited-model-switcher | Unlimited Model Switcher | Display models exposed by the client/account. | Cannot enable models not authorized by the service. |
| unlimited-prompt | Unlimited Prompt | Templates, snippets, and prompt organization. | Local utility; no entitlement bypass. |
| unlimited-translator | Unlimited Translator | Translation helpers and reusable settings. | Remote translation must use authorized services. |
| unlimited-pdf | Unlimited PDF | Local PDF preparation and organization. | Must respect file access and size constraints. |
| unlimited-web | Unlimited Web | Organize supported web research workflows. | Cannot bypass browsing availability or restrictions. |
| unlimited-backup | Unlimited Backup | User-triggered export/backup of data the user can access. | No hidden extraction of credentials or private app data. |

## Current implementation notes

- **Unlimited Prompt:** local catalog, custom templates, favorites, validated snapshots, and a file-backed storage boundary exist. ChatGPT UI/Morphe integration and on-device verification are still pending.
- **Unlimited Backup:** a versioned local ZIP archive codec with SHA-256 validation, path allowlisting, and size limits exists. Android file-picker integration and restore wiring are still pending.

## Current implementation notes

- **Unlimited Prompt:** local catalog, custom templates, favorites, validated snapshots, and file-backed storage boundary exist; ChatGPT UI/Morphe integration and device verification remain pending.
- **Unlimited Backup:** versioned local ZIP archive, SHA-256 integrity checks, strict path/size validation, prompt-library export/restore, and file-backed atomic storage exist; Android file-picker and device integration remain pending.
- **Unlimited Translator:** language-tag/request validation and lossless Unicode-safe text chunking exist; no translation engine/provider or ChatGPT integration is included yet.

- **Unlimited Research:** structured local brief builder and prompt rendering exist; no search engine or app integration.
- **Unlimited Code:** language-aware task prompt builder with validation exists; no code execution runtime or app integration.
- **Unlimited Files:** user-selected file import policy validates type, size, and safe display name; no Android picker or upload integration.
- **Unlimited PDF:** bounded header/end-marker preflight exists; no PDF parser, renderer, OCR, or app integration.

- **Unlimited Images:** structured image prompt builder with supported aspect-ratio validation; no generation engine or account-limit bypass.
- **Unlimited Voice:** local transcript normalization; no audio capture or speech recognition.
- **Unlimited Memory:** local user-authored note collection with CRUD, tags, and search; no private app/server memory access.
- **Unlimited Agent:** bounded user-authored plan/checklist builder; does not execute actions.
- **Unlimited GPTs:** local directory/search/favorites for entries supplied by the user or authorized source.
- **Unlimited Model Switcher:** selector limited to enabled models supplied by the client/account.
- **Unlimited Web:** HTTP/HTTPS source organizer with credential-bearing URLs rejected; does not perform searches.

## Status model

- PLANNED: scoped but not implemented.
- IN_DEVELOPMENT: implementation is underway.
- IMPLEMENTED: code exists and builds.
- VERIFIED: behavior has been tested on a documented target version.

A module must not be marked VERIFIED based on compilation alone.