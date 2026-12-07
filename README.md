# ChatGPT Unlimited Patches

A community project exploring modular patches and local productivity tools for the ChatGPT Android client, with compatibility goals for Morphe.

> **Important:** This project does not unlock paid subscriptions, bypass account entitlements, defeat server-side limits, or provide unauthorized access to OpenAI services. A patch can only expose functionality the signed-in account and service are already authorized to use.

## V1 modules

The V1 roadmap contains 14 modules:

1. Unlimited Research
2. Unlimited Images
3. Unlimited Voice
4. Unlimited Code
5. Unlimited Files
6. Unlimited Memory
7. Unlimited Agent
8. Unlimited GPTs
9. Unlimited Model Switcher
10. Unlimited Prompt
11. Unlimited Translator
12. Unlimited PDF
13. Unlimited Web
14. Unlimited Backup

The Model Switcher is limited to models exposed by the installed client and authorized account. It cannot grant access to models the account or service does not authorize.

## Current implementation status

The repository contains:
- A Kotlin catalog and documented acceptance criteria for all 14 modules.
- Local foundations and automated tests for module data models, validation, and persistence.
- Prompt templates, custom prompt CRUD, favorites, snapshots, and file-backed persistence.
- User-controlled memory notes and bounded Agent plans with persistence.
- Research briefs, translation preferences/chunking, web source organization, GPT directory, and visible-model selection persistence.
- An Unlimited Files metadata catalog with add/update/remove/search, tags, notes, versioned snapshots, and file-backed persistence.
- A versioned ZIP backup format with SHA-256 integrity checks, path allowlisting, and bounded sizes.
- APK/APKM/APKS/XAPK and DEX inventory tools with Python tests.
- GitHub Actions workflows for Kotlin/Morphe builds and Python tooling tests.

**Build evidence:** CI run [47890364965](https://github.com/hollowboyk/ChatGPT-Unlimited-Patches/actions/runs/47890364965) completed successfully on commit `73f5ccb575d2dc92b8df09d700add81f8ccd8dd9`. The latest Unlimited Files work has its own CI run; its result is pending and will be recorded after completion.

These foundations are **not equivalent to 14 finished ChatGPT patches**. No ChatGPT-specific Morphe entry point or verified target-app fingerprint is currently included. The modules still need the appropriate client/service integrations and target-device validation.

## Build locally

```bash
./gradlew --no-daemon buildAndroid
```

The generated Morphe patch bundle is placed under `patches/build/libs/`. A CI workflow artifact is a development build, not a signed, versioned public release.

## Compatibility and validation

Before claiming support for a ChatGPT Android version, record the exact APK/APKM version, package, ABI, certificate metadata, and hashes. Inspect the DEX/resources, use only evidence-backed fingerprints, patch a clean input, and test installation, launch, sign-in, core chat, and the affected feature on a device.

See:
- [V1 acceptance checklist](docs/V1_ACCEPTANCE_CHECKLIST.md)
- [Module roadmap](docs/MODULE_ROADMAP.md)
- [Implementation architecture](docs/IMPLEMENTATION_ARCHITECTURE.md)
- [Morphe integration status](docs/MORPHE_INTEGRATION_STATUS.md)
- [APK and DEX analysis workflow](docs/ANALYSIS_WORKFLOW.md)

## Development principles
- Keep modules independently scoped and testable.
- Prefer local processing where practical.
- Use legitimate, user-authorized services and APIs for network features.
- Never collect credentials, session tokens, or private account data.
- Treat server-side limits and entitlements as authoritative.
- Do not claim a module is complete until its acceptance evidence exists.

## Disclaimer

This is an independent community project and is not affiliated with, endorsed by, or supported by OpenAI or Morphe. ChatGPT and related names are trademarks of their respective owners.
