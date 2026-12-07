#!/usr/bin/env python3
"""Inventory an APKM/APKS/XAPK or APK without modifying the input.

Uses only the Python standard library. It reports hashes, nested APK names,
DEX counts and basic ZIP integrity. Android binary manifests are intentionally
not decoded; use aapt2/apktool for package/version/signing metadata.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
import sys
import zipfile
from pathlib import Path


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def inspect_apk_bytes(name: str, data: bytes) -> dict:
    import io

    result = {
        "name": name,
        "size_bytes": len(data),
        "sha256": hashlib.sha256(data).hexdigest(),
        "dex_files": [],
        "zip_valid": False,
        "error": None,
    }
    try:
        with zipfile.ZipFile(io.BytesIO(data)) as apk:
            bad_member = apk.testzip()
            result["zip_valid"] = bad_member is None
            result["dex_files"] = sorted(
                member for member in apk.namelist()
                if re.fullmatch(r"classes(?:[0-9]+)?\.dex", member)
            )
            members = set(apk.namelist())
            result["has_manifest"] = "AndroidManifest.xml" in members
            result["has_resources"] = "resources.arsc" in members
            result["signing_metadata"] = sorted(
                member for member in members
                if member.startswith("META-INF/")
                and member.upper().endswith((".RSA", ".DSA", ".EC", ".SF"))
            )
            if bad_member:
                result["error"] = f"Corrupt ZIP member: {bad_member}"
    except (zipfile.BadZipFile, OSError) as exc:
        result["error"] = str(exc)
    return result


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", type=Path, help="Path to APKM, APKS, XAPK or APK")
    parser.add_argument("--output", type=Path, help="Optional JSON report path")
    args = parser.parse_args()

    source = args.bundle
    if not source.is_file():
        parser.error(f"File not found: {source}")

    report = {
        "input": source.name,
        "size_bytes": source.stat().st_size,
        "sha256": sha256_file(source),
        "format": source.suffix.lower(),
        "apk_entries": [],
        "notes": [
            "Input is read-only; no APK is modified or installed.",
            "Binary AndroidManifest.xml and signing certificates are not decoded.",
            "Use aapt2/apktool and apksigner for full manifest and signature inspection.",
        ],
    }

    if source.suffix.lower() == ".apk":
        report["apk_entries"].append(inspect_apk_bytes(source.name, source.read_bytes()))
    else:
        try:
            with zipfile.ZipFile(source) as bundle:
                bad_member = bundle.testzip()
                if bad_member:
                    raise zipfile.BadZipFile(f"Corrupt bundle member: {bad_member}")
                for name in sorted(bundle.namelist()):
                    if name.lower().endswith(".apk"):
                        report["apk_entries"].append(
                            inspect_apk_bytes(name, bundle.read(name))
                        )
        except zipfile.BadZipFile as exc:
            print(f"Invalid bundle: {exc}", file=sys.stderr)
            return 2

    report["apk_count"] = len(report["apk_entries"])
    report["dex_count_total"] = sum(
        len(entry["dex_files"]) for entry in report["apk_entries"]
    )

    rendered = json.dumps(report, indent=2, ensure_ascii=False)
    if args.output:
        args.output.write_text(rendered + "\n", encoding="utf-8")
    print(rendered)
    if not report["apk_count"]:
        return 3
    if any(not entry["zip_valid"] for entry in report["apk_entries"]):
        return 4
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
