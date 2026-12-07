# ChatGPT Unlimited Patches

A community project for modular, user-controlled patches to the ChatGPT Android client, with compatibility goals for Morphe.

> **Important:** This project does not unlock paid subscriptions, bypass account entitlements, defeat server-side limits, or provide unauthorized access to OpenAI services. A patch can only expose or improve workflows the signed-in account and service are already authorized to use.

## V1 modules

The V1 scope contains 14 modules: Unlimited Research, Unlimited Images, Unlimited Voice, Unlimited Code, Unlimited Files, Unlimited Memory, Unlimited Agent, Unlimited GPTs, Unlimited Model Switcher, Unlimited Prompt, Unlimited Translator, Unlimited PDF, Unlimited Web, and Unlimited Backup.

Their exact responsibilities and implementation status are tracked in [modules/modules.json](modules/modules.json). The module names are a roadmap, not a claim that every feature is already implemented.

## Current status

The repository contains the Morphe build template, project metadata, the V1 module manifest, policy validation, and a CI workflow for manifest and build checks. The feature patches still require verified ChatGPT class/method fingerprints and real-device compatibility tests. See [implementation status](docs/IMPLEMENTATION_STATUS.md).

## Development

- Morphe settings plugin: 2.1.2
- Morphe patcher: 2.8.2
- Reference target: ChatGPT Android package `com.openai.chatgpt`; planned reference build 1.2026.335 (versionCode 2633517), not yet device-validated.
- Run manifest validation: `node tools/validate-v1.mjs`
- Build patch bundle: `./gradlew :patches:buildAndroid --no-daemon`

See [architecture](docs/ARCHITECTURE.md), [test plan](docs/TEST_PLAN.md), and [release checklist](docs/RELEASE_CHECKLIST.md).

## Development principles

- Keep modules independent, scoped, and testable.
- Prefer local functionality where practical.
- Use legitimate, user-authorized services and APIs where network features are necessary.
- Do not collect credentials, session tokens, or private account data.
- Document compatibility, limitations, and risks for every patch.
- Never mark a module implemented or tested without code and evidence.

## Disclaimer

This is an independent community project and is not affiliated with, endorsed by, or supported by OpenAI or Morphe. ChatGPT and related names are trademarks of their respective owners.
