package com.xlox;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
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
    private static final java.util.concurrent.atomic.AtomicInteger directCount =
            new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger intermediaryCount =
            new java.util.concurrent.atomic.AtomicInteger();
    private static volatile String lastCallback = "-";
    private static volatile String lastProbe = "-";

    public static String webLoginSummary() {
        return "opens=" + opens.get() + " pages=" + pages.get()
                + " callbacks=" + callbacks.get() + " returned=" + returnedCount.get()
                + " errors=" + errors.get() + " last=" + lastPageHost
                + " direct=" + directCount.get() + " inter=" + intermediaryCount.get()
                + " cb=" + lastCallback + " probe=" + lastProbe;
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
        try {
            if (deliverDirectly(candidate, data, component)) {
                directCount.incrementAndGet();
                markReturned();
                return true;
            }
        } catch (RuntimeException ignored) {
            Log.w(TAG, "Direct guest launch unavailable");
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
     * Starts the resolved guest callback handler directly. Returns false
     * when the container cannot resolve a handler for this return, leaving
     * the core intermediary path as the remaining delivery option.
     */
    private boolean deliverDirectly(Intent candidate, Uri data, ComponentName component) {
        ComponentName target = component;
        if (target == null) {
            target = resolveGuestHandler(data);
            if (target == null) return false;
        } else {
            lastProbe = "comp";
        }
        Intent explicit = new Intent(candidate);
        explicit.setComponent(target);
        explicit.setPackage(GameLoginRouter.GAME);
        explicit.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(explicit);
        return true;
    }

    /**
     * Resolves the guest callback handler with progressively looser
     * probes. The first probe demands BROWSABLE, which guest SDK
     * callback filters often lack (device evidence: callback reached
     * the intermediary because every direct probe missed). Records
     * which probe hit (ok1/ok2/ok3/none) for the support sheet.
     */
    private ComponentName resolveGuestHandler(Uri data) {
        Intent[] probes = new Intent[] {
                new Intent(Intent.ACTION_VIEW, data)
                        .setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, data)
                        .setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, data)
                        .addCategory(Intent.CATEGORY_DEFAULT),
        };
        for (int i = 0; i < probes.length; i++) {
            ActivityInfo info = MetaPackageManager.resolveActivityInfo(probes[i]);
            if (info != null && GameLoginRouter.GAME.equals(info.packageName)
                    && info.enabled && info.name != null) {
                lastProbe = "ok" + (i + 1);
                return new ComponentName(info.packageName, info.name);
            }
        }
        lastProbe = "none";
        return null;
    }

    private void markReturned() {
        returnedCount.incrementAndGet();
        returned = true;
        origin.setText(R.string.game_web_returning);
        progress.setVisibility(View.INVISIBLE);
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
        progress.setVisibility(View.INVISIBLE);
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
