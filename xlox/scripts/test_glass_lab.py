#!/usr/bin/env python3
"""Liquid Glass Stage 1 spike pins (2.7.0-glass-test).

Locks the agreed Stage 1 constraints so later edits can't quietly regress them:
  - single GlassTokens source for glass values
  - GPU-only sampling (no CPU pixel copies in the glass package)
  - the fixed tier matrix (33+ lens / 31-32 blur / <31 or low-end solid)
  - low-end = isLowRamDevice OR power-save (no RenderScript)
  - the lab is a hidden, non-exported screen gated on the version name
"""
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[1]
GLASS = ROOT / 'app/src/main/java/com/xlox/glass'
MAIN = ROOT / 'app/src/main'


def read(path: Path) -> str:
    return path.read_text(encoding='utf-8')


class GlassSpike(unittest.TestCase):

    def test_tokens_hold_every_glass_value(self):
        tokens = read(GLASS / 'GlassTokens.java')
        for name in ('BLUR_RADIUS_DP', 'BLUR_RADIUS_MAX_PX', 'SATURATION',
                     'LENS_WIDTH_DP', 'LENS_HEIGHT_DP', 'LENS_CORNER_DP',
                     'REFRACT_MAGNIFY', 'REFRACT_CHROMA',
                     'EDGE_BAND_START', 'EDGE_BAND_DARKEN',
                     'RIM_WIDTH_DP', 'SHADOW_ELEVATION_DP',
                     'PROBE_WINDOW', 'JANK_MS', 'MAX_GLASS_PER_SCREEN'):
            self.assertIn(name, tokens, name)

    def test_sampling_is_gpu_only(self):
        for f in GLASS.glob('*.java'):
            src = read(f)
            self.assertNotIn('PixelCopy', src, f.name)
            self.assertNotIn('createBitmap', src, f.name)
            self.assertNotIn('copyPixelsToBuffer', src, f.name)

    def test_tier_matrix_is_fixed(self):
        cap = read(GLASS / 'GlassCapability.java')
        self.assertIn('Build.VERSION.SDK_INT < 31', cap)
        self.assertIn('Build.VERSION.SDK_INT >= 33', cap)
        self.assertIn('isLowRamDevice()', cap)
        self.assertIn('isPowerSaveMode()', cap)
        self.assertNotIn('RenderScript', cap)
        # Low-end always forces the solid tier.
        self.assertRegex(cap, r'isLowEnd\(context\)\) return TIER_SOLID')

    def test_engine_chains_blur_saturation_then_refraction(self):
        engine = read(GLASS / 'GpuGlassEngine.java')
        self.assertIn('createBlurEffect', engine)
        self.assertIn('createColorFilterEffect', engine)
        self.assertIn('createRuntimeShaderEffect', engine)
        self.assertIn('createChainEffect', engine)
        self.assertIn('setSaturation', engine)
        # Refraction is guarded to API 33+.
        self.assertRegex(engine, r'Build\.VERSION\.SDK_INT >= 33')

    def test_lab_is_hidden_and_never_exported(self):
        manifest = read(MAIN / 'AndroidManifest.xml')
        block = re.search(r'<activity[^>]*glass\.GlassLabActivity[^>]*/>', manifest, re.S)
        self.assertIsNotNone(block)
        self.assertIn('android:exported="false"', block.group(0))
        settings = read(MAIN / 'res/layout/page_settings.xml')
        self.assertIn('@+id/glassLabRow', settings)
        self.assertIn('android:visibility="gone"', settings)
        mact = read(MAIN / 'java/com/xlox/MAct.java')
        self.assertIn('VERSION_NAME.contains("glass")', mact)

    def test_matte_finish_covers_all_sheets_and_dialogs(self):
        ui = read(MAIN / 'java/com/xlox/ui/Ui.java')
        self.assertIn('GlassSheets.matte(dialog, content)', ui)
        sheets = read(GLASS / 'GlassSheets.java')
        self.assertIn('FLAG_BLUR_BEHIND', sheets)
        self.assertIn('isCrossWindowBlurEnabled', sheets)
        self.assertIn('Build.VERSION.SDK_INT < 31', sheets)
        self.assertIn('bg_sheet_matte', sheets)
        self.assertIn('bg_dialog_matte', sheets)
        mact = read(MAIN / 'java/com/xlox/MAct.java')
        self.assertIn('GlassSheets.matte(crashDialog, null)', mact)
        for d in ('bg_sheet_matte.xml', 'bg_dialog_matte.xml'):
            body = read(MAIN / f'res/drawable/{d}')
            self.assertIn('@color/matte_surface', body)
            self.assertIn('@color/matte_stroke', body)

    def test_release_builds_are_not_debuggable(self):
        manifest = read(MAIN / 'AndroidManifest.xml')
        self.assertNotIn('android:debuggable="true"', manifest)
        gradle = read(ROOT / 'app/build.gradle')
        release = re.search(r'release \{(.*?)\n    \}', gradle, re.S).group(0)
        self.assertNotIn('debuggable', release)

    def test_labels_draw_above_the_lens(self):
        main = read(MAIN / 'res/layout/activity_main.xml')
        self.assertIn('@dimen/nav_labels_elevation', main)

    def test_version_is_the_glass_spike(self):
        gradle = read(ROOT / 'app/build.gradle')
        self.assertIn("versionName '2.7.0-glass-test'", gradle)
        self.assertIn('versionCode 33', gradle)

    def test_stage2_nav_indicator_is_glass(self):
        main = read(MAIN / 'res/layout/activity_main.xml')
        self.assertIn('com.xlox.glass.GlassNavIndicator', main)
        self.assertIn('@+id/mainContentLayer', main)
        self.assertIn('com.xlox.glass.GlassContentLayer', main)
        # The capsule floats over the content and lets the lozenge overshoot.
        self.assertIn('android:layout_gravity="bottom"', main)
        self.assertIn('android:clipChildren="false"', main)

    def test_stage2_indicator_interaction_is_spring_based(self):
        nav = read(GLASS / 'GlassNavIndicator.java')
        self.assertIn('SpringAnimation', nav)
        self.assertIn('setExpanded', nav)
        self.assertIn('setStretch', nav)
        self.assertIn('reducedMotion', nav)
        capsule = read(MAIN / 'java/com/xlox/ui/CapsuleNavigation.java')
        self.assertIn('instanceof GlassNavIndicator', capsule)
        self.assertIn('setExpanded', capsule)

    def test_stage2_pages_clear_the_floating_pill(self):
        for page in ('page_home.xml', 'page_settings.xml'):
            self.assertIn('@dimen/content_bottom_clearance', read(MAIN / f'res/layout/{page}'))
        home = read(MAIN / 'res/layout/page_home.xml')
        self.assertIn('com.xlox.glass.GlowView', home)
        mact = read(MAIN / 'java/com/xlox/MAct.java')
        self.assertIn('mainContentLayer', mact)
        self.assertIn('refreshGlassTier', mact)
        gradle = read(ROOT / 'app/build.gradle')
        self.assertIn('androidx.dynamicanimation:dynamicanimation', gradle)


if __name__ == '__main__':
    unittest.main()
