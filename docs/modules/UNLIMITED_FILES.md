# Unlimited Files

## Implemented local foundation
- Policy for validating explicitly user-selected files.
- Allowlist of common document/image media types.
- Size checks and safe display-name normalization.
- Unknown size is allowed for later stream-time enforcement; negative size is rejected.

## Not yet complete
- No Android document picker, content resolver, or upload integration.
- The policy does not read files or bypass Android permissions.
- No target-device test exists.
