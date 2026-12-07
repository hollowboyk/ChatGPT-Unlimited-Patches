# ChatGPT Android target baseline

## Candidate target supplied by the project maintainer

- App: ChatGPT for Android
- Android application ID (from APKMirror bundle metadata): `com.openai.chatgpt`
- Version name (from APKMirror bundle metadata): `1.2026.335`
- Version code (from APKMirror bundle metadata): `2633517`
- APKMirror bundle post date: `2026-12-04 10:49:21`
- Package format supplied: `.apkm` bundle containing `base.apk` and configuration splits.
- Variant: arm64-v8a + armeabi-v7a, 480/640 dpi, Android 7.1+
- Minimum API declared by bundle metadata: `25`
- Status: artifact received; static inspection started. Morphe compatibility is not yet verified.

## Artifact inspection

- Bundle contains `base.apk` plus ABI, density, and language split APKs.
- Base APK contains ten DEX files (`classes.dex` through `classes10.dex`).
- Base APK SHA-256: `96115ced4aeb3c884e87bf44ae2d9eb10900e6861c5551d1b67d1ac7b0e0893f`.
- Full APKM SHA-256: `8e9ecd4470e7335adca1b7a641aefd5304508a060b1a0421e674ddb945b20af6`.
- DEX string inspection shows application namespaces including `com.openai.feature.conversations` and related feature packages. This is reconnaissance only, not proof of stable patch fingerprints.

## Remaining verification

1. Inspect the APK manifest and signing certificate from the extracted APK set.
2. Determine exact Morphe-compatible package/version metadata and supported patch API.
3. Identify stable class/method fingerprints for a narrowly scoped first patch.
4. Build the patch bundle and test installation and app launch against this exact APK set.

## Safety and compatibility

Only client-side changes that respect account permissions and service-side restrictions are in scope. This project will not bypass subscription checks, model entitlements, usage quotas, authentication, or server-side access controls.

`1.2026.335` is a development target, not a claim that any patch currently works with it.