# APK bundle inventory

Use `tools/apk_inventory.py` to create a read-only inventory of the exact
APKM/APKS/XAPK or APK supplied for analysis. It uses only Python's standard
library and does not modify, install, sign, or patch the input.

```bash
python3 tools/apk_inventory.py ChatGPT.apkM --output apk-inventory.json
```

The report records the input SHA-256, nested APK names, sizes, per-APK hashes,
ZIP integrity, and DEX file names/counts. Preserve the original bundle and
attach the JSON report to the analysis notes.

This is only the first inventory pass. It does **not** decode Android's binary
manifest or verify signing certificates. For those checks, use Android
Build Tools (`aapt2`) and `apksigner`, or Apktool. Record the exact tool
versions and outputs in `docs/CHATGPT_ANDROID_TARGET.md`.

Never publish the original APK/APKM bundle or extracted proprietary APKs in
this public repository. Do not include account data, tokens, or private app data
in analysis reports.
