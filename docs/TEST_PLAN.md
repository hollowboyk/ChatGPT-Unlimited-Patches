# V1 test plan

## Automated checks

1. Parse `modules/modules.json`.
2. Assert that exactly the 14 approved module IDs exist, with no duplicates.
3. Assert the policy explicitly forbids subscription/limit bypass, credential extraction, and hidden server-data access.
4. Build the Morphe patch bundle with the repository's pinned Gradle/Morphe toolchain.
5. Run Android API compatibility checks supplied by the template.

## Patch-level checks (required when each patch is added)

- Confirm the target class and method fingerprints against the exact unpatched APK.
- Verify the patch applies cleanly and produces a valid output APK/APKM.
- Verify the modified app launches and the affected screen opens.
- Verify normal behavior remains intact when the patch is disabled.
- Verify unsupported app versions are rejected or clearly marked experimental.
- Record APK SHA-256, package name, version name/code, ABI, Android version, Morphe version, and test result.

## Device matrix

At minimum, test on:
- One supported ARM64 Android device.
- One additional Android version or device configuration.
- The exact ChatGPT app build declared in the compatibility metadata.

A real-device test must be performed by a human with the target app installed. CI cannot substitute for this test.

## Privacy and regression checks

- No passwords, cookies, bearer tokens, or session credentials in logs, backups, or repository files.
- Backup export contains only explicitly selected user-controlled local data.
- Restore validates schema/version before applying changes and never overwrites unrelated app data.
- Network handoffs require user action and disclose the destination/provider.
- No patch alters subscription state, server quotas, account entitlements, or authorization checks.

## Evidence format

For every test, record date, tester, device, Android version, app version/code, Morphe version, patch commit, steps, expected result, actual result, and pass/fail. Attach redacted logs only; never attach account secrets.
