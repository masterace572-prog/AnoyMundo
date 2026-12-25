package com.xlox;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.splashscreen.SplashScreen;
import androidx.core.splashscreen.SplashScreenViewProvider;

import com.airbnb.lottie.LottieAnimationView;

import com.xlox.ui.Motion;
import com.xlox.ui.Ui;
import com.xlox.utils.AppUpdater;
import com.xlox.utils.UpdateException;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fade from the Android startup mark into the V3 stacked wordmark.
 * The film and the asynchronous update check must both finish before hand-off.
 */
public class SplashActivity extends AppCompatActivity {

    // ---- Timeline (ms). Tuned together: change one, check the others. ----
    /** System-splash wordmark cross-fades out as the lockup arrives. */
    private static final long MARK_FADE_MS = 220L;
    private static final long ARRIVE_FADE_MS = 400L;
    private static final long NAME_AT_MS = 120L;
    /** Version fades in early; the status line at ~600 ms. */
    private static final long VERSION_AT_MS = 260L;
    private static final long VERSION_MS = 320L;
    private static final long STATUS_AT_MS = 600L;
    private static final long STATUS_MS = 280L;
    private static final long FILM_MS = 1500L;
    /** Safety net if the first frame never arrives. */
    private static final long SAFETY_MS = FILM_MS + 2500L;

    private static final Interpolator FAST_OUT_SLOW_IN = new PathInterpolator(0.4f, 0f, 0.2f, 1f);

    /** Debug builds only: hold the splash (used by the screenshot QA). */
    public static final String EXTRA_HOLD = "qa_hold";
    /** Debug builds only: freeze the film at a time in seconds for screenshots. */
    public static final String EXTRA_FRAME = "qa_frame";
    /**
     * Debug builds only: simulate the app update check without the network -
     * checking | up_to_date | available | mandatory | fail.
     */
    public static final String EXTRA_QA_APP_UPDATE = "qa_app_update";
    /**
     * Debug builds only (2.3.2 end-to-end test): offer this real release
     * instead of asking the panel. The download, the APK checks and the
     * PackageInstaller hand-off on the update screen are all real.
     */
    public static final String EXTRA_QA_REAL_URL = "qa_real_update_url";
    public static final String EXTRA_QA_REAL_CODE = "qa_real_update_code";
    public static final String EXTRA_QA_REAL_NAME = "qa_real_update_name";
    /** Status line: the check starts once the version and status have faded in. */
    private static final long CHECK_AT_MS = VERSION_AT_MS + VERSION_MS;
    /** "Up to date" (green check) stays on screen at least this long before the hand-off. */
    private static final long CURRENT_HOLD_MS = 700L;
    /** "Update available" stays readable this long after its crossfade. */
    private static final long PROCEED_MS = 400L;
    /** Status crossfades (2.3.4: all of them, "Up to date" too): 100 out / 180 in. */
    private static final long DONE_OUT_MS = Ui.SWAP_OUT;
    private static final long DONE_IN_MS = Ui.SWAP_IN;
    private static final long SWAP_OUT_MS = Ui.SWAP_OUT;
    private static final long SWAP_IN_MS = Ui.SWAP_IN;
    /** A check still running this long says so: the status, then the detail line. */
    private static final long SLOW_STATUS_MS = Ui.SLOW_MS;
    private static final long SLOW_DETAIL_MS = 15_000L;
    /** Debug simulation: how long the fake check takes. */
    private static final long QA_CHECK_MS = 900L;

    private enum Check { PENDING, CHECKING, CURRENT, AVAILABLE, FAILED }

    private final Handler handler = new Handler(Looper.getMainLooper());
    /** Film finished (or never started): hand off as soon as the check allows. */
    private final Runnable next = this::onFilmDone;
    private final ExecutorService checker = Executors.newSingleThreadExecutor(r -> new Thread(r, "anoy-app-check"));
    private View root;
    private View mark;
    private View lockup;
    private View name;
    private TextView version;
    private View statusBar;
    private View statusRow;
    private LottieAnimationView statusMark;
    /** Uptime when the current status text appeared (for the "Up to date" hold). */
    private long statusShownAt;
    private TextView statusLine;
    private TextView statusDetail;
    private View retry;
    private Check check = Check.PENDING;
    private AppUpdater.Release release;
    /** Bumped on every (re)check so a stale answer is ignored. */
    private int checkRun;
    private boolean filmDone;
    private boolean handingOff;
    private String qaUpdate;
    private AppUpdater.Release qaReal;
    private ValueAnimator film;
    private boolean opened;
    private boolean hold;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splash = SplashScreen.installSplashScreen(this);
        // Our first frame is the same wordmark in the same place, so drop the
        // system splash at once. Without a listener the platform fades it out
        // on its own and a cold start can show it dim, then an empty window,
        // then this activity fading in.
        splash.setOnExitAnimationListener(SplashScreenViewProvider::remove);
        super.onCreate(savedInstanceState);
        // Re-launch from the launcher while a task already exists: just finish.
        if (!isTaskRoot() && getIntent() != null && Intent.ACTION_MAIN.equals(getIntent().getAction())
                && getIntent().hasCategory(Intent.CATEGORY_LAUNCHER)) {
            finish();
            return;
        }
        hold = BuildConfig.DEBUG && getIntent() != null && getIntent().getBooleanExtra(EXTRA_HOLD, false);
        qaUpdate = BuildConfig.DEBUG && getIntent() != null ? getIntent().getStringExtra(EXTRA_QA_APP_UPDATE) : null;
        String qaRealUrl = BuildConfig.DEBUG && getIntent() != null ? getIntent().getStringExtra(EXTRA_QA_REAL_URL) : null;
        if (qaRealUrl != null) {
            String qaRealName = getIntent().getStringExtra(EXTRA_QA_REAL_NAME);
            qaReal = new AppUpdater.Release(qaRealName != null ? qaRealName : "e2e",
                    getIntent().getIntExtra(EXTRA_QA_REAL_CODE, 0), qaRealUrl, "End-to-end update test", false);
        }
        final float qaFrame = BuildConfig.DEBUG && getIntent() != null
                ? getIntent().getFloatExtra(EXTRA_FRAME, -1f) : -1f;
        try {
            Ui.edgeToEdge(this);
            setContentView(R.layout.activity_splash);
            root = findViewById(R.id.splashRoot);
            mark = findViewById(R.id.splashMark);
            lockup = findViewById(R.id.splashLockup);
            name = findViewById(R.id.splashName);
            version = findViewById(R.id.splashVersion);
            version.setText(getString(R.string.splash_version, BuildConfig.VERSION_NAME));
            statusBar = findViewById(R.id.splashStatusBar);
            statusRow = findViewById(R.id.splashStatusRow);
            statusMark = findViewById(R.id.splashStatusMark);
            Motion.arc(statusMark); // as the old spinner: waiting from the first frame
            statusLine = findViewById(R.id.splashStatus);
            statusDetail = findViewById(R.id.splashStatusDetail);
            retry = findViewById(R.id.splashRetry);
            retry.setOnClickListener(v -> {
                Ui.tap(v);
                startCheck();
            });
            final int footerMargin = Ui.dp(this, 56);
            Ui.onInsets(root, (bars, bottom, ime) -> {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) version.getLayoutParams();
                int versionBottom = Ui.dp(this, 24) + bars.bottom;
                if (lp.bottomMargin != versionBottom) {
                    lp.bottomMargin = versionBottom;
                    version.setLayoutParams(lp);
                }
                ViewGroup.MarginLayoutParams sp = (ViewGroup.MarginLayoutParams) statusBar.getLayoutParams();
                int margin = footerMargin + bars.bottom;
                if (sp.bottomMargin != margin || sp.leftMargin != bars.left || sp.rightMargin != bars.right) {
                    sp.bottomMargin = margin;
                    sp.leftMargin = bars.left;
                    sp.rightMargin = bars.right;
                    statusBar.setLayoutParams(sp);
                }
            });
        } catch (RuntimeException e) {
            // Never let a cosmetic screen block the app.
            Log.e("SplashActivity", "Splash layout failed", e);
            openLogin();
            return;
        }

        if (qaFrame >= 0f) {
            // QA: one still frame of the film, no navigation, no network.
            hold = true;
            if (qaUpdate == null) qaUpdate = "checking";
            root.post(() -> {
                if (!Ui.alive(this) || !measure()) return;
                applyTime(Math.round(qaFrame * 1000f));
            });
            startCheck();
            return;
        }
        // The hold screenshots never touch the network either.
        if (hold && qaUpdate == null) qaUpdate = "checking";
        handler.postDelayed(this::startCheck, CHECK_AT_MS);
        if (Ui.reducedMotion(this)) {
            playReduced();
            return;
        }
        // Start on the first drawn frame (after layout) so a slow cold start
        // can't eat into the film; until then the system wordmark stays put.
        root.post(() -> {
            if (!Ui.alive(this)) return;
            if (!measure()) {
                onFilmDone();
                return;
            }
            film = ValueAnimator.ofFloat(0f, FILM_MS);
            film.setDuration(FILM_MS);
            film.setInterpolator(new LinearInterpolator());
            film.addUpdateListener(a -> applyTime((long) (float) a.getAnimatedValue()));
            film.addListener(new AnimatorListenerAdapter() {
                private boolean done;

                @Override
                public void onAnimationEnd(Animator animation) {
                    if (done) return;
                    done = true;
                    applyTime(FILM_MS);
                    onFilmDone();
                }
            });
            film.start();
        });
        handler.postDelayed(next, SAFETY_MS);
    }

    // ------------------------------------------------------ app update check

    /** The film is over (or could not run): go on once the check allows it. */
    private void onFilmDone() {
        if (filmDone || !Ui.alive(this)) return;
        filmDone = true;
        handler.removeCallbacks(next);
        maybeProceed();
    }

    /** (Re)runs the check; the status line follows its real state. */
    private void startCheck() {
        if (!Ui.alive(this) || handingOff) return;
        if (check == Check.CHECKING) return;
        final int run = ++checkRun;
        check = Check.CHECKING;
        release = null;
        setStatus(getString(R.string.splash_status_checking), 0, 0, true, 0, 0);
        hideFailure();
        handler.postDelayed(() -> {
            if (run != checkRun || check != Check.CHECKING || !Ui.alive(this)) return;
            Ui.swapText(statusLine, getString(R.string.splash_status_slow));
        }, SLOW_STATUS_MS);
        handler.postDelayed(() -> {
            if (run != checkRun || check != Check.CHECKING || !Ui.alive(this)) return;
            statusDetail.setText(R.string.splash_status_slow_detail);
            Ui.fadeReserved(statusDetail, true);
        }, SLOW_DETAIL_MS);
        if (qaUpdate != null) {
            simulateCheck(run);
            return;
        }
        if (qaReal != null) {
            Log.i("SplashActivity", "Debug: offering " + qaReal.versionName + " (" + qaReal.versionCode + ") from the intent");
            handler.postDelayed(() -> onChecked(run, qaReal), QA_CHECK_MS);
            return;
        }
        Log.i("SplashActivity", "Checking for an app update");
        checker.execute(() -> {
            try {
                // 2.3.3: up to date less than 10 minutes ago -> no network.
                if (AppUpdater.recentlyUpToDate(this)) {
                    Log.i("SplashActivity", "Up to date (checked within 10 minutes); skipping the network check");
                    handler.post(() -> onChecked(run, null));
                    return;
                }
                AppUpdater.Release found = AppUpdater.checkForSplash(this);
                handler.post(() -> onChecked(run, found));
            } catch (UpdateException e) {
                Log.w("SplashActivity", "App update check failed: " + e.getMessage());
                handler.post(() -> onCheckFailed(run, e.getMessage()));
            } catch (RuntimeException e) {
                Log.e("SplashActivity", "App update check crashed", e);
                handler.post(() -> onCheckFailed(run, getString(R.string.update_unavailable)));
            }
        });
    }

    private void onChecked(int run, AppUpdater.Release found) {
        if (run != checkRun || !Ui.alive(this)) return;
        release = found;
        if (found == null) {
            check = Check.CURRENT;
            Log.i("SplashActivity", "App is up to date (" + BuildConfig.VERSION_CODE + ")");
            setStatus(getString(R.string.splash_status_current), R.drawable.ic_check, R.color.success, false,
                    DONE_OUT_MS, DONE_IN_MS);
        } else {
            check = Check.AVAILABLE;
            Log.i("SplashActivity", "App update available: " + found.versionName + " (" + found.versionCode + ")");
            setStatus(getString(R.string.splash_status_available, found.versionName), 0, 0, false,
                    SWAP_OUT_MS, SWAP_IN_MS);
        }
        // The slow-connection detail (if it came up) leaves with the answer.
        Ui.fadeReserved(statusDetail, false);
        maybeProceed();
    }

    private void onCheckFailed(int run, String reason) {
        if (run != checkRun || !Ui.alive(this)) return;
        check = Check.FAILED;
        setStatus(getString(R.string.splash_status_failed), R.drawable.dot_status, R.color.warning, false,
                SWAP_OUT_MS, SWAP_IN_MS);
        // Try again sits right below, so the reason drops its own "Try again."
        String detail = Ui.dropTryAgain(reason);
        statusDetail.animate().cancel();
        statusDetail.setAlpha(1f);
        statusDetail.setText(detail);
        statusDetail.setVisibility(detail == null || detail.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        retry.setVisibility(View.VISIBLE);
        // Never left invisible behind a still-running film.
        statusBar.setAlpha(1f);
    }

    /**
     * Hands off when both the film and the check are done: up to date goes to
     * sign in, a newer release to the update screen. False while waiting (or
     * after a failure, which waits for Try again).
     */
    private boolean maybeProceed() {
        if (!filmDone || hold || handingOff) return false;
        long shown = android.os.SystemClock.uptimeMillis() - statusShownAt;
        if (check == Check.CURRENT) {
            // The green check + "Up to date" holds for at least 700 ms.
            handingOff = true;
            handler.postDelayed(this::openLogin, Math.max(0L, DONE_OUT_MS + CURRENT_HOLD_MS - shown));
            return true;
        }
        if (check == Check.AVAILABLE && release != null) {
            handingOff = true;
            handler.postDelayed(this::openUpdate, Math.max(0L, SWAP_OUT_MS + SWAP_IN_MS + PROCEED_MS - shown));
            return true;
        }
        return false;
    }

    /**
     * Status line: Caption text with the quiet arc, the check (2.3.7: Lottie,
     * one-shot), a tinted glyph (amber dot) or nothing. With durations it crossfades (opacity
     * only); before the line is visible, or with animations off, it is instant.
     */
    private void setStatus(String text, int iconRes, int colourRes, boolean spinner, long outMs, long inMs) {
        statusShownAt = android.os.SystemClock.uptimeMillis();
        boolean animate = outMs > 0 && statusBar.getAlpha() > 0f && !Ui.reducedMotion(this);
        statusRow.animate().cancel();
        if (!animate) {
            statusRow.setAlpha(1f);
            applyStatus(text, iconRes, colourRes, spinner);
            return;
        }
        statusRow.animate().alpha(0f).setDuration(outMs).setInterpolator(new LinearInterpolator())
                .withEndAction(() -> {
                    if (!Ui.alive(this)) return;
                    applyStatus(text, iconRes, colourRes, spinner);
                    statusRow.animate().alpha(1f).setDuration(inMs).setInterpolator(new LinearInterpolator()).start();
                }).start();
    }

    private void applyStatus(String text, int iconRes, int colourRes, boolean spinner) {
        // Drop a pending "Taking longer than usual…" swap: the real state wins.
        statusLine.animate().cancel();
        statusLine.setAlpha(1f);
        statusLine.setTag(R.id.tag_swap_text, null);
        statusLine.setText(text);
        int colour = ContextCompat.getColor(this, colourRes != 0 ? colourRes : R.color.text_secondary);
        // 2.3.7: "Up to date" is the Lottie check drawing in, not a glyph.
        boolean done = iconRes == R.drawable.ic_check;
        Drawable glyph = null;
        if (iconRes != 0 && !done) {
            glyph = ContextCompat.getDrawable(this, iconRes);
            if (glyph != null) {
                int size = getResources().getDimensionPixelSize(R.dimen.icon_chip);
                glyph = glyph.mutate();
                glyph.setBounds(0, 0, size, size);
            }
        }
        statusLine.setCompoundDrawablesRelative(glyph, null, null, null);
        androidx.core.widget.TextViewCompat.setCompoundDrawableTintList(statusLine, ColorStateList.valueOf(colour));
        if (spinner) Motion.arc(statusMark);
        else if (done) Motion.check(statusMark);
        else Motion.hide(statusMark);
    }

    /** The detail line keeps its space (INVISIBLE), so the status never jumps. */
    private void hideFailure() {
        statusDetail.animate().cancel();
        statusDetail.setAlpha(1f);
        statusDetail.setVisibility(View.INVISIBLE);
        statusDetail.setText("");
        retry.setVisibility(View.GONE);
    }

    /** Debug only: the check's answers without the network. */
    private void simulateCheck(int run) {
        final String qa = qaUpdate.toLowerCase(Locale.US);
        if ("checking".equals(qa)) return;
        handler.postDelayed(() -> {
            switch (qa) {
                case "available":
                case "mandatory":
                    onChecked(run, sampleRelease("mandatory".equals(qa)));
                    break;
                case "fail":
                    onCheckFailed(run, getString(R.string.net_offline));
                    // A Try again in the sample then succeeds.
                    qaUpdate = "up_to_date";
                    break;
                default:
                    onChecked(run, null);
                    break;
            }
        }, QA_CHECK_MS);
    }

    private static AppUpdater.Release sampleRelease(boolean mandatory) {
        return new AppUpdater.Release("2.4.0", BuildConfig.VERSION_CODE + 1,
                "https://example.com/" + BuildConfig.DISPLAY_BRAND + ".apk",
                "Faster start-up\nClearer update messages\nFixes for the game files copy", mandatory);
    }

    private void openUpdate() {
        if (opened || !Ui.alive(this) || release == null) return;
        opened = true;
        Intent intent = new Intent(this, AppUpdateActivity.class);
        release.writeTo(intent);
        if (qaUpdate != null) intent.putExtra(AppUpdateActivity.EXTRA_QA_PREVIEW, true);
        startActivity(intent);
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    private boolean measure() {
        return root.getHeight() > 0 && name.getHeight() > 0;
    }

    private void applyTime(long t) {
        mark.setAlpha(1f - progress(t, 0, MARK_FADE_MS, FAST_OUT_SLOW_IN));
        lockup.setAlpha(progress(t, 0, ARRIVE_FADE_MS, FAST_OUT_SLOW_IN));
        name.setAlpha(progress(t, NAME_AT_MS, ARRIVE_FADE_MS, FAST_OUT_SLOW_IN));
        version.setAlpha(progress(t, VERSION_AT_MS, VERSION_MS, FAST_OUT_SLOW_IN));
        // Once shown, the status line stays (it may carry an error and Try again).
        float status = progress(t, STATUS_AT_MS, STATUS_MS, FAST_OUT_SLOW_IN);
        if (statusBar.getAlpha() < status) statusBar.setAlpha(status);
    }

    private static float progress(long t, long start, long duration, Interpolator easing) {
        if (t <= start) return 0f;
        if (t >= start + duration) return 1f;
        return easing.getInterpolation((t - start) / (float) duration);
    }

    /** Reduced motion presents the final frame without a transition. */
    private void playReduced() {
        applyTime(FILM_MS);
        handler.postDelayed(next, FILM_MS);
    }

    private void openLogin() {
        if (opened || !Ui.alive(this)) return;
        opened = true;
        startActivity(new Intent(this, LogAct.class));
        // 280 ms crossfade (res/anim/fade_in, fade_out).
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (film != null) {
            // cancel() invokes end listeners: detach them first so destruction
            // cannot trigger a cosmetic-film hand-off or schedule new work.
            film.removeAllListeners();
            film.removeAllUpdateListeners();
            film.cancel();
        }
        if (statusMark != null) statusMark.cancelAnimation();
        checker.shutdownNow();
        super.onDestroy();
    }
}
