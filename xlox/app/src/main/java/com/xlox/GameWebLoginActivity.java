package com.xlox;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.ActivityManager;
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
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.xlox.ui.Ui;
import com.xlox.utils.GameLoginRouter;
import com.xlox.utils.GameWebPolicy;
import com.xlox.utils.GameWebNavigator;
import com.xlox.utils.GuestApps;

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
    /** The game's original sign-in start, handed back to the engine for cloned-Facebook login. */
    public static final String EXTRA_ORIGINAL_INTENT = "com.xlox.extra.ORIGINAL_INTENT";
    private static boolean webViewPrepared;
    private WebView web;
    private FrameLayout webContainer;
    private TextView origin;
    private MaterialButton backButton;
    private boolean facebookAuth;
    private TextView error;
    private LinearProgressIndicator progress;
    private LinearLayout statusPanel;
    private TextView statusText;
    private MaterialButton retryButton;
    private boolean returned;
    private int fallbackLoads;
    private String url;
    private Intent originalIntent;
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
        backButton = findViewById(R.id.gameWebBack);
        backButton.setOnClickListener(v -> {
            if (web != null && web.canGoBack()) web.goBack();
        });
        backButton.setEnabled(false);
        error = findViewById(R.id.gameWebError);
        progress = findViewById(R.id.gameWebProgress);
        statusPanel = findViewById(R.id.gameWebStatusPanel);
        statusText = findViewById(R.id.gameWebStatusText);
        retryButton = findViewById(R.id.gameWebRetry);
        retryButton.setOnClickListener(v -> retryCurrentFlow());
        findViewById(R.id.gameWebClose).setOnClickListener(v -> closeToGame());
        // The login WebView is created lazily (see ensureWebView): the
        // cloned-Facebook path never touches WebView at all, so a
        // device with a broken/disabled WebView provider cannot break
        // that login before it even starts.
        webContainer = findViewById(R.id.gameWebContainer);
        progress.setVisibility(View.INVISIBLE);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (web != null && web.canGoBack()) web.goBack();
                else closeToGame();
            }
        });
        Intent intent = getIntent();
        url = intent == null ? null : intent.getDataString();
        try {
            originalIntent = intent == null ? null : intent.getParcelableExtra(EXTRA_ORIGINAL_INTENT);
        } catch (Throwable ignored) {
            originalIntent = null;
        }
        if (state != null || intent == null || !GameWebPolicy.ACTION.equals(intent.getAction())
                || !GameWebPolicy.isWebPage(url)) {
            showError(R.string.game_web_interrupted);
            return;
        }
        origin.setText(GameWebPolicy.displayUrl(url));
        facebookAuth = GameWebPolicy.isFacebookAuth(url);
        // Lifecycle diagnosis (numbers/flags only, never the URL): a
        // gamePid change across one login means the game process
        // died mid-login and its in-memory OAuth transaction
        // (e.g. Twitter request-token secret) was lost with it.
        Log.i(TAG, "Web login start (fb=" + facebookAuth
                + ", clone=" + GuestApps.isFacebookAppEnabled(this)
                + ", user=" + GameLoginRouter.USER
                + ", gamePid=" + guestGamePid(this) + ")");
        // Twitter and generic web logins open in the cloned Via
        // helper; the auto-open patch makes Via confirm the return
        // into the game immediately (no "open BGMI?" tap). The
        // cloned Facebook app runs only when the user enabled it
        // in Settings; Facebook web login otherwise runs in the
        // loader's own browser, which intercepts the game's https
        // return host that a plain browser clone strands. The
        // contained browser is only the fallback when a helper
        // cannot be prepared or launched.
        if (facebookAuth && GuestApps.isFacebookAppEnabled(this)) startFacebookFlow();
        else if (facebookAuth) startLoginBrowser();
        else startWebHelperFlow();
    }

    static synchronized void prepareWebView() {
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
        // a second Android app.
        // Facebook refuses its login dialog to the stock WebView UA
        // ("; wv" / "Version/4.0") with an error page before any login;
        // strip those tokens so the dialog loads like a real browser.
        String ua = settings.getUserAgentString();
        if (ua != null && ua.contains("; wv")) {
            settings.setUserAgentString(ua.replace("; wv)", ")")
                    .replace("Version/4.0 ", ""));
        }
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
                origin.setText(GameWebPolicy.displayUrl(url));
                error.setVisibility(View.GONE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                updateBackButton();
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError sslError) {
                handler.cancel();
                showError(R.string.net_ssl);
            }

            @Override
            public void onReceivedError(WebView view, int code, String description, String failingUrl) {
                showError(R.string.game_web_failed);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError failure) {
                if (request.isForMainFrame()) showError(R.string.game_web_failed);
            }
        });
    }

    /** true means consumed here. Never throws into the WebView client. */
    private boolean navigate(String url) {
        try {
            return navigateInternal(url);
        } catch (Throwable t) {
            Log.w(TAG, "Navigation handling failed (" + t.getClass().getSimpleName() + ")");
            if (!isDestroyed() && !isFinishing()) showError(R.string.game_web_return_failed);
            return true;
        }
    }

    /** There is deliberately NO ACTION_VIEW/startActivity fallback. */
    private boolean navigateInternal(String url) {
        if (returned || web == null || isDestroyed() || isFinishing()) return true;
        if (facebookAuth && GameWebPolicy.isGameWebReturn(url)) {
            // The Facebook return lands on BGMI's verified https App
            // Link host: loading it here would strand the login in
            // the browser (an unpatched Via clone strands it the same way),
            // so hand it to the game like any other callback.
            try {
                if (returnToVirtualGame(new Intent(Intent.ACTION_VIEW, Uri.parse(url)))) {
                    return true;
                }
            } catch (Throwable ignored) {
                Log.w(TAG, "Game web return handling failed");
            }
            showError(R.string.game_web_return_failed);
            return true;
        }
        GameWebNavigator.Decision decision = GameWebNavigator.navigate(url, new GameWebNavigator.Callbacks() {
            @Override
            public boolean forwardToGame(String value) {
                try {
                    Intent candidate = value.startsWith("intent:") ? Intent.parseUri(value, Intent.URI_INTENT_SCHEME)
                            : new Intent(Intent.ACTION_VIEW, Uri.parse(value));
                    return returnToVirtualGame(candidate);
                } catch (Throwable ignored) {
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
        if (!deliverReturn(this, candidate)) return false;
        markReturned();
        return true;
    }

    /**
     * Delivers an auth callback (fbconnect or another game scheme)
     * into the virtual game. Core intermediary first (preserves the
     * pending login transaction), direct guest-handler launch as
     * fallback. Only the scheme is ever logged.
     */
    static boolean deliverReturn(Activity activity, Intent candidate) {
        ComponentName component = candidate.getComponent();
        if ((component != null && !GameLoginRouter.GAME.equals(component.getPackageName()))
                || (candidate.getPackage() != null && !GameLoginRouter.GAME.equals(candidate.getPackage()))) return false;
        Uri uri = candidate.getData();
        if (uri == null || !GameWebPolicy.mayBeCallback(uri.toString())) return false;
        boolean gameRunning = false;
        try {
            gameRunning = MetaActivityManager.isAppRunning(
                    GameLoginRouter.GAME, GameLoginRouter.USER);
        } catch (Throwable ignored) {
            // Diagnostics only; delivery below still proceeds.
        }
        Log.i(TAG, "Callback delivery (scheme=" + uri.getScheme()
                + ", gameRunning=" + gameRunning
                + ", gamePid=" + guestGamePid(activity) + ")");
        try {
            Intent handoff = new Intent(Intent.ACTION_VIEW, uri)
                    .setClassName(activity, CORE_INTERMEDIARY);
            if ("fbconnect".equals(uri.getScheme())) {
                copyPrimitiveExtras(candidate, handoff);
            } else {
                Intent inner = new Intent(Intent.ACTION_VIEW, uri);
                if (component != null) inner.setComponent(component);
                copyPrimitiveExtras(candidate, inner);
                handoff.putExtra(Intent.EXTRA_INTENT, inner);
            }
            activity.startActivity(handoff);
            Log.i(TAG, "Auth callback via core intermediary (scheme=" + uri.getScheme() + ")");
            return true;
        } catch (Throwable ignored) {
            Log.w(TAG, "Core login handoff unavailable");
        }
        ComponentName target = resolveGuestHandler(uri, component);
        if (target != null) {
            try {
                Intent scoped = new Intent(Intent.ACTION_VIEW, uri);
                scoped.setComponent(target);
                copyPrimitiveExtras(candidate, scoped);
                scoped.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                MetaActivityManager.launchIntent(scoped, GameLoginRouter.USER);
                Log.i(TAG, "Auth callback via direct guest launch (scheme=" + uri.getScheme() + ")");
                return true;
            } catch (Throwable ignored) {
                Log.w(TAG, "Direct guest launch unavailable");
            }
        }
        return false;
    }

    /**
     * Resolves the game's own callback handler for a return. Guest
     * SDK activities commonly declare only DEFAULT (not BROWSABLE),
     * so the probes degrade from strict to loose instead of failing
     * the return outright.
     */
    private static ComponentName resolveGuestHandler(Uri data, ComponentName component) {
        if (component != null) {
            ActivityInfo info = MetaPackageManager.resolveActivityInfo(component);
            return isGuestHandler(info) ? component : null;
        }
        Intent[] probes = new Intent[] {
                new Intent(Intent.ACTION_VIEW, data).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, data).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, data).setPackage(GameLoginRouter.GAME),
        };
        for (Intent probe : probes) {
            ActivityInfo info = MetaPackageManager.resolveActivityInfo(probe);
            if (isGuestHandler(info)) {
                return new ComponentName(info.packageName, info.name);
            }
        }
        return null;
    }

    private static boolean isGuestHandler(ActivityInfo info) {
        return info != null && GameLoginRouter.GAME.equals(info.packageName)
                && info.enabled && info.exported && info.name != null;
    }

    /**
     * Optional cloned-Facebook flow (Settings toggle): make sure the
     * clone exists (setup pre-clones it while the toggle is on), then
     * hand the game's original sign-in start back to the engine.
     */
    private void startFacebookFlow() {
        statusPanel.setVisibility(View.VISIBLE);
        retryButton.setVisibility(View.GONE);
        hideWebView();
        setStatus(R.string.game_login_preparing_fb);
        progress.setIndeterminate(true);
        progress.setVisibility(View.VISIBLE);
        GuestApps.ensureFacebook(this, new GuestApps.Callback() {
            @Override
            public void onReady() {
                if (isFinishing() || isDestroyed()) return;
                redispatchOriginal();
            }

            @Override
            public void onFailed(GuestApps.Failure failure) {
                if (isFinishing() || isDestroyed()) return;
                progress.setVisibility(View.INVISIBLE);
                setStatus(facebookFailureMessage(failure));
                retryButton.setVisibility(View.VISIBLE);
            }
        });
    }

    /** One clear message per Facebook preparation failure; the panel keeps Retry visible. */
    private int facebookFailureMessage(GuestApps.Failure failure) {
        if (failure == GuestApps.Failure.NOT_ON_DEVICE) return R.string.game_login_fb_not_found;
        if (failure == GuestApps.Failure.NO_SPACE) return R.string.game_login_no_space;
        if (failure == GuestApps.Failure.TIMED_OUT) return R.string.game_login_taking_too_long;
        return R.string.game_login_fb_clone_failed;
    }

    /**
     * Twitter, Discord, generic OAuth and plain links open in the
     * cloned Via helper inside the virtual space — the path that
     * demonstrably completed logins on device (the built-in browser
     * finished the provider page but the game session was never
     * established). Facebook web login uses the loader's own
     * browser instead (see startLoginBrowser). The contained
     * browser is only the fallback when the helper cannot be
     * prepared or launched.
     */
    private void startWebHelperFlow() {
        statusPanel.setVisibility(View.VISIBLE);
        retryButton.setVisibility(View.GONE);
        hideWebView();
        setStatus(GameWebPolicy.isAuthenticationEntry(url)
                ? R.string.game_login_preparing_web : R.string.game_login_opening_link);
        progress.setIndeterminate(true);
        progress.setVisibility(View.VISIBLE);
        GuestApps.ensureVia(this, new GuestApps.Callback() {
            @Override
            public void onReady() {
                if (isFinishing() || isDestroyed()) return;
                Log.i(TAG, "Via helper ready (gamePid="
                        + guestGamePid(GameWebLoginActivity.this) + ")");
                if (GuestApps.openLinkInVia(GameWebLoginActivity.this, url)) {
                    markReturned();
                    finish();
                } else {
                    fallbackToWebView();
                }
            }

            @Override
            public void onFailed(GuestApps.Failure failure) {
                if (isFinishing() || isDestroyed()) return;
                Log.w(TAG, "Via helper unavailable (" + failure + ")");
                fallbackToWebView();
            }
        });
    }

    /** Last resort when the Via helper cannot serve the link: the contained browser. */
    private void fallbackToWebView() {
        Log.i(TAG, "Using contained browser instead");
        statusPanel.setVisibility(View.GONE);
        progress.setIndeterminate(false);
        showError(R.string.game_login_helper_fallback);
        if (!ensureWebView()) return;
        web.setVisibility(View.VISIBLE);
        web.loadUrl(url);
    }

    private void retryCurrentFlow() {
        if (facebookAuth && GuestApps.isFacebookAppEnabled(this)) startFacebookFlow();
        else if (facebookAuth) startLoginBrowser();
        else startWebHelperFlow();
    }

    /** Facebook web login in the loader's own browser (no external browser app involved). */
    private void startLoginBrowser() {
        Log.i(TAG, "Opening Facebook login in loader browser");
        try {
            Intent browser = new Intent(this, LoginBrowserActivity.class);
            browser.putExtra(LoginBrowserActivity.EXTRA_URL, url);
            startActivity(browser);
            finish();
        } catch (Throwable t) {
            Log.w(TAG, "Loader browser unavailable");
            fallbackToWebView();
        }
    }

    /** Hands the game's original sign-in start back to the engine now that Facebook is cloned. */
    private void redispatchOriginal() {
        if (originalIntent != null) {
            try {
                Intent dispatch = new Intent(originalIntent);
                dispatch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                MetaActivityManager.launchIntent(dispatch, GameLoginRouter.USER);
                markReturned();
                finish();
                return;
            } catch (Throwable ignored) {
                Log.w(TAG, "Facebook redispatch unavailable");
            }
        }
        String facebook = GuestApps.clonedFacebook(this);
        if (facebook != null && GuestApps.launchGuestApp(this, facebook)) {
            markReturned();
            finish();
            return;
        }
        progress.setVisibility(View.INVISIBLE);
        setStatus(R.string.game_login_fb_launch_failed);
        retryButton.setVisibility(View.VISIBLE);
    }

    /**
     * PID of the guest game process, or -1 when not running/API&lt;22.
     * Lifecycle diagnosis only: comparing it at login start versus
     * callback delivery shows whether the process survived the
     * browser round-trip.
     */
    private static int guestGamePid(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP_MR1) return -1;
        try {
            ActivityManager manager =
                    (ActivityManager) activity.getSystemService(ACTIVITY_SERVICE);
            if (manager == null) return -1;
            for (ActivityManager.RunningAppProcessInfo info : manager.getRunningAppProcesses()) {
                if (GameLoginRouter.GAME.equals(info.processName)) return info.pid;
            }
        } catch (Throwable ignored) {
            // Diagnostics only; never let logging break login.
        }
        return -1;
    }

    private void hideWebView() {
        if (web != null) web.setVisibility(View.GONE);
    }

    /**
     * Creates the login WebView on first actual need. Devices with a
     * missing/disabled/broken WebView provider throw from the WebView
     * constructor; that is caught here (the error text stays visible and
     * Close still works) instead of crashing the login screen.
     */
    private boolean ensureWebView() {
        if (web != null) return true;
        try {
            web = new WebView(this);
            webContainer.addView(web, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } catch (Throwable t) {
            Log.w(TAG, "Login WebView unavailable (" + t.getClass().getSimpleName() + ")");
            web = null;
            return false;
        }
        configureWebView();
        web.setVisibility(View.GONE);
        return true;
    }

    private void updateBackButton() {
        if (backButton != null) backButton.setEnabled(web != null && web.canGoBack());
    }

    private void setStatus(int message) {
        statusText.setText(message);
    }

    private void markReturned() {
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
        } catch (Throwable ignored) {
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
