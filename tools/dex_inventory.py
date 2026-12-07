#!/usr/bin/env python3
"""Read-only DEX class inventory for APK/APKM/APKS/XAPK files.

Uses only Python's standard library. It reads DEX tables directly and reports
class descriptors and package counts; it does not decompile or modify bytecode.
"""
from __future__ import annotations

import argparse
import json
import struct
import sys
import zipfile
from collections import Counter
from pathlib import Path


class DexFormatError(ValueError):
    """Raised when a DEX header or table is malformed or unsupported."""


def u32(data: bytes, offset: int, limit: int) -> int:
    if offset < 0 or offset + 4 > limit:
        raise DexFormatError("DEX table points outside the file")
    return struct.unpack_from("<I", data, offset)[0]


def read_uleb128(data: bytes, offset: int, limit: int) -> tuple[int, int]:
    value = 0
    shift = 0
    for _ in range(5):
        if offset >= limit:
            raise DexFormatError("Truncated ULEB128 string length")
        byte = data[offset]
        offset += 1
        value |= (byte & 0x7F) << shift
        if byte < 0x80:
            return value, offset
        shift += 7
    raise DexFormatError("Invalid ULEB128 string length")


def parse_dex(data: bytes, name: str = "classes.dex") -> dict:
    if len(data) < 0x70 or not data.startswith(b"dex\\n"):
        raise DexFormatError("Not a standard DEX file or header is truncated")
    if data[7] != 0:
        raise DexFormatError("Invalid DEX magic terminator")

    version = data[4:7].decode("ascii", errors="replace")
    file_size = u32(data, 32, len(data))
    header_size = u32(data, 36, len(data))
    endian_tag = u32(data, 40, len(data))
    if file_size < 0x70 or file_size > len(data):
        raise DexFormatError("Invalid DEX file_size")
    if header_size < 0x70 or header_size > file_size:
        raise DexFormatError("Invalid DEX header_size")
    if endian_tag != 0x12345678:
        raise DexFormatError("Unsupported DEX endian tag")

    string_count = u32(data, 56, file_size)
    string_off = u32(data, 60, file_size)
    type_count = u32(data, 64, file_size)
    type_off = u32(data, 68, file_size)
    class_count = u32(data, 96, file_size)
    class_off = u32(data, 100, file_size)

    def check_table(offset: int, count: int, item_size: int, label: str) -> None:
        if count == 0:
            return
        if offset < header_size or offset + count * item_size > file_size:
            raise DexFormatError(f"Invalid {label} table bounds")

    check_table(string_off, string_count, 4, "string_ids")
    check_table(type_off, type_count, 4, "type_ids")
    check_table(class_off, class_count, 32, "class_defs")

    string_offsets = [
        u32(data, string_off + index * 4, file_size)
        for index in range(string_count)
    ]
    type_descriptors = [
        u32(data, type_off + index * 4, file_size)
        for index in range(type_count)
    ]

    def get_string(index: int) -> str:
        if index >= len(string_offsets):
            raise DexFormatError("Type references a missing string_id")
        cursor = string_offsets[index]
        if cursor < header_size or cursor >= file_size:
            raise DexFormatError("string_data offset is outside the DEX file")
        _utf16_size, cursor = read_uleb128(data, cursor, file_size)
        end = data.find(b"\\x00", cursor, file_size)
        if end < 0:
            raise DexFormatError("Unterminated DEX string_data")
        return data[cursor:end].decode("utf-8", errors="replace")

    classes = []
    for index in range(class_count):
        class_index = u32(data, class_off + index * 32, file_size)
        if class_index >= len(type_descriptors):
            raise DexFormatError("class_def references a missing type_id")
        descriptor_index = type_descriptors[class_index]
        descriptor = get_string(descriptor_index)
        if not (descriptor.startswith("L") and descriptor.endswith(";")):
            raise DexFormatError(f"Invalid class descriptor: {descriptor!r}")
        classes.append(descriptor)

    package_counts = Counter(
        descriptor[1:-1].rsplit("/", 1)[0].replace("/", ".")
        if "/" in descriptor[1:-1] else "(default)"
        for descriptor in classes
    )
    return {
        "name": name,
        "dex_version": version,
        "class_count": len(classes),
        "classes": sorted(classes),
        "package_counts": dict(sorted(package_counts.items())),
    }


def collect_dex(source: Path) -> list[tuple[str, bytes]]:
    if source.suffix.lower() == ".dex":
        return [(source.name, source.read_bytes())]

    found: list[tuple[str, bytes]] = []
    with zipfile.ZipFile(source) as outer:
        if source.suffix.lower() == ".apk":
            apk_sources = [(source.name, source.read_bytes())]
        else:
            apk_sources = [
                (member, outer.read(member))
                for member in sorted(outer.namelist())
                if member.lower().endswith(".apk")
            ]

    for apk_name, apk_data in apk_sources:
        import io
        with zipfile.ZipFile(io.BytesIO(apk_data)) as apk:
            for member in sorted(apk.namelist()):
                if member == "classes.dex" or (
                    member.startswith("classes")
                    and member.endswith(".dex")
                    and member[7:-4].isdigit()
                ):
                    found.append((f"{apk_name}!/{member}", apk.read(member)))
    return found


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path, help="DEX, APK, APKM, APKS or XAPK")
    parser.add_argument("--output", type=Path, help="Optional JSON report path")
    args = parser.parse_args()
    if not args.source.is_file():
        parser.error(f"File not found: {args.source}")

    try:
        dex_entries = collect_dex(args.source)
        parsed = [parse_dex(data, name) for name, data in dex_entries]
    except (DexFormatError, OSError, zipfile.BadZipFile, KeyError) as exc:
        print(f"Analysis failed: {exc}", file=sys.stderr)
        return 2

    report = {
        "input": args.source.name,
        "dex_count": len(parsed),
        "class_count_total": sum(item["class_count"] for item in parsed),
        "dex_files": parsed,
        "notes": [
            "Read-only static inventory; no code is modified or executed.",
            "Class names are evidence for navigation, not proof of patch compatibility.",
            "Inspect candidate methods and build fingerprints from the exact target APK.",
        ],
    }
    rendered = json.dumps(report, indent=2, ensure_ascii=False)
    if args.output:
        args.output.write_text(rendered + "\\n", encoding="utf-8")
    print(rendered)
    return 0 if parsed else 3


if __name__ == "__main__":
    raise SystemExit(main())
