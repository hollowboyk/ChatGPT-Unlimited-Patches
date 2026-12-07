# Target APK analysis workflow

This document defines the evidence required before implementing a ChatGPT Android patch.

## Current baseline

See [CHATGPT_ANDROID_TARGET.md](CHATGPT_ANDROID_TARGET.md) for the maintainer-supplied bundle metadata and recorded hashes. The APKM binary itself is not currently attached to the active working session, so its DEX files cannot be re-opened or independently re-verified in this step.

## Required analysis sequence

1. Obtain the exact original APKM bundle and preserve it unchanged.
2. Extract the base APK and all required configuration splits.
3. Record package name, version name/code, min/target SDK, split names, ABIs, and signing-certificate fingerprints.
4. Inspect the base APK DEX files with JADX and/or baksmali.
5. Locate candidate classes and methods only from observed bytecode; do not infer names from UI labels or guessed package paths.
6. Build Morphe fingerprints using stable method/class evidence and narrow version constraints.
7. Implement one small, reversible, user-visible patch that does not alter authentication, subscription, quota, or server-side entitlement checks.
8. Build the MPP bundle, apply it to a clean copy of the exact target APK set, install it on a test device, and record launch and regression results.

## Evidence required for each patch

- Target package and supported version range.
- Exact class and method fingerprint derived from the APK.
- Patch purpose and user-visible behavior.
- Files/resources/bytecode modified.
- Build result and Morphe version.
- Installation, launch, and regression test result.
- Known limitations and rollback instructions.

## Current status

No ChatGPT-specific class/method fingerprint has been approved yet. No functional patch has been implemented or verified. Do not mark a module as implemented or verified until the evidence above exists.

## Boundaries

Patches may add local conveniences and interface customizations. They must not bypass paid subscriptions, model access entitlements, server-side usage limits, authentication, or access controls.
