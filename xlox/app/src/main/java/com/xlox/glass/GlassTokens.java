package com.xlox.glass;

/**
 * Liquid Glass design tokens — the single source of truth for every glass
 * value (geometry, sampling, refraction, rim, shadow, probe). No glass
 * numbers may live anywhere else; layouts reference dimens only for the
 * generic spacing scale.
 *
 * Stage 1 spike: one lens over scrolling content, GPU-only sampling.
 * (CI retriggers: Maven Central 429 flakes, not code.)
 */
public final class GlassTokens {

    private GlassTokens() {
    }

    // ---- Sampling (GPU: RenderNode + RenderEffect chain) ----
    /** Gaussian blur radius applied to the sampled content. */
    public static final float BLUR_RADIUS_DP = 22f;
    /** Hard cap so extreme density screens stay inside the GPU budget. */
    public static final float BLUR_RADIUS_MAX_PX = 28f;
    /** Vibrancy: saturation multiplier on the sampled content. */
    public static final float SATURATION = 1.35f;

    // ---- Lens geometry (Stage 1 pill) ----
    public static final float LENS_WIDTH_DP = 236f;
    public static final float LENS_HEIGHT_DP = 56f;
    public static final float LENS_CORNER_DP = 28f;
    /** Resting distance of the lens centre above the bottom edge. */
    public static final float LENS_BOTTOM_OFFSET_DP = 120f;

    // ---- Refraction (AGSL runtime shader, API 33+ only) ----
    /** Centre magnification factor added on top of 1.0. */
    public static final float REFRACT_MAGNIFY = 0.18f;
    /** Chromatic split strength, grows toward the rim. */
    public static final float REFRACT_CHROMA = 0.016f;
    /** Normalised |y| where the dark refraction band starts (0..1). */
    public static final float EDGE_BAND_START = 0.72f;
    /** How dark the top/bottom refraction bands get (0..1). */
    public static final float EDGE_BAND_DARKEN = 0.30f;

    // ---- Rim & inner shade ----
    public static final float RIM_WIDTH_DP = 1f;
    public static final float INNER_SHADE_WIDTH_DP = 2f;

    // ---- Ambient shadow: system elevation (GPU, follows the pill outline) ----
    public static final float SHADOW_ELEVATION_DP = 10f;

    // ---- Frame probe (Stage 1 measurements) ----
    public static final int PROBE_WINDOW = 600;
    public static final int PROBE_REPORT_EVERY = 45;
    /** Frames slower than this count as jank (60 Hz budget). */
    public static final double JANK_MS = 16.7;

    // ---- Nav indicator interaction (Stage 2) ----
    /** Press-expand overshoot of the nav lozenge (x / y scale). */
    public static final float NAV_EXPAND_X = 1.30f;
    public static final float NAV_EXPAND_Y = 1.16f;
    /** Extra horizontal stretch at full drag velocity. */
    public static final float NAV_STRETCH_MAX = 0.18f;
    /** Stretch per px/ms of capsule drag velocity. */
    public static final float NAV_STRETCH_PER_PX_MS = 0.55f;
    /** iOS-like settle spring: quick with a gentle bounce. */
    public static final float SPRING_STIFFNESS = 380f;
    public static final float SPRING_DAMPING = 0.55f;

    // ---- Matte sheets/dialogs (system window blur-behind on API 31+) ----
    public static final float SHEET_BLUR_RADIUS_DP = 26f;
    public static final float SHEET_BLUR_MAX_PX = 80f;

    // ---- Budgets ----
    /** Maximum glass elements sampling the backdrop on one screen. */
    public static final int MAX_GLASS_PER_SCREEN = 3;
}
