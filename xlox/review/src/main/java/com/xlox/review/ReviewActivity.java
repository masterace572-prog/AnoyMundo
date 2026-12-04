package com.xlox.review;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.xlox.R;
import com.xlox.ui.Appearance;
import com.xlox.ui.HomeSettingsNavigation;
import com.xlox.ui.HomeSettingsPager;
import com.xlox.ui.LicenceKeyVisibility;
import com.xlox.ui.StatePanel;
import com.xlox.ui.Ui;

/** Offline design review. All account and update data displayed here are examples. */
public final class ReviewActivity extends AppCompatActivity {
    private static final String[] SCREENS = {
            "Splash", "Sign in", "Home", "Settings", "App update", "Library update", "Connection", "Help", "Sign out"
    };
    private HomeSettingsNavigation navigation;

    @Override protected void onCreate(Bundle state) {
        String requested = getIntent().getStringExtra("theme");
        for (Appearance.Mode mode : Appearance.Mode.values()) {
            if (mode.name().equals(requested)) Appearance.select(this, mode);
        }
        getIntent().removeExtra("theme");
        Appearance.apply(this);
        super.onCreate(state);
        Ui.edgeToEdge(this);
        String screen = getIntent().getStringExtra("screen");
        if (screen == null) {
            menu();
        } else {
            switch (screen) {
                case "Splash":
                    setContentView(R.layout.activity_splash);
                    findViewById(R.id.splashLockup).setAlpha(1f);
                    findViewById(R.id.splashStatusBar).setAlpha(1f);
                    text(R.id.splashStatus, getString(R.string.splash_status_checking));
                    break;
                case "Sign in":
                    setContentView(R.layout.activity_login);
                    new LicenceKeyVisibility(findViewById(R.id.userkey), findViewById(R.id.toggleKey));
                    Ui.maxWidth(findViewById(R.id.loginContent), 440);
                    text(R.id.versionFooter, "v3.0.0");
                    findViewById(R.id.login).setEnabled(false);
                    EditText key = findViewById(R.id.userkey);
                    key.setHint(R.string.licence_key_hint);
                    break;
                case "App update":
                    setContentView(R.layout.activity_app_update);
                    text(R.id.appUpdateSubtitle, "2.4.4 → 3.0.0");
                    text(R.id.appUpdateKicker, "Update available");
                    TextView note = new TextView(this);
                    note.setText("Updated appearance and accessibility.");
                    this.<LinearLayout>findViewById(R.id.appUpdateNotes).addView(note);
                    findViewById(R.id.appUpdateLater).setVisibility(View.VISIBLE);
                    break;
                case "Connection":
                    setContentView(R.layout.state_full);
                    StatePanel.show(findViewById(R.id.fullState), R.string.splash_status_failed,
                            getString(R.string.net_offline), R.drawable.ic_wifi_off, this::finish);
                    break;
                default:
                    dashboard("Settings".equals(screen) || "Help".equals(screen) || "Sign out".equals(screen));
                    if ("Library update".equals(screen)) {
                        View panel = getLayoutInflater().inflate(R.layout.dialog_update, null);
                        ((TextView) panel.findViewById(R.id.gateTitle)).setText("Checking for updates");
                        ((TextView) panel.findViewById(R.id.gateMessage)).setText("Checking the library version.");
                        dialog(panel);
                    } else if ("Help".equals(screen) || "Sign out".equals(screen)) {
                        dialog(getLayoutInflater().inflate("Help".equals(screen)
                                ? R.layout.sheet_help : R.layout.sheet_sign_out, null));
                    }
            }
        }
        View root = ((android.view.ViewGroup) findViewById(android.R.id.content)).getChildAt(0);
        Ui.onInsets(root, (bars, bottom, ime) -> {
            root.setPadding(bars.left, bars.top, bars.right, bottom);
            View hero = findViewById(R.id.loginBrandArea);
            if (hero != null) hero.setVisibility(ime ? View.GONE : View.VISIBLE);
        });
    }

    private void menu() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(Ui.dp(this, 20), Ui.dp(this, 24), Ui.dp(this, 20), Ui.dp(this, 24));
        TextView title = new TextView(this);
        title.setText(getString(R.string.brand_name) + " · UI review");
        title.setTextSize(22);
        list.addView(title);
        TextView description = new TextView(this);
        description.setText("Offline sample screens. Change the palette in Settings.");
        list.addView(description);
        for (String screen : SCREENS) {
            MaterialButton button = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonStyle);
            button.setText(screen);
            button.setOnClickListener(v -> startActivity(new Intent(this, ReviewActivity.class).putExtra("screen", screen)));
            list.addView(button);
        }
        scroll.addView(list);
        setContentView(scroll);
    }

    private void dashboard(boolean settings) {
        setContentView(R.layout.activity_main);
        navigation = new HomeSettingsNavigation(findViewById(R.id.mainRoot), new HomeSettingsNavigation.Listener() {
            @Override public void onPageSelected(boolean selected) {}
            @Override public void onMotionChanged(boolean moving) {}
        });
        navigation.select(settings ? HomeSettingsPager.SETTINGS : HomeSettingsPager.HOME, false);
        Appearance.bindSettings(this, () -> true);
        text(R.id.timeLeftValue, "12 days");
        text(R.id.statusValue, "Active");
        text(R.id.serverValue, "Online");
        text(R.id.gameStateValue, "Installed");
        text(R.id.gameVersion, "v4.0");
        text(R.id.homeLibraryVersion, "Library 1.0");
        text(R.id.licenceKeyValue, "•••• •••• E2D4");
        text(R.id.licenceStatusValue, "Active");
        text(R.id.licenceExpiresValue, "16 Dec, 2026");
        text(R.id.appVersionValue, "3.0.0 (35)");
        text(R.id.libraryVersionValue, "1.0");
        text(R.id.modelValue, Build.MODEL);
        text(R.id.androidValue, Build.VERSION.RELEASE);
        this.<MaterialButton>findViewById(R.id.primaryAction).setIconResource(R.drawable.ic_play);
    }

    private void dialog(View panel) {
        BottomSheetDialog sheet = Ui.sheet(this, panel, true);
        sheet.setOnDismissListener(unused -> finish());
        sheet.show();
    }

    private void text(int id, String value) {
        TextView label = findViewById(id);
        label.setText(value);
        label.setVisibility(View.VISIBLE);
    }

    @Override protected void onDestroy() {
        if (navigation != null) navigation.dispose();
        super.onDestroy();
    }
}
