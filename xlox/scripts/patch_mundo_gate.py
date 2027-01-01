#!/usr/bin/env python3
"""Disable the MNative delivery gates inside the compiled LV10 Mundo AAR.

Reverse-engineering summary (see docs/PROJECT_MEMORY.md history):
The LV10 core gates the activity-launch wrap behind a native config
flag (gate id 15699, pushed with sipush) parsed with
Boolean.parseBoolean(MNative.get(15699, null)). When the flag does not
parse to "true" (null, "1", a Number, ...), the wrap returns null and
the intermediary silently drops every provider return (fbconnect).
(Since 4.5.0 the LV10 AAR is the only Mundo engine; the normal-core
AAR and its flavor were removed, so this script supports LV10 only.)

The gates patched here:

  1. the (Intent, String, IBinder, ActivityInfo) -> Intent wrap:
     `ifne <past-null-return>` becomes `goto <same target>`
  2. the (String, String, String) -> stub allocator (same transform)
  3. the (String, I) -> I helper returning -11 when gated off (same)
  4. every "()Z" flag getter in the touched classes: first instruction
     becomes `iconst_1; ireturn`

Four native 15706 sites are also replaced with the Android `Class` constants
required by their subsequent reflective constructor calls: ComponentName,
ActivityInfo, Intent, and ApplicationInfo.  Every byte sequence is checked
before writing.  Native numeric configuration keys and all other native calls
are deliberately unchanged.

Usage:
  patch_mundo_gate.py <aar-path>           # patch in place
  patch_mundo_gate.py --check <aar-path>   # verify patches present, no writes

Every site is asserted against the exact bytecode observed during
reverse engineering; the script aborts rather than guessing if
anything has drifted.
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
ALLOC_LV10_DESC = (
    "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)"
    "Ltop/bienvenido/date_24323/品牌;"
)
STRING_INT_DESC = "(Ljava/lang/String;I)I"
FIVE_ARG_DESC = (
    "(Landroid/os/IBinder;Landroid/content/Intent;"
    "Ltop/bienvenido/date_24323/品牌;Landroid/content/pm/ActivityInfo;Z)"
    "Landroid/content/Intent;"
)

# Native gate 15706 is also used as an offline class-token resolver.  At each
# of these four sites the result is used as both the Class.getConstructor(...)
# receiver and its own constructor parameter type.  The following checkcast
# and constructor signatures require ComponentName, ActivityInfo, Intent, or
# ApplicationInfo.  Keeping the native call here makes the loader depend on a
# server response even though the required classes are already in the APK.
# The byte sequence is replaced with an ldc_w of the existing Class constant;
# seven nop instructions preserve the original code length and every branch
# and exception-table offset.
CLASS_TOKEN_SITES = [
    # ComponentName(String, String), then Intent.setComponent(...).
    (
        "top/bienvenido/date_24323/公关", "赋能", FIVE_ARG_DESC, 24,
        "5c3cb0c0c604d27c5fa3b4f1cb853b4961c092eabec9250d0129843c974d93bb299ea5beb230e55b156d468b8bfdb05e99829dbf3e57ec19cf74105c09e82646",
        "android/content/ComponentName",
    ),
    # ActivityInfo(ActivityInfo), used before the guest brand is allocated.
    (
        "top/bienvenido/date_24323/公关", "赋能", WRAP_DESC, 43,
        "05da480a2e6b96101e23154016c6de50aa37a1fa9cf19c2866a1b796eb1e51af1faff776a7eaa0abfc9d7fe3ac3ab3c3d6c16ac3983b2c0178773527e23e00c1",
        "android/content/pm/ActivityInfo",
    ),
    # Intent(Intent), used by the final wrapper and by the other Intent
    # construction paths through the 公关.平台 Function0.
    (
        "top/bienvenido/date_24323/公关", "响应", "()Ljava/lang/Class;", 0,
        "1baa7e79d5ffd06c8f418924e9777c475cabffe9f04ce2ca2819c0b920422c4f0b558af304793ef9b11ef42457e7587c",
        "android/content/Intent",
    ),
    # ApplicationInfo() followed by ApplicationInfo(ApplicationInfo).
    (
        "top/bienvenido/date_24323/高地", "赋能", ALLOC_LV10_DESC, 38,
        "1235c11252c3956fa5eab4477be72753f17d83d31893aed8f6982430fbe8e868ffb1e9291c214d17ae9150c93231c334f4ffa46820fa62236334cec7ca6d073d",
        "android/content/pm/ApplicationInfo",
    ),
]

# (class internal name, descriptor, kind, pc, target, window)
# kind "ifne": pc points at the iload feeding the gate ifne; the whole
#   load+branch window (window bytes) is replaced with goto+nops so the
#   operand-stack height at the target matches the original branch edge.
#   (Flipping ifne alone would leave the flag on the stack; R8 and ART
#   both reject the resulting height mismatch at merge points.)
# kind "headtrue": require the gate load at pc 0; write iconst_1/ireturn.
LV10_SITES = [
    ("top/bienvenido/date_24323/公关", WRAP_DESC, "ifne", 36, 43, 5),
    ("top/bienvenido/date_24323/公关", "()Z", "headtrue", 0, None, 0),
    ("top/bienvenido/date_24323/高地", ALLOC_LV10_DESC, "ifne", 32, 38, 4),
    ("top/bienvenido/date_24323/体系", "()Z", "headtrue", 0, None, 0),
    ("top/bienvenido/date_24323/边界", STRING_INT_DESC, "ifne", 32, 39, 4),
]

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
                # References and NameAndType contain two u2 indices, not
                # two u4 values.  Reading >II here corrupts the resolved
                # indices even though the following entry stays aligned.
                self.cp[i] = (tag, struct.unpack_from(">HH", self.data, pos))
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

    def class_index(self, internal_name: str) -> int:
        """Return the unique CONSTANT_Class index for an internal name."""
        hits = []
        for index, entry in enumerate(self.cp):
            if entry is None or entry[0] != 7:
                continue
            if self.utf8(entry[1]) == internal_name:
                hits.append(index)
        if len(hits) != 1:
            fail(f"expected one class constant {internal_name}, found {len(hits)}")
        return hits[0]

    def string_index(self, value: str) -> int:
        """Return the unique CONSTANT_String index for a UTF-8 value."""
        hits = []
        for index, entry in enumerate(self.cp):
            if entry is None or entry[0] != 8:
                continue
            if self.utf8(entry[1]) == value:
                hits.append(index)
        if len(hits) != 1:
            fail(f"expected one string constant {value[:32]}..., found {len(hits)}")
        return hits[0]

    def method_ref_index(self, owner: str, name: str, desc: str) -> int:
        """Return the unique Methodref/InterfaceMethodref index."""
        hits = []
        for index, entry in enumerate(self.cp):
            if entry is None or entry[0] not in (10, 11):
                continue
            class_ref, name_type_ref = entry[1]
            class_entry = self.cp[class_ref]
            name_type_entry = self.cp[name_type_ref]
            if class_entry is None or class_entry[0] != 7:
                continue
            if name_type_entry is None or name_type_entry[0] != 12:
                continue
            name_index, desc_index = name_type_entry[1]
            if (self.utf8(class_entry[1]) == owner
                    and self.utf8(name_index) == name
                    and self.utf8(desc_index) == desc):
                hits.append(index)
        if len(hits) != 1:
            fail(f"expected one method reference {owner}.{name}{desc}, "
                 f"found {len(hits)}")
        return hits[0]

    def code(self, off, ln):
        return bytes(self.data[off : off + ln])

    def find_method(self, desc):
        hits = [m for m in self.methods if m[1] == desc and m[2] is not None]
        if len(hits) != 1:
            fail(f"expected exactly 1 method {desc}, found {len(hits)}")
        return hits[0]

    def find_methods(self, desc):
        return [m for m in self.methods if m[1] == desc and m[2] is not None]


def gate_at_head(code: bytes) -> bool:
    """True when the method head loads the LV10 native gate flag (sipush 15699)."""
    return code[:3] == LV10_SIPUSH


def head_is_patched(code: bytes) -> bool:
    return code[0] == 0x04 and code[1] == 0xAC  # iconst_1; ireturn


NATIVE_CLASS_METHOD_OWNER = "top/bienvenido/mundo/common/initialize/MNative"
NATIVE_CLASS_METHOD_NAME = "赋能"
NATIVE_CLASS_METHOD_DESC = "(ILjava/io/Serializable;)Ljava/lang/Object;"


def token_sequences(cf: ClassFile, site):
    """Build the exact original and replacement byte sequences for a site."""
    _cls, _name, _desc, _pc, key, target = site
    key_index = cf.string_index(key)
    native_index = cf.method_ref_index(
        NATIVE_CLASS_METHOD_OWNER, NATIVE_CLASS_METHOD_NAME,
        NATIVE_CLASS_METHOD_DESC)
    # ldc_w key; sipush 15706; swap; invokestatic MNative.赋能
    original = (b"\x13" + struct.pack(">H", key_index)
                + b"\x11\x3d\x5a\x5f\xb8" + struct.pack(">H", native_index))
    # ldc_w target Class; nop × 7.  The original sequence is ten bytes.
    patched = (b"\x13" + struct.pack(">H", cf.class_index(target))
               + b"\x00" * 7)
    if len(original) != 10 or len(patched) != 10:
        fail("internal class-token sequence length error")
    return original, patched


def process_token_sites(cf: ClassFile, class_name: str, check: bool) -> bool:
    """Replace only the four bytecode-asserted native class-token sites."""
    changed = False
    for site in CLASS_TOKEN_SITES:
        cls, name, desc, pc, key, target = site
        if cls != class_name:
            continue
        original, patched = token_sequences(cf, site)
        candidates = []
        for method in cf.methods:
            method_name, method_desc, off, ln = method
            if method_name != name or method_desc != desc or off is None:
                continue
            code = cf.code(off, ln)
            if len(code) < pc + len(original):
                continue
            actual = code[pc:pc + len(original)]
            if actual == original or actual == patched:
                candidates.append((method, actual))
        if len(candidates) != 1:
            fail(f"{cls}.{name}{desc}: expected one asserted native "
                 f"class-token site at pc {pc}, found {len(candidates)}")
        method, actual = candidates[0]
        if check:
            if actual != patched:
                fail(f"{cls}.{name}{desc}: class-token patch missing at "
                     f"pc {pc} ({target})")
            continue
        if actual == patched:
            continue
        off = method[2]
        cf.data[off + pc:off + pc + len(patched)] = patched
        changed = True
        print(f"patched class token {target} in {cls}.{name}{desc} at pc {pc}")
    return changed


def gate_bypass_present(code: bytes, pc: int, target: int, window: int) -> bool:
    """Recognize the exact goto+nop form emitted by this script."""
    return (pc + window <= len(code)
            and code[pc] == 0xA7
            and pc + struct.unpack_from(">h", code, pc + 1)[0] == target
            and all(b == 0 for b in code[pc + 3:pc + window]))


def process_class(cf: ClassFile, sites, check: bool) -> bool:
    """Apply (or verify) this class's sites. Returns True if bytes changed."""
    changed = False
    class_name = sites[0][0]
    for _cls, desc, kind, pc, target, window in sites:
        if kind == "ifne":
            # Obfuscation reuses descriptors under different names (the
            # allocator exists twice); the gated overload is the one whose
            # head loads the native flag.
            cands = cf.find_methods(desc)
            gated = [m for m in cands if gate_at_head(cf.code(m[2], m[3]))]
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
                if not gate_bypass_present(code, pc, target, window):
                    fail(f"{desc}: goto gate-bypass missing at pc {pc}")
            else:
                if gate_bypass_present(code, pc, target, window):
                    continue
                if code[pc] == 0x15:  # iload <n>
                    ifne_pc = pc + 2
                elif 0x1A <= code[pc] <= 0x1D:  # iload_<n>
                    ifne_pc = pc + 1
                else:
                    fail(f"{desc}: expected iload feeding gate ifne at pc {pc}")
                if ifne_pc + 3 - pc != window:
                    fail(f"{desc}: gate window at pc {pc} is {ifne_pc + 3 - pc} bytes, expected {window}")
                if code[ifne_pc] != 0x9A:
                    fail(f"{desc}: expected ifne at pc {ifne_pc}, found {code[ifne_pc]:#x}")
                off_val = struct.unpack_from(">h", code, ifne_pc + 1)[0]
                if ifne_pc + off_val != target:
                    fail(f"{desc}: ifne at pc {ifne_pc} targets {ifne_pc + off_val}, expected {target}")
                tail = code[ifne_pc + 3 : ifne_pc + 6]
                if target - ifne_pc == 5 and tail[:2] != b"\x01\xb0":
                    fail(f"{desc}: expected aconst_null/areturn after gate at pc {ifne_pc}")
                if target - ifne_pc == 6 and tail != b"\x10\xf5\xac":
                    fail(f"{desc}: expected bipush -11/ireturn after gate at pc {ifne_pc}")
                delta = target - pc
                cf.data[off + pc] = 0xA7  # goto
                cf.data[off + pc + 1] = (delta >> 8) & 0xFF
                cf.data[off + pc + 2] = delta & 0xFF
                for p in range(pc + 3, pc + window):
                    cf.data[off + p] = 0x00  # nop padding
                changed = True
        elif kind == "headtrue":
            if check:
                if not head_is_patched(code):
                    fail(f"{desc}: iconst_1/ireturn head patch missing")
            else:
                if head_is_patched(code):
                    continue
                if not gate_at_head(code):
                    fail(f"{desc}: head does not load the native gate flag")
                cf.data[off] = 0x04  # iconst_1
                cf.data[off + 1] = 0xAC  # ireturn
                changed = True
        else:
            fail(f"unknown site kind {kind}")
    if process_token_sites(cf, class_name, check):
        changed = True
    return changed


def patch_aar(aar_path: Path, check: bool) -> None:
    if "lv10" not in aar_path.name:
        fail(f"{aar_path.name}: only the LV10 Mundo AAR is supported "
             "(the normal core was removed in 4.5.0)")
    sites = LV10_SITES
    by_class = {}
    for site in sites:
        by_class.setdefault(site[0], []).append(site)
    for site in CLASS_TOKEN_SITES:
        if site[0] not in by_class:
            fail(f"class-token site has no gate-processing class: {site[0]}")

    with zipfile.ZipFile(aar_path) as aar:
        jar_bytes = aar.read("classes.jar")
        aar_infos = aar.infolist()

    jar_in = zipfile.ZipFile(io.BytesIO(jar_bytes))
    new_entries = {}
    changed_any = False
    jar_infos = jar_in.infolist()
    for cls, cls_sites in by_class.items():
        entry = cls + ".class"
        if entry not in jar_in.namelist():
            fail(f"{entry} not found in {aar_path.name}")
        cf = ClassFile(jar_in.read(entry))
        if process_class(cf, cls_sites, check):
            new_entries[entry] = bytes(cf.data)
            changed_any = True
            print(f"patched {entry}")
        elif check:
            print(f"verified {entry}")

    if check:
        print(f"{aar_path.name}: all LV10 gate and class-token patches present")
        return

    if not changed_any:
        print(f"{aar_path.name}: all LV10 gate and class-token patches already present")
        jar_in.close()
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
    print(f"{aar_path.name}: gate and class-token patches applied")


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
