package com.xlox;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Message;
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
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.xlox.ui.Ui;
import com.xlox.utils.GameLoginRouter;
import com.xlox.utils.GameWebCallbackBridge;
import com.xlox.utils.GameWebNavigator;
import com.xlox.utils.GameWebPolicy;
import com.xlox.utils.GameWebTrace;

import net_62v.external.MetaActivityManager;
import net_62v.external.MetaPackageManager;

import java.util.List;

/**
 * In-app web login browser for game authentication (Facebook, X/Twitter,
 * Discord, iTOP, Google). Non-exported loader activity with no native JS bridge,
 * strict HTTPS/SSL checks, popup-window support in the same session, and
 * cookie persistence.
 *
 * <p>OAuth callbacks are handed to {@code MundoIntermediary} FIRST so the
 * container engine attaches its real binder token and stub wrapper (avoiding
 * dropped callback transactions), with {@code MetaActivityManager.launchIntent}
 * retained as a fallback.</p>
 */
public final class GameWebLoginActivity extends AppCompatActivity {
    private static final String TAG = "GameWebLogin";
    private static final String CORE_INTERMEDIARY = "top.bienvenido.mundo.manifest.MundoIntermediary";
    private static boolean webViewPrepared;

    private WebView web;
    private View externalPanel;
    private View navBar;
    private TextView origin;
    private View errorRow;
    private TextView error;
    private View returnButton;
    private ImageButton navBack;
    private ImageButton navForward;
    private LinearProgressIndicator progress;
    private IBinder guestBridge;
    private String initialUrl;
    private String lastTraceHost;
    private boolean inAppLoaded;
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
        errorRow = findViewById(R.id.gameWebErrorRow);
        error = findViewById(R.id.gameWebError);
        returnButton = findViewById(R.id.gameWebReturnButton);
        navBack = findViewById(R.id.gameWebBack);
        navForward = findViewById(R.id.gameWebForward);
        progress = findViewById(R.id.gameWebProgress);
        externalPanel = findViewById(R.id.gameWebExternalPanel);
        navBar = findViewById(R.id.gameWebNavBar);
        web = findViewById(R.id.gameWebView);

        findViewById(R.id.gameWebClose).setOnClickListener(v -> closeToGame());
        returnButton.setOnClickListener(v -> closeToGame());
        findViewById(R.id.gameWebReload).setOnClickListener(v -> {
            if (web != null && inAppLoaded) {
                hideError();
                web.reload();
            } else if (GameWebPolicy.isHttps(initialUrl)) {
                openExternally();
            }
        });
        findViewById(R.id.gameWebRetry).setOnClickListener(v -> {
            if (web != null && inAppLoaded) {
                hideError();
                if (web.getUrl() != null && !web.getUrl().isEmpty() && !"about:blank".equals(web.getUrl())) {
                    web.reload();
                } else if (GameWebPolicy.isHttps(initialUrl)) {
                    web.loadUrl(initialUrl);
                }
            } else if (GameWebPolicy.isHttps(initialUrl)) {
                startInAppLogin();
            }
        });
        findViewById(R.id.gameWebOpenChrome).setOnClickListener(v -> openExternally());
        findViewById(R.id.gameWebExternalOpen).setOnClickListener(v -> openExternally());
        findViewById(R.id.gameWebTryInApp).setOnClickListener(v -> startInAppLogin());
        navBack.setOnClickListener(v -> {
            if (web != null && web.canGoBack()) web.goBack();
        });
        navForward.setOnClickListener(v -> {
            if (web != null && web.canGoForward()) web.goForward();
        });

        configureWebView();
        updateNavButtons();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (inAppLoaded && web != null && web.canGoBack()) web.goBack();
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
        initialUrl = url;
        Bundle extras = intent.getExtras();
        if (extras != null) {
            try {
                guestBridge = extras.getBinder(GameWebCallbackBridge.EXTRA_BRIDGE);
            } catch (RuntimeException ignored) {
                guestBridge = null;
            }
        }
        GameWebCallbackBridge.rememberPendingHostBridge(guestBridge);
        origin.setText(GameWebPolicy.origin(url));
        String startHost = GameWebPolicy.hostOnly(url);
        lastTraceHost = startHost;
        GameWebTrace.append(this, "open:" + startHost + ":b=" + (guestBridge != null ? 1 : 0));
        if (GameWebPolicy.preferExternalBrowser(url)) {
            showExternalPanel();
            if (!openInCustomTab(url)) {
                GameWebTrace.append(this, "ext:nowv=0");
                startInAppLogin();
            }
            return;
        }
        startInAppLogin();
    }

    private void showExternalPanel() {
        inAppLoaded = false;
        if (externalPanel != null) externalPanel.setVisibility(View.VISIBLE);
        if (web != null) web.setVisibility(View.GONE);
        if (navBar != null) navBar.setVisibility(View.GONE);
        if (progress != null) progress.setVisibility(View.INVISIBLE);
    }

    private void startInAppLogin() {
        if (!GameWebPolicy.isHttps(initialUrl) || web == null) return;
        inAppLoaded = true;
        hideError();
        if (externalPanel != null) externalPanel.setVisibility(View.GONE);
        web.setVisibility(View.VISIBLE);
        if (navBar != null) navBar.setVisibility(View.VISIBLE);
        web.loadUrl(initialUrl);
    }

    private static synchronized void prepareWebView() {
        if (webViewPrepared) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            try {
                WebView.setDataDirectorySuffix("loader_game_web");
            } catch (IllegalStateException ignored) {
                // An already-initialized host WebView keeps its profile/lock.
                Log.i(TAG, "Using the existing host WebView profile");
            }
        }
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG);
        webViewPrepared = true;
    }

    @SuppressLint("SetJavaScriptEnabled") // Required by official OAuth pages; no native JS bridge is exposed.
    private void configureWebView() {
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        // Handle window.open()/target=_blank OAuth popups inside this same WebView
        // via onCreateWindow rather than dropping them or leaving the loader.
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) settings.setSafeBrowsingEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int value) {
                progress.setVisibility(value < 100 ? View.VISIBLE : View.INVISIBLE);
                progress.setProgressCompat(value, false);
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                // Redirect OAuth popup windows straight into the main WebView
                // so Facebook/X/Discord flows never stall on blank popups.
                WebView temp = new WebView(view.getContext());
                final boolean[] handled = {false};
                temp.setWebViewClient(new WebViewClient() {
                    private void forwardPopup(WebView popup, String target) {
                        if (handled[0] || target == null || target.isEmpty() || "about:blank".equals(target)) return;
                        handled[0] = true;
                        GameWebTrace.append(GameWebLoginActivity.this, "pop:" + GameWebPolicy.callbackSummary(target));
                        if (!navigate(target) && web != null && GameWebPolicy.isHttps(target)) {
                            web.loadUrl(target);
                        }
                        popup.stopLoading();
                        popup.post(popup::destroy);
                    }

                    @Override
                    public boolean shouldOverrideUrlLoading(WebView popup, WebResourceRequest request) {
                        forwardPopup(popup, request.getUrl().toString());
                        return true;
                    }

                    @Override
                    public boolean shouldOverrideUrlLoading(WebView popup, String target) {
                        forwardPopup(popup, target);
                        return true;
                    }

                    @Override
                    public void onPageStarted(WebView popup, String target, Bitmap favicon) {
                        forwardPopup(popup, target);
                    }
                });
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(temp);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public void onCloseWindow(WebView window) {
                GameWebTrace.append(GameWebLoginActivity.this, "close=1");
                if (returned) return;
                if (returnButton != null) returnButton.setVisibility(View.VISIBLE);
            }
        });

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (tryHttpsGameCallback(url)) return true;
                return navigate(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String target = request.getUrl().toString();
                if (!request.isForMainFrame()) {
                    if (tryHttpsGameCallback(target)) return true;
                    String scheme = request.getUrl().getScheme();
                    if ("https".equalsIgnoreCase(scheme) || "about".equals(scheme)
                            || "data".equals(scheme) || "blob".equals(scheme)) {
                        return false;
                    }
                    GameWebTrace.append(GameWebLoginActivity.this, "sub:" + GameWebPolicy.callbackSummary(target));
                    if (target.startsWith("intent:") || GameWebPolicy.mayBeCallback(target)) {
                        return navigate(target);
                    }
                    return true;
                }
                if (tryHttpsGameCallback(target)) return true;
                return navigate(target);
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap icon) {
                if (returned) return;
                traceHost(url);
                if (tryHttpsGameCallback(url)) return;
                origin.setText(GameWebPolicy.origin(url));
                hideError();
                updateNavButtons();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (returned) return;
                traceHost(url);
                if (tryHttpsGameCallback(url)) return;
                origin.setText(GameWebPolicy.origin(url));
                updateNavButtons();
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request,
                                            android.webkit.WebResourceResponse errorResponse) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && request != null
                        && request.isForMainFrame() && errorResponse != null) {
                    int code = errorResponse.getStatusCode();
                    if (code >= 400) {
                        GameWebTrace.append(GameWebLoginActivity.this,
                                "http=" + code + ":" + GameWebPolicy.hostOnly(request.getUrl().toString()));
                    }
                }
            }

            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError sslError) {
                GameWebTrace.append(GameWebLoginActivity.this, "sslErr");
                handler.cancel();
                showError(R.string.net_ssl);
            }

            @Override
            public void onReceivedError(WebView view, int code, String description, String failingUrl) {
                if (returned) return;
                if (code == WebViewClient.ERROR_UNSUPPORTED_SCHEME && failingUrl != null && navigate(failingUrl)) {
                    return;
                }
                GameWebTrace.append(GameWebLoginActivity.this, "err=" + code);
                showError(R.string.game_web_failed);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError failure) {
                if (!request.isForMainFrame() || returned) return;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                        && failure != null
                        && failure.getErrorCode() == WebViewClient.ERROR_UNSUPPORTED_SCHEME
                        && navigate(request.getUrl().toString())) {
                    return;
                }
                int code = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && failure != null
                        ? failure.getErrorCode() : -1;
                GameWebTrace.append(GameWebLoginActivity.this, "err=" + code);
                showError(R.string.game_web_failed);
            }
        });
    }

    private void traceHost(String url) {
        String host = GameWebPolicy.hostOnly(url);
        if (!host.isEmpty() && !host.equals(lastTraceHost)) {
            lastTraceHost = host;
            GameWebTrace.append(this, "h:" + host);
        }
    }

    private void updateNavButtons() {
        boolean back = web != null && web.canGoBack();
        boolean fwd = web != null && web.canGoForward();
        if (navBack != null) {
            navBack.setEnabled(back);
            navBack.setAlpha(back ? 1f : 0.35f);
        }
        if (navForward != null) {
            navForward.setEnabled(fwd);
            navForward.setAlpha(fwd ? 1f : 0.35f);
        }
    }

    /** Opens sign-in in a real Custom Tab (preferring Chrome) while keeping the guest bridge ready. */
    private void openExternally() {
        String current = inAppLoaded && web != null ? web.getUrl() : initialUrl;
        String target = GameWebPolicy.isHttps(current) ? current : initialUrl;
        if (!GameWebPolicy.isHttps(target)) return;
        GameWebCallbackBridge.rememberPendingHostBridge(guestBridge);
        if (!openInCustomTab(target)) {
            showError(R.string.game_web_failed);
        }
    }

    private boolean openInCustomTab(String target) {
        if (!GameWebPolicy.isHttps(target)) return false;
        String ctPkg = resolveCustomTabPackage();
        Intent external = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
        external.addCategory(Intent.CATEGORY_BROWSABLE);
        if (ctPkg != null) {
            external.setPackage(ctPkg);
            Bundle session = new Bundle();
            session.putBinder("android.support.customtabs.extra.SESSION", null);
            external.putExtras(session);
            external.putExtra("android.support.customtabs.extra.TITLE_VISIBILITY", 1);
            external.putExtra("android.support.customtabs.extra.SHARE_MENU_ITEM", false);
        } else {
            external.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        try {
            GameWebTrace.append(this, "ext:" + GameWebPolicy.hostOnly(target) + ":ct=" + (ctPkg != null ? 1 : 0));
            startActivity(external);
            return true;
        } catch (ActivityNotFoundException | SecurityException firstErr) {
            if (ctPkg != null) {
                try {
                    Intent plain = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
                    plain.addCategory(Intent.CATEGORY_BROWSABLE);
                    plain.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    GameWebTrace.append(this, "ext:" + GameWebPolicy.hostOnly(target) + ":ct=0");
                    startActivity(plain);
                    return true;
                } catch (ActivityNotFoundException | SecurityException ignored) {
                    return false;
                }
            }
            return false;
        }
    }

    private String resolveCustomTabPackage() {
        try {
            Intent service = new Intent("android.support.customtabs.action.CustomTabsService");
            List<ResolveInfo> providers = getPackageManager().queryIntentServices(service, 0);
            if (providers == null || providers.isEmpty()) return null;
            String first = null;
            for (ResolveInfo info : providers) {
                if (info == null || info.serviceInfo == null || info.serviceInfo.packageName == null) continue;
                String pkg = info.serviceInfo.packageName;
                if ("com.android.chrome".equals(pkg)) return pkg;
                if (first == null) first = pkg;
            }
            return first;
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private boolean tryHttpsGameCallback(String url) {
        if (returned || !GameWebPolicy.isGameHttpsCallback(url)) return false;
        try {
            Uri uri = Uri.parse(url);
            if (guestBridge != null) {
                int status = GameWebCallbackBridge.deliver(guestBridge, uri, null, null, true);
                if (status == GameWebCallbackBridge.STATUS_ACTIVITY || status == GameWebCallbackBridge.STATUS_APP) {
                    Log.i(TAG, "Verified HTTPS OAuth return delivered inside guest process");
                    GameWebTrace.append(this, "hcb:" + GameWebPolicy.hostOnly(url) + ":bs=" + status);
                    markReturned("bridge", GameWebPolicy.callbackSummary(url));
                    return true;
                }
                GameWebTrace.append(this, "hcb:" + GameWebPolicy.hostOnly(url) + ":bs=" + status);
                return false;
            }
            ComponentName target = resolveGuestHandler(uri, null);
            if (target != null) {
                GameWebTrace.append(this, "hcb:" + GameWebPolicy.hostOnly(url) + ":fb");
                return returnToVirtualGame(new Intent(Intent.ACTION_VIEW, uri).setComponent(target));
            }
            GameWebTrace.append(this, "hcb:" + GameWebPolicy.hostOnly(url) + ":no");
        } catch (RuntimeException ignored) {
            Log.w(TAG, "Verified HTTPS OAuth return probe failed");
        }
        return false;
    }

    /** true means consumed here. There is deliberately NO automatic ACTION_VIEW fallback. */
    private boolean navigate(String url) {
        if (returned) return true;
        GameWebNavigator.Decision decision = GameWebNavigator.navigate(url, new GameWebNavigator.Callbacks() {
            @Override
            public boolean forwardToGame(String value) {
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
        String summary = GameWebPolicy.callbackSummary(url);
        GameWebTrace.append(this, "blk:" + (summary.isEmpty() ? "unknown" : summary));
        if (!summary.isEmpty()) {
            error.setText(getString(R.string.game_web_return_failed_detail, summary));
            errorRow.setVisibility(View.VISIBLE);
            progress.setVisibility(View.INVISIBLE);
        } else {
            showError(R.string.game_web_return_failed);
        }
        return true;
    }

    private boolean returnToVirtualGame(Intent candidate) {
        ComponentName component = candidate.getComponent();
        if ((component != null && !GameLoginRouter.GAME.equals(component.getPackageName()))
                || (candidate.getPackage() != null && !GameLoginRouter.GAME.equals(candidate.getPackage()))) return false;
        Uri data = candidate.getData();
        if (data == null || !GameWebPolicy.mayBeCallback(data.toString())) return false;
        String summary = GameWebPolicy.callbackSummary(data.toString());

        // Primary path: invoke our same-UID Binder bridge INSIDE the virtual
        // game's live process so callbacks execute directly inside the
        // container's task/process boundary with no host-to-virtual drop.
        int bridgeStatus = -1;
        if (guestBridge != null) {
            Bundle safeExtras = toPrimitiveBundle(candidate);
            bridgeStatus = GameWebCallbackBridge.deliver(guestBridge, data, component, safeExtras, false);
            if (bridgeStatus == GameWebCallbackBridge.STATUS_DIRECT_DELIVERED) {
                Log.i(TAG, "OAuth return delivered directly to waiting activity");
                GameWebTrace.append(this, "cb:" + summary + ":bs=" + bridgeStatus + ":via=bridge");
                markReturned("bridge", summary);
                if (!isFinishing() && !isDestroyed()) finish();
                return true;
            }
            if (bridgeStatus == GameWebCallbackBridge.STATUS_ACTIVITY || bridgeStatus == GameWebCallbackBridge.STATUS_APP) {
                Log.i(TAG, "OAuth return delivered in guest process");
                GameWebTrace.append(this, "cb:" + summary + ":bs=" + bridgeStatus + ":via=bridge");
                markReturned("bridge", summary);
                return true;
            }
            Log.w(TAG, "Guest bridge status=" + bridgeStatus);
        }

        // Secondary path: MundoIntermediary with explicit user extra, categories,
        // package scope, and task flags so callbacks match cleanly without a picker.
        try {
            Intent handoff = new Intent(Intent.ACTION_VIEW, data)
                    .setClassName(this, CORE_INTERMEDIARY);
            handoff.putExtra(String.class.getName(), GameLoginRouter.USER);
            if ("fbconnect".equals(data.getScheme())) {
                handoff.addCategory(Intent.CATEGORY_DEFAULT);
                handoff.addCategory(Intent.CATEGORY_BROWSABLE);
                copyPrimitiveExtras(candidate, handoff);
            } else {
                Intent inner = new Intent(Intent.ACTION_VIEW, data);
                if (component != null) inner.setComponent(component);
                else inner.setPackage(GameLoginRouter.GAME);
                inner.addCategory(Intent.CATEGORY_DEFAULT);
                inner.addCategory(Intent.CATEGORY_BROWSABLE);
                inner.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                copyPrimitiveExtras(candidate, inner);
                handoff.putExtra(Intent.EXTRA_INTENT, inner);
            }
            startActivity(handoff);
            GameWebTrace.append(this, "cb:" + summary + ":bs=" + bridgeStatus + ":via=core");
            markReturned("core", summary);
            return true;
        } catch (RuntimeException ignored) {
            Log.w(TAG, "Core login handoff unavailable");
        }

        // Fallback: resolve the game's callback handler directly inside the container.
        ComponentName target = resolveGuestHandler(data, component);
        if (target != null) {
            try {
                Intent scoped = new Intent(Intent.ACTION_VIEW, data);
                scoped.setComponent(target);
                scoped.addCategory(Intent.CATEGORY_DEFAULT);
                scoped.addCategory(Intent.CATEGORY_BROWSABLE);
                copyPrimitiveExtras(candidate, scoped);
                scoped.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MetaActivityManager.launchIntent(scoped, GameLoginRouter.USER);
                GameWebTrace.append(this, "cb:" + summary + ":bs=" + bridgeStatus + ":via=direct");
                markReturned("direct", summary);
                return true;
            } catch (RuntimeException ignored) {
                Log.w(TAG, "Direct guest launch unavailable");
            }
        }
        GameWebTrace.append(this, "cb:" + summary + ":bs=" + bridgeStatus + ":via=none");
        return false;
    }

    /** Resolves the game's own callback handler inside the container. */
    private ComponentName resolveGuestHandler(Uri data, ComponentName component) {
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
        int[] flagOrder = new int[] {
                android.content.pm.PackageManager.MATCH_DEFAULT_ONLY, 0
        };
        for (int flags : flagOrder) {
            for (Intent probe : probes) {
                try {
                    // Untyped URI: pass null MIME type (NOT GameLoginRouter.USER).
                    List<ResolveInfo> list = GameWebCallbackBridge.queryVirtualActivities(probe, null, flags);
                    if (list != null) {
                        for (ResolveInfo resolve : list) {
                            if (resolve != null && isGuestHandler(resolve.activityInfo)) {
                                return new ComponentName(resolve.activityInfo.packageName, resolve.activityInfo.name);
                            }
                        }
                    }
                } catch (RuntimeException ignored) {
                    // Fall back to resolveActivityInfo below.
                }
            }
        }
        for (Intent probe : probes) {
            ActivityInfo info = MetaPackageManager.resolveActivityInfo(probe);
            if (isGuestHandler(info)) {
                return new ComponentName(info.packageName, info.name);
            }
        }
        return null;
    }

    private static boolean isGuestHandler(ActivityInfo info) {
        return GameWebCallbackBridge.isEligibleHandler(info);
    }

    private void markReturned(String route, String summary) {
        returned = true;
        flushCookies();
        if (summary != null && !summary.isEmpty()) {
            origin.setText(route + " · " + summary);
        } else {
            origin.setText(R.string.game_web_returning);
        }
        progress.setVisibility(View.INVISIBLE);
        // Keep manual recovery available while this screen remains visible —
        // dispatching a launch intent does not prove the owning SDK accepted it.
        if (returnButton != null) {
            returnButton.setVisibility(View.VISIBLE);
        }
        Log.i(TAG, "Web login return dispatched via " + route);
    }

    private static void flushCookies() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                CookieManager.getInstance().flush();
            }
        } catch (RuntimeException ignored) {
            // Best-effort persistence only.
        }
    }

    private static Bundle toPrimitiveBundle(Intent source) {
        Bundle extras = source.getExtras();
        if (extras == null) return null;
        Bundle out = new Bundle();
        for (String key : extras.keySet()) {
            if (key.startsWith("android.") || key.startsWith("androidx.") || "browser_fallback_url".equals(key)) continue;
            Object obj = extras.get(key);
            if (obj instanceof String) out.putString(key, (String) obj);
            else if (obj instanceof Boolean) out.putBoolean(key, ((Boolean) obj).booleanValue());
            else if (obj instanceof Integer) out.putInt(key, ((Integer) obj).intValue());
            else if (obj instanceof Long) out.putLong(key, ((Long) obj).longValue());
        }
        return out.isEmpty() ? null : out;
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
        errorRow.setVisibility(View.VISIBLE);
        progress.setVisibility(View.INVISIBLE);
    }

    private void hideError() {
        errorRow.setVisibility(View.GONE);
    }

    private void closeToGame() {
        GameWebCallbackBridge.clearPendingHostBridge();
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
        flushCookies();
        if (web != null) web.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (GameWebCallbackBridge.consumeExternalReturnHandled()) {
            returned = true;
            if (!isFinishing() && !isDestroyed()) finish();
            return;
        }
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
