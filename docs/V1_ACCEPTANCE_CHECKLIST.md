# V1 acceptance and release checklist

This checklist is the release gate for ChatGPT Unlimited Patches V1. A checked item requires evidence; a source file or successful compilation alone is not sufficient.

## Repository and build

- [x] Public repository and development branch established.
- [x] Morphe build workflow configured.
- [x] APK/APKM/APKS/XAPK inventory tooling and tests added.
- [x] DEX structure inventory tooling and tests added.
- [x] Kotlin/Morphe build and Kotlin unit-test task completed successfully on commit `4bd9315f859063cf198e417dfdc24c06d16dbc49` (CI run 47879907740).
- [x] Python APK/DEX tooling tests passed on the same commit (CI run 47879919835).
- [x] MPP artifact generated and uploaded: [CI artifact](https://github.com/hollowboyk/ChatGPT-Unlimited-Patches/actions/runs/47879907740/artifacts/16087332016), 192,287 bytes, SHA-256 `f624f914de2e6f38c716a992e93c4454cf20156d7bcac719dd265f4e3d55f192`.
- [ ] MPP artifact opened and inspected in the supported Morphe Manager/Desktop version.
- [ ] Release notes and checksums published for the final V1 artifact.

## Local productivity foundation

- [x] Prompt catalog, categories, search, and stable identifiers.
- [x] Required placeholder discovery and validation.
- [x] Custom prompt CRUD and favorites.
- [x] Versioned prompt snapshot codec and validation.
- [x] File-backed prompt snapshot store with size limits and rollback behavior.
- [x] User-authored memory notes, versioned snapshot codec, storage abstraction, and file-backed persistence.
- [x] Bounded Agent plan, checklist rendering, versioned snapshot codec, and persistence abstraction.
- [ ] Android integration supplies app-private storage locations.
- [ ] On-device persistence and restore verified after force-stop/restart.

## Module acceptance gates

Every module must have a documented scope, real implementation, tests, a Morphe patch entry point where applicable, and target-app evidence before it can be called complete.

- [x] Unlimited Research: structured local brief builder and prompt rendering.
- [ ] Unlimited Research: authorized search integration and target-app validation.
- [x] Unlimited Images: structured image prompt builder and aspect-ratio validation.
- [ ] Unlimited Images: image service integration and device validation.
- [x] Unlimited Voice: local transcript normalization and input bounds.
- [ ] Unlimited Voice: audio/transcription integration and device validation.
- [x] Unlimited Code: validated language-aware code task prompt builder.
- [ ] Unlimited Code: ChatGPT workflow integration and target-app validation.
- [x] Unlimited Files: user-selected file type, size, and display-name policy.
- [ ] Unlimited Files: Android picker/content resolver and upload integration.
- [x] Unlimited Memory: local user-authored notes, CRUD, tags, search, snapshots, and file persistence.
- [ ] Unlimited Memory: Android UI and any authorized ChatGPT memory integration.
- [x] Unlimited Agent: bounded plan, checklist, snapshot codec, and persistence abstraction.
- [ ] Unlimited Agent: permission-scoped tool execution and UI integration.
- [x] Unlimited GPTs: local directory, search, favorites, and URL validation.
- [ ] Unlimited GPTs: authorized discovery and ChatGPT UI integration.
- [x] Unlimited Model Switcher: selector restricted to supplied enabled model options.
- [ ] Unlimited Model Switcher: client-visible model discovery and target-app integration.
- [x] Unlimited Prompt: local template catalog, search, placeholder validation, custom library, favorites, snapshots, and file-backed persistence.
- [ ] Unlimited Prompt: Android storage adapter, Morphe entry point, and on-device integration.
- [x] Unlimited Translator: language validation and bounded lossless text chunking.
- [ ] Unlimited Translator: authorized translation provider and target-app integration.
- [x] Unlimited PDF: bounded PDF header/end-marker preflight.
- [ ] Unlimited PDF: actual PDF parsing and ChatGPT attachment integration.
- [x] Unlimited Web: safe HTTP/HTTPS source organizer.
- [ ] Unlimited Web: authorized browsing/search integration.
- [x] Unlimited Backup: local versioned archive codec, integrity validation, path allowlisting, size limits, and file-backed storage.
- [ ] Unlimited Backup: Android export picker, restore integration, and on-device validation.

## Target app and device validation

- [ ] Exact target APKM/APK obtained from an authorized source.
- [ ] Package, version name/code, ABI, certificate metadata, and SHA-256 recorded for the exact target binary.
- [ ] DEX and resources inspected; no guessed class or method names.
- [ ] Evidence-backed fingerprints established for each patch point.
- [ ] Clean input artifact patched successfully.
- [ ] Patched package installs and launches on a test device.
- [ ] Sign-in, chat, file selection, and core app flows regression-tested as relevant.
- [ ] Each implemented module behavior tested on the target version.
- [ ] Failure/rollback path documented.

## Security, privacy, and claims

- [x] Project scope explicitly excludes entitlement, quota, authentication, and server-control bypasses.
- [x] No credential extraction or hidden data collection is permitted.
- [x] Backup formats only serialize explicitly supplied user-owned data; they do not scan private app storage.
- [ ] Every export is explicit and limited to user-accessible data.
- [ ] Privacy behavior and permissions documented for every module.
- [x] README and module documentation avoid claiming that paid access or server limits are unlocked.

## Release decision

V1 is ready only when all applicable implementation, build, compatibility, installation, regression, and privacy gates are satisfied. Items that depend on unavailable account entitlements or service-side capabilities must be documented as limitations, not represented as unlocked features. The current CI artifact is a development build, not a final verified V1 release.
