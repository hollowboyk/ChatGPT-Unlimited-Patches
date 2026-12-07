# Implementation architecture

## Purpose

Define a maintainable architecture for the 14 planned modules before writing ChatGPT-specific bytecode hooks. This is a design document, not a claim that any module is implemented.

## Repository layers

### 1. Patch entry points

Each independently selectable user feature should have its own Morphe patch entry point and stable patch identifier. Keep patch names, descriptions, options, and compatibility declarations explicit.

### 2. Shared core

Shared code may contain:
- Stable module identifiers and status metadata.
- Version and package compatibility declarations.
- Safe option parsing and validation.
- Small utilities that do not depend on guessed ChatGPT internals.

The shared core must not contain authentication extraction, subscription manipulation, quota manipulation, or hidden data collection.

### 3. App-specific integration

Any integration with ChatGPT internals must be isolated behind a narrow adapter for the exact app version. Do not reference a ChatGPT class or method until it has been observed in the target APK and recorded with evidence.

Prefer the least invasive patch type:
- Bytecode patch only when a verified method-level change is required.
- Raw resource patch for files that do not need Android resource decoding.
- Resource patch only when decoded Android resources must change.

### 4. Local utilities and privacy

Features such as prompt templates, translation text preparation, PDF organization, and user-triggered exports should prefer local processing where practical. Every export must be explicit, user initiated, and limited to information the user can legitimately access.

## Module grouping

| Group | Modules | Design approach |
|---|---|---|
| Local productivity | Prompt, Translator, PDF, Backup | Build local helpers first; avoid private app storage and credential access. |
| Client workflow | Research, Images, Voice, Code, Files, Agent, GPTs, Web | Improve organization and accessibility around capabilities already exposed to the account. |
| Account-visible selection | Model Switcher | Reflect only models the client and service make available to the signed-in account. |
| User data controls | Memory, Backup | Explicit user control, clear scope, no hidden extraction. |

## Implementation order

1. **Foundation:** verify the Morphe template build and document toolchain versions.
2. **Low-risk local utility:** implement a prompt-template helper that does not hook ChatGPT internals.
3. **APK reconnaissance:** inspect the exact target bundle and record manifest, certificate, DEX inventory, and hashes.
4. **First app integration:** choose one narrowly scoped, reversible UI/workflow enhancement based on a verified fingerprint.
5. **Test and release:** build the MPP, validate fingerprints, patch a clean copy, install, launch, and run regression checks.
6. **Expand incrementally:** implement and test one module at a time; do not mark the entire catalog complete when only one module works.

## Compatibility and testing rules

- Pin the Morphe plugin/patcher versions used by the build.
- Record the target package, version name/code, supported range, and artifact hashes.
- Validate that each fingerprint matches exactly one intended method.
- Test on a clean, unmodified input APK and preserve the original.
- Verify APK signature, installation, first launch, core chat flow, and the feature being changed.
- Keep a rollback path and document known limitations.
- A successful Kotlin compilation is not proof that a patch works on-device.

## Security boundaries

This project is an independent client customization project. It must not:
- Unlock paid plans, restricted models, GPTs, or service-side features.
- Bypass authentication, subscription checks, usage quotas, or server-side access controls.
- Extract or transmit passwords, session cookies, bearer tokens, or private app databases.
- Claim to provide unlimited generations, voice, research, or agent runs when those limits are controlled by the service.

## Current state

The module catalog, roadmap, local prompt catalog/library, versioned snapshot codec, platform-neutral persistence boundary, file-backed snapshot store, a bounded ZIP backup archive codec with SHA-256 validation, translation request validation and Unicode-safe chunking, structured research/code prompt builders, user-selected file import validation, bounded PDF preflight checks, image prompt preparation, voice transcript normalization, local user-authored memory notes, agent plan rendering, accessible GPT directory organization, account-visible model selection, safe web source organization, and automated tests exist. The file-backed store accepts a caller-supplied destination and must be given an app-private path by a future Android integration. Morphe patch conventions and the distinction between APK-build-time resource APIs and installed-app runtime storage have been documented in [MORPHE_INTEGRATION_STATUS.md](MORPHE_INTEGRATION_STATUS.md). No Android UI/storage adapter, ChatGPT-specific patch entry point, or verified APK fingerprint has been implemented yet.
