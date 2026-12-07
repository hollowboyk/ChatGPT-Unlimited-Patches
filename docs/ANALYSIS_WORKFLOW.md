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

## Local DEX class inventory tool

The repository includes `tools/dex_inventory.py`, a read-only Python standard-library utility. It can read a standalone DEX file, an APK, or an APKM/APKS/XAPK bundle and produce a JSON report with DEX versions, class descriptors, and package counts.

Example:

```bash
python3 tools/dex_inventory.py ChatGPT.apkm --output dex-inventory.json
```

For an APK:

```bash
python3 tools/dex_inventory.py base.apk --output dex-inventory.json
```

The tool parses the DEX header and class/type/string tables; it does not decompile methods, infer patch points, or modify the input. Use JADX or baksmali next to inspect the exact candidate methods and their instructions. Treat class names as navigation evidence only. The Python CI workflow runs synthetic fixtures and does not certify compatibility with the ChatGPT APK.

## DEX method-reference inventory

The DEX inventory also lists method IDs and reconstructs their owner/name/prototype signatures, for example `Lpkg/Screen;->open()V`. These entries come from the DEX method_ids table: they are references recorded by the DEX and must not be mistaken for a complete list of methods declared by that owner class.

Use the output to narrow down candidate classes and names, then inspect the actual bytecode and call sites with JADX or baksmali. A method name alone is not a valid Morphe fingerprint. Fingerprints must be based on the exact target build and verified instruction patterns.

The report distinguishes `method_references` (the DEX method_ids table) from `declared_methods` (methods associated with each class through its class_data_item). For declared methods it records the direct/virtual group, access flags, and whether a non-zero code offset exists. A non-zero code offset only indicates bytecode is present; it does not decode instructions or establish a safe patch point.
