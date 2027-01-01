package com.xlox.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.xlox.R;
import com.xlox.utils.Prefs;

/**
 * The two independent, local Appearance switches from Anoy-Approved.html:
 * Rounded controls (default ON) and Canvas (default ON).
 *
 * <p>Both live in the same "settings" preferences file as the rest of the app,
 * so they survive a restart and a sign-out, and neither is a theme picker, a
 * font-size picker or a dummy setting. They are applied in place, so flipping a
 * switch never restarts the activity or loses what the user typed.
 *
 * <p>Rounded controls moves card corners 18dp to 26dp and the field, paste,
 * gear and button backgrounds from soft rectangles to full pills or circles.
 * The visibility eye follows its own rule (see {@link #applyEyeBacking}) and is
 * deliberately not driven by the control radius.
 */
public final class Appearance {

    /** Rounded controls: on by default. */
    public static final String KEY_ROUNDED = "appearance_rounded";
    /** Canvas is on unless the user explicitly turned it off. */
    public static final String KEY_CANVAS = "appearance_canvas";

    private Appearance() {}

    public static boolean rounded(Context context) {
        return new Prefs(context).getBool(KEY_ROUNDED, true);
    }

    public static boolean canvas(Context context) {
        return new Prefs(context).getBool(KEY_CANVAS, true);
    }

    public static void setRounded(Context context, boolean value) {
        new Prefs(context).setBool(KEY_ROUNDED, value);
    }

    public static void setCanvas(Context context, boolean value) {
        new Prefs(context).setBool(KEY_CANVAS, value);
    }

    /** 18dp soft rectangles, or 26dp card corners while rounded is on. */
    public static int cardRadius(Context context) {
        return Ui.dp(context, rounded(context) ? 26 : 18);
    }

    /** 14dp soft rectangles, or a full pill while rounded is on. */
    public static int controlRadius(Context context, int heightPx) {
        return rounded(context) ? heightPx / 2 : Ui.dp(context, 14);
    }

    /**
     * Applies both switches to an inflated tree. Safe to call repeatedly: it is
     * idempotent, so a switch can re-apply in place without a restart.
     */
    public static void apply(@Nullable View root) {
        if (root == null) return;
        applyRecursive(root);
    }

    /** One shared layer beneath both pages. Never show a stale fade after a rapid toggle. */
    public static void showCanvas(@Nullable View layer, boolean on) {
        if (layer == null) return;
        float target = on ? 0.85f : 0f;
        layer.animate().withEndAction(null).cancel();
        if (!layer.isLaidOut() || Ui.reducedMotion(layer.getContext())) {
            layer.setAlpha(target);
            // INVISIBLE keeps the layer measured even when initially off.
            layer.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
            return;
        }
        if (layer.getAlpha() == target) {
            layer.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
            return;
        }
        if (layer.getVisibility() != View.VISIBLE) layer.setAlpha(0f);
        layer.setVisibility(View.VISIBLE);
        layer.animate().alpha(target).setDuration(190L).withEndAction(() -> {
            if (!on && layer.getAlpha() == 0f) layer.setVisibility(View.INVISIBLE);
        }).start();
    }

    private static void applyRecursive(@NonNull View view) {
        Context context = view.getContext();
        boolean rounded = rounded(context);

        if (view instanceof MaterialCardView) {
            ((MaterialCardView) view).setRadius(Ui.dp(context, rounded ? 26 : 18));
        } else if (view instanceof MaterialButton) {
            applyButtonRadius((MaterialButton) view, rounded);
        }

        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyRecursive(group.getChildAt(i));
            }
        }
    }

    private static void applyButtonRadius(@NonNull MaterialButton button, boolean rounded) {
        ShapeAppearanceModel.Builder builder = button.getShapeAppearanceModel().toBuilder();
        if (rounded) {
            // A full pill. ShapeAppearanceModel.PILL is the library's own
            // relative 50% corner size, which is what "full pill" means here:
            // half the shorter side, whatever the button's height happens to be.
            builder.setAllCornerSizes(ShapeAppearanceModel.PILL);
        } else {
            builder.setAllCorners(CornerFamily.ROUNDED, Ui.dp(button.getContext(), 14));
        }
        button.setShapeAppearanceModel(builder.build());
    }

    /**
     * The visibility eye keeps its 48dp target and centred position in both
     * modes. Only the backing differs: a 40dp dark circle appears in rounded
     * mode, and with rounded off the eye sits bare on the field with no square,
     * circle, outline or persistent backing.
     */
    public static void applyEyeBacking(@Nullable View eye, @Nullable View backing, boolean rounded) {
        if (backing != null) {
            backing.setVisibility(rounded ? View.VISIBLE : View.GONE);
        }
        if (eye != null && !rounded) {
            // The bare eye must not inherit a filled background of its own.
            eye.setBackground(null);
        }
    }

    /**
     * A soft rectangle when rounded is off and a full circle when it is on, for
     * the gear target and any other 48dp control that is not a MaterialButton.
     */
    public static void applyCircleOrRect(@Nullable View view, boolean rounded) {
        applyCircleOrRect(view, rounded,
                view != null ? Ui.dp(view.getContext(), 48) : 0, R.color.surface_1);
    }

    /**
     * The same shape rule for a square control of any size, in the fill that
     * control already uses. {@code diameterPx} is the control's own measured
     * size, so a 40dp badge and a 48dp target each end up a true circle rather
     * than a corner radius borrowed from the wrong box.
     */
    public static void applyCircleOrRect(@Nullable View view, boolean rounded,
                                         int diameterPx, int colorRes) {
        if (view == null) return;
        Context context = view.getContext();
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(rounded ? diameterPx / 2f : Ui.dp(context, 14));
        drawable.setColor(ContextCompat.getColor(context, colorRes));
        view.setBackground(drawable);
    }

    /**
     * The key field and the paste control: a soft 14dp rectangle when rounded is
     * off, a full pill when it is on. The field keeps its three approved states
     * (rest, focus accent, error danger) at either radius, so the shape change
     * never costs the user their error or focus feedback.
     */
    public static void applyFieldBackground(@Nullable View field, boolean rounded) {
        if (field == null) return;
        Context context = field.getContext();
        int radius = rounded ? Ui.dp(context, 28) : Ui.dp(context, 14);
        int restStroke = Ui.dp(context, 1f);
        int stroke = Ui.dp(context, 1.5f);

        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{android.R.attr.state_activated},
                rect(context, radius, stroke, R.color.danger, R.color.field_inset));
        states.addState(new int[]{android.R.attr.state_focused},
                rect(context, radius, stroke, R.color.accent, R.color.surface_1));
        states.addState(new int[]{}, rect(context, radius, restStroke, R.color.hairline, R.color.field_inset));
        field.setBackground(states);
    }

    private static GradientDrawable rect(Context context, int radius, int stroke, int color, int fill) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(radius);
        drawable.setColor(ContextCompat.getColor(context, fill));
        if (stroke > 0) {
            drawable.setStroke(stroke, ContextCompat.getColor(context, color));
        }
        return drawable;
    }
}
