# V1 acceptance and release checklist

This checklist is the release gate for ChatGPT Unlimited Patches V1. A checked item requires evidence; a source file or successful compilation alone is not sufficient.

## Repository and build

- [x] Public repository and development branch established.
- [x] Morphe build workflow configured.
- [x] APK/APKM/APKS/XAPK inventory tooling and tests added.
- [x] DEX structure inventory tooling and tests added.
- [ ] Latest full CI run passes on the final V1 commit.
- [ ] MPP artifact downloaded and opened in the supported Morphe Manager/Desktop version.
- [ ] Release notes and checksums published for the final artifact.

## Local productivity foundation

- [x] Prompt catalog, categories, search, and stable identifiers.
- [x] Required placeholder discovery and validation.
- [x] Custom prompt CRUD and favorites.
- [x] Versioned snapshot codec and validation.
- [x] File-backed snapshot store with size limits and rollback behavior.
- [ ] Android integration supplies an app-private storage location.
- [ ] On-device persistence and restore verified after force-stop/restart.

## Module acceptance gates

Every module below must have a documented scope, real implementation, tests, a Morphe patch entry point where applicable, and target-app evidence before it can be called complete.

- [x] Unlimited Research: structured brief builder and prompt rendering implemented.
- [ ] Unlimited Research: authorized search integration and target-app validation.
- [ ] Unlimited Images.
- [ ] Unlimited Voice.
- [x] Unlimited Code: validated language-aware code task prompt builder implemented.
- [ ] Unlimited Code: ChatGPT workflow integration and target-app validation.
- [x] Unlimited Files: user-selected file type, size, and display-name policy implemented.
- [ ] Unlimited Files: Android picker/content resolver and upload integration.
- [ ] Unlimited Memory.
- [ ] Unlimited Agent.
- [ ] Unlimited GPTs.
- [ ] Unlimited Model Switcher.
- [ ] Unlimited Prompt.
- [x] Unlimited Translator: language validation and bounded lossless text chunking implemented.
- [ ] Unlimited Translator: authorized translation provider and target-app integration tested.
- [x] Unlimited PDF: bounded PDF header/end-marker preflight implemented.
- [ ] Unlimited PDF: actual PDF parsing and ChatGPT attachment integration.
- [ ] Unlimited Web.
- [x] Unlimited Backup: local versioned archive codec, integrity validation, path allowlisting, and size limits implemented.
- [ ] Unlimited Backup: Android export picker, restore integration, and on-device validation.

## Target app and device validation

- [ ] Exact target APKM/APK obtained from an authorized source.
- [ ] Package, version name/code, ABI, certificate metadata, and SHA-256 recorded.
- [ ] DEX and resources inspected; no guessed class or method names.
- [ ] Every patch fingerprint matches only the intended method.
- [ ] Clean input artifact patched successfully.
- [ ] Patched package installs and launches on a test device.
- [ ] Sign-in, chat, file selection, and core app flows regressions checked as relevant.
- [ ] Each implemented module behavior tested on the target version.
- [ ] Failure/rollback path documented.

## Security, privacy, and claims

- [x] Project scope explicitly excludes entitlement, quota, authentication, and server-control bypasses.
- [x] No credential extraction or hidden data collection is permitted.
- [x] Backup codec only serializes explicitly supplied user-owned data; it does not scan private app storage.
- [ ] Every export is explicit and limited to user-accessible data.
- [ ] Privacy behavior and permissions documented for every module.
- [ ] README and release description make no unsupported unlimited-access claims.

## Release decision

V1 is ready only when all applicable implementation, build, compatibility, installation, regression, and privacy gates are satisfied. Items that depend on unavailable account entitlements or service-side capabilities must be documented as limitations, not represented as unlocked features.
