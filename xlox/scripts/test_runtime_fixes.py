#!/usr/bin/env python3
"""Run credential-free JVM regressions and Android wiring checks.

CI uses its JDK's javac. For a local JRE-only environment, JAVA and ECJ_JAR may
point at an Eclipse Java compiler; no tools/dependencies are downloaded here.
Optional APK arguments additionally check the actual merged callback manifest.
"""
from __future__ import annotations

import hashlib
from io import BytesIO
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import unittest
from zipfile import ZipFile
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'app/src/main/java/com/xlox'
RES = ROOT / 'app/src/main/res'
ANDROID = '{http://schemas.android.com/apk/res/android}'
TOOLS = '{http://schemas.android.com/tools}'
MANIFEST = ROOT / 'app/src/main/AndroidManifest.xml'


class AndroidWiring(unittest.TestCase):
    def test_lv10_mundo_is_the_only_dependency(self):
        # 4.5.0 ships the LV10 engine only; the normal-core AAR was removed.
        self.assertFalse((ROOT / 'app/libs/mundo-release.aar').exists())
        gradle = (ROOT / 'app/build.gradle').read_text()
        self.assertIn("implementation fileTree(dir: 'libs', includes: ['recommendpermission-release.aar'])", gradle)
        self.assertNotIn("anoyImplementation files('libs/mundo-release.aar')", gradle)
        self.assertIn("anoylv10Implementation files('libs/mundo-release-lv10_patched.aar')", gradle)
        lv10 = ROOT / 'app/libs/mundo-release-lv10_patched.aar'
        self.assertEqual(hashlib.sha256(lv10.read_bytes()).hexdigest(), '514203800f7007c67484cf842f42afd162453498a0725d0c1d97030f8677d37d')
        self.assertNotIn('test-inputs', gradle)
        self.assertNotIn('checkAnoyReleaseAarMetadata', gradle)
        for value in ('minSdk 21', 'targetSdk 28', 'compileSdk 36'):
            self.assertIn(value, gradle)
        self.assertIn('versionCode 64', gradle)
        self.assertIn("versionName '4.6.10'", gradle)

    def test_mundo_native_delivery_gates_are_bypassed(self):
        # The LV10 core gates activity-launch delivery behind a native flag
        # (gate 15699 via sipush) parsed with Boolean.parseBoolean. Any
        # answer other than "true" makes the wrap return null and provider
        # returns (fbconnect) are silently dropped inside the engine.
        # patch_mundo_gate.py flips those branches to unconditional gotos;
        # enforce that here so a swapped or regenerated AAR fails loudly
        # instead of breaking login again.
        script = ROOT / 'scripts/patch_mundo_gate.py'
        aar_name = 'mundo-release-lv10_patched.aar'
        result = subprocess.run(
            [sys.executable, str(script), '--check', str(ROOT / 'app/libs' / aar_name)],
            capture_output=True, text=True)
        self.assertEqual(result.returncode, 0, f'{aar_name}: {result.stdout} {result.stderr}')

    def test_facebook_login_is_cloned_inside_the_loader(self):
        # Facebook sign-in opens in the loader's contained WebView and the
        # fbconnect return goes through the engine core intermediary
        # first (it owns the pending login transaction; direct handler
        # launch is only the fallback). No exported catcher and no
        # binder/instrumentation hooks remain.
        app = ET.parse(MANIFEST).getroot().find('application')
        names = [e.get(ANDROID + 'name') for e in app]
        self.assertNotIn('.ProviderLoginCatcherActivity', names)
        box = (JAVA / 'BoxApplication.java').read_text()
        self.assertGreaterEqual(box.count('installGameWebRouting(false)'), 2)
        self.assertNotIn('ProviderLogin', box)
        browser = (JAVA / 'GameWebLoginActivity.java').read_text()
        self.assertIn('resolveGuestHandler(uri, component)', browser)
        self.assertIn('MetaPackageManager.resolveActivityInfo', browser)
        self.assertIn('MetaActivityManager.launchIntent(scoped, GameLoginRouter.USER)', browser)
        # Core intermediary delivery (EXTRA_INTENT handoff) comes first;
        # the direct guest launch is reachable only as its fallback.
        self.assertLess(browser.index('Intent.EXTRA_INTENT'),
                        browser.index('MetaActivityManager.launchIntent(scoped, GameLoginRouter.USER)'))
        self.assertIn('gameWebRetry', browser)
        self.assertFalse((JAVA / 'utils/ProviderLoginBinderProxy.java').exists())
        self.assertFalse((JAVA / 'utils/ProviderLoginInstrumentation.java').exists())
        self.assertFalse((JAVA / 'ProviderLoginCatcherActivity.java').exists())
        policy = (JAVA / 'utils/GameWebPolicy.java').read_text()
        self.assertNotIn('twitter.com', policy)
        self.assertNotIn('.x.com', policy)
        self.assertNotIn('com.android.chrome', policy)

    def test_no_login_fix_hacks_remain(self):
        # Clean-source rule (4.5.0): no binder proxy, no instrumentation,
        # no browser lock, no diagnostics counters. The routing chain is
        # the plain service-interpreter install and the WebView keeps
        # its primitive-extras return delivery only.
        routing = (JAVA / 'utils/GameWebRouting.java').read_text()
        self.assertNotIn('ProviderLoginBinderProxy', routing)
        self.assertNotIn('reassert', routing)
        self.assertNotIn('isLockedExternalWeb', routing)
        self.assertIn('addServiceInterpreter', routing)
        policy = (JAVA / 'utils/GameWebPolicy.java').read_text()
        self.assertNotIn('isBrowserPackage', policy)
        self.assertNotIn('isLockedExternalWeb', policy)
        self.assertNotIn('BROWSERS', policy)
        self.assertIn('isWebPage', (JAVA / 'utils/GameWebNavigator.java').read_text())
        self.assertIn('public static boolean isWebPage', policy)
        self.assertIn('private GameWebPolicy()', policy)
        self.assertNotIn('Login fix: ', (JAVA / 'MAct.java').read_text())
        self.assertNotIn('Web login: ', (JAVA / 'MAct.java').read_text())
        self.assertNotIn('loginFix=', (JAVA / 'utils/LibManager.java').read_text())
        self.assertNotIn('ProviderLoginInstrumentation',
                         (ROOT / 'app/proguard-rules.pro').read_text())
        browser = (JAVA / 'GameWebLoginActivity.java').read_text()
        self.assertNotIn('resolveCallbackHandler', browser)
        self.assertNotIn('watchdog', browser)
        self.assertNotIn('webLoginSummary', browser)
        self.assertIn('MetaActivityManager.launchIntent', browser)

    def test_guest_login_helpers_clone_facebook_and_via(self):
        # Setup pre-clones both helpers: Facebook app login always uses the
        # cloned real Facebook app (host install, splits included, no web
        # variant); every other web login/link uses the bundled Via APK
        # cloned the same way. Neither may fall back to host Chrome.
        guests = (JAVA / 'utils/GuestApps.java').read_text()
        self.assertIn('com.facebook.katana', guests)
        self.assertIn('mark.via.gp', guests)
        self.assertIn('MetaApplicationInstaller.cloneApp', guests)
        self.assertIn('MetaApplicationInstaller.installAppByPath', guests)
        self.assertIn('MetaApplicationInstaller.installAppsByPath', guests)
        self.assertIn('MetaActivityManager.launchAppWithSplash', guests)
        self.assertIn('openLinkInVia', guests)
        # Proper clone error handling: stale clones refresh (inner copy
        # uninstalled first, never the game), missing space and a hung
        # clone are reported distinctly instead of spinning forever.
        self.assertIn('uninstallAppFully', guests)
        self.assertIn('isStaleClone', guests)
        self.assertIn('NO_SPACE', guests)
        self.assertIn('TIMED_OUT', guests)
        self.assertIn('verifyApk', guests)
        # Via's first-run welcome is pre-accepted (agreement2=1 in the
        # clone's settings.xml) so web logins open without a manual tap.
        self.assertIn('preAgreeVia', guests)
        self.assertIn('obtainAppDataDir', guests)
        self.assertIn('agreement2', guests)
        self.assertIn('settings.xml', guests)
        # Facebook app login is optional (default weblogin in the
        # built-in browser): the clone is gated by a Settings pref
        # and can be installed/removed manually from Settings.
        self.assertIn('isFacebookAppEnabled', guests)
        self.assertIn('KEY_FB_APP_ENABLED', guests)
        self.assertIn('removeFacebook', guests)
        self.assertIn('facebookCloneState', guests)
        # Crash-hardening: routing fails open (never throws into the
        # game), the fallback WebView is lazy (FB/Via paths never create
        # one), and setup verification is memoized per process.
        self.assertIn('redirectInternal',
                      (JAVA / 'utils/GameWebRouting.java').read_text())
        self.assertIn('defaultResult',
                      (JAVA / 'utils/GameWebCallRouter.java').read_text())
        login_activity = (JAVA / 'GameWebLoginActivity.java').read_text()
        self.assertIn('ensureWebView', login_activity)
        self.assertIn('gameWebContainer',
                      (RES / 'layout/activity_game_web_login.xml').read_text())
        self.assertNotIn('R.id.gameWebView', login_activity)
        self.assertIn('PREPARE_MEMO_TTL_MS', guests)
        # Crash diagnostics: a sanitized, shareable stack log written by
        # the crash handler installed at Application startup, plus the
        # loader load error (redacted) in support reports.
        self.assertTrue((JAVA / 'utils/CrashLog.java').is_file())
        self.assertIn('crash_last.txt', (JAVA / 'utils/CrashLog.java').read_text())
        self.assertIn('CrashLog.write', (JAVA / 'utils/CrashSignal.java').read_text())
        self.assertIn('CrashSignal.install', (JAVA / 'BoxApplication.java').read_text())
        self.assertIn('Loader error: ', (JAVA / 'MAct.java').read_text())
        # Game-process start can never throw into the container. The
        # Loader library always loads (its old Settings toggle was
        # removed); Facebook clone controls live in Settings instead.
        box = (JAVA / 'BoxApplication.java').read_text()
        self.assertIn('onVirtualProcessStartedInternal', box)
        self.assertNotIn('isLibEnabled', box)
        self.assertNotIn('KEY_LIB_ENABLED', (JAVA / 'utils/LibManager.java').read_text())
        settings_layout = (RES / 'layout/page_settings.xml').read_text()
        self.assertNotIn('settingsLibraryRow', settings_layout)
        self.assertIn('settingsFbAppRow', settings_layout)
        self.assertNotIn('settingsFbInstallRow', settings_layout)
        self.assertNotIn('settingsFbRemoveRow', settings_layout)
        self.assertIn('R.id.settingsFbApp', (JAVA / 'MAct.java').read_text())
        self.assertIn('GuestApps.removeFacebook', (JAVA / 'MAct.java').read_text())
        self.assertIn('CORE_INTERMEDIARY', (JAVA / 'GameWebLoginActivity.java').read_text())
        self.assertIn('R.string.game_login_no_space',
                      (JAVA / 'GameWebLoginActivity.java').read_text())
        identity = (JAVA / 'utils/DeviceIdentity.java').read_text()
        self.assertIn('verifyWrittenState', identity)
        self.assertIn('acquireStateLock', identity)
        self.assertIn('device_id_restore_failed',
                      (JAVA / 'MAct.java').read_text())
        self.assertIn('prepareLoginHelpers', guests)
        self.assertIn('prepareLoginHelpers', (JAVA / 'MAct.java').read_text())
        self.assertTrue((ROOT / 'app/src/main/assets/via.apk').exists())
        self.assertTrue((JAVA / 'utils/ViaPatch.java').exists())
        # Auto-open patch covers the bundled Via 7.7.0 prompt site.
        self.assertIn('patchDex77', (JAVA / 'utils/ViaPatch.java').read_text())
        self.assertIn('needsPatchRefresh', guests)
        self.assertIn('markPatched', guests)
        self.assertIn('viaCloneState', guests)
        self.assertIn('viaCloneState', (JAVA / 'MAct.java').read_text())
        # Lifecycle diagnostics stay free of URLs/tokens (the
        # token-log guard in the WebView test scans these lines).
        self.assertIn('guestGamePid', (JAVA / 'GameWebLoginActivity.java').read_text())
        # Facebook web login runs in the loader's own browser;
        # Twitter/generic stay on the cloned Via helper.
        login_browser = (JAVA / 'LoginBrowserActivity.java').read_text()
        self.assertIn('startLoginBrowser', (JAVA / 'GameWebLoginActivity.java').read_text())
        self.assertIn('isGameWebReturn', login_browser)
        self.assertIn('deliverReturn', login_browser)
        self.assertIn('onCreateWindow', login_browser)
        self.assertNotIn('androidx.browser', login_browser)
        self.assertIn('isCallbackScheme',
                      (JAVA / 'utils/GameWebRouting.java').read_text())
        manifest = MANIFEST.read_text()
        self.assertIn('<queries>', manifest)
        self.assertIn('com.facebook.katana', manifest)
        self.assertIn('com.facebook.lite', manifest)
        routing = (JAVA / 'utils/GameWebRouting.java').read_text()
        self.assertIn('isGuestWebLink', routing)
        self.assertIn('EXTRA_ORIGINAL_INTENT', routing)
        browser = (JAVA / 'GameWebLoginActivity.java').read_text()
        self.assertIn('GuestApps.ensureFacebook', browser)
        self.assertIn('GuestApps.ensureVia', browser)
        self.assertIn('GuestApps.openLinkInVia', browser)
        self.assertIn('GuestApps.isFacebookAppEnabled', browser)
        self.assertIn('fallbackToWebView', browser)
        self.assertNotIn('startBrowserFlow', browser)
        self.assertIn('isGameWebReturn', browser)
        self.assertIn('isFacebookAuth', browser)
        self.assertIn('startFacebookFlow', browser)
        layout = (RES / 'layout/activity_game_web_login.xml').read_text()
        self.assertNotIn('gameWebFacebook', layout)
        self.assertIn('gameWebRetry', layout)
        self.assertIn('gameWebClose', layout)
        self.assertIn('gameWebBack', layout)
        self.assertIn('displayUrl', (JAVA / 'utils/GameWebPolicy.java').read_text())
        self.assertNotIn('CustomTabsIntent', browser)
        self.assertNotIn('startCustomTabFlow', browser)
        self.assertIn('deliverReturn', browser)
        # No app-side fbconnect catcher: the core alias owns returns.
        self.assertFalse((JAVA / 'FbReturnActivity.java').exists())
        self.assertIn('top.bienvenido.mundo.FBLoginAbility', MANIFEST.read_text())

    def test_core_owns_provider_returns_via_the_aar_alias(self):
        app = ET.parse(MANIFEST).getroot().find('application')
        alias = next(e for e in app.findall('activity-alias')
                     if e.get(ANDROID + 'name') == 'top.bienvenido.mundo.FBLoginAbility')
        # No retarget: the compiled core (MundoIntermediary) owns delivery,
        # so the generic virtual-launch path cannot drop OAuth transactions.
        self.assertIsNone(alias.get(ANDROID + 'targetActivity'))
        self.assertNotIn('targetActivity', alias.get(TOOLS + 'replace', ''))
        own_schemes = {e.get(ANDROID + 'scheme') for e in alias.findall('.//data')}
        self.assertTrue({'itopfacebook', 'itopfacebook1450'} <= own_schemes)
        self.assertTrue({'twittersdk', 'twitterkit', 'twitter'} & own_schemes == set())
        for aar_name in ('mundo-release-lv10_patched.aar',):
            with ZipFile(ROOT / 'app/libs' / aar_name) as aar:
                old = ET.fromstring(aar.read('AndroidManifest.xml')).find('application')
            old_alias = next(e for e in old.findall('activity-alias')
                             if e.get(ANDROID + 'name') == 'top.bienvenido.mundo.FBLoginAbility')
            self.assertEqual(old_alias.get(ANDROID + 'targetActivity'),
                             'top.bienvenido.mundo.manifest.MundoIntermediary')
            schemes = {e.get(ANDROID + 'scheme') for e in old_alias.findall('.//data')}
            self.assertTrue({'fbconnect', 'imobile1450', 'tencent1106545419'} <= schemes)

    def test_app_bridge_no_longer_intercepts_provider_returns(self):
        app = ET.parse(MANIFEST).getroot().find('application')
        names = [e.get(ANDROID + 'name') for e in app]
        self.assertNotIn('.GameLoginCallbackActivity', names)
        self.assertFalse((JAVA / 'GameLoginCallbackActivity.java').exists())

    def test_compiled_manifest_parser_requires_core_owned_routes(self):
        alias = '    E: activity-alias (line=20)\n      A: android:name(0x01010003)="top.bienvenido.mundo.FBLoginAbility"\n      A: android:targetActivity(0x01010202)="top.bienvenido.mundo.manifest.MundoIntermediary"\n      E: intent-filter (line=21)\n        E: data (line=22)\n          A: android:scheme(0x01010027)="fbconnect"\n        E: data (line=23)\n          A: android:scheme(0x01010027)="imobile1450"\n        E: data (line=24)\n          A: android:scheme(0x01010027)="tencent1106545419"\n        E: data (line=25)\n          A: android:scheme(0x01010027)="itopfacebook"\n'
        verify_compiled_manifest(alias)
        bridge = '    E: activity (line=10)\n      A: android:name(0x01010003)="com.xlox.GameLoginCallbackActivity"\n'
        for invalid in (alias + alias, alias + bridge,
                        alias.replace('top.bienvenido.mundo.manifest.MundoIntermediary', 'com.xlox.GameLoginCallbackActivity'),
                        alias.replace('"imobile1450"', '"https"'),
                        alias.replace('"fbconnect"', '"missing"'),
                        alias.replace('android:targetActivity', 'android:wrong')):
            with self.assertRaises(AssertionError):
                verify_compiled_manifest(invalid)

    def test_outbound_web_routing_is_installed_only_for_the_virtual_game(self):
        app = (JAVA / 'BoxApplication.java').read_text()
        android_create = app.split('public void onCreate() {', 1)[1].split('public void onCreate(String', 1)[0]
        self.assertNotIn('GameWebRouting.install', android_create)
        guest_create = app.split('public void onCreate(String', 1)[1].split('public void onInitialized()', 1)[0]
        self.assertIn('virtualGameProcess = game == GameTarget.BGMI;', guest_create)
        self.assertIn('if (virtualGameProcess) installGameWebRouting(false);', guest_create)
        self.assertIn('GameTarget.forProcess(processName, processName2)', guest_create)
        self.assertIn('if (virtualGameProcess) installGameWebRouting(true);', app)
        routing = (JAVA / 'utils/GameWebRouting.java').read_text()
        self.assertIn('MetaCore.addServiceInterpreter(service, method, handler)', routing)
        self.assertIn('BuildConfig.APPLICATION_ID', routing)
        self.assertIn('Intent.ACTION_CHOOSER', routing)
        self.assertIn('GameWebPolicy.contain', routing)
        self.assertIn('MetaPackageManager.resolveActivityInfo(component)', routing)
        self.assertIn('inGame.setComponent(new ComponentName(info.packageName, info.name))', routing)
        self.assertNotIn('setAccessible', routing)

    def test_lv10_sdk_supports_the_exact_outbound_hook_api_and_method_hashes(self):
        with ZipFile(ROOT / 'app/libs/mundo-release-lv10_patched.aar') as aar:
            with ZipFile(BytesIO(aar.read('classes.jar'))) as jar:
                core = jar.read('net_62v/external/MetaCore.class')
                self.assertIn(b'addServiceInterpreter', core)
                self.assertIn(b'(Ljava/lang/String;Ljava/lang/String;Ljava/lang/reflect/InvocationHandler;)Ljava/lang/reflect/InvocationHandler;', core)
                start = jar.read('top/bienvenido/date_24323/模型.class')
                for name in ('startActivity', 'startActivityAsUser', 'startActivityAndWait', 'startActivityWithConfig',
                             'startActivityAsCaller', 'startActivityWithFeature', 'startActivityAsUserWithFeature'):
                    value = 0
                    for char in name:
                        value = (31 * value + ord(char)) & 0xffffffff
                    self.assertIn(value.to_bytes(4, 'big'), start, name)

    def test_contained_browser_is_private_and_not_an_os_browser_handler(self):
        app = ET.parse(MANIFEST).getroot().find('application')
        activity = next(e for e in app.findall('activity') if e.get(ANDROID + 'name') == '.GameWebLoginActivity')
        self.assertEqual(activity.get(ANDROID + 'exported'), 'false')
        self.assertEqual(activity.findall('intent-filter'), [])
        self.assertIsNone(activity.get(ANDROID + 'process'))
        self.assertNotEqual(activity.get(ANDROID + 'noHistory'), 'true')
        layout = ET.parse(ROOT / 'app/src/main/res/layout/activity_game_web_login.xml').getroot()
        origin = next(e for e in layout.iter() if e.get(ANDROID + 'id') == '@+id/gameWebOrigin')
        self.assertEqual(origin.get(ANDROID + 'singleLine'), 'true')
        self.assertIsNone(origin.get(ANDROID + 'maxLines'))

    def test_webview_cannot_launch_an_outside_app_or_expose_a_native_js_bridge(self):
        browser = (JAVA / 'GameWebLoginActivity.java').read_text()
        self.assertIn('MetaActivityManager.launchIntent(scoped, GameLoginRouter.USER)', browser)
        self.assertIn('top.bienvenido.mundo.manifest.MundoIntermediary', browser)
        self.assertIn('Intent.EXTRA_INTENT', browser)
        for forbidden in ('addJavascriptInterface(', 'evaluateJavascript(', 'handler.proceed(',
                          'URI_ALLOW_UNSAFE', 'FLAG_GRANT_', 'launchApp(', 'killApp'):
            self.assertNotIn(forbidden, browser)
        self.assertIn('settings.setAllowFileAccess(false)', browser)
        # The only UA override strips WebView tokens off the stock UA
        # so Facebook serves its login dialog; never a free-form UA.
        self.assertIn('settings.setUserAgentString(ua.replace', browser)
        self.assertIn('settings.setAllowContentAccess(false)', browser)
        self.assertIn('WebSettings.MIXED_CONTENT_NEVER_ALLOW', browser)
        self.assertIn('handler.cancel();', browser)
        self.assertIn('WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)', browser)
        self.assertIn('GameWebNavigator.navigate', browser)
        self.assertIn('getOnBackPressedDispatcher().addCallback', browser)
        self.assertNotIn('public void onBackPressed()', browser)
        self.assertNotIn('setResult(RESULT_OK', browser)
        self.assertIn('if (returned && !isFinishing()) finish();', browser)
        self.assertLess(browser.index('prepareWebView();'), browser.index('setContentView('))
        self.assertIn('WebView.setDataDirectorySuffix("loader_game_web")', browser)
        for line in browser.splitlines():
            if 'Log.' in line:
                self.assertNotRegex(line, r'\b(url|value|candidate|data|parsed|ignored|fallback)\b')

    def test_compiled_browser_parser_refuses_exported_or_globally_registered_webview(self):
        private = '    E: activity (line=8)\n      A: android:name(0x01010003)="com.xlox.GameWebLoginActivity"\n      A: android:exported(0x01010010)=(type 0x12)0x0\n'
        verify_contained_browser(private)
        verify_contained_browser(private.replace('0x0\n', 'false\n'))
        for invalid in ('', private + private, private.replace('0x0\n', '0xffffffff\n'),
                        private + '      E: intent-filter (line=9)\n',
                        private + '      A: android:process(0x01)=":other"\n'):
            with self.assertRaises(AssertionError):
                verify_contained_browser(invalid)

    def test_disposed_gates_cancel_network_and_queued_work(self):
        gate = (JAVA / 'ui/UpdateGate.java').read_text()
        self.assertIn('request.cancel();', gate)
        self.assertIn('task.cancel(true);', gate)
        self.assertIn('gate.task = BACKGROUND.submit(', gate)
        self.assertIn('task = EXECUTOR.submit(', gate)
        self.assertNotIn('Downtwo.check(activity);', gate)
        self.assertNotIn('percent == lastPercent', gate)
        self.assertIn('if (optional) runRedownload();\n            else runCheck();', gate)

    def test_one_fresh_manifest_also_updates_the_game_support_notice(self):
        client = (JAVA / 'utils/Downtwo.java').read_text()
        support = (JAVA / 'utils/GameSupport.java').read_text()
        home = (JAVA / 'MAct.java').read_text()
        self.assertIn('GameSupport.remember(app, json.optString("game_version", ""))', client)
        self.assertNotIn('HttpURLConnection', support)
        self.assertNotIn('GameSupport.refresh', home)
        self.assertIn('showGameSupport(installedVersionName(PKG_BGMI));', home)
        self.assertIn('CHECK_BUDGET_MS = 20_000L', client)
        self.assertIn('DOWNLOAD_BUDGET_MS = 90_000L', client)
        self.assertIn('expectedSha.equalsIgnoreCase(actualSha)', client)
        self.assertIn('USER_AGENT, release.sha256.isEmpty(), request)', client)
        self.assertNotIn('lastReported', client)
        self.assertIn('LibManager.saveInstalled', client)
        self.assertIn('MAX_ATTEMPTS = 2', client)

    def test_game_version_mismatch_blocks_launch(self):
        support = (JAVA / 'utils/GameSupport.java').read_text()
        home = (JAVA / 'MAct.java').read_text()
        self.assertIn('public static boolean matches(String installed, String supported)', support)
        self.assertIn('if (a != b) return false;', support)  # older OR newer: any mismatch refuses
        self.assertIn('if (supported == null || supported.trim().isEmpty()) return true;', support)
        self.assertIn('GameSupport.matches(installedGame, supportedGame)', home)
        self.assertIn('showVersionRestriction(installedGame, supportedGame);', home)
        self.assertIn('R.layout.sheet_version_block', home)
        strings = (RES / 'values/strings.xml').read_text()
        self.assertIn('version_block_message', strings)
        layout = (RES / 'layout/sheet_version_block.xml').read_text()
        self.assertIn('@+id/versionBlockOk', layout)


def compiled_components(text: str) -> list:
    components = []
    for match in re.finditer(r'(?m)^([ \t]*)E: (activity-alias|activity)\b[^\n]*\n', text):
        indent = len(match[1])
        lines = []
        for line in text[match.end():].splitlines():
            if line.strip() and len(line) - len(line.lstrip()) <= indent:
                break
            lines.append(line)
        components.append((match[2], '\n'.join(lines)))
    return components


def verify_compiled_manifest(text: str) -> None:
    components = compiled_components(text)
    aliases = [body for kind, body in components
               if kind == 'activity-alias' and '"top.bienvenido.mundo.FBLoginAbility"' in body]
    assert len(aliases) == 1, 'Missing/duplicate core login alias'
    alias = aliases[0]
    assert re.search(r'android:targetActivity[^\n]*"top\.bienvenido\.mundo\.manifest\.MundoIntermediary"', alias), \
        'Provider returns must stay owned by the compiled core intermediary'
    for scheme in ('fbconnect', 'imobile1450', 'tencent1106545419'):
        assert f'"{scheme}"' in alias, 'Core login alias lost scheme: ' + scheme
    assert '"com.xlox.GameLoginCallbackActivity"' not in text, \
        'The app bridge must not intercept provider returns'


def verify_contained_browser(text: str) -> None:
    browsers = [body for kind, body in compiled_components(text)
                if kind == 'activity' and '"com.xlox.GameWebLoginActivity"' in body]
    assert len(browsers) == 1, 'Missing/duplicate contained web login'
    browser = browsers[0]
    assert re.search(r'android:exported[^\n]*(?:\b0x0\b|false)', browser), 'Web login must not be exported'
    assert 'E: intent-filter' not in browser, 'Not a global browser/deep-link handler'
    assert 'android:process' not in browser, 'Use the initialized host core and a separate WebView profile'


def check_apk(path: Path) -> None:
    sdk = os.environ.get('ANDROID_SDK_ROOT') or os.environ.get('ANDROID_HOME')
    tools = sorted(Path(sdk).glob('build-tools/*/aapt2')) if sdk else []
    if not tools:
        raise RuntimeError('aapt2 is required for compiled callback checks')
    text = subprocess.check_output([str(tools[-1]), 'dump', 'xmltree', '--file',
                                    'AndroidManifest.xml', str(path)], text=True)
    verify_compiled_manifest(text)
    verify_contained_browser(text)
    print('PASS compiled private WebView and legacy callback manifest:', path.name)


def main() -> None:
    suite = unittest.defaultTestLoader.loadTestsFromTestCase(AndroidWiring)
    if not unittest.TextTestRunner(verbosity=2).run(suite).wasSuccessful():
        raise SystemExit(1)
    if len(sys.argv) > 1:
        for arg in sys.argv[1:]:
            check_apk(Path(arg))
        return
    java = os.environ.get('JAVA') or shutil.which('java')
    javac = shutil.which('javac')
    ecj = os.environ.get('ECJ_JAR')
    if not java or not (javac or ecj):
        raise RuntimeError('A JDK is needed (or JAVA + ECJ_JAR for a JRE-only local environment)')
    sources = [JAVA / 'utils' / name for name in ('GameLoginRouter.java', 'UpdateRequest.java', 'LibraryHttp.java', 'GameWebPolicy.java', 'GameWebCallRouter.java', 'GameWebNavigator.java')]
    sources.extend(ROOT / 'tests/runtime' / name for name in ('RuntimeFixesTest.java', 'GameWebFlowTest.java'))
    with tempfile.TemporaryDirectory(prefix='loader-runtime-test-') as output:
        compiler = [javac, '-source', '8', '-target', '8'] if javac else [java, '-jar', ecj, '-8', '-warn:none']
        subprocess.run([*compiler, '-d', output, *map(str, sources)], check=True)
        for test in ('RuntimeFixesTest', 'GameWebFlowTest'):
            subprocess.run([java, '-ea', '-cp', output, 'com.xlox.tests.' + test], check=True, timeout=30)
    # SDK-free structural checks (host Android UI behavior runs separately in Gradle).
    subprocess.run([sys.executable, '-B', str(ROOT / 'scripts/test_navigation.py')], check=True)


if __name__ == '__main__':
    main()
