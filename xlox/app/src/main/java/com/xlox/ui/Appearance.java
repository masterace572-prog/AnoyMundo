package com.xlox.ui;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.SwitchCompat;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.util.TypedValue;

import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;

import com.xlox.R;

public final class Appearance {
    private Appearance() {}

    public enum Mode {
        SYSTEM(R.string.theme_system), LIGHT(R.string.theme_light),
        DARK(R.string.theme_dark), AMOLED(R.string.theme_amoled);

        public final int label;
        Mode(int label) { this.label = label; }
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("appearance", Context.MODE_PRIVATE);
    }

    public static Mode selected(Context context) {
        String name = preferences(context).getString("theme", Mode.DARK.name());
        for (Mode mode : Mode.values()) if (mode.name().equals(name)) return mode;
        return Mode.DARK;
    }

    public static void select(Context context, Mode mode) {
        preferences(context).edit().putString("theme", mode.name()).apply();
    }

    public static boolean light(Context context) {
        Mode mode = selected(context);
        int night = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Mode.LIGHT || (mode == Mode.SYSTEM && night != Configuration.UI_MODE_NIGHT_YES);
    }

    public static void apply(Context context) {
        int palette = light(context) ? R.style.Palette_Light : selected(context) == Mode.AMOLED
                ? R.style.Palette_Amoled : R.style.Palette_Dark;
        context.getTheme().applyStyle(palette, true);
    }

    @ColorInt
    public static int color(Context context, @AttrRes int role) {
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(role, value, true)) {
            throw new IllegalStateException("Missing theme colour " + role);
        }
        return value.data;
    }

    public static boolean reduceMotion(Context context) {
        return preferences(context).getBoolean("reduce_motion", false);
    }

    public static void reduceMotion(Context context, boolean enabled) {
        preferences(context).edit().putBoolean("reduce_motion", enabled).apply();
    }

    public interface CanChange {
        boolean now();
    }

    public static void bindSettings(Activity activity, CanChange canChange) {
        TextView value = activity.findViewById(R.id.themeValue);
        value.setText(selected(activity).label);
        SwitchCompat motion = activity.findViewById(R.id.reduceMotion);
        motion.setChecked(reduceMotion(activity));
        motion.setOnCheckedChangeListener((button, checked) -> reduceMotion(activity, checked));
        activity.findViewById(R.id.themeRow).setOnClickListener(row -> {
            if (!canChange.now()) {
                Ui.snackbar(activity, activity.getString(R.string.theme_busy));
                return;
            }
            View content = activity.getLayoutInflater().inflate(R.layout.sheet_theme, null, false);
            BottomSheetDialog sheet = Ui.sheet(activity, content, true);
            RadioGroup choices = content.findViewById(R.id.themeChoices);
            for (Mode mode : Mode.values()) {
                AppCompatRadioButton choice = new AppCompatRadioButton(activity);
                choice.setText(mode.label);
                choice.setMinHeight(Ui.dp(activity, 48));
                choices.addView(choice, RadioGroup.LayoutParams.MATCH_PARENT, RadioGroup.LayoutParams.WRAP_CONTENT);
                choice.setChecked(mode == selected(activity));
                choice.setOnClickListener(v -> {
                    sheet.dismiss();
                    if (selected(activity) != mode && canChange.now()) {
                        select(activity, mode);
                        activity.recreate();
                    }
                });
            }
            sheet.show();
        });
    }
}
