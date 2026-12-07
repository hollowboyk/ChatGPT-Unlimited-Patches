# ChatGPT Unlimited Patches

A community project exploring modular patches for the ChatGPT Android client, with compatibility goals for Morphe.

> **Important:** This project does not unlock paid subscriptions, bypass account entitlements, defeat server-side limits, or provide unauthorized access to OpenAI services. A patch can only expose functionality the signed-in account and service are already authorized to use.

## V1 roadmap

The planned modules are:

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

The Model Switcher aims to present models supported by the installed client and account. It cannot grant access to models that the account or service does not authorize.

## Project status

**Initial setup and architecture.** These module names describe the roadmap; they are not a claim that the features are already implemented. Compatibility must be tested against specific ChatGPT Android app versions and Morphe releases.

## Development principles

- Keep modules independent and clearly scoped.
- Prefer local functionality where practical.
- Use legitimate, user-authorized services and APIs where network features are necessary.
- Do not collect credentials, session tokens, or private account data.
- Document compatibility, limitations, and risks for every patch.

## Morphe compatibility

This repository is intended to use the Morphe patches template and toolchain. Build and installation instructions will be documented after the initial build configuration is validated.

## Contributing

Contributions should include a clear description, supported app version, test notes, and known limitations. Do not submit secrets, access tokens, private account data, or code intended to bypass paid access controls.

## Disclaimer

This is an independent community project and is not affiliated with, endorsed by, or supported by OpenAI or Morphe. ChatGPT and related names are trademarks of their respective owners.
