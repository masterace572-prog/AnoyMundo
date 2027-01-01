package com.xlox;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import com.airbnb.lottie.LottieAnimationView;

import com.xlox.ui.LicenceKeyVisibility;
import com.xlox.ui.Motion;
import com.xlox.ui.Appearance;
import com.xlox.ui.PermissionSheet;
import com.xlox.ui.Ui;
import com.xlox.ui.UpdateGate;
import com.xlox.utils.Net;
import com.xlox.utils.Prefs;
import com.xlox.utils.StorageAccess;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;

/**
 * Sign in with a licence key.
 *
 * Order on every launch: mandatory library update gate, then storage /
 * install permissions, then the form becomes usable. JNI: {@code Check} keeps
 * its native name and signature.
 */
public class LogAct extends AppCompatActivity {

    static {
        try {
            System.loadLibrary("XloX");
        } catch (UnsatisfiedLinkError e) {
            Log.e("LogAct", "libXloX.so failed to load", e);
        }
    }

    private static native String Check(Context mContext, String userKey);

    /**
     * Serialises licence checks: sign in here and home's quiet refresh
     * (MAct) never run Check at the same time, and home never reads the
     * native session while Check is rewriting it.
     */
    static final ReentrantLock CHECK_LOCK = new ReentrantLock();

    /**
     * Runs the unchanged native Check under {@link #CHECK_LOCK}.
     * {@code quietRefresh} = home re-checking an active session: if that check
     * fails, home keeps showing the last good session instead of signing out.
     */
    static String checkLicence(Context context, String key, boolean quietRefresh) {
        CHECK_LOCK.lock();
        try {
            String result = Check(context, key);
            MAct.onLicenceChecked("OK".equals(result), quietRefresh);
            return result;
        } finally {
            CHECK_LOCK.unlock();
        }
    }

    private static final String TAG = "LogAct";
    private static final String PREF_USER = "USER";
    private static final Pattern KEY_PATTERN = Pattern.compile("^[A-Z0-9_-]{4,64}$");
    private static final int MAX_KEY_LENGTH = 64;
    /** Pause on the "Signed in" check before the home screen. */
    private static final long SUCCESS_HOLD_MS = 400L;

    /** Debug builds only (screenshot QA): simulate a sign-in result. */
    public static final String EXTRA_QA_RESULT = "qa_result";
    /** Debug builds only (screenshot QA): show an update-gate state. */
    public static final String EXTRA_QA_GATE = "qa_gate";
    /**
     * Debug builds only (screenshot QA): store the Canvas preference exactly as
     * the Settings switch would have left it, so a capture can show the artwork
     * on or off. Never read in a release build.
     */
    public static final String EXTRA_QA_CANVAS = "qa_canvas";
    /** Panel reason that signed the user out (e.g. "USER BLOCKED"), shown once. */
    public static final String EXTRA_SIGNED_OUT = "signed_out";

    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> new Thread(r, "anoy-login"));
    private final Handler main = new Handler(Looper.getMainLooper());
    /** 2.3.4: a login still waiting after this long says "Still logging in…". */
    private static final long SLOW_LOGIN_MS = 8000L;
    private final Runnable slowLogin = () -> {
        if (!this.signingIn || !Ui.alive(this)) return;
        Ui.setLoading(this.loginButton, true, getString(R.string.still_logging_in));
        this.loginButton.setContentDescription(getString(R.string.still_logging_in));
    };

    private Prefs prefs;
    private EditText keyInput;
    private View keyField;
    private ImageButton toggleKey;
    private View pasteKey;
    private TextView keyError;
    private MaterialButton loginButton;
    private View notice;
    private TextView noticeText;
    private View footer;
    /** Messages that belong to the key itself (shown under the field). */
    private final Set<String> fieldErrors = new HashSet<>();

    private UpdateGate gate;
    private boolean gatePassed;
    private boolean signingIn;
    /** Explanation shown before the All files access / Install unknown apps page. */
    private BottomSheetDialog permissionSheet;
    private LicenceKeyVisibility keyVisibility;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.edgeToEdge(this);
        setContentView(R.layout.activity_login);
        prefs = new Prefs(this);

        keyInput = findViewById(R.id.userkey);
        // Keys stay one line and scroll in-place; both icons keep a full hit area.
        Ui.capFontScale(keyInput, 1.5f);
        keyField = findViewById(R.id.keyField);
        toggleKey = findViewById(R.id.toggleKey);
        pasteKey = findViewById(R.id.pasteKey);
        keyError = findViewById(R.id.keyError);
        loginButton = findViewById(R.id.login);
        notice = findViewById(R.id.loginNotice);
        noticeText = findViewById(R.id.loginNoticeText);
        footer = findViewById(R.id.loginFooter);
        for (int id : new int[]{R.string.error_key_empty, R.string.error_key_format, R.string.error_key_unknown,
                R.string.error_key_blocked, R.string.error_key_expired, R.string.error_key_devices,
                R.string.clipboard_empty}) {
            fieldErrors.add(getString(id));
        }
        setupInsets();
        // Debug builds only (QA): force the shared Canvas preference before the
        // login surface is dressed, so the artwork can be captured on and off.
        if (BuildConfig.DEBUG && getIntent() != null && getIntent().hasExtra(EXTRA_QA_CANVAS)) {
            Appearance.setCanvas(this, getIntent().getBooleanExtra(EXTRA_QA_CANVAS, false));
        }
        applyAppearance();

        keyInput.setFilters(new InputFilter[]{new KeyFilter(), new InputFilter.LengthFilter(MAX_KEY_LENGTH)});
        String saved = prefs.getSt(PREF_USER, "");
        if (saved != null && !saved.isEmpty()) {
            keyInput.setText(sanitize(saved));
            keyInput.setSelection(keyInput.getText().length());
        }
        keyInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                clearError();
                updateLoginEnabled();
            }
        });
        keyInput.setOnEditorActionListener((v, actionId, event) -> {
            boolean enter = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN;
            if (actionId == EditorInfo.IME_ACTION_DONE || enter) {
                attemptSignIn();
                return true;
            }
            return false;
        });

        keyVisibility = new LicenceKeyVisibility(keyInput, toggleKey);
        pasteKey.setOnClickListener(v -> {
            Ui.tap(v);
            pasteFromClipboard();
        });
        loginButton.setOnClickListener(v -> attemptSignIn());
        findViewById(R.id.loginNoticeRetry).setOnClickListener(v -> {
            Ui.tap(v);
            attemptSignIn();
        });
        // Approved maintenance screen: Try again re-runs the real status check.
        // It must NOT call attemptSignIn() -- that needs a typed key and returns
        // early when the field is empty, so a retry would silently do nothing.
        findViewById(R.id.maintenanceRetry).setOnClickListener(v -> {
            Ui.tap(v);
            v.setEnabled(false);
            Log.i(TAG, "Maintenance: retry asked");
            if (gate != null) {
                gate.recheck();
            } else {
                v.setEnabled(true);
            }
        });
        findViewById(R.id.getKey).setOnClickListener(v -> {
            Ui.tap(v);
            Ui.openUrl(this, getString(R.string.telegram_url));
        });

        updateVersionFooter();
        setFormEnabled(false);

        // QA only (debug builds): show one update-gate state without the network.
        String qaGate = BuildConfig.DEBUG && getIntent() != null ? getIntent().getStringExtra(EXTRA_QA_GATE) : null;
        if (qaGate != null) {
            gate = UpdateGate.qaPreview(this, qaGate, this::onGatePassed);
            return;
        }
        // Every launch: check the library first. Sign in stays disabled until
        // the gate reports the library is current.
        gate = UpdateGate.start(this, this::onGatePassed);
    }


    /**
     * Applies both Appearance switches in place. The visibility eye keeps its
     * 48dp target and centred position in both modes; only the 40dp dark
     * circular backing is conditional on Rounded controls. The Canvas stays
     * visible unless the user disables it in Settings.
     */
    private void applyAppearance() {
        boolean rounded = Appearance.rounded(this);
        Appearance.apply(findViewById(R.id.loginRoot));
        Appearance.applyEyeBacking(toggleKey, findViewById(R.id.eyeBacking), rounded);
        Appearance.applyFieldBackground(keyField, rounded);
        Appearance.applyFieldBackground(pasteKey, rounded);
        Appearance.showCanvas(findViewById(R.id.canvasOverlay), Appearance.canvas(this));
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (keyField != null && pasteKey != null) applyAppearance();
    }

    /** Status bar on top; navigation bar or keyboard (whichever is taller) below. */
    private void setupInsets() {
        View root = findViewById(R.id.loginRoot);
        // One width restriction per column. loginActions is a child of
        // loginContent, so capping both measured the parent twice and squeezed
        // Continue / Telegram on a tablet.
        //
        // The brand row is a sibling of the scroll, not a child of the capped
        // column, so it needs its own cap: without one it stayed at the 20 dp
        // gutter on a tablet while the form was centred at 180 dp, leaving the
        // lockup stranded at the left edge.
        Ui.maxWidth(findViewById(R.id.loginContent), 440);
        Ui.maxWidth(findViewById(R.id.loginBrandRow), 440);
        Ui.onInsets(root, (bars, bottom, ime) -> {
            root.setPadding(bars.left, bars.top, bars.right, bottom);
            View maintenance = findViewById(R.id.maintenanceScreen);
            int gutter = getResources().getDimensionPixelSize(R.dimen.screen_padding);
            maintenance.setPadding(bars.left + gutter, bars.top, bars.right + gutter, bars.bottom);
            // Keyboard open: the brand row stays, the top space shrinks, the
            // footer hides and Sign in is scrolled into view above the keyboard.
            footer.setVisibility(ime ? View.GONE : View.VISIBLE);
            View top = findViewById(R.id.loginTopSpace);
            ViewGroup.LayoutParams lp = top.getLayoutParams();
            int want = getResources().getDimensionPixelSize(ime ? R.dimen.space_16 : R.dimen.login_top_space);
            if (lp.height != want) {
                lp.height = want;
                top.setLayoutParams(lp);
            }
            if (ime) {
                View button = findViewById(R.id.login);
                button.post(() -> button.requestRectangleOnScreen(
                        new android.graphics.Rect(0, 0, button.getWidth(), button.getHeight()), true));
            }
        });
    }

    /** QA only (debug builds): plays a sign-in outcome through the real UI states. */
    private void runQaResult(String result) {
        if (keyInput.getText().length() == 0) keyInput.setText((BuildConfig.DISPLAY_BRAND.toUpperCase(Locale.US) + "-7D-QA7K2"));
        if ("empty".equals(result)) {
            keyInput.setText("");
            attemptSignIn();
            return;
        }
        if ("malformed".equals(result)) {
            keyInput.setText("AB");
            attemptSignIn();
            return;
        }
        setSigningIn(true);
        if ("loading".equals(result)) return;
        if ("success".equals(result)) {
            // Freeze on the "Signed in" check (the real one lasts 400 ms).
            main.postDelayed(() -> Ui.setSuccess(loginButton, getString(R.string.signed_in)), 600L);
            return;
        }
        final boolean ok = "ok".equals(result);
        final String message;
        switch (result) {
            case "wrong":
                message = getString(R.string.error_key_unknown);
                break;
            case "offline":
                message = getString(R.string.net_offline);
                break;
            case "vpn":
                message = getString(R.string.error_vpn);
                break;
            case "server":
                message = getString(R.string.error_server_busy);
                break;
            case "maintenance":
                // Approved: a confirmed maintenance response gets its own
                // screen, not an inline notice. The sign-in attempt itself is
                // not retried, so nothing is submitted twice.
                showMaintenance();
                return;
            default:
                message = null;
                break;
        }
        main.postDelayed(() -> onSignInResult(ok, message), 900L);
    }

    /**
     * Approved maintenance screen. Shown only when the server says so, with
     * Try again re-running the real status check. A network failure never
     * reaches this screen -- it keeps its inline notice and its own retry.
     */
    private void showMaintenance() {
        View screen = findViewById(R.id.maintenanceScreen);
        if (screen == null) return;
        if (screen.getVisibility() == View.VISIBLE) return;   // already showing
        View retry = findViewById(R.id.maintenanceRetry);
        if (retry != null) retry.setEnabled(true);
        Log.i(TAG, "Maintenance: dedicated screen shown");
        // Keep one shared Canvas and prevent login controls showing through
        // the transparent maintenance view, including during its fade.
        hideKeyboard();
        findViewById(R.id.loginRoot).setVisibility(View.INVISIBLE);
        Appearance.showCanvas(findViewById(R.id.canvasOverlay), Appearance.canvas(this));
        // The approved crane animates; reduced motion shows the finished frame.
        Motion.maintenanceCrane(findViewById(R.id.maintenanceCrane));
        screen.setAlpha(0f);
        screen.setVisibility(View.VISIBLE);
        // Reduced motion shows the finished screen immediately, with no fade.
        if (Ui.reducedMotion(this)) {
            screen.setAlpha(1f);
        } else {
            screen.animate().alpha(1f).setDuration(160).start();
        }
        screen.announceForAccessibility(getString(R.string.maintenance_a11y));
    }

    /** Leaves the maintenance screen once the server answers normally again. */
    private void hideMaintenance() {
        View screen = findViewById(R.id.maintenanceScreen);
        if (screen != null && screen.getVisibility() == View.VISIBLE) {
            screen.animate().cancel();
            screen.setVisibility(View.GONE);
            findViewById(R.id.loginRoot).setVisibility(View.VISIBLE);
            // Stop the crane so it is not drawing behind the login form.
            View crane = findViewById(R.id.maintenanceCrane);
            if (crane instanceof LottieAnimationView) Motion.hide((LottieAnimationView) crane);
            // The saved Appearance choice returns with the login screen.
            View canvas = findViewById(R.id.canvasOverlay);
            if (canvas != null) Appearance.showCanvas(canvas, Appearance.canvas(this));
        }
    }

    private void onGatePassed() {
        gatePassed = true;
        // The server answered normally, so it is no longer in maintenance.
        hideMaintenance();
        updateVersionFooter();
        setFormEnabled(true);
        requestPermissionsIfNeeded();
        if (keyInput.getText().length() == 0) {
            keyInput.requestFocus();
        }
        String qa = BuildConfig.DEBUG && getIntent() != null ? getIntent().getStringExtra(EXTRA_QA_RESULT) : null;
        if (qa != null) runQaResult(qa);
        // Signed out by the panel (key banned): say why, once.
        String out = getIntent() != null ? getIntent().getStringExtra(EXTRA_SIGNED_OUT) : null;
        if (out != null) {
            getIntent().removeExtra(EXTRA_SIGNED_OUT);
            if (out.toUpperCase(Locale.US).contains("BLOCKED")) showError(getString(R.string.error_key_blocked));
        }
    }

    @Override
    protected void onStop() {
        if (keyVisibility != null) keyVisibility.hide();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        main.removeCallbacks(slowLogin);
        if (gate != null) gate.dispose();
        if (permissionSheet != null) {
            permissionSheet.setOnDismissListener(null);
            permissionSheet.dismiss();
            permissionSheet = null;
        }
        main.removeCallbacksAndMessages(null);
        executor.shutdownNow();
        super.onDestroy();
    }

    // ------------------------------------------------------------------ form

    private void setFormEnabled(boolean enabled) {
        keyInput.setEnabled(enabled);
        toggleKey.setEnabled(enabled);
        pasteKey.setEnabled(enabled);
        updateLoginEnabled();
    }

    private void updateLoginEnabled() {
        // While signing in the pill stays blue (loading); taps are ignored by
        // attemptSignIn and by Ui.setLoading.
        loginButton.setEnabled(signingIn || (gatePassed && keyInput.getText().toString().trim().length() > 0));
    }

    private void pasteFromClipboard() {
        String text = null;
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            ClipData clip = clipboard == null ? null : clipboard.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence value = clip.getItemAt(0).coerceToText(this);
                if (value != null) text = sanitize(value.toString());
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "Clipboard unavailable", e);
        }
        if (text == null || text.isEmpty()) {
            showError(getString(R.string.clipboard_empty));
            return;
        }
        keyInput.setText(text);
        keyInput.setSelection(keyInput.getText().length());
    }

    /**
     * Problems with the key go under the field (red border, alert icon, shake,
     * REJECT haptic). Network / server / VPN / maintenance messages go to the
     * neutral notice block with "Try again" (2.3.4: grey, not red; the message
     * drops its own trailing "Try again." since the button is right there).
     */
    private void showError(String message) {
        if (message == null) message = getString(R.string.error_sign_in_generic);
        if (fieldErrors.contains(message)) {
            Ui.fade(notice, false);
            keyError.setText(message);
            keyError.setVisibility(View.VISIBLE);
            keyField.setActivated(true);
            Ui.reject(keyField);
        } else {
            keyError.setVisibility(View.GONE);
            keyField.setActivated(false);
            noticeText.setText(Ui.dropTryAgain(message));
            Ui.fade(notice, true);
            Ui.rejectHaptic(notice);
            // Connection problems aren't fixed by typing: drop the keyboard and
            // bring the whole card (and its Try again) into view once resized.
            hideKeyboard();
            notice.postDelayed(() -> {
                if (notice.getVisibility() == View.VISIBLE) {
                    notice.requestRectangleOnScreen(
                            new android.graphics.Rect(0, 0, notice.getWidth(), notice.getHeight()), false);
                }
            }, Ui.MEDIUM + 80L);
        }
    }

    private void clearError() {
        if (keyError.getVisibility() != View.GONE) keyError.setVisibility(View.GONE);
        if (notice.getVisibility() != View.GONE) Ui.fade(notice, false);
        keyField.setActivated(false);
    }

    private void updateVersionFooter() {
        TextView footer = findViewById(R.id.versionFooter);
        // Approved login footer: the app version only (e.g. "v4.5.0"). The library
        // version belongs to the update gate, which reports it where it matters;
        // the sign-in screen carries one version, not two.
        footer.setText(getString(R.string.splash_version, BuildConfig.VERSION_NAME));
    }

    // --------------------------------------------------------------- sign in

    private void attemptSignIn() {
        if (signingIn || !gatePassed) return;
        String key = sanitize(keyInput.getText().toString());
        if (!key.equals(keyInput.getText().toString())) {
            keyInput.setText(key);
            keyInput.setSelection(key.length());
        }
        if (key.isEmpty()) {
            showError(getString(R.string.error_key_empty));
            return;
        }
        if (!KEY_PATTERN.matcher(key).matches()) {
            showError(getString(R.string.error_key_format));
            return;
        }
        if (!Net.isOnline(this)) {
            showError(getString(R.string.net_offline));
            return;
        }
        if (Net.isVpn(this)) {
            showError(getString(R.string.error_vpn));
            return;
        }

        hideKeyboard();
        clearError();
        prefs.setSt(PREF_USER, key);
        setSigningIn(true);
        Ui.tap(loginButton);

        final Context app = getApplicationContext();
        try {
            executor.execute(() -> {
                String result;
                try {
                    result = checkLicence(app, key, false);
                } catch (Throwable t) {
                    Log.e(TAG, "Native licence check unavailable", t);
                    result = null;
                    final String message = getString(R.string.error_native_missing);
                    main.post(() -> onSignInResult(false, message));
                    return;
                }
                final boolean ok = "OK".equals(result);
                final String message = ok ? null : friendlyLoginError(result);
                main.post(() -> onSignInResult(ok, message));
            });
        } catch (java.util.concurrent.RejectedExecutionException e) {
            setSigningIn(false);
        }
    }

    private void onSignInResult(boolean ok, String message) {
        main.removeCallbacks(slowLogin);
        if (!Ui.alive(this)) return;
        if (ok) {
            // "Signed in" check + CONFIRM haptic, then the home screen.
            Ui.setSuccess(loginButton, getString(R.string.signed_in));
            main.postDelayed(() -> {
                if (!Ui.alive(this)) return;
                Intent intent = new Intent(this, MAct.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                if (BuildConfig.DEBUG && getIntent() != null && getIntent().hasExtra(EXTRA_QA_RESULT)) {
                    intent.putExtra(MAct.EXTRA_PREVIEW, true);
                }
                startActivity(intent);
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
            }, SUCCESS_HOLD_MS);
            return;
        }
        setSigningIn(false);
        showError(message);
    }

    private void setSigningIn(boolean busy) {
        signingIn = busy;
        keyInput.setEnabled(!busy);
        toggleKey.setEnabled(!busy);
        pasteKey.setEnabled(!busy);
        // Loading: the label is replaced by the 18 dp spinner; width unchanged.
        // After 8 s the spinner gains "Still logging in…".
        main.removeCallbacks(slowLogin);
        Ui.setLoading(loginButton, busy, busy ? "" : getString(R.string.sign_in));
        loginButton.setContentDescription(busy ? getString(R.string.signing_in) : null);
        if (busy) main.postDelayed(slowLogin, SLOW_LOGIN_MS);
        updateLoginEnabled();
    }

    /** Maps raw panel / libcurl messages to plain language. */
    private String friendlyLoginError(String raw) {
        if (raw == null || raw.trim().isEmpty()) return getString(R.string.error_sign_in_generic);
        String r = raw.trim();
        String u = r.toUpperCase(Locale.US);
        if (u.contains("RESOLVE HOST") || u.contains("RESOLVE PROXY")) {
            return getString(Net.isOnline(this) ? R.string.net_no_host : R.string.net_offline);
        }
        if (u.contains("TIMEOUT") || u.contains("TIMED OUT")) return getString(R.string.net_timeout);
        if (u.contains("CONNECT TO SERVER") || u.contains("COULDN'T CONNECT")) return getString(R.string.net_refused);
        if (u.contains("SSL") || u.contains("CERTIFICATE")) return getString(R.string.net_ssl);
        if (u.contains("SEND FAILURE") || u.contains("RECV FAILURE") || u.contains("EMPTY REPLY")
                || u.contains("PARTIAL FILE")) {
            return getString(R.string.net_interrupted);
        }
        if (u.contains("NOT REGISTERED")) return getString(R.string.error_key_unknown);
        if (u.contains("BLOCKED")) return getString(R.string.error_key_blocked);
        if (u.contains("EXPIRED")) return getString(R.string.error_key_expired);
        if (u.contains("MAX DEVICE")) return getString(R.string.error_key_devices);
        if (u.contains("OUT OF SYNC")) return getString(R.string.error_clock);
        if (u.contains("INVALID TOKEN")) return getString(R.string.error_token);
        if (u.contains("BAD PARAMETER") || u.contains("INVALID PARAMETER")) return getString(R.string.error_key_format);
        if (u.contains("SERVER UNAVAILABLE") || u.contains("HTTP 5")) return getString(R.string.error_server_busy);
        if (u.contains("HTTP ")) return getString(R.string.error_sign_in_generic) + " (" + r + ")";
        if (u.contains("PARSE_ERROR") || u.contains("JSON") || u.contains("TYPE_ERROR")) {
            return getString(R.string.error_bad_response);
        }
        // Maintenance text and any other panel reason are already readable.
        return r.length() > 160 ? r.substring(0, 160) : r;
    }

    private void hideKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(keyInput.getWindowToken(), 0);
        } catch (RuntimeException ignored) {
            // Keyboard service unavailable.
        }
    }

    static String sanitize(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(raw.length());
        String upper = raw.trim().toUpperCase(Locale.US);
        for (int i = 0; i < upper.length() && sb.length() < MAX_KEY_LENGTH; i++) {
            char c = upper.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_') sb.append(c);
        }
        return sb.toString();
    }

    /** Uppercases input and drops anything that can't be part of a key. */
    private static final class KeyFilter implements InputFilter {
        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            StringBuilder out = null;
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);
                char u = Character.toUpperCase(c);
                boolean allowed = (u >= 'A' && u <= 'Z') || (u >= '0' && u <= '9') || u == '-' || u == '_';
                if (!allowed || u != c) {
                    if (out == null) out = new StringBuilder(source.subSequence(start, i));
                    if (allowed) out.append(u);
                } else if (out != null) {
                    out.append(c);
                }
            }
            return out == null ? null : out.toString();
        }
    }

    // ----------------------------------------------------------- permissions

    private void requestPermissionsIfNeeded() {
        // A missing OEM settings page must never block sign in.
        try {
            // All files access, Files and Install unknown apps are needed to
            // copy the OBB (see StorageAccess). Sign in asks for the first
            // missing one; home asks for the rest and Launch for any still
            // missing.
            if (!hasStorageAccess()) requestStorageAccess();
        } catch (RuntimeException e) {
            Log.w(TAG, "Special-access settings unavailable", e);
        }
    }

    /** Shared with home (MAct) through {@link StorageAccess}. */
    static boolean hasStorageAccess(Context context) {
        return StorageAccess.has(context);
    }

    private boolean hasStorageAccess() {
        return hasStorageAccess(this);
    }

    private void requestStorageAccess() {
        StorageAccess.Need need = StorageAccess.firstMissing(this);
        if (need == null) return;
        if (!PermissionSheet.explains(need)) {
            StorageAccess.request(this, need);
            return;
        }
        // A short explanation first; the settings page opens only after
        // "Continue to Settings". "Not now" leaves sign in exactly as it is.
        if (permissionSheet != null && permissionSheet.isShowing()) return;
        permissionSheet = PermissionSheet.show(this, need, new PermissionSheet.Callback() {
            @Override
            public void onContinue() {
                permissionSheet = null;
                if (!Ui.alive(LogAct.this)) return;
                try {
                    StorageAccess.request(LogAct.this, need);
                } catch (RuntimeException e) {
                    Log.w(TAG, "Special-access settings unavailable", e);
                }
            }

            @Override
            public void onNotNow() {
                permissionSheet = null;
                StorageAccess.markAsked(need);
            }
        });
    }
}
