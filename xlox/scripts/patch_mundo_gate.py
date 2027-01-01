#!/usr/bin/env python3
"""Disable the MNative delivery gates inside the compiled Mundo AARs.

Reverse-engineering summary (see docs/PROJECT_MEMORY.md history):
Both Mundo cores gate the activity-launch wrap behind a native config
flag parsed with Boolean.parseBoolean(MNative.get(<gate>, null)):

  * normal core: gate id 34597 (ldc/ldc_w), class resolver 34604
  * lv10 core:   gate id 15699 (sipush),    class resolver 15706

When the flag does not parse to "true" (null, "1", a Number, ...), the
wrap returns null and the intermediary silently drops every provider
return (fbconnect / twitter), on both flavors. The gates patched here:

  1. the (Intent, String, IBinder, ActivityInfo) -> Intent wrap:
     `ifne <past-null-return>` becomes `goto <same target>`
  2. the (String, String, String) -> stub allocator (same transform)
  3. the (String, I) -> I helper returning -11 when gated off (same)
  4. every "()Z" flag getter in the touched classes: first instruction
     becomes `iconst_1; ireturn`

Usage:
  patch_mundo_gate.py <aar-path>           # patch in place
  patch_mundo_gate.py --check <aar-path>   # verify patches present, no writes

Flavor is auto-detected from the AAR file name. Every site is asserted
against the exact bytecode observed during reverse engineering; the
script aborts rather than guessing if anything has drifted.
"""

import io
import struct
import sys
import zipfile
from pathlib import Path

WRAP_DESC = (
    "(Landroid/content/Intent;Ljava/lang/String;Landroid/os/IBinder;"
    "Landroid/content/pm/ActivityInfo;)Landroid/content/Intent;"
)
ALLOC_NORMAL_DESC = (
    "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)"
    "Ltop/bienvenido/date_24323/p5;"
)
ALLOC_LV10_DESC = (
    "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)"
    "Ltop/bienvenido/date_24323/品牌;"
)
STRING_INT_DESC = "(Ljava/lang/String;I)I"

# (class internal name, descriptor, kind, pc, ifne-target)
# kind "ifne": require 0x9A at pc with the given branch target; flip to goto.
# kind "headtrue": require the gate load at pc 0; write iconst_1/ireturn.
NORMAL_SITES = [
    ("top/bienvenido/date_24323/i6", WRAP_DESC, "ifne", 37, 42),
    ("top/bienvenido/date_24323/i6", "()Z", "headtrue", 0, None),
    ("top/bienvenido/date_24323/r5", ALLOC_NORMAL_DESC, "ifne", 36, 41),
    ("top/bienvenido/date_24323/n3", "()Z", "headtrue", 0, None),
    ("top/bienvenido/date_24323/o5", STRING_INT_DESC, "ifne", 34, 40),
]

LV10_SITES = [
    ("top/bienvenido/date_24323/公关", WRAP_DESC, "ifne", 38, 43),
    ("top/bienvenido/date_24323/公关", "()Z", "headtrue", 0, None),
    ("top/bienvenido/date_24323/高地", ALLOC_LV10_DESC, "ifne", 33, 38),
    ("top/bienvenido/date_24323/体系", "()Z", "headtrue", 0, None),
    ("top/bienvenido/date_24323/边界", STRING_INT_DESC, "ifne", 33, 39),
]

NORMAL_GATE = 34597
LV10_GATE = 15699
LV10_SIPUSH = bytes([0x11, 0x3D, 0x53])  # sipush 15699


def fail(msg):
    raise SystemExit(f"patch_mundo_gate: {msg}")


class ClassFile:
    """Minimal class-file reader: constant pool + method Code offsets."""

    def __init__(self, data: bytes):
        self.data = bytearray(data)
        if self.data[:4] != b"\xca\xfe\xba\xbe":
            fail("not a class file")
        pos = 8
        cp_count = struct.unpack_from(">H", self.data, pos)[0]
        pos += 2
        self.cp = [None] * cp_count
        i = 1
        while i < cp_count:
            tag = self.data[pos]
            pos += 1
            if tag == 1:
                ln = struct.unpack_from(">H", self.data, pos)[0]
                raw = bytes(self.data[pos + 2 : pos + 2 + ln])
                self.cp[i] = ("Utf8", raw.decode("utf-8", "surrogatepass"))
                pos += 2 + ln
            elif tag == 3:
                self.cp[i] = ("Int", struct.unpack_from(">i", self.data, pos)[0])
                pos += 4
            elif tag in (7, 8, 16, 19, 20):
                self.cp[i] = (tag, struct.unpack_from(">H", self.data, pos)[0])
                pos += 2
            elif tag in (9, 10, 11, 12, 17, 18):
                self.cp[i] = (tag, struct.unpack_from(">II", self.data, pos))
                pos += 4
            elif tag == 4:
                self.cp[i] = (tag, bytes(self.data[pos : pos + 4]))
                pos += 4
            elif tag in (5, 6):
                self.cp[i] = (tag, bytes(self.data[pos : pos + 8]))
                pos += 8
                i += 1
            elif tag == 15:
                self.cp[i] = (tag, bytes(self.data[pos : pos + 3]))
                pos += 3
            else:
                fail(f"unknown CP tag {tag}")
            i += 1
        pos += 6  # access, this, super
        ifaces = struct.unpack_from(">H", self.data, pos)[0]
        pos += 2 + 2 * ifaces
        pos = self._skip_members(pos)  # fields
        self.methods = []  # (name, descriptor, code_offset, code_length)
        count = struct.unpack_from(">H", self.data, pos)[0]
        pos += 2
        for _ in range(count):
            name_idx, desc_idx = struct.unpack_from(">HH", self.data, pos + 2)
            name = self.utf8(name_idx)
            desc = self.utf8(desc_idx)
            pos += 6
            attrs = struct.unpack_from(">H", self.data, pos)[0]
            pos += 2
            code_off = code_len = None
            for _ in range(attrs):
                attr_name = self.utf8(struct.unpack_from(">H", self.data, pos)[0])
                attr_len = struct.unpack_from(">I", self.data, pos + 2)[0]
                if attr_name == "Code":
                    # body: max_stack(2) max_locals(2) code_length(4) code[]
                    code_len = struct.unpack_from(">I", self.data, pos + 10)[0]
                    code_off = pos + 14
                pos += 6 + attr_len
            self.methods.append((name, desc, code_off, code_len))

    def _skip_members(self, pos):
        count = struct.unpack_from(">H", self.data, pos)[0]
        pos += 2
        for _ in range(count):
            pos += 6
            attrs = struct.unpack_from(">H", self.data, pos)[0]
            pos += 2
            for _ in range(attrs):
                pos += 6 + struct.unpack_from(">I", self.data, pos + 2)[0]
        return pos

    def utf8(self, idx):
        entry = self.cp[idx]
        if entry is None or entry[0] != "Utf8":
            fail(f"CP #{idx} is not Utf8")
        return entry[1]

    def code(self, off, ln):
        return bytes(self.data[off : off + ln])

    def find_method(self, desc):
        hits = [m for m in self.methods if m[1] == desc and m[2] is not None]
        if len(hits) != 1:
            fail(f"expected exactly 1 method {desc}, found {len(hits)}")
        return hits[0]

    def find_methods(self, desc):
        return [m for m in self.methods if m[1] == desc and m[2] is not None]


def gate_at_head(cf: ClassFile, code: bytes, flavor: str) -> bool:
    """True when the method head loads the native gate flag."""
    if flavor == "lv10":
        return code[:3] == LV10_SIPUSH
    if code[0] == 0x12:  # ldc
        idx = code[1]
    elif code[0] == 0x13:  # ldc_w
        idx = struct.unpack_from(">H", code, 1)[0]
    else:
        return False
    entry = cf.cp[idx] if idx < len(cf.cp) else None
    return entry is not None and entry[0] == "Int" and entry[1] == NORMAL_GATE


def head_is_patched(code: bytes) -> bool:
    return code[0] == 0x04 and code[1] == 0xAC  # iconst_1; ireturn


def process_class(cf: ClassFile, sites, flavor: str, check: bool) -> bool:
    """Apply (or verify) this class's sites. Returns True if bytes changed."""
    changed = False
    for _cls, desc, kind, pc, target in sites:
        if kind == "ifne":
            # Obfuscation reuses descriptors under different names (the
            # allocator exists twice); the gated overload is the one whose
            # head loads the native flag.
            cands = cf.find_methods(desc)
            gated = [m for m in cands if gate_at_head(cf, cf.code(m[2], m[3]), flavor)]
            if len(cands) == 1:
                method = cands[0]
            elif len(gated) == 1:
                method = gated[0]
            else:
                fail(f"{desc}: {len(cands)} overloads, {len(gated)} gated")
            _name, _desc, off, ln = method
        else:
            _name, _desc, off, ln = cf.find_method(desc)
        code = cf.code(off, ln)
        if kind == "ifne":
            if check:
                if not (code[pc] == 0xA7 and pc + struct.unpack_from(">h", code, pc + 1)[0] == target):
                    fail(f"{desc}: goto gate-bypass missing at pc {pc}")
            else:
                if code[pc] != 0x9A:
                    fail(f"{desc}: expected ifne at pc {pc}, found {code[pc]:#x}")
                off_val = struct.unpack_from(">h", code, pc + 1)[0]
                if pc + off_val != target:
                    fail(f"{desc}: ifne at pc {pc} targets {pc + off_val}, expected {target}")
                if target - pc == 5 and not (code[pc + 3] == 0x01 and code[pc + 4] == 0xB0):
                    fail(f"{desc}: expected aconst_null/areturn after gate at pc {pc}")
                if target - pc == 6 and not (code[pc + 3] == 0x10 and code[pc + 4] == 0xF5 and code[pc + 5] == 0xAC):
                    fail(f"{desc}: expected bipush -11/ireturn after gate at pc {pc}")
                cf.data[off + pc] = 0xA7  # goto, same 16-bit offset
                changed = True
        elif kind == "headtrue":
            if check:
                if not head_is_patched(code):
                    fail(f"{desc}: iconst_1/ireturn head patch missing")
            else:
                if head_is_patched(code):
                    continue
                if not gate_at_head(cf, code, flavor):
                    fail(f"{desc}: head does not load the native gate flag")
                cf.data[off] = 0x04  # iconst_1
                cf.data[off + 1] = 0xAC  # ireturn
                changed = True
        else:
            fail(f"unknown site kind {kind}")
    return changed


def patch_aar(aar_path: Path, check: bool) -> None:
    flavor = "lv10" if "lv10" in aar_path.name else "normal"
    sites = LV10_SITES if flavor == "lv10" else NORMAL_SITES
    by_class = {}
    for site in sites:
        by_class.setdefault(site[0], []).append(site)

    with zipfile.ZipFile(aar_path) as aar:
        jar_bytes = aar.read("classes.jar")
        aar_infos = aar.infolist()

    jar_in = zipfile.ZipFile(io.BytesIO(jar_bytes))
    new_entries = {}
    jar_infos = jar_in.infolist()
    for cls, cls_sites in by_class.items():
        entry = cls + ".class"
        if entry not in jar_in.namelist():
            fail(f"{entry} not found in {aar_path.name}")
        cf = ClassFile(jar_in.read(entry))
        if process_class(cf, cls_sites, flavor, check):
            new_entries[entry] = bytes(cf.data)
            print(f"patched {entry}")
        elif check:
            print(f"verified {entry}")

    if check:
        print(f"{aar_path.name}: all {flavor} gate patches present")
        return

    jar_out = io.BytesIO()
    with zipfile.ZipFile(jar_out, "w", zipfile.ZIP_DEFLATED) as zout:
        for info in jar_infos:
            data = new_entries.get(info.filename)
            if data is None:
                data = jar_in.read(info.filename)
            zi = zipfile.ZipInfo(info.filename, info.date_time)
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = info.external_attr
            zout.writestr(zi, data)
    jar_in.close()

    tmp = aar_path.with_suffix(".aar.tmp")
    with zipfile.ZipFile(aar_path) as ain, zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as aout:
        for info in aar_infos:
            data = jar_out.getvalue() if info.filename == "classes.jar" else ain.read(info.filename)
            zi = zipfile.ZipInfo(info.filename, info.date_time)
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = info.external_attr
            aout.writestr(zi, data)
    tmp.replace(aar_path)
    print(f"{aar_path.name}: gate patches applied")


def main(argv):
    check = False
    args = []
    for a in argv[1:]:
        if a == "--check":
            check = True
        else:
            args.append(a)
    if len(args) != 1:
        fail("usage: patch_mundo_gate.py [--check] <aar-path>")
    path = Path(args[0])
    if not path.is_file():
        fail(f"no such file: {path}")
    patch_aar(path, check)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
