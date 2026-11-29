package com.xlox.glass;

import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;

import androidx.annotation.RequiresApi;

/**
 * GPU glass renderer (API 31+). Replays the shared content layer's display
 * list into a small lens-sized RenderNode and renders it through a chained
 * RenderEffect:
 *
 *   content node -> blur (both tiers)
 *                 -> saturation boost (vibrancy)
 *                 -> AGSL refraction lens (API 33+ only)
 *
 * Everything is display-list work on the GPU; there are no CPU-side pixel
 * copies or readbacks in this class. Instantiated only when the capability
 * tier says sampling is allowed.
 */
@RequiresApi(31)
final class GpuGlassEngine {

    /**
     * Refraction lens shader: magnifies the centre, compresses toward the
     * rim, splits channels slightly near the rim, and darkens the top/bottom
     * edge bands — the iOS "liquid" distortion. All look values arrive as
     * uniforms from GlassTokens. The `content` input is the already
     * blurred + saturated layer (chained below).
     */
    private static final String AGSL_LENS =
            "uniform shader content;\n"
            + "uniform float2 size;\n"
            + "uniform float magnify;\n"
            + "uniform float chroma;\n"
            + "uniform float bandStart;\n"
            + "uniform float bandDarken;\n"
            + "half4 main(float2 coord) {\n"
            + "    float2 c = size * 0.5;\n"
            + "    float2 d = coord - c;\n"
            + "    float2 n = d / c;\n"
            + "    float r = length(n);\n"
            + "    float mag = 1.0 + magnify * max(0.0, 1.0 - r);\n"
            + "    float2 sc = c + d / mag;\n"
            + "    float ca = chroma * r * r;\n"
            + "    half4 src = content.eval(sc);\n"
            + "    half4 col;\n"
            + "    col.r = content.eval(c + (sc - c) * (1.0 - ca)).r;\n"
            + "    col.g = src.g;\n"
            + "    col.b = content.eval(c + (sc - c) * (1.0 + ca)).b;\n"
            + "    col.a = src.a;\n"
            + "    float band = smoothstep(bandStart, 1.0, abs(n.y));\n"
            + "    col.rgb *= 1.0 - bandDarken * band;\n"
            + "    return col;\n"
            + "}\n";

    private final boolean refraction;
    private final float blurRadiusPx;
    private final float saturation;

    /** Lens-sized sample node; re-recorded on every lens draw. */
    private final RenderNode sample = new RenderNode("glassSample");
    private RenderEffect effect;
    private int effectWidth = -1;
    private int effectHeight = -1;

    GpuGlassEngine(boolean refraction, float blurRadiusPx, float saturation) {
        this.refraction = refraction;
        this.blurRadiusPx = blurRadiusPx;
        this.saturation = saturation;
    }

    /**
     * Draws the region of {@code content} covered by the lens (lens position
     * given in content-layer coordinates) into {@code target} at that same
     * position. The caller has already clipped to the lens shape.
     */
    void render(Canvas target, RenderNode content, float left, float top, int width, int height) {
        Canvas rc = sample.beginRecording(width, height);
        try {
            rc.translate(-left, -top);
            rc.drawRenderNode(content);
        } finally {
            sample.endRecording();
        }
        sample.setRenderEffect(effect(width, height));
        target.save();
        target.translate(left, top);
        target.drawRenderNode(sample);
        target.restore();
    }

    private RenderEffect effect(int width, int height) {
        if (effect != null && effectWidth == width && effectHeight == height) return effect;
        RenderEffect chain = RenderEffect.createBlurEffect(
                blurRadiusPx, blurRadiusPx, Shader.TileMode.CLAMP);
        ColorMatrix matrix = new ColorMatrix();
        matrix.setSaturation(saturation);
        chain = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(matrix), chain);
        if (refraction && Build.VERSION.SDK_INT >= 33) {
            try {
                RuntimeShader shader = new RuntimeShader(AGSL_LENS);
                shader.setFloatUniform("size", width, height);
                shader.setFloatUniform("magnify", GlassTokens.REFRACT_MAGNIFY);
                shader.setFloatUniform("chroma", GlassTokens.REFRACT_CHROMA);
                shader.setFloatUniform("bandStart", GlassTokens.EDGE_BAND_START);
                shader.setFloatUniform("bandDarken", GlassTokens.EDGE_BAND_DARKEN);
                chain = RenderEffect.createChainEffect(
                        RenderEffect.createRuntimeShaderEffect(shader, "content"), chain);
            } catch (IllegalArgumentException shaderError) {
                // A broken shader must never kill glass: keep blur + vibrancy.
            }
        }
        effect = chain;
        effectWidth = width;
        effectHeight = height;
        return chain;
    }
}
