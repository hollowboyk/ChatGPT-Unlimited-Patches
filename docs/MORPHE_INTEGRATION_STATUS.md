# Morphe integration status

## Verified toolchain contract

This repository follows the official Morphe Patches template conventions:

- Patch entry points are declared with Morphe's `patch(...)` API.
- APK modifications execute inside `execute { ... }`.
- Bytecode edits use verified fingerprints and instruction extensions.
- The template build task is `./gradlew --no-daemon buildAndroid`.
- The generated `.mpp` bundle is intended to be tested with Morphe Desktop before distribution.

Reference material:
- [Official Morphe patches template](https://github.com/MorpheApp/morphe-patches-template)
- [Morphe Patcher introduction](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/1_patcher_intro.md)
- [Morphe patches introduction](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_patches_intro.md)
- [Morphe advanced APIs](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/4_apis.md)

## Important API distinction

Morphe's `resourceFile(...)` and `document(...)` APIs operate on files inside the APK being patched. They are not runtime APIs for an installed app to persist user data after installation.

The public template and API documentation inspected for this milestone do not establish a supported runtime app-private storage API for patch extension code. Therefore this repository does not invent a file path, Android context lookup, preference provider, or storage lifecycle.

## Current integration boundary

The Unlimited Prompt core now exposes:
- `PromptSnapshotStore`: a platform-neutral read/write contract.
- `PromptLibraryPersistence`: coordinates snapshot encoding and validated restoration.
- Unit tests using an in-memory test store.

A future host-specific adapter must:
1. Use app-private storage belonging to the installed target app, not the patcher's build workspace.
2. Obtain Android context/storage access through a documented, supported integration point.
3. Avoid external storage and broad permissions.
4. Keep prompt data local and out of logs/analytics.
5. Handle missing, corrupt, and older snapshot versions without destroying current data.
6. Be tested on an installed patched build, including upgrade and uninstall behavior.

## Why no ChatGPT patch entry point exists yet

A real patch needs a fingerprint tied to an actual method or resource in the exact target APK. The project has target APK metadata and an analysis workflow, but no validated fingerprint for a prompt UI insertion point. Adding a speculative fingerprint or placeholder patch would create a false impression of compatibility and may fail during patching.

The next app-specific milestone is APK reconnaissance followed by selection and validation of one narrow, reversible prompt integration point. No paid-feature, quota, authentication, or entitlement bypass is in scope.
