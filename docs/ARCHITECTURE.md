# Architecture

## Scope

This repository contains independent patches for the ChatGPT Android client. It is not a replacement ChatGPT client, does not provide server-side services, and cannot grant account entitlements.

## Module roadmap

| Module | Intended responsibility | Important boundary |
|---|---|---|
| Unlimited Research | Improve access to research-related client workflows | Cannot remove service-side quotas |
| Unlimited Images | Organize image-generation entry points and local results | Cannot grant paid image credits |
| Unlimited Voice | Improve voice UI/workflow integration | Cannot bypass voice availability or usage limits |
| Unlimited Code | Convenience tools for code-related workflows | Cannot grant unavailable model access |
| Unlimited Files | Local file workflow and supported attachment handling | Subject to app and service upload limits |
| Unlimited Memory | User-facing organization/export of locally available memory data | Cannot read hidden server data |
| Unlimited Agent | Convenience controls for available agent workflows | Cannot bypass server authorization |
| Unlimited GPTs | Organize and launch GPTs available to the account | Cannot unlock restricted GPTs |
| Unlimited Model Switcher | Present models exposed by the client/account | Cannot unlock models not authorized for the account |
| Unlimited Prompt | Local prompt templates and organization | No server entitlement changes |
| Unlimited Translator | Translation helpers and prompt workflows | External providers require user consent |
| Unlimited PDF | Local PDF preparation and supported attachment workflows | Subject to client upload constraints |
| Unlimited Web | Browser/search workflow conveniences | Cannot bypass service-side access controls |
| Unlimited Backup | Export and restore user-controlled local settings/data where technically supported | Never collect passwords, cookies, or session tokens |

## Proposed source organization

The exact package and source layout will follow the APIs supported by the selected Morphe patcher version. Keep shared utilities separate from feature-specific patches, and keep each module independently testable.

## Compatibility strategy

1. Record the exact ChatGPT Android package/version being targeted.
2. Record the Morphe patcher/toolchain version.
3. Implement one small, reversible patch at a time.
4. Build the patch bundle and validate it against the target app.
5. Document tested versions and known limitations before release.

## Security and privacy

- Never request or commit passwords, authentication cookies, session tokens, or private account exports.
- Do not transmit user data to third-party services without explicit, informed consent.
- Keep backups under user control and document exactly what is included.
- Do not implement bypasses for subscriptions, payment, quotas, or server-side authorization.

## Implemented foundations

- Unlimited Prompt has a local prompt catalog/library, validated snapshots, and a file-backed storage boundary.
- Unlimited Backup has a bounded, versioned ZIP archive codec with per-item SHA-256 checks and strict entry validation. It only processes data explicitly supplied by a caller.

These foundations are not substitutes for Android UI integration or target-app testing.

## Release status

All modules are roadmap items until their code, build, and compatibility tests exist. Do not describe a planned module as implemented or unlimited until it has been validated.
