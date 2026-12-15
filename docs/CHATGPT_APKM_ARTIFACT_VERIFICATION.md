# ChatGPT Android target artifact verification

Artifact supplied for analysis:
- Container: uploaded ZIP containing one APKM v5 bundle
- App: ChatGPT
- Package: `com.openai.chatgpt`
- Version name: `1.2026.335`
- Version code: `2633517`
- Minimum Android API: `25` (Android 7.1)
- ABIs: `arm64-v8a`, `armeabi-v7a`
- Density splits: `xxhdpi`, `xxxhdpi`
- Language splits: 24
- APKM metadata post date: `2026-12-04 10:49:21`

## Container and base APK inventory

- APKM archive entries: 35
- `base.apk`: 59,880,523 bytes
- Base APK DEX files: 10 (`classes.dex` through `classes10.dex`)
- Base APK resource entries: 2,344
- Base APK native-library entries: 0
- Manifest entry: present (`AndroidManifest.xml`)

## SHA-256

- `base.apk`: `96115ced4aeb3c884e87bf44ae2d9eb10900e6861c5551d1b67d1ac7b0e0893f`
- `split_config.arm64_v8a.apk`: `4ec6f3bbdd1531f09315d8ab9032ec917c8ed7a6bc4c4ed4e6a5e6c41b7f404c`
- `split_config.armeabi_v7a.apk`: `f549d22ae145ec75fc28cf1f469cc03818950062d73595ddc3633566f07a9364`

The APKM and nested APK ZIP structures were opened and read successfully. The values above are artifact inventory facts, not a claim that Android package signatures or runtime behavior have been validated.

## Compatibility status

The package/version metadata above is verified from the supplied APKM's `info.json`. The base APK inventory was inspected, but its binary Android manifest and DEX code have not been decompiled or mapped to verified patch fingerprints. This does **not** verify that any behavioral patch works. No ChatGPT-specific bytecode/resource fingerprint has been approved from this artifact.

Keep the current compatibility check non-invasive until a legitimate, permitted feature change is independently specified and its exact target methods/resources are reviewed. Do not use this metadata as evidence that a patch is ready for release.
