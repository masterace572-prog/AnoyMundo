package com.xlox;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.xlox.ui.Ui;
import com.xlox.utils.GameLoginRouter;
import com.xlox.utils.GameWebPolicy;
import com.xlox.utils.GameWebNavigator;

import net_62v.external.MetaActivityManager;
import net_62v.external.MetaPackageManager;

/**
 * A game-initiated web page stays in this non-exported loader activity. Its
 * callback is delivered to the game's resolved handler inside the virtual
 * game, with the compiled core intermediary as fallback. No JavaScript
 * interface, token parsing, URL logging or SSL bypass.
 */
public final class GameWebLoginActivity extends AppCompatActivity {
    private static final String TAG = "GameWebLogin";
    private static final String CORE_INTERMEDIARY = "top.bienvenido.mundo.manifest.MundoIntermediary";
    private static boolean webViewPrepared;
    // Flow counters for the loader support sheet (counts and last
    // page host only; never paths, queries or tokens). They show
    // whether sign-in stalls at page load, callback forwarding or
    // the return dispatch to the cloned game.
    private static final java.util.concurrent.atomic.AtomicInteger opens =
            new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger pages =
            new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger callbacks =
            new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger returnedCount =
            new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger errors =
            new java.util.concurrent.atomic.AtomicInteger();
    private static volatile String lastPageHost = "-";
    private static final java.util.concurrent.atomic.AtomicInteger launchCount =
            new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger intermediaryCount =
            new java.util.concurrent.atomic.AtomicInteger();
    private static volatile String lastCallback = "-";
    private static volatile String lastProbe = "-";
    private static volatile String lastQueries = "-";
    private static volatile String lastActCount = "-";
    private static volatile String lastNamed = "-";

    public static String webLoginSummary() {
        return "opens=" + opens.get() + " pages=" + pages.get()
                + " callbacks=" + callbacks.get() + " returned=" + returnedCount.get()
                + " errors=" + errors.get() + " last=" + lastPageHost
                + " launch=" + launchCount.get() + " inter=" + intermediaryCount.get()
                + " cb=" + lastCallback + " probe=" + lastProbe
                + " q=" + lastQueries + " act=" + lastActCount + " named=" + lastNamed;
    }

    private static void noteCallback(String value) {
        try {
            Uri uri = Uri.parse(value);
            String scheme = uri.getScheme() == null ? "-" : uri.getScheme();
            String host = uri.getHost() == null ? "-" : uri.getHost();
            lastCallback = scheme + "://" + host;
        } catch (RuntimeException ignored) {
            // Diagnostics only.
        }
    }

    private static void notePageHost(String value) {
        try {
            String host = value == null ? null : Uri.parse(value).getHost();
            if (host != null) lastPageHost = host;
        } catch (RuntimeException ignored) {
            // Diagnostics only.
        }
    }
    private WebView web;
    private TextView origin;
    private TextView error;
    private LinearProgressIndicator progress;
    private boolean returned;
    private int fallbackLoads;
    private String initialUrl;
    private com.google.android.material.button.MaterialButton retryButton;
    private final Handler watchdogHandler = new Handler(Looper.getMainLooper());
    private final Runnable watchdog = new Runnable() {
        @Override
        public void run() {
            // The return was dispatched but the game never took this
            // screen: surface a proper, styled failure with retry
            // instead of leaving the user on a silent spinner.
            if (returned && !isFinishing() && !isDestroyed()) {
                showError(R.string.game_web_return_failed);
            }
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        // The host profile must not share the virtual game's WebView data-dir
        // lock on Android 9+. Set this BEFORE inflating/constructing a WebView.
        prepareWebView();
        setContentView(R.layout.activity_game_web_login);
        Ui.edgeToEdge(this);
        View root = findViewById(R.id.gameWebRoot);
        Ui.onInsets(root, (bars, bottom, ime) -> root.setPadding(0, bars.top, 0, bottom));
        origin = findViewById(R.id.gameWebOrigin);
        error = findViewById(R.id.gameWebError);
        progress = findViewById(R.id.gameWebProgress);
        findViewById(R.id.gameWebClose).setOnClickListener(v -> closeToGame());
        retryButton = findViewById(R.id.gameWebRetry);
        retryButton.setOnClickListener(v -> retryLogin());
        web = findViewById(R.id.gameWebView);
        configureWebView();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (web.canGoBack()) web.goBack();
                else closeToGame();
            }
        });
        Intent intent = getIntent();
        String url = intent == null ? null : intent.getDataString();
        if (state != null || intent == null || !GameWebPolicy.ACTION.equals(intent.getAction())
                || !GameWebPolicy.isHttps(url)) {
            showError(R.string.game_web_interrupted);
            return;
        }
        origin.setText(GameWebPolicy.origin(url));
        initialUrl = url;
        opens.incrementAndGet();
        notePageHost(url);
        web.loadUrl(url);
    }

    private static synchronized void prepareWebView() {
        if (webViewPrepared) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                WebView.setDataDirectorySuffix("loader_game_web");
            } catch (IllegalStateException ignored) {
                // An already-initialized host WebView has its profile/lock. Do
                // not clear cookies/data or attempt a second provider setup.
                Log.i(TAG, "Using the existing host WebView profile");
            }
        }
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG);
        webViewPrepared = true;
    }

    @SuppressLint("SetJavaScriptEnabled") // Required by the official provider page; no native JS bridge is exposed.
    private void configureWebView() {
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        // target=_blank/window.open stays in this same WebView, not Chrome or
        // a second Android app. Keep the normal System WebView user agent.
        settings.setSupportMultipleWindows(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) settings.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int value) {
                progress.setVisibility(value < 100 ? View.VISIBLE : View.INVISIBLE);
                progress.setProgressCompat(value, false);
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return navigate(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                if (!request.isForMainFrame()) {
                    String scheme = request.getUrl().getScheme();
                    return !("https".equalsIgnoreCase(scheme) || "about".equals(scheme)
                            || "data".equals(scheme) || "blob".equals(scheme));
                }
                return navigate(request.getUrl().toString());
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap icon) {
                pages.incrementAndGet();
                notePageHost(url);
                origin.setText(GameWebPolicy.origin(url));
                error.setVisibility(View.GONE);
                if (retryButton != null) retryButton.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError sslError) {
                errors.incrementAndGet();
                handler.cancel();
                showError(R.string.net_ssl);
            }

            @Override
            public void onReceivedError(WebView view, int code, String description, String failingUrl) {
                errors.incrementAndGet();
                showError(R.string.game_web_failed);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError failure) {
                if (request.isForMainFrame()) {
                    errors.incrementAndGet();
                    showError(R.string.game_web_failed);
                }
            }
        });
    }

    /** true means consumed here. There is deliberately NO ACTION_VIEW/startActivity fallback. */
    private boolean navigate(String url) {
        if (returned) return true;
        GameWebNavigator.Decision decision = GameWebNavigator.navigate(url, new GameWebNavigator.Callbacks() {
            @Override
            public boolean forwardToGame(String value) {
                noteCallback(value);
                try {
                    Intent candidate = value.startsWith("intent:") ? Intent.parseUri(value, Intent.URI_INTENT_SCHEME)
                            : new Intent(Intent.ACTION_VIEW, Uri.parse(value));
                    return returnToVirtualGame(candidate);
                } catch (Exception ignored) {
                    // Never log URI/exception text: it can contain OAuth tokens.
                    Log.w(TAG, "Virtual callback resolution failed");
                    return false;
                }
            }

            @Override
            public String httpsFallback(String value) {
                try {
                    return Intent.parseUri(value, Intent.URI_INTENT_SCHEME).getStringExtra("browser_fallback_url");
                } catch (Exception ignored) {
                    return null;
                }
            }
        });
        switch (decision.action) {
            case LOAD_WEB:
                return false;
            case RETURNED_TO_GAME:
                callbacks.incrementAndGet();
                return true;
            case LOAD_FALLBACK:
                if (++fallbackLoads <= 3) {
                    web.loadUrl(decision.fallback);
                    return true;
                }
                break;
            default:
                break;
        }
        showError(R.string.game_web_return_failed);
        return true;
    }

    private boolean returnToVirtualGame(Intent candidate) {
        ComponentName component = candidate.getComponent();
        if ((component != null && !GameLoginRouter.GAME.equals(component.getPackageName()))
                || (candidate.getPackage() != null && !GameLoginRouter.GAME.equals(candidate.getPackage()))) return false;
        Uri data = candidate.getData();
        if (data == null || !GameWebPolicy.mayBeCallback(data.toString())) return false;
        // Loader-cloned delivery first: resolve the game's own callback
        // handler and start it explicitly. The container's hooked activity
        // service stub-wraps explicit guest components, so the return
        // reaches the game SDK handler inside the virtual process
        // (cold-starting it when the browser round-trip idle-killed the
        // guest). The core intermediary remains the fallback for returns
        // the container cannot resolve to a guest handler.
        ComponentName target = resolveCallbackHandler(data, component);
        if (target != null) {
            try {
                Intent scoped = new Intent(Intent.ACTION_VIEW, data);
                scoped.setComponent(target);
                copyPrimitiveExtras(candidate, scoped);
                scoped.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                MetaActivityManager.launchIntent(scoped, GameLoginRouter.USER);
                launchCount.incrementAndGet();
                markReturned();
                return true;
            } catch (RuntimeException ignored) {
                Log.w(TAG, "Direct guest launch unavailable");
            }
        }
        // Core-owned delivery: hand the return to the engine intermediary,
        // which resolves the guest handler and wraps it in the engine's
        // internal stub dispatch (binder token + base bundle). The
        // intermediary also copes with a guest process that was
        // idle-killed during web auth: it cold-starts the handler itself.
        try {
            Intent handoff = new Intent(Intent.ACTION_VIEW, data)
                    .setClassName(this, CORE_INTERMEDIARY);
            if ("fbconnect".equals(data.getScheme())) {
                copyPrimitiveExtras(candidate, handoff);
            } else {
                Intent inner = new Intent(Intent.ACTION_VIEW, data);
                if (component != null) inner.setComponent(component);
                copyPrimitiveExtras(candidate, inner);
                handoff.putExtra(Intent.EXTRA_INTENT, inner);
            }
            startActivity(handoff);
            intermediaryCount.incrementAndGet();
        } catch (RuntimeException ignored) {
            Log.w(TAG, "Core login handoff unavailable");
            return false;
        }
        markReturned();
        return true;
    }

    /**
     * Resolves the guest callback handler for a return. The virtual
     * package manager's implicit query missed the SDK callback
     * activity for every standard probe shape, so this first sweeps
     * several intent shapes through queryIntentActivities recording
     * per-shape hit counts, then falls back to scanning the guest
     * activity list for a twitter/auth/login named component.
     * Returns the explicit handler component, or null when nothing
     * resolves (the core intermediary remains the fallback).
     */
    private ComponentName resolveCallbackHandler(Uri data, ComponentName component) {
        if (component != null) {
            lastProbe = "comp";
            try {
                ActivityInfo info = MetaPackageManager.resolveActivityInfo(component);
                if (info != null && GameLoginRouter.GAME.equals(info.packageName)
                        && info.enabled && info.name != null) return component;
            } catch (RuntimeException ignored) {
                // Fall through to the sweep below.
            }
            return null;
        }
        Intent[] variants = new Intent[] {
                new Intent(Intent.ACTION_VIEW, data).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, data).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, data)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, data),
                new Intent(Intent.ACTION_VIEW, data).setPackage(GameLoginRouter.GAME),
                new Intent(Intent.ACTION_VIEW, data).setType("*/*")
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, data).setPackage(GameLoginRouter.GAME)
                        .setType("*/*").addCategory(Intent.CATEGORY_DEFAULT),
        };
        StringBuilder counts = new StringBuilder();
        ComponentName hit = null;
        String hitLabel = "-";
        for (int i = 0; i < variants.length; i++) {
            int count = 0;
            try {
                java.util.List<ResolveInfo> list =
                        MetaPackageManager.queryIntentActivities(variants[i], null, 0);
                count = list == null ? 0 : list.size();
                if (count > 0 && hit == null) {
                    ActivityInfo info = list.get(0).activityInfo;
                    if (info != null && GameLoginRouter.GAME.equals(info.packageName)
                            && info.enabled && info.name != null) {
                        hit = new ComponentName(info.packageName, info.name);
                        hitLabel = "v" + (i + 1);
                    }
                }
            } catch (RuntimeException ignored) {
                count = -1;
            }
            if (counts.length() > 0) counts.append(',');
            counts.append(count);
        }
        lastQueries = counts.toString();
        if (hit != null) {
            lastProbe = hitLabel;
            return hit;
        }
        return scanNamedHandler();
    }

    private ComponentName scanNamedHandler() {
        ActivityInfo[] activities = null;
        try {
            PackageInfo info = MetaPackageManager.getPackageInfo(GameLoginRouter.GAME);
            activities = info == null ? null : info.activities;
            if (activities == null) {
                PackageInfo inner = MetaPackageManager.getInnerAppPackageInfo(
                        GameLoginRouter.GAME, 1);
                activities = inner == null ? null : inner.activities;
            }
        } catch (RuntimeException ignored) {
            // Fall through to the intermediary.
        }
        lastActCount = activities == null ? "-" : String.valueOf(activities.length);
        if (activities == null) {
            lastProbe = "none";
            return null;
        }
        ComponentName authHit = null;
        for (ActivityInfo activity : activities) {
            if (activity == null || activity.name == null) continue;
            String lower = activity.name.toLowerCase(java.util.Locale.US);
            boolean twitter = lower.contains("twitter");
            boolean auth = lower.contains("auth") || lower.contains("login");
            if (!twitter && !auth) continue;
            String simple = activity.name;
            int dot = simple.lastIndexOf('.');
            if (dot >= 0) simple = simple.substring(dot + 1);
            lastNamed = simple;
            ComponentName found = new ComponentName(GameLoginRouter.GAME, activity.name);
            if (twitter) {
                lastProbe = "name-twitter";
                return found;
            }
            if (authHit == null) authHit = found;
        }
        if (authHit != null) {
            lastProbe = "name-auth";
            return authHit;
        }
        lastProbe = "none";
        return null;
    }

    private void markReturned() {
        returnedCount.incrementAndGet();
        returned = true;
        origin.setText(R.string.game_web_returning);
        progress.setVisibility(View.INVISIBLE);
        if (retryButton != null) retryButton.setVisibility(View.GONE);
        watchdogHandler.removeCallbacks(watchdog);
        watchdogHandler.postDelayed(watchdog, 7000);
        Log.i(TAG, "Web login return dispatched to the game");
        // Dispatch is not proof of provider authentication: do not fabricate
        // RESULT_OK or finish before the game's callback activity can run.
        // Close only after the virtual game actually takes this screen away.
    }

    /** intent:// callbacks can carry provider data in primitive extras; never copy grant flags or parcelables. */
    private static void copyPrimitiveExtras(Intent source, Intent target) {
        Bundle extras = source.getExtras();
        if (extras == null) return;
        for (String key : extras.keySet()) {
            if (key.startsWith("android.") || key.startsWith("androidx.") || "browser_fallback_url".equals(key)) continue;
            Object value = extras.get(key);
            if (value instanceof String) target.putExtra(key, (String) value);
            else if (value instanceof Boolean) target.putExtra(key, ((Boolean) value).booleanValue());
            else if (value instanceof Integer) target.putExtra(key, ((Integer) value).intValue());
            else if (value instanceof Long) target.putExtra(key, ((Long) value).longValue());
        }
    }

    private void showError(int message) {
        error.setText(message);
        error.setVisibility(View.VISIBLE);
        if (retryButton != null) retryButton.setVisibility(View.VISIBLE);
        progress.setVisibility(View.INVISIBLE);
    }

    private void retryLogin() {
        watchdogHandler.removeCallbacks(watchdog);
        returned = false;
        fallbackLoads = 0;
        error.setVisibility(View.GONE);
        if (retryButton != null) retryButton.setVisibility(View.GONE);
        if (web == null || initialUrl == null) {
            showError(R.string.game_web_interrupted);
            return;
        }
        progress.setVisibility(View.VISIBLE);
        web.loadUrl(initialUrl);
    }

    private void closeToGame() {
        try {
            if (MetaActivityManager.isAppRunning(GameLoginRouter.GAME, GameLoginRouter.USER)) {
                MetaActivityManager.launchActivityExistingAppProcess(GameLoginRouter.GAME, GameLoginRouter.USER);
            }
        } catch (RuntimeException ignored) {
            Log.w(TAG, "Could not foreground the existing virtual game");
        }
        finish();
    }

    @Override
    protected void onPause() {
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override
    protected void onStop() {
        watchdogHandler.removeCallbacks(watchdog);
        super.onStop();
        if (returned && !isFinishing()) finish();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.stopLoading();
            web.setWebChromeClient(null);
            web.setWebViewClient(null);
            if (web.getParent() instanceof android.view.ViewGroup) {
                ((android.view.ViewGroup) web.getParent()).removeView(web);
            }
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
