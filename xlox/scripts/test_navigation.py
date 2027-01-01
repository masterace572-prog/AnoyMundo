#!/usr/bin/env python3
"""SDK-free structural guards; Android behavior is tested separately by Robolectric."""
import hashlib
from pathlib import Path
import struct
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / 'app/src/main/res'
JAVA = ROOT / 'app/src/main/java/com/xlox'
A = '{http://schemas.android.com/apk/res/android}'


def ids(layout):
    return {e.get(A + 'id'): e for e in ET.parse(RES / 'layout' / layout).getroot().iter()
            if e.get(A + 'id')}


class NavigationWiring(unittest.TestCase):
    def test_home_and_settings_are_two_pages_with_gear_and_back(self):
        root = ET.parse(RES / 'layout/activity_main.xml').getroot()
        self.assertEqual(root.tag, 'LinearLayout')
        # The approved Canvas sits behind both pages, so the pager lives inside
        # a stacking FrameLayout instead of being the root's first child.
        pager = next(e for e in root.iter() if e.tag == 'com.xlox.ui.HomeSettingsPager')
        self.assertEqual(pager.get(A + 'layout_height'), 'match_parent')
        self.assertEqual([e.get('layout') for e in pager],
                         ['@layout/page_home', '@layout/page_settings'])
        # The Canvas is behind the pages and activated from the stored preference on bind.
        canvas = next(e for e in root.iter() if e.get(A + 'id') == '@+id/canvasOverlay')
        self.assertEqual(canvas.get(A + 'visibility'), 'gone')
        # V3 has no bottom capsule / tab labels.
        self.assertNotIn('@+id/bottomNavigationHost', ids('activity_main.xml'))
        self.assertNotIn('@+id/navigationHome', ids('activity_main.xml'))
        home = ids('page_home.xml')
        settings = ids('page_settings.xml')
        self.assertIn('@+id/settingsButton', home)
        self.assertIn('@+id/settingsBackButton', settings)

    def test_appearance_switches_default_on(self):
        """Approved Appearance: two independent local switches, Rounded on,
        Canvas on, and no Vibration anywhere."""
        appearance = (JAVA / 'ui' / 'Appearance.java').read_text()
        self.assertIn('KEY_ROUNDED = "appearance_rounded"', appearance)
        self.assertIn('KEY_CANVAS = "appearance_canvas"', appearance)
        # Defaults: rounded controls ON, canvas ON.
        self.assertIn('getBool(KEY_ROUNDED, true)', appearance)
        self.assertIn('getBool(KEY_CANVAS, true)', appearance)
        # Both apply in place, so a switch never restarts the activity.
        self.assertIn('applyEyeBacking', appearance)

        settings = (RES / 'layout' / 'page_settings.xml').read_text()
        for switch_id in ('@+id/settingsCanvas', '@+id/settingsRounded'):
            self.assertIn(switch_id, settings)
        # Vibration is gone: no row, no string, no haptic call.
        self.assertNotIn('settingsVibration', settings)
        strings = (RES / 'values' / 'strings.xml').read_text()
        self.assertNotIn('settings_vibration', strings)
        ui = (JAVA / 'ui' / 'Ui.java').read_text()
        self.assertNotIn('performHapticFeedback', ui)
        for name in ('tap', 'confirm', 'rejectHaptic'):
            body = ui.split('public static void ' + name + '(')[1].split('}')[0]
            self.assertNotIn('performHapticFeedback', body)

    def test_automatic_diagnostics_and_splash_row(self):
        for name, key in (('sheet_support_info.xml', 'supportInfoText'),
                          ('sheet_report_problem.xml', 'reportProblemPreview')):
            view = ids(name)['@+id/' + key]
            self.assertEqual(view.tag, 'TextView')
            self.assertEqual(view.get(A + 'focusable'), 'false')
            self.assertIsNone(view.get(A + 'inputType'))
        report = ids('sheet_report_problem.xml')['@+id/reportProblemInput']
        self.assertEqual(report.tag, 'EditText')
        self.assertEqual(report.get(A + 'background'), '@drawable/bg_report_input')
        main = (JAVA / 'MAct.java').read_text()
        self.assertNotIn('b.append("Plan: ', main)
        self.assertIn('R.id.reportProblemInput, diagnostics)', main)
        self.assertIn('R.id.supportIssue, info)', main)
        self.assertIn('SupportDraft.format(issue.getText().toString(), snapshot)', main)
        self.assertEqual(ids('sheet_support_info.xml')['@+id/supportIssue'].tag, 'EditText')
        self.assertEqual(ids('sheet_support_info.xml')['@+id/supportInfoReport'].get(A + 'text'),
                         '@string/report_problem_send')
        self.assertIn('R.dimen.game_action_icon', main)
        for glyph in ('ah_play', 'ah_stop'):
            vector = ET.parse(RES / 'drawable' / (glyph + '.xml')).getroot()
            self.assertEqual(vector.get(A + 'width'), '@dimen/game_action_icon')
            self.assertEqual(len(vector.findall('path')), 1)
            self.assertEqual(vector.find('path').get(A + 'fillColor'), '@android:color/transparent')
            self.assertEqual(vector.find('path').get(A + 'strokeLineJoin'), 'round')
        self.assertIn('Appearance.KEY_CANVAS, true', main)
        self.assertIn('String payload = info;', main)
        splash = ET.parse(RES / 'layout' / 'activity_splash.xml').getroot()
        words = splash.find('.//com.xlox.ui.BrandLine')
        self.assertEqual(words.get(A + 'orientation'), 'horizontal')
        self.assertEqual([v.get(A + 'id') for v in words], ['@+id/splashAnoy', '@+id/splashHax'])
        self.assertTrue(all(v.get(A + 'maxLines') == '1' for v in words))

    def test_airdrop_tile_is_shared_by_login_home_and_settings(self):
        drawable = RES / 'drawable' / 'canvas_airdrop.xml'
        tile = ET.parse(drawable).getroot()
        self.assertEqual(tile.get(A + 'width'), '372dp')
        self.assertEqual(tile.get(A + 'height'), '520dp')
        self.assertEqual(hashlib.sha256(drawable.read_bytes().replace(b'\r\n', b'\n')).hexdigest(),
                         "0803ee2130aa555de9a633e830e87e7a5555b283acdb6bc5c15303eaba3ddff5")
        self.assertIn('<color name="canvas_line">#FFCDD5E2</color>',
                      (RES / 'values' / 'colors.xml').read_text())
        layer = (JAVA / 'ui' / 'AirdropCanvas.java').read_text()
        self.assertIn('R.drawable.canvas_airdrop', layer)
        self.assertIn('Shader.TileMode.REPEAT, Shader.TileMode.REPEAT', layer)
        self.assertIn('ink.setAlpha(27)', layer)
        for kind in ('login', 'main', 'splash', 'app_update'):
            root = ET.parse(RES / 'layout' / ('activity_' + kind + '.xml')).getroot()
            found = [v for v in root.iter() if v.get(A + 'id') == '@+id/canvasOverlay']
            self.assertEqual(len(found), 1)
            self.assertEqual(found[0].tag, 'com.xlox.ui.AirdropCanvas')
            self.assertEqual(found[0].get(A + 'alpha'), '0.85')
            self.assertEqual(found[0].get(A + 'visibility'), 'gone')
            self.assertEqual(found[0].get(A + 'importantForAccessibility'), 'no')
        for layout in ('page_home.xml', 'page_settings.xml'):
            self.assertIsNone(ET.parse(RES / 'layout' / layout).getroot().get(A + 'background'))

    def test_pages_share_the_matte_canvas_and_keep_launch_actions_inside_home(self):
        main = ET.parse(RES / 'layout/activity_main.xml').getroot()
        self.assertEqual(main.get(A + 'background'), '@color/background')
        layers = list(main.find("FrameLayout"))
        self.assertEqual(layers[0].get(A + 'id'), '@+id/canvasOverlay')
        self.assertEqual(layers[1].get(A + 'id'), '@+id/homeSettingsPager')
        for layout in ('page_home.xml', 'page_settings.xml'):
            root = ET.parse(RES / 'layout' / layout).getroot()
            self.assertIsNone(root.get(A + 'background'), layout + ' hides Canvas')
            self.assertNotIn(root.get(A + 'visibility'), ('gone', 'invisible'))
        home = ids('page_home.xml')
        settings = ids('page_settings.xml')
        for key in ('primaryAction', 'gameCard'):
            self.assertIn('@+id/' + key, home)
            self.assertNotIn('@+id/' + key, settings)
        for key in ('airPrimaryAction', 'airGameCard'):
            self.assertNotIn('@+id/' + key, home)
        self.assertNotIn('@+id/helpButton', home)
        self.assertIn('@+id/settingsButton', home)
        self.assertIn('@+id/helpButton', settings)

    def test_sign_out_moves_into_the_account_sheet(self):
        # Figma V3: no Sign out on the Settings page; the About group opens the account sheet.
        self.assertNotIn('@+id/signOut', ids('page_settings.xml'))
        main = (JAVA / 'MAct.java').read_text()
        self.assertIn('findViewById(R.id.settingsAccountRow)', main)
        self.assertIn('openAccountSheet()', main)
        self.assertIn('confirmSignOut();', main)
        self.assertIn('new Prefs(this).remove(PREF_USER)', main)
        self.assertIn('findViewById(R.id.helpButton).setOnClickListener', main)
        self.assertIn('findViewById(R.id.settingsBackButton).setOnClickListener', main)
        self.assertIn('closeSettings()', main)

    def test_native_pager_retains_two_pages_without_fade_transformers(self):
        pager = (JAVA / 'ui/HomeSettingsPager.java').read_text()
        self.assertIn('extends ViewPager', pager)
        self.assertIn('R.layout.page_home', pager)
        self.assertIn('R.layout.page_settings', pager)
        self.assertIn('setOffscreenPageLimit(1)', pager)
        self.assertNotIn('setPageTransformer(', pager)
        self.assertNotIn('.setAlpha(', pager)
        nav = (JAVA / 'ui/HomeSettingsNavigation.java').read_text()
        self.assertIn('pager.setCurrentItem(page, animate && !Ui.reducedMotion', nav)
        self.assertIn('View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS', nav)
        self.assertNotIn('CapsuleNavigation', nav)

    def test_back_countdown_and_key_masking_follow_page_state_not_visibility(self):
        main = (JAVA / 'MAct.java').read_text()
        self.assertIn('settingsBack.setEnabled(settings)', main)
        self.assertIn('navigation.homeIsSettled()', main)
        self.assertIn('if (moving) maskLicenceKey()', main)
        self.assertIn('navigation.select(HomeSettingsPager.HOME, true)', main)
        self.assertIn('outState.putInt(STATE_PAGE, navigation.currentPage())', main)
        self.assertIn('savedInstanceState.getInt(STATE_PAGE, HomeSettingsPager.HOME)', main)
        self.assertNotIn('settingsPage.getVisibility()', main)
        self.assertNotIn('actionBarView.setVisibility(', main)
        stop = main.split('protected void onStop()', 1)[1].split('super.onStop()', 1)[0]
        self.assertIn('homeStarted = false', stop)
        self.assertIn('maskLicenceKey()', stop)

    def test_navigation_insets_are_not_added_twice_to_the_pages(self):
        main = (JAVA / 'MAct.java').read_text()
        self.assertNotIn('root.setPadding(bars.left, bars.top, bars.right, bottom)', main)
        self.assertIn('lp.setMargins(bars.left, bars.top, bars.right, bottom)', main)
        self.assertIn('pager.setLayoutParams(lp)', main)
        self.assertNotIn('Ui.padBottom(settingsContent, bars.bottom)', main)
        self.assertNotIn('Ui.padBottom(actionPanel, bars.bottom)', main)
        self.assertNotIn('R.id.actionBar', main)
        self.assertNotIn('R.id.actionPanel', main)
        self.assertNotIn('addOnLayoutChangeListener', main.split('private void setupInsets()', 1)[1].split('private void confirmSignOut()', 1)[0])

    def test_game_controls_and_feedback_are_inside_their_own_scrolling_cards(self):
        home = ids('page_home.xml')
        for card, children in (
                ('gameCard', ('primaryAction', 'gameStateValue', 'statusMessage', 'taskProgress')),):
            descendants = {e.get(A + 'id') for e in home['@+id/' + card].iter()}
            for child in children:
                self.assertIn('@+id/' + child, descendants)
            self.assertNotIn('@+id/serverValue', descendants)
            self.assertNotIn('@+id/statusValue', descendants)
            self.assertIn(home['@+id/' + card], list(home['@+id/mainScroll'].iter()))
        self.assertNotIn('@+id/actionBar', home)
        self.assertNotIn('@+id/actionPanel', home)
        self.assertNotIn('@+id/libraryValue', home)
        # BGMI Air support was removed; only the BGMI card remains.
        for gone in ('airGameCard', 'airPrimaryAction', 'airGameStateValue',
                     'airStatusMessage', 'airTaskProgress', 'airComingSoonDetail', 'airLibraryValue'):
            self.assertNotIn('@+id/' + gone, home)
        strings = {e.get('name'): e.text for e in ET.parse(RES / 'values/strings.xml').getroot()}
        self.assertEqual(strings['home_title'], 'Welcome back')
        for gone in ('game_air_name', 'game_air_library', 'game_air_coming_soon_action',
                     'game_air_coming_soon_detail', 'coming_soon'):
            self.assertNotIn(gone, strings)

    def test_header_has_one_shield_and_one_safety_value(self):
        """Approved home header: the gear, the licence time remaining, and one
        shield with one safety value. The licence "Active" label and the second
        service status are gone."""
        home = ids('page_home.xml')
        header_ids = {e.get(A + 'id') for e in home['@+id/mainHeader'].iter()}
        for name in ('licenceSummary', 'timeLeftValue', 'serverValue'):
            self.assertIn('@+id/' + name, header_ids)
        self.assertNotIn('@+id/statusValue', header_ids)
        self.assertNotIn('@+id/licenceCard', home)
        self.assertNotIn('@+id/expiresValue', home)
        # Account expiry moved to the account secondary sheet.
        self.assertIn('@+id/licenceExpiresValue', ids('sheet_account.xml'))
        self.assertNotIn('@+id/licenceExpiresValue', ids('page_settings.xml'))

    def test_home_notice_is_a_wrapping_footer_with_amber_icon_and_rule(self):
        home = ids('page_home.xml')
        note = home['@+id/panelNoteCard']
        self.assertEqual(note.get(A + 'visibility'), 'gone')
        self.assertEqual(note[0].get(A + 'background'), '@color/ah_rule')
        self.assertIsNone(note.get(A + 'background'))
        self.assertEqual(home['@+id/panelNote'].get(A + 'textColor'), '@color/ah_notice')
        self.assertIsNone(home['@+id/panelNote'].get(A + 'maxLines'))
        self.assertEqual(home['@+id/panelNoteKicker'].get(A + 'visibility'), 'gone')
        icon = note.find('.//ImageView')
        self.assertEqual(icon.get('{http://schemas.android.com/apk/res-auto}tint'), '@color/home_announcement')
        self.assertEqual(home['@+id/mainContent'][-2], home['@+id/gameCard'])
        self.assertEqual(note.get(A + 'layout_marginTop'), '@dimen/space_32')
        self.assertEqual(home['@+id/mainContent'][-1], note)

    def test_swipes_arbitrate_actual_events_before_child_scroll_interception(self):
        pager = (JAVA / 'ui/HomeSettingsPager.java').read_text()
        for required in ('dispatchTouchEvent(MotionEvent event)', 'onInterceptTouchEvent(MotionEvent event)',
                         'requestDisallowInterceptTouchEvent(boolean disallowIntercept)',
                         'direction = dx > dy ? HORIZONTAL : VERTICAL',
                         'direction != HORIZONTAL', 'direction == VERTICAL',
                         'MotionEvent.ACTION_CANCEL', 'super.onTouchEvent(event)'):
            self.assertIn(required, pager)
        self.assertNotIn('beginFakeDrag(', pager)
        self.assertNotIn('setOnTouchListener(', pager)
        host = (ROOT / 'app/src/test/java/com/xlox/ui/HomeSettingsNavigationTest.java').read_text()
        self.assertIn('root.dispatchTouchEvent(event)', host)
        self.assertIn('diagonalSwipeFromScrolledSettingsContentReachesHome', host)
        self.assertIn('diagonalSwipeStartingOnLaunchCancelsTheButtonAndTapStillWorks', host)
        self.assertIn('verticalSwipeStartingOnGameButtonKeepsItsScrollAndNeverLaunches', host)

    def test_login_icon_controls_and_masking_do_not_reset_the_input_type(self):
        login = ids('activity_login.xml')
        self.assertEqual(login['@+id/pasteKey'].tag, 'ImageButton')
        self.assertNotIn(A + 'text', login['@+id/pasteKey'].attrib)
        self.assertEqual(login['@+id/pasteKey'].get(A + 'contentDescription'), '@string/paste_key_description')
        self.assertEqual(login['@+id/userkey'].get(A + 'scrollHorizontally'), 'true')
        visibility = (JAVA / 'ui/LicenceKeyVisibility.java').read_text()
        self.assertIn('PasswordTransformationMethod.getInstance()', visibility)
        self.assertIn('HideReturnsTransformationMethod.getInstance()', visibility)
        self.assertNotIn('setInputType(', visibility)
        self.assertNotIn('getFont(', visibility)
        self.assertIn('ViewCompat.setStateDescription', visibility)
        log = (JAVA / 'LogAct.java').read_text()
        self.assertIn('keyVisibility.hide()', log)
        self.assertIn('keyInput.setFilters(new InputFilter[]{new KeyFilter()', log)
        self.assertIn('gate = UpdateGate.start(this, this::onGatePassed)', log)
        self.assertIn('result = Check(context, key)', log)

    def test_splash_animation_changes_render_properties_not_text_or_layout_per_frame(self):
        splash = (JAVA / 'SplashActivity.java').read_text()
        frame = splash.split('private void applyTime(long t)', 1)[1].split('private void setTextLayers', 1)[0]
        for forbidden in ('setText(', 'setLayoutParams(', 'requestLayout(', 'new ValueAnimator'):
            self.assertNotIn(forbidden, frame)
        # Figma V3: the centered group fades in and holds. The old film moved the
        # hidden splashName/loader/hax layers, which no longer exist visually.
        self.assertIn('lockup.setAlpha(', frame)
        self.assertIn('crest.setProgress(', frame)
        self.assertIn('anoy.seek(t)', frame)
        self.assertIn('FILM_MS = 1400L', splash)
        self.assertIn('version.setAlpha(', frame)
        self.assertNotIn('name.setAlpha(', frame)
        self.assertNotIn('loader.setTranslationY(', frame)
        self.assertNotIn('hax.setTranslationY(', frame)
        # measure() must not depend on the collapsed splashName view.
        measure = splash.split('private boolean measure()', 1)[1].split('private void applyTime', 1)[0]
        self.assertNotIn('name.getHeight()', measure)
        self.assertNotIn('name.getTop()', measure)
        self.assertIn('film.removeAllListeners()', splash)
        self.assertIn('film.removeAllUpdateListeners()', splash)
        self.assertIn('if (!filmDone || hold || handingOff) return false', splash)
        self.assertIn('check = Check.FAILED', splash)
        home = ids('page_home.xml')
        self.assertIn('@+id/settingsButton', home)

    def test_static_dashboard_fonts_are_licensed_pinned_and_not_variable(self):
        fonts = {
            'regular': (400, '913622a3cceba603ede19f59f227462a2025520c7ed7f362bf66cf0134bfcd87'),
            'medium': (500, '2d97aaf3baaf885f0897c0bc19c7f477a7ac1161f53d37ec840c61596797c6bd'),
            'semibold': (600, '6be4b4f246f52fa13471cbb80df1d9c520c269992059abaed894bbe5080aa7a3'),
        }
        for style, (weight, digest) in fonts.items():
            data = (RES / 'font' / ('inter_' + style + '.ttf')).read_bytes()
            self.assertEqual(hashlib.sha256(data).hexdigest(), digest)
            self.assertEqual(data[:4], b'\x00\x01\x00\x00')
            count = struct.unpack_from('>H', data, 4)[0]
            tables = {}
            for i in range(count):
                tag, _, offset, size = struct.unpack_from('>4sIII', data, 12 + i * 16)
                self.assertLessEqual(offset + size, len(data))
                tables[tag] = (offset, size)
            self.assertNotIn(b'fvar', tables)  # Android 21 cannot use variable fonts.
            self.assertEqual(struct.unpack_from('>H', data, tables[b'OS/2'][0] + 4)[0], weight)
            for required in (b'glyf', b'cmap', b'name', b'hmtx'):
                self.assertIn(required, tables)
        licence = (ROOT / 'app/src/main/assets/licenses/OFL-Inter.txt').read_text()
        self.assertIn('SIL OPEN FONT LICENSE Version 1.1', licence)
        styles = (RES / 'values/styles.xml').read_text()
        self.assertIn('<style name="Text.Dashboard" parent="Text">', styles)
        self.assertIn('@font/inter_regular', styles)
        self.assertIn('@font/inter_medium', styles)
        self.assertIn('@font/inter_semibold', styles)

    def test_source_version_and_compatible_runtime_pins(self):
        gradle = (ROOT / 'app/build.gradle').read_text()
        for value in ("versionName '4.6.10'", 'versionCode 64', 'minSdk 21', 'targetSdk 28',
                      'compileSdk 36', "androidx.viewpager:viewpager:1.0.0", "namespace 'com.xlox'"):
            self.assertIn(value, gradle)
        self.assertIn("testImplementation 'org.robolectric:robolectric:4.14.1'", gradle)
        self.assertIn('unitTests.includeAndroidResources = true', gradle)


if __name__ == '__main__':
    unittest.main(verbosity=2)
