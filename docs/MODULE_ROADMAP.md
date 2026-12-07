# Module roadmap

This document defines the intended scope of the 14 planned modules. A roadmap entry is not a claim of working functionality.

## Shared rules
- Never bypass subscriptions, quotas, model entitlements, authentication, or server-side access controls.
- Never extract, log, transmit, or expose session cookies, bearer tokens, passwords, or other secrets.
- Prefer local processing when it can provide the feature safely.
- Network integrations must use an authorized API or an existing user-authorized capability.
- Every module must document supported ChatGPT Android versions, Morphe compatibility, privacy behavior, and test evidence.
- A module is not complete until it is built and tested against a documented app version.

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

## Implementation status

- **Unlimited Prompt:** local catalog, custom templates, favorites, placeholder validation, snapshots, and file-backed persistence. Android UI/Morphe integration and device verification remain pending.
- **Unlimited Backup:** versioned local ZIP archive, SHA-256 integrity checks, strict path/size validation, prompt-library export/restore, and file-backed storage. Android file-picker integration remains pending.
- **Unlimited Translator:** language/request validation, lossless Unicode-safe text chunking, preferences, and persistence. No translation engine/provider is included.
- **Unlimited Research:** structured local brief builder and persisted snapshots. No search engine or app integration.
- **Unlimited Code:** language-aware task prompt builder with validation. No code execution runtime or app integration.
- **Unlimited Files:** user-selected file validation, local metadata catalog, CRUD, tags, notes, search, versioned snapshots, and file-backed persistence. Android picker, ContentResolver, persisted URI permissions, streaming enforcement, and upload integration remain pending.
- **Unlimited PDF:** bounded header/end-marker preflight. No PDF parser, renderer, OCR, or app integration.
- **Unlimited Images:** structured image prompt builder with supported aspect-ratio validation. No generation engine or account-limit bypass.
- **Unlimited Voice:** local transcript normalization. No audio capture or speech recognition.
- **Unlimited Memory:** local user-authored note collection with CRUD, tags, search, snapshots, and file persistence. No private app/server memory access.
- **Unlimited Agent:** bounded user-authored plan/checklist builder with snapshot persistence. Does not execute actions.
- **Unlimited GPTs:** local directory/search/favorites for entries supplied by the user or authorized source, with snapshot persistence.
- **Unlimited Model Switcher:** selector/persistence limited to enabled models supplied by the client/account.
- **Unlimited Web:** HTTP/HTTPS source organizer with credential-bearing URLs rejected, search, snapshots, and file persistence. Does not perform web searches.

## Status model
- PLANNED: scoped but not implemented.
- IN_DEVELOPMENT: implementation is underway.
- IMPLEMENTED: code exists and builds.
- VERIFIED: behavior has been tested on a documented target version.

A module must not be marked VERIFIED based on compilation alone.
