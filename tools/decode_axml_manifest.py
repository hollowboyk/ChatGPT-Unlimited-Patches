#!/usr/bin/env python3
"""Decode the basic structure of Android binary XML (AXML) using stdlib only.

Usage: python decode_axml_manifest.py AndroidManifest.xml [output.json]
This is an audit helper, not a substitute for Android SDK aapt2.
"""
import json
import struct
import sys
from pathlib import Path

NO_INDEX = 0xFFFFFFFF
UTF8_FLAG = 0x100
START_TAG = 0x0102
STRING_POOL = 0x0001


def u16(data, offset):
    return struct.unpack_from("<H", data, offset)[0]


def u32(data, offset):
    return struct.unpack_from("<I", data, offset)[0]


def length8(data, offset):
    first = data[offset]
    if first & 0x80:
        return ((first & 0x7F) << 8) | data[offset + 1], offset + 2
    return first, offset + 1


def length16(data, offset):
    first = u16(data, offset)
    if first & 0x8000:
        return ((first & 0x7FFF) << 16) | u16(data, offset + 2), offset + 4
    return first, offset + 2


def decode_string_pool(data, chunk_offset, header_size):
    count, _, flags, strings_start, _ = struct.unpack_from("<IIIII", data, chunk_offset + 8)
    offsets = [u32(data, chunk_offset + header_size + i * 4) for i in range(count)]
    result = []
    for rel in offsets:
        pos = chunk_offset + strings_start + rel
        if flags & UTF8_FLAG:
            _, pos = length8(data, pos)
            byte_len, pos = length8(data, pos)
            result.append(data[pos:pos + byte_len].decode("utf-8", "replace"))
        else:
            char_len, pos = length16(data, pos)
            result.append(data[pos:pos + char_len * 2].decode("utf-16le", "replace"))
    return result


def decode_value(value_type, value_data, raw_index, strings):
    if raw_index != NO_INDEX and raw_index < len(strings):
        return strings[raw_index]
    if value_type == 0x03 and value_data < len(strings):
        return strings[value_data]
    if value_type == 0x12:
        return bool(value_data)
    if value_type == 0x10:
        return value_data
    if value_type == 0x11:
        return f"0x{value_data:08x}"
    if value_type in (0x01, 0x02):
        return ("@" if value_type == 0x01 else "?") + f"0x{value_data:08x}"
    if value_type == 0x04:
        return struct.unpack("<f", struct.pack("<I", value_data))[0]
    return f"type{value_type}:0x{value_data:08x}"


def decode_axml(path):
    data = Path(path).read_bytes()
    if len(data) < 8:
        raise ValueError("File is too small to be Android binary XML")

    strings = []
    pos = 8
    while pos + 8 <= len(data):
        chunk_type, header_size, chunk_size = struct.unpack_from("<HHI", data, pos)
        if chunk_size < 8 or pos + chunk_size > len(data):
            raise ValueError(f"Invalid chunk at offset {pos}")
        if chunk_type == STRING_POOL:
            strings = decode_string_pool(data, pos, header_size)
            break
        pos += chunk_size
    if not strings:
        raise ValueError("No string pool found")

    components, permissions, actions = [], [], []
    manifest = None
    pos = 8
    while pos + 8 <= len(data):
        chunk_type, _, chunk_size = struct.unpack_from("<HHI", data, pos)
        if chunk_size < 8 or pos + chunk_size > len(data):
            raise ValueError(f"Invalid chunk at offset {pos}")
        if chunk_type == START_TAG:
            _, name_index = struct.unpack_from("<II", data, pos + 16)
            tag = strings[name_index] if name_index < len(strings) else "<invalid>"
            attr_start, attr_size, attr_count = struct.unpack_from("<HHH", data, pos + 24)
            attrs = {}
            attr_base = pos + 16 + attr_start
            for i in range(attr_count):
                off = attr_base + i * attr_size
                _, attr_name, raw_value = struct.unpack_from("<III", data, off)
                _, _, value_type, value_data = struct.unpack_from("<HBBI", data, off + 12)
                key = strings[attr_name] if attr_name < len(strings) else f"attr_{i}"
                attrs[key] = decode_value(value_type, value_data, raw_value, strings)
            element = {"tag": tag, "attrs": attrs}
            if tag == "manifest":
                manifest = element
            if tag.startswith("uses-permission"):
                permissions.append(element)
            elif tag in {"activity", "activity-alias", "service", "receiver", "provider", "permission", "application"}:
                components.append(element)
            elif tag == "action":
                actions.append(attrs.get("name"))
        pos += chunk_size

    return {
        "source": Path(path).name,
        "file_size_bytes": len(data),
        "string_count": len(strings),
        "manifest": manifest,
        "components": components,
        "uses_permissions": permissions,
        "intent_actions": actions,
    }


def main():
    if len(sys.argv) not in (2, 3):
        raise SystemExit(__doc__)
    result = decode_axml(sys.argv[1])
    output = json.dumps(result, indent=2, ensure_ascii=False)
    if len(sys.argv) == 3:
        Path(sys.argv[2]).write_text(output + "\n", encoding="utf-8")
    else:
        print(output)


if __name__ == "__main__":
    main()
