# ChatGPT Android target artifact verification

Artifact supplied for analysis:
- Container: APKMirror ZIP containing one APKM v5 bundle
- App: ChatGPT
- Package: `com.openai.chatgpt`
- Version name: `1.2026.335`
- Version code: `2633517`
- Minimum Android API: `25` (Android 7.1)
- ABIs: `arm64-v8a`, `armeabi-v7a`
- Density splits: `xxhdpi`, `xxxhdpi`
- Language splits: 24
- APKM metadata post date: `2026-12-04 10:49:21`

SHA-256 of extracted APK members:
- `base.apk`: `96115ced4aeb3c884e87bf44ae2d9eb10900e6861c5551d1b67d1ac7b0e0893f`
- `split_config.arm64_v8a.apk`: `4ec6f3bbdd1531f09315d8ab9032ec917c8ed7a6bc4c4ed4e6a5e6c41b7f404c`
- `split_config.armeabi_v7a.apk`: `f549d22ae145ec75fc28cf1f469cc03818950062d73595ddc3633566f07a9364`

The APKM container and ZIP member integrity were verified by successfully opening and reading the listed entries. The base APK contains ten DEX files. Package-related string inspection found OpenAI/ChatGPT references, but this is not equivalent to decompilation or verification of patch fingerprints.

## Compatibility status

The package/version metadata above is verified from the supplied APKM's `info.json`. This does **not** verify that any behavioral patch works. No ChatGPT-specific bytecode/resource fingerprint has been approved from this artifact. Keep the current compatibility check non-invasive until a legitimate, permitted feature change is independently specified and its exact target methods/resources are reviewed.

Do not use this metadata as evidence that a patch is ready for release.
