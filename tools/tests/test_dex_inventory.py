"""Tests for the read-only DEX class inventory."""
from __future__ import annotations

import contextlib
import io
import json
import struct
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))

import dex_inventory  # noqa: E402


def make_minimal_dex(descriptor: str = "Lcom/example/Test;") -> bytes:
    encoded = descriptor.encode("utf-8")
    string_off = 0x70
    type_off = string_off + 4
    class_off = type_off + 4
    string_data_off = class_off + 32
    string_data = bytes([len(descriptor)]) + encoded + b"\x00"
    total_size = string_data_off + len(string_data)
    data = bytearray(total_size)
    data[0:8] = b"dex\n039\x00"
    struct.pack_into("<I", data, 32, total_size)
    struct.pack_into("<I", data, 36, 0x70)
    struct.pack_into("<I", data, 40, 0x12345678)
    struct.pack_into("<I", data, 56, 1)
    struct.pack_into("<I", data, 60, string_off)
    struct.pack_into("<I", data, 64, 1)
    struct.pack_into("<I", data, 68, type_off)
    struct.pack_into("<I", data, 96, 1)
    struct.pack_into("<I", data, 100, class_off)
    struct.pack_into("<I", data, string_off, string_data_off)
    struct.pack_into("<I", data, type_off, 0)
    struct.pack_into("<I", data, class_off, 0)
    data[string_data_off:] = string_data
    return bytes(data)


class DexInventoryTests(unittest.TestCase):
    def test_parses_class_and_package(self) -> None:
        result = dex_inventory.parse_dex(make_minimal_dex())
        self.assertEqual(result["dex_version"], "039")
        self.assertEqual(result["class_count"], 1)
        self.assertEqual(result["classes"], ["Lcom/example/Test;"])
        self.assertEqual(result["package_counts"], {"com.example": 1})

    def test_parses_default_package(self) -> None:
        result = dex_inventory.parse_dex(make_minimal_dex("LMain;"))
        self.assertEqual(result["package_counts"], {"(default)": 1})

    def test_rejects_non_dex_input(self) -> None:
        with self.assertRaises(dex_inventory.DexFormatError):
            dex_inventory.parse_dex(b"not a dex")

    def test_reads_dex_from_apk(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            apk_path = Path(directory) / "sample.apk"
            with zipfile.ZipFile(apk_path, "w") as archive:
                archive.writestr("classes.dex", make_minimal_dex())
            found = dex_inventory.collect_dex(apk_path)
            self.assertEqual(len(found), 1)
            self.assertIn("classes.dex", found[0][0])
            self.assertEqual(dex_inventory.parse_dex(found[0][1])["class_count"], 1)

    def test_empty_apk_returns_three(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            apk_path = Path(directory) / "empty.apk"
            with zipfile.ZipFile(apk_path, "w"):
                pass
            output = io.StringIO()
            with patch.object(sys, "argv", ["dex_inventory.py", str(apk_path)]):
                with contextlib.redirect_stdout(output):
                    code = dex_inventory.main()
            self.assertEqual(code, 3)
            self.assertEqual(json.loads(output.getvalue())["dex_count"], 0)


if __name__ == "__main__":
    unittest.main()
