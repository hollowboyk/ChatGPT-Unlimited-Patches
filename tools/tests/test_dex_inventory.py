"""Tests for the read-only DEX class and method inventory."""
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


def make_minimal_dex(descriptor: str = "Lcom/example/Test;", method_name: str | None = None) -> bytes:
    strings = [descriptor]
    if method_name is not None:
        strings.append(method_name)
    strings.append("V")
    string_indexes = {value: index for index, value in enumerate(strings)}
    string_ids_off = 0x70
    type_ids_off = string_ids_off + len(strings) * 4
    proto_ids_off = type_ids_off + 2 * 4
    method_ids_off = proto_ids_off + (12 if method_name else 0)
    class_defs_off = method_ids_off + (8 if method_name else 0)
    class_data_off = class_defs_off + 32
    class_data = bytes([0, 0, 1, 0, 0, 1, 0]) if method_name else b""
    string_data_off = class_data_off + len(class_data)
    string_data = bytearray()
    string_offsets = []
    for value in strings:
        string_offsets.append(string_data_off + len(string_data))
        encoded = value.encode("utf-8")
        string_data.extend(bytes([len(value)]) + encoded + b"\x00")
    total_size = string_data_off + len(string_data)
    data = bytearray(total_size)
    data[0:8] = b"dex\n039\x00"
    struct.pack_into("<I", data, 32, total_size)
    struct.pack_into("<I", data, 36, 0x70)
    struct.pack_into("<I", data, 40, 0x12345678)
    struct.pack_into("<I", data, 56, len(strings))
    struct.pack_into("<I", data, 60, string_ids_off)
    struct.pack_into("<I", data, 64, 2)
    struct.pack_into("<I", data, 68, type_ids_off)
    struct.pack_into("<I", data, 72, 1 if method_name else 0)
    struct.pack_into("<I", data, 76, proto_ids_off if method_name else 0)
    struct.pack_into("<I", data, 88, 1 if method_name else 0)
    struct.pack_into("<I", data, 92, method_ids_off if method_name else 0)
    struct.pack_into("<I", data, 96, 1)
    struct.pack_into("<I", data, 100, class_defs_off)
    for index, offset in enumerate(string_offsets):
        struct.pack_into("<I", data, string_ids_off + index * 4, offset)
    struct.pack_into("<I", data, type_ids_off, string_indexes[descriptor])
    struct.pack_into("<I", data, type_ids_off + 4, string_indexes["V"])
    if method_name:
        struct.pack_into("<III", data, proto_ids_off, string_indexes["V"], 1, 0)
        struct.pack_into("<HHI", data, method_ids_off, 0, 0, string_indexes[method_name])
    struct.pack_into("<I", data, class_defs_off, 0)
    struct.pack_into("<I", data, class_defs_off + 24, class_data_off if method_name else 0)
    if method_name:
        data[class_data_off:class_data_off + len(class_data)] = class_data
    data[string_data_off:] = string_data
    return bytes(data)


class DexInventoryTests(unittest.TestCase):
    def test_parses_class_and_package(self) -> None:
        result = dex_inventory.parse_dex(make_minimal_dex())
        self.assertEqual(result["dex_version"], "039")
        self.assertEqual(result["class_count"], 1)
        self.assertEqual(result["classes"], ["Lcom/example/Test;"])
        self.assertEqual(result["package_counts"], {"com.example": 1})
        self.assertEqual(result["method_id_count"], 0)
        self.assertEqual(result["declared_method_count"], 0)

    def test_parses_default_package(self) -> None:
        result = dex_inventory.parse_dex(make_minimal_dex("LMain;"))
        self.assertEqual(result["package_counts"], {"(default)": 1})

    def test_parses_method_reference_signature(self) -> None:
        result = dex_inventory.parse_dex(make_minimal_dex(method_name="launch"))
        self.assertEqual(result["method_id_count"], 1)
        self.assertEqual(
            result["method_references"][0]["signature"],
            "Lcom/example/Test;->launch()V",
        )
        self.assertEqual(result["declared_method_count"], 1)
        declared = result["declared_methods"][0]
        self.assertEqual(declared["signature"], "Lcom/example/Test;->launch()V")
        self.assertEqual(declared["kind"], "direct")
        self.assertTrue(declared["has_code"] is False)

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
