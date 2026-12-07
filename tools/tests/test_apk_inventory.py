"""Unit tests for the read-only APK inventory CLI."""
from __future__ import annotations

import contextlib
import hashlib
import io
import json
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))

import apk_inventory  # noqa: E402


class ApkInventoryTests(unittest.TestCase):
    def make_apk(self, path: Path) -> bytes:
        buffer = io.BytesIO()
        with zipfile.ZipFile(buffer, "w") as archive:
            archive.writestr("AndroidManifest.xml", b"manifest")
            archive.writestr("resources.arsc", b"resources")
            archive.writestr("classes.dex", b"dex-one")
            archive.writestr("classes2.dex", b"dex-two")
            archive.writestr("classes-not-a-dex.dex", b"not-a-dex")
            archive.writestr("META-INF/CERT.RSA", b"signature")
        data = buffer.getvalue()
        path.write_bytes(data)
        return data

    def run_cli(self, *args: str) -> tuple[int, str]:
        output = io.StringIO()
        with patch.object(sys, "argv", ["apk_inventory.py", *args]):
            with contextlib.redirect_stdout(output):
                try:
                    code = apk_inventory.main()
                except SystemExit as exc:
                    code = int(exc.code)
        return code, output.getvalue()

    def test_single_apk_reports_hash_dex_and_metadata(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            apk = Path(directory) / "sample.apk"
            data = self.make_apk(apk)
            code, output = self.run_cli(str(apk))
            report = json.loads(output)
            self.assertEqual(code, 0)
            self.assertEqual(report["sha256"], hashlib.sha256(data).hexdigest())
            self.assertEqual(report["apk_count"], 1)
            entry = report["apk_entries"][0]
            self.assertTrue(entry["zip_valid"])
            self.assertEqual(entry["dex_files"], ["classes.dex", "classes2.dex"])
            self.assertTrue(entry["has_manifest"])
            self.assertTrue(entry["has_resources"])
            self.assertEqual(entry["signing_metadata"], ["META-INF/CERT.RSA"])

    def test_apkm_discovers_nested_apks_and_writes_json_report(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            apk = root / "base.apk"
            self.make_apk(apk)
            bundle = root / "sample.apkm"
            with zipfile.ZipFile(bundle, "w") as archive:
                archive.write(apk, "base.apk")
                archive.writestr("readme.txt", "fixture")
            report_path = root / "inventory.json"
            code, output = self.run_cli(str(bundle), "--output", str(report_path))
            report = json.loads(output)
            self.assertEqual(code, 0)
            self.assertEqual(report["apk_count"], 1)
            self.assertEqual(report["apk_entries"][0]["name"], "base.apk")
            self.assertEqual(json.loads(report_path.read_text()), report)

    def test_bundle_without_apks_returns_three(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            bundle = Path(directory) / "empty.apks"
            with zipfile.ZipFile(bundle, "w") as archive:
                archive.writestr("readme.txt", "no APK here")
            code, output = self.run_cli(str(bundle))
            self.assertEqual(code, 3)
            self.assertEqual(json.loads(output)["apk_count"], 0)

    def test_corrupt_bundle_returns_two(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            bundle = Path(directory) / "broken.apkm"
            bundle.write_bytes(b"not a zip")
            code, _ = self.run_cli(str(bundle))
            self.assertEqual(code, 2)

    def test_corrupt_nested_apk_returns_four(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            bundle = Path(directory) / "bad-inner.apkm"
            with zipfile.ZipFile(bundle, "w") as archive:
                archive.writestr("base.apk", b"not a zip")
            code, output = self.run_cli(str(bundle))
            self.assertEqual(code, 4)
            self.assertFalse(json.loads(output)["apk_entries"][0]["zip_valid"])


if __name__ == "__main__":
    unittest.main()
