# V1 acceptance and release checklist

This checklist is the release gate for ChatGPT Unlimited Patches V1. A checked item requires evidence; source code or compilation alone is not sufficient.

## Repository and build
- [x] Public repository and development branch established.
- [x] Morphe build workflow configured.
- [x] APK/APKM/APKS/XAPK and DEX inventory tooling with automated tests.
- [x] Kotlin/Morphe build and unit tests passed on commit `73f5ccb575d2dc92b8df09d700add81f8ccd8dd9` (CI run 47890364965).
- [x] Python inventory tests passed on the same commit (CI run 47890364969).
- [ ] Latest Unlimited Files changes pass Kotlin/Morphe CI.
- [ ] MPP artifact inspected in a supported Morphe Manager/Desktop version.
- [ ] Final V1 release notes and checksums published.

## Local productivity foundation
- [x] Prompt catalog, custom CRUD, favorites, placeholder validation, snapshots, and file persistence.
- [x] User-authored memory notes with CRUD, tags, search, snapshots, and file persistence.
- [x] Bounded Agent plans, checklist rendering, snapshots, and file persistence.
- [x] Research briefs with validated snapshots and file persistence.
- [x] Translation language preferences, validation, lossless Unicode-safe chunking, and persistence.
- [x] Web source organizer with validation, search, snapshots, and file persistence.
- [x] GPT directory with search/favorites, snapshots, and file persistence.
- [x] Visible-model selection persistence restricted to enabled client/account models.
- [x] Backup archive format with SHA-256 validation, path allowlisting, size limits, and file-backed storage.
- [x] Files metadata catalog with CRUD, tags, notes, search, versioned snapshots, and file-backed persistence.
- [ ] Android integration supplies app-private storage and document-picker adapters.
- [ ] On-device persistence and restore verified after force-stop/restart.

## Module acceptance gates
Every module needs a documented scope, real implementation, tests, an applicable Morphe entry point, and target-app evidence before it can be called complete.

- [x] Unlimited Research: structured local brief and persisted snapshots.
- [ ] Unlimited Research: authorized search integration and target-app validation.
- [x] Unlimited Images: structured image prompt and aspect-ratio validation.
- [ ] Unlimited Images: image service integration and device validation.
- [x] Unlimited Voice: local transcript normalization and input bounds.
- [ ] Unlimited Voice: audio/transcription integration and device validation.
- [x] Unlimited Code: validated language-aware code task prompt builder.
- [ ] Unlimited Code: ChatGPT workflow integration and target-app validation.
- [x] Unlimited Files: selected-file validation plus local metadata catalog, search, tags, notes, snapshots, and file-backed persistence.
- [ ] Unlimited Files: Android picker, ContentResolver, persisted URI permission, streaming size enforcement, and upload integration.
- [x] Unlimited Memory: local user-authored notes, CRUD, tags, search, snapshots, and file persistence.
- [ ] Unlimited Memory: Android UI and any authorized ChatGPT memory integration.
- [x] Unlimited Agent: bounded plan, checklist, snapshot codec, and persistence.
- [ ] Unlimited Agent: permission-scoped tool execution and UI integration.
- [x] Unlimited GPTs: local directory, search, favorites, snapshots, and persistence.
- [ ] Unlimited GPTs: authorized discovery and ChatGPT UI integration.
- [x] Unlimited Model Switcher: selection restricted to enabled models supplied by client/account.
- [ ] Unlimited Model Switcher: client-visible model discovery and target-app integration.
- [x] Unlimited Prompt: templates, placeholders, custom library, favorites, snapshots, and file persistence.
- [ ] Unlimited Prompt: Android storage adapter, Morphe entry point, and on-device integration.
- [x] Unlimited Translator: language validation, Unicode-safe chunking, preferences, and persistence.
- [ ] Unlimited Translator: authorized translation provider and target-app integration.
- [x] Unlimited PDF: bounded PDF header/end-marker preflight.
- [ ] Unlimited PDF: actual PDF parsing and ChatGPT attachment integration.
- [x] Unlimited Web: safe HTTP/HTTPS source organizer, snapshots, and file persistence.
- [ ] Unlimited Web: authorized browsing/search integration.
- [x] Unlimited Backup: local versioned archive codec, integrity validation, path allowlisting, size limits, and file-backed storage.
- [ ] Unlimited Backup: Android export picker, restore integration, and on-device validation.

## Target app and device validation
- [ ] Exact target APKM/APK obtained from an authorized source.
- [ ] Package, version, ABI, certificate metadata, and SHA-256 recorded for the exact target binary.
- [ ] DEX/resources inspected; no guessed class or method names.
- [ ] Evidence-backed fingerprints established for each patch point.
- [ ] Clean input artifact patched successfully.
- [ ] Patched package installs and launches on a test device.
- [ ] Sign-in, chat, file selection, and relevant core flows regression-tested.
- [ ] Each implemented module behavior tested on the target version.
- [ ] Failure/rollback path documented.

## Security, privacy, and claims
- [x] No entitlement, quota, authentication, or server-control bypasses.
- [x] No credential extraction or hidden data collection.
- [x] Backup formats serialize only explicitly supplied user-owned data.
- [ ] Every export is explicit and limited to user-accessible data.
- [ ] Privacy behavior and permissions documented for every module.
- [x] Documentation does not claim paid access or server limits are unlocked.

## Release decision
V1 is ready only when all applicable implementation, build, compatibility, installation, regression, and privacy gates are satisfied. Features dependent on unavailable entitlements or service-side capabilities must be documented as limitations. The current artifact is a development build, not a final verified V1 release.
