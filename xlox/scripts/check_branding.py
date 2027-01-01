#!/usr/bin/env python3
"""Single-brand/channel gates for the Anoy LV10 build (4.5.0+).
Without args: static checks, no Android SDK.
With Anoy.apk: also inspect the compiled package/resources.
"""
from __future__ import annotations
import glob
import os
from pathlib import Path
import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / 'app'
failures = []
checks = 0


def annotation(message):
    if os.environ.get('GITHUB_ACTIONS'):
        print('::error title=Brand/channel APK check::' + str(message).replace('%', '%25').replace('\r', '%0D').replace('\n', '%0A'))


def gate(condition, message):
    global checks
    checks += 1
    print(('PASS  ' if condition else 'FAIL  ') + message)
    if not condition:
        failures.append(message)
        annotation(message)


def strings(path):
    return {e.attrib['name']: ''.join(e.itertext()) for e in ET.parse(path).getroot().findall('string')}


def compiled_sdk_value(manifest, name):
    # Old aapt2: android:minSdkVersion(...)= (type 0x10)0x15
    # New aapt2: http://schemas.android.com/apk/res/android:minSdkVersion(...)=21
    match = re.search(r'android:' + re.escape(name)
                      + r'\([^)]*\)\s*=\s*(?:\(type 0x1[01]\)\s*)?(0x[0-9a-fA-F]+|[0-9]+)(?=\s|$)', manifest)
    return int(match[1], 0) if match else None


def manifest_resource_id(manifest, name):
    match = re.search(r'android:' + re.escape(name)
                      + r'\([^)]*\)\s*=\s*@(?:0x)?([0-9a-fA-F]+)(?=\s|$)', manifest)
    return int(match[1], 16) if match else None


def drawable_resource_id(resources, name):
    match = re.search(r'^\s*resource\s+(0x[0-9a-fA-F]+)\s+[^\n]*\bdrawable/'
                      + re.escape(name) + r'(?=\s|$)', resources, re.M)
    return int(match[1], 16) if match else None


gate(all(compiled_sdk_value(xml, 'minSdkVersion') == number for xml, number in (
    ('A: android:minSdkVersion(0x0101020c)=(type 0x10)0x15', 21),
    ('A: http://schemas.android.com/apk/res/android:minSdkVersion(0x0101020c)=21', 21),
    ('A: http://schemas.android.com/apk/res/android:minSdkVersion(0x0101020c)=23', 23),
    ('A: android:targetSdkVersion(0x01010270)=28', None),
)), 'compiled SDK parser accepts both aapt2 formats without masking changed SDK values')
gate(all(manifest_resource_id(xml, 'roundIcon') == 0x7f080123 for xml in (
    'A: android:roundIcon(0x0101052c)=@0x7f080123',
    'A: http://schemas.android.com/apk/res/android:roundIcon(0x0101052c)=@0x7f080123',
)) and all(drawable_resource_id(xml, 'ic_launcher_round') == 0x7f080123 for xml in (
    '    resource 0x7f080123 drawable/ic_launcher_round\n',
    '    resource 0x7f080123 com.xlox:drawable/ic_launcher_round\n',
)) and drawable_resource_id('resource 0x7f080123 drawable/ic_launcher_round_extra\n', 'ic_launcher_round') is None,
     'compiled icon reference parser accepts aapt2 formats without confusing similarly named resources')

main = strings(APP / 'src/main/res/values/strings.xml')
gate(main['app_name'] == 'Anoy', 'launcher/app name is Anoy')
gate(main['telegram_url'] == 'https://t.me/libAkAudioVisiual', 'Anoy Telegram contact is unchanged')
gate(not (APP / 'src/kenny').exists(), 'discontinued Kenny flavor source set is absent')

gradle = (APP / 'build.gradle').read_text()
gate("namespace 'com.xlox'" in gradle
     and gradle.count("applicationId 'com.xlox'") == 2
     and 'com.kennypvt' not in gradle,
     'the Anoy build keeps the com.xlox package/JNI identity; no KennyPvt package remains')
gate("arguments 'RELEASE_CHANNEL=anoylv10'" in gradle
     and "arguments 'RELEASE_CHANNEL=anoy'" not in gradle,
     'native build uses the LV10 channel argument only')
gate("anoyImplementation files('libs/mundo-release.aar')" not in gradle
     and "anoylv10Implementation files('libs/mundo-release-lv10_patched.aar')" in gradle
     and "includes: ['recommendpermission-release.aar']" in gradle,
     'the LV10 mundo engine is the only linked engine; the normal-core AAR is removed')
gate(not (APP / 'libs' / 'mundo-release.aar').exists()
     and all((APP / 'libs' / name).is_file() for name in
             ('mundo-release-lv10_patched.aar', 'recommendpermission-release.aar')),
     'only the LV10 engine (plus the permission helper) is bundled in app/libs')
gate(not (APP / 'src/main/assets' / 'via.apk').exists()
     and not (APP / 'src/main/java/com/xlox/utils/ViaPatch.java').is_file(),
     'no bundled Via helper; every web login uses the loader login browser')
gate("anoylv10Implementation platform('org.jetbrains.kotlin:kotlin-bom:2.1.21')" in gradle,
     'lv10 variant aligns kotlin-stdlib 2.1.21 (HexFormat used by lv10 storage classes)')
gate('-DLOADER_KENNY=1' not in (APP / 'src/main/jni/Android.mk').read_text(),
     'native build has no discontinued Kenny variant')
header = APP / 'src/main/jni/panel_config.h'
macros = subprocess.run(['cpp', '-dM', str(header)], check=True, capture_output=True, text=True).stdout
gate('/api/lib/version?channel=anoy"' in macros
     and '/api/lib/download?channel=anoy"' in macros,
     'anoy: native version/download endpoints select the Anoy channel')
gate('#define ANOY_TELEGRAM_URL "https://t.me/libAkAudioVisiual"' in macros,
     'anoy: native Telegram contact agrees with the flavor resources')

java = APP / 'src/main/java/com/xlox'
lib_client = (java / 'utils/Downtwo.java').read_text()
app_client = (java / 'utils/AppUpdater.java').read_text()
gate('appendQueryParameter("channel", BuildConfig.RELEASE_CHANNEL)' in lib_client
     and 'BuildConfig.PANEL_BASE_URL' in lib_client
     and '&channel=" + BuildConfig.RELEASE_CHANNEL' in app_client,
     'Java manifest/version/download/APK checks use the compiled channel (including fallbacks)')
gate('app.getPackageName().equals(info.packageName)' in app_client
     and 'BuildConfig.APPLICATION_ID + ".APP_INSTALL_STATUS"' in app_client,
     'APK package validation and installer callbacks are isolated by application ID')
gate('BuildConfig.DISPLAY_BRAND' in (java / 'MAct.java').read_text(), 'support info uses the correct display brand')
game_targets = (java / 'utils/GameTarget.java').read_text()
lib_manager = (java / 'utils/LibManager.java').read_text()
gate('BGMI("com.pubg.imobile", "libbgmi.so", "BGMI");' in game_targets
     and 'BGMI_AIR' not in game_targets and 'bgmilite' not in game_targets
     and 'public static final String LIB_NAME = GameTarget.BGMI.libraryName;' in lib_manager
     and 'return libFile(context, GameTarget.BGMI);' in lib_manager
     and 'new File(loaderDir(context), game.libraryName)' in lib_manager,
     'the BGMI-only package/library identity is retained')
workflow = (ROOT.parent / '.github/workflows/build-xlox.yml').read_text()
gate(all(task in workflow for task in (':app:assembleAnoylv10Release', 'dist/Anoy-XLOX-loader.apk'))
     and not re.search(r'gh\s+release\s+delete|git/refs/tags|publish-release\.mjs', workflow),
     'one workflow builds/uploads the Anoy LV10 APK (panel asset name kept) without deleting releases')

if len(sys.argv) > 1:
    if len(sys.argv) != 2:
        sys.exit('usage: check_branding.py [Anoy.apk]')
    sdk = os.environ.get('ANDROID_SDK_ROOT') or os.environ.get('ANDROID_HOME') or ''
    tools = sorted(glob.glob(str(Path(sdk) / 'build-tools/*/aapt2')))
    if not tools:
        sys.exit('aapt2 not found under ANDROID_SDK_ROOT/build-tools')
    def aapt(*args):
        result = subprocess.run([tools[-1], 'dump', *args], capture_output=True, text=True)
        if result.returncode:
            annotation(f'aapt2 {args[0]}: {result.stderr[:2000]}')
            sys.exit(result.returncode)
        return result.stdout

    for apk, package, brand in zip(sys.argv[1:], ('com.xlox',), ('Anoy',)):
        badging = aapt('badging', apk)
        summary = '\n'.join(line for line in badging.splitlines() if re.match(r'package:|application-label:|sdkVersion:|targetSdkVersion:', line))
        print(summary)
        gate(f"package: name='{package}'" in badging and "application-label:'Anoy'" in badging,
             f'{brand}: compiled APK has the correct package and app label')
        if f"package: name='{package}'" not in badging or "application-label:'Anoy'" not in badging:
            annotation(summary)
        expected_name = re.search(r"(?m)^\s*versionName\s+'([^']+)'", gradle)[1]
        expected_code = re.search(r"(?m)^\s*versionCode\s+(\d+)", gradle)[1]
        gate(f"versionCode='{expected_code}'" in badging and f"versionName='{expected_name}'" in badging,
             f'{brand}: compiled version is {expected_name} ({expected_code})')
        # Check the authoritative compiled uses-sdk attributes. aapt2's
        # badging labels vary across build-tools; resource XML integer values
        # are stable and must be EXACTLY 21 / 28 for container compatibility.
        manifest = aapt('xmltree', '--file', 'AndroidManifest.xml', apk)
        minimum = compiled_sdk_value(manifest, 'minSdkVersion')
        target = compiled_sdk_value(manifest, 'targetSdkVersion')
        sdk_lines = '\n'.join(line.strip() for line in manifest.splitlines() if re.search('minSdkVersion|targetSdkVersion', line))
        if os.environ.get('GITHUB_ACTIONS'):
            metadata = f'{brand}: {summary}\n{sdk_lines}'
            print('::notice title=Compiled APK metadata::' + metadata.replace('%', '%25').replace('\r', '%0D').replace('\n', '%0A'))
        gate(minimum == 21 and target == 28,
             f'{brand}: compiled minSdk={minimum}, targetSdk={target} (required 21 / 28)')
        if minimum != 21 or target != 28:
            annotation(sdk_lines or 'Compiled uses-sdk attributes were not found in the aapt2 XML dump.')
        dump = aapt('resources', apk)
        for attribute, resource in (('icon', 'ic_launcher'),
                                    ('roundIcon', 'ic_launcher')):
            actual_id = manifest_resource_id(manifest, attribute)
            expected_id = drawable_resource_id(dump, resource)
            gate(expected_id is not None and actual_id == expected_id,
                 f'{brand}: compiled {attribute} selects drawable/{resource}')
        with ZipFile(apk) as package_zip:
            gate('assets/licenses/KENNY_ARTWORK.md' not in package_zip.namelist(),
                 f'{brand}: discontinued Kenny artwork provenance is absent')
        contact_block = re.search(r'(?ms)^\s*resource [^\n]*\bstring/telegram_url[^\n]*\n(.*?)(?=^\s*resource |\Z)', dump)
        gate(bool(contact_block and 'https://t.me/libAkAudioVisiual' in contact_block[1]),
             f'{brand}: compiled Telegram resource points to the correct contact')

print(f'\n{checks - len(failures)}/{checks} branding/channel gates passed')
sys.exit(bool(failures))
