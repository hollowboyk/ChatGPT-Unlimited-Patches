# ChatGPT Android target baseline

## Candidate target supplied by the project maintainer

- App: ChatGPT for Android
- Android application ID: `com.openai.chatgpt`
- Version name: `1.2026.335`
- Version code/build: `2633521`
- Reported publication date: 2026-12-05
- Status: candidate baseline; exact APK artifact not yet inspected in this repository.

## Important verification notes

The maintainer confirmed that 1.2026.335 is the version currently installed and intended as the initial target.
Public APK catalogs do not all show the same newest package variant at the same time. The exact APK or split-APK set must therefore be supplied and inspected before fingerprints or a Morphe compatibility target are committed.

Before declaring this target supported, record and verify:

1. Exact APK/XAPK/APKM artifact and package manifest.
2. Version name and version code from the artifact itself.
3. Signing certificate fingerprint.
4. Supported ABI and split configuration.
5. Relevant DEX classes, methods, and stable fingerprints for the first feature.
6. A successful Morphe build and a real patch/app launch test on this exact version.

## Safety and compatibility

Only client-side changes that respect account permissions and service-side restrictions are in scope. This project will not bypass subscription checks, model entitlements, usage quotas, authentication, or server-side access controls.

`1.2026.335` is a development target, not a claim that any patch currently works with it.