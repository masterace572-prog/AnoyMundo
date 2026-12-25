package com.xlox;

import android.app.Activity;
import android.app.usage.StorageStats;
import android.app.usage.StorageStatsManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.storage.StorageManager;
import android.provider.Settings;
import android.text.format.Formatter;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;

import com.xlox.ui.Ui;
import java.io.IOException;
import java.util.IdentityHashMap;
import java.util.Map;

/** Display preferences for the two retained pages. Never change the system font scale. */
final class V3Settings {
    private final Activity activity;
    private final SharedPreferences prefs;
    private final Map<TextView, Float> sizes = new IdentityHashMap<>();
    private final String[] themes;
    private final String[] textSizes;

    static void bind(Activity activity) {
        new V3Settings(activity).setup();
    }

    private V3Settings(Activity activity) {
        this.activity = activity;
        prefs = activity.getSharedPreferences("v3_display", 0);
        themes = new String[]{activity.getString(R.string.v3_dark), activity.getString(R.string.v3_black)};
        textSizes = new String[]{activity.getString(R.string.v3_default),
                activity.getString(R.string.v3_large), activity.getString(R.string.v3_larger)};
    }

    private void setup() {
        collect(activity.findViewById(R.id.homePage));
        collect(activity.findViewById(R.id.settingsPage));
        apply();
        choice(R.id.v3Theme, R.string.v3_theme, "theme", themes);
        choice(R.id.v3Text, R.string.v3_text, "text", textSizes);
        View vibration = activity.findViewById(R.id.v3Vibration);
        SwitchCompat toggle = activity.findViewById(R.id.v3VibrationSwitch);
        toggle.setChecked(prefs.getBoolean("haptics", true));
        describe(vibration, toggle.isChecked());
        vibration.setOnClickListener(v -> {
            toggle.toggle();
            prefs.edit().putBoolean("haptics", toggle.isChecked()).apply();
            describe(v, toggle.isChecked());
            Ui.tap(v);
        });
        TextView label = activity.findViewById(R.id.v3AboutLabel);
        label.setText(activity.getString(R.string.v3_about_label, activity.getString(R.string.brand_name)));
        TextView version = activity.findViewById(R.id.v3Version);
        version.setText(activity.getString(R.string.v3_version, BuildConfig.VERSION_NAME));
        View extras = activity.findViewById(R.id.v3Extras);
        ScrollView scroll = activity.findViewById(R.id.settingsScroll);
        activity.findViewById(R.id.v3About).setOnClickListener(v -> {
            Ui.tap(v);
            boolean expand = extras.getVisibility() != View.VISIBLE;
            extras.setVisibility(expand ? View.VISIBLE : View.GONE);
            if (expand) extras.post(() -> scroll.smoothScrollTo(0, extras.getTop() - v.getHeight() * 2));
        });
        activity.findViewById(R.id.v3Licences).setOnClickListener(v ->
                new AlertDialog.Builder(activity).setTitle(R.string.v3_licences)
                        .setMessage(R.string.v3_oss)
                        .setPositiveButton(R.string.v3_view, (d, which) ->
                                Ui.openUrl(activity, "https://www.apache.org/licenses/LICENSE-2.0"))
                        .setNegativeButton(android.R.string.cancel, null).show());
        activity.findViewById(R.id.v3Storage).setOnClickListener(v -> {
            Intent info = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", activity.getPackageName(), null));
            if (info.resolveActivity(activity.getPackageManager()) != null) activity.startActivity(info);
        });
        TextView storage = activity.findViewById(R.id.v3StorageValue);
        storage.setText(R.string.v3_details);
        if (Build.VERSION.SDK_INT >= 26) new Thread(() -> {
            try {
                StorageStatsManager manager = activity.getSystemService(StorageStatsManager.class);
                if (manager == null) return;
                StorageStats stats = manager.queryStatsForPackage(StorageManager.UUID_DEFAULT,
                        activity.getPackageName(), android.os.Process.myUserHandle());
                long bytes = stats.getAppBytes() + stats.getDataBytes();
                activity.runOnUiThread(() -> {
                    if (!activity.isDestroyed() && !activity.isFinishing())
                        storage.setText(Formatter.formatShortFileSize(activity, bytes));
                });
            } catch (IOException | android.content.pm.PackageManager.NameNotFoundException
                     | RuntimeException ignored) {
                // Devices that restrict storage stats still offer the system details page.
            }
        }, "SettingsStorage").start();
    }

    private void describe(View row, boolean enabled) {
        row.setContentDescription(activity.getString(enabled ? R.string.v3_vib_on : R.string.v3_vib_off));
    }

    private void choice(int id, int title, String key, String[] options) {
        activity.findViewById(id).setOnClickListener(v -> {
            Ui.tap(v);
            new AlertDialog.Builder(activity).setTitle(title)
                    .setSingleChoiceItems(options, prefs.getInt(key, 0), (dialog, selected) -> {
                        prefs.edit().putInt(key, selected).apply();
                        apply();
                        dialog.dismiss();
                    }).setNegativeButton(android.R.string.cancel, null).show();
        });
    }

    private void collect(View view) {
        if (view instanceof TextView) sizes.put((TextView) view, ((TextView) view).getTextSize());
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i));
        }
    }

    private void apply() {
        int theme = prefs.getInt("theme", 0);
        int size = prefs.getInt("text", 0);
        int color = theme == 0 ? 0xff09090b : 0xff000000;
        activity.findViewById(R.id.homePage).setBackgroundColor(color);
        activity.findViewById(R.id.settingsPage).setBackgroundColor(color);
        ((TextView) activity.findViewById(R.id.v3ThemeValue)).setText(themes[theme]);
        ((TextView) activity.findViewById(R.id.v3TextValue)).setText(textSizes[size]);
        for (Map.Entry<TextView, Float> entry : sizes.entrySet())
            entry.getKey().setTextSize(TypedValue.COMPLEX_UNIT_PX, entry.getValue() * (1 + size * 0.1f));
    }
}
