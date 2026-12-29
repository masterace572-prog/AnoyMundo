#!/usr/bin/env python3
"""Report an AAR's manifest, classes, native libraries, ABIs and dependencies.

Read-only. Used by the isolated Mundo AAR test workflow so the compatibility
report is produced the same way every time, with no local SDK needed.
"""
import argparse
import collections
import hashlib
import re
import sys
import zipfile
from pathlib import Path


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('aar')
    a = ap.parse_args()
    path = Path(a.aar)
    if not path.is_file():
        sys.exit(f'no such AAR: {path}')

    data = path.read_bytes()
    print(f'AAR       : {path}')
    print(f'size      : {len(data)} bytes')
    print(f'sha256    : {hashlib.sha256(data).hexdigest()}')
    print()

    with zipfile.ZipFile(path) as z:
        names = z.namelist()

        print('== entries ==')
        for n in sorted(names):
            if not n.endswith('/'):
                print(f'  {z.getinfo(n).file_size:>9}  {n}')
        print()

        print('== native libraries / ABIs ==')
        abis = collections.defaultdict(list)
        for n in names:
            # jni/<abi>/libX.so  -> parts == ['jni', '<abi>', 'libX.so']
            if n.startswith('jni/') and n.endswith('.so'):
                parts = n.split('/')
                if len(parts) == 3:
                    abis[parts[1]].append(parts[2])
        if not abis:
            print('  none')
        for abi in sorted(abis):
            print(f'  {abi}: {", ".join(sorted(abis[abi]))}')
        expected = {'arm64-v8a'}
        extra = set(abis) - expected
        missing = expected - set(abis)
        if extra:
            print(f'  NOTE: extra ABIs ignored by this build (abiFilters arm64-v8a): {sorted(extra)}')
        if missing:
            print(f'  WARNING: no arm64-v8a libraries - the APK will fail at runtime on '
                  f'arm64 devices: {sorted(missing)}')
        print()

        print('== manifest ==')
        if 'AndroidManifest.xml' in names:
            xml = z.read('AndroidManifest.xml').decode('utf-8', 'replace')
            pkg = re.search(r'package="([^"]+)"', xml)
            print(f'  package: {pkg.group(1) if pkg else "?"}')
            perms = sorted(set(re.findall(r'<uses-permission[^>]*android:name="([^"]+)"', xml)))
            print(f'  permissions ({len(perms)}):')
            for p in perms:
                print(f'    {p}')
            feats = sorted(set(re.findall(r'<uses-feature[^>]*android:name="([^"]+)"', xml)))
            if feats:
                print(f'  features: {", ".join(feats)}')
            comps = collections.Counter(re.findall(r'<(activity|service|receiver|provider)\b', xml))
            print(f'  components: {dict(comps)}')
            exported = len(re.findall(r'android:exported="true"', xml))
            print(f'  exported="true" components: {exported}')
            for kw in ('BIND_VPN_SERVICE', 'SYSTEM_ALERT_WINDOW', 'REQUEST_INSTALL_PACKAGES',
                       'QUERY_ALL_PACKAGES', 'MANAGE_EXTERNAL_STORAGE'):
                if kw in xml:
                    print(f'  sensitive: {kw} referenced')
            min_sdk = re.search(r'minSdkVersion="(\d+)"', xml)
            print(f'  minSdkVersion: {min_sdk.group(1) if min_sdk else "not declared"}')
        else:
            print('  no AndroidManifest.xml')
        print()

        print('== classes ==')
        if 'classes.jar' in names:
            with zipfile.ZipFile(__import__('io').BytesIO(z.read('classes.jar'))) as cj:
                classes = [n for n in cj.namelist() if n.endswith('.class')]
                print(f'  {len(classes)} classes')
                pkgs = collections.Counter('/'.join(n.split('/')[:3]) for n in classes)
                for k, v in pkgs.most_common(15):
                    print(f'    {v:>5}  {k}')
                api = sorted({n[:-len('.class')] for n in classes
                              if n.startswith('net_62v/') and '$' not in n})
                print(f'  app-facing API packages: {api or "none"}')
        else:
            print('  no classes.jar')
        print()

        print('== dependencies ==')
        found = False
        for n in ('pom.properties', 'META-INF/com/android/build/gradle/aar-metadata.properties'):
            if n in names:
                print(f'  {n}:')
                for line in z.read(n).decode('utf-8', 'replace').strip().splitlines():
                    print(f'    {line}')
                found = True
        if not found:
            print('  no pom.properties (no declared Maven dependencies)')
        if 'proguard.txt' in names:
            keep = sum(1 for l in z.read('proguard.txt').decode('utf-8', 'replace').splitlines()
                       if l.strip().startswith(('-keep', '-keepclass', '-keepclasses')))
            print(f'  proguard.txt: {keep} keep rules')


if __name__ == '__main__':
    main()
