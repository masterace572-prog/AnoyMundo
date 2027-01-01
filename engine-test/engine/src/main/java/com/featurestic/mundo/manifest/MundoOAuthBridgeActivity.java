// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import com.featurestic.mundo.auth.AuthTabProviders;
import com.featurestic.mundo.auth.OAuthSessionStore;
import com.featurestic.mundo.core.MundoEngine;
import com.featurestic.mundo.engine.PackageState;

import java.util.List;
import java.util.Locale;

/**
 * Browser bridge for guest OAuth (web) logins.
 *
 * <p>Facebook login must not run in an embedded WebView when a real browser
 * is available: Facebook blocks or degrades embedded-WebView logins and the
 * user's existing Chrome Facebook session cannot be reused there. So the
 * bridge launches a Chrome/Auth-Tab provider first, keeps a short-lived
 * session describing the expected {@code fbconnect://cct.<guest>} redirect,
 * and only falls back to an embedded WebView when no provider exists. The
 * redirect landing in {@link MundoFacebookCallbackActivity} validates
 * against the session and the validated callback is then dispatched into
 * the guest Facebook CustomTab activity (plus delivered as this bridge's
 * activity result) so the guest SDK completes the login.</p>
 */
public class MundoOAuthBridgeActivity extends Activity {
    private static final String TAG = "MundoOAuthBridge";
    private static final int REQUEST_AUTH_TAB = 0x5041;
    private static final int USER_ID = 0;

    private static final String EXTRA_URL = "mundo_oauth_url";
    private static final String EXTRA_TARGET_PKG = "mundo_target_pkg";

    private static final String FB_CUSTOM_TAB_ACTIVITY =
            "com.facebook.CustomTabActivity";
    private static final String FB_CUSTOM_TAB_MAIN_ACTIVITY =
            "com.facebook.CustomTabMainActivity";
    private static final String FB_CUSTOM_TAB_REDIRECT_ACTION =
            "CustomTabActivity.action_customTabRedirect";
    private static final String FB_CUSTOM_TAB_EXTRA_URL =
            "CustomTabMainActivity.extra_url";
    private static final String ITOP_CUSTOM_TAB_ACTIVITY =
            "com.itop.imsdk.android.base.login.customtabs.ITOPCustomTabActivity";

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Runnable fbCompletionListener = new Runnable() {
        @Override
        public void run() {
            mainHandler.post(new Runnable() {
                @Override
                public void run() {
                    onFacebookSessionCompleted();
                }
            });
        }
    };

    private String virtualPackage;
    private Uri authUri;
    private Uri expectedRedirectUri;
    private String expectedScheme;
    private boolean facebookFlow;
    private long fbGeneration = -1L;
    private WebView webView;
    private ProgressBar progressBar;
    private boolean callbackDispatched;
    private boolean webViewTried;
    private long externalLaunchElapsedRealtime;
    private int webRetryCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Intent intent = getIntent();
        String urlStr = intent != null ? intent.getStringExtra(EXTRA_URL) : null;
        virtualPackage = intent != null ? intent.getStringExtra(EXTRA_TARGET_PKG) : null;
        if (virtualPackage == null || virtualPackage.isEmpty()) {
            virtualPackage = MundoEngine.getActivePackage();
            if (virtualPackage == null || virtualPackage.isEmpty()) {
                virtualPackage = PackageState.guestPackage;
            }
        }
        if (urlStr == null || urlStr.isEmpty()) {
            setResult(RESULT_CANCELED);
            finish();
            return;
        }
        authUri = Uri.parse(urlStr);
        facebookFlow = isFacebookFlow(authUri);
        if (facebookFlow && virtualPackage != null && !virtualPackage.isEmpty()) {
            expectedRedirectUri = deriveFacebookRedirect(authUri, virtualPackage);
            expectedScheme = expectedRedirectUri.getScheme();
            OAuthSessionStore.attachContext(getApplicationContext());
            fbGeneration = OAuthSessionStore.begin(
                    authUri, expectedRedirectUri, virtualPackage, USER_ID);
            OAuthSessionStore.setCompletionListener(fbCompletionListener);
        }
        Log.i(TAG, "OAuth bridge start host=" + authUri.getHost()
                + " facebook=" + facebookFlow + " pkg=" + virtualPackage);
        diag("start host=" + authUri.getHost() + " facebook=" + facebookFlow
                + " pkg=" + virtualPackage);
        try {
            launchExternalOrEmbedded();
        } catch (Throwable t) {
            Log.w(TAG, "Bridge startup failed; falling back to WebView", t);
            diag("startup_failed " + t.getClass().getSimpleName());
            if (!fallbackToWebViewIfAvailable("startup_failed")) {
                setResult(RESULT_CANCELED);
                finish();
            }
        }
    }

    private static boolean isFacebookFlow(Uri uri) {
        if (uri == null) {
            return false;
        }
        if (AuthTabProviders.isFacebookHost(uri)) {
            return true;
        }
        try {
            String redirect = uri.getQueryParameter("redirect_uri");
            if (redirect != null && !redirect.trim().isEmpty()) {
                String scheme = lower(Uri.parse(redirect.trim()).getScheme());
                return scheme.startsWith("fb");
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static Uri deriveFacebookRedirect(Uri authUri, String pkg) {
        try {
            String redirect = authUri.getQueryParameter("redirect_uri");
            if (redirect != null && !redirect.trim().isEmpty()) {
                Uri parsed = Uri.parse(redirect.trim());
                if (parsed.getScheme() != null && !parsed.getScheme().isEmpty()) {
                    return parsed;
                }
            }
        } catch (Throwable ignored) {
        }
        String authority = pkg != null && !pkg.isEmpty() ? ("cct." + pkg) : "cct";
        return new Uri.Builder().scheme("fbconnect").authority(authority).build();
    }

    private void launchExternalOrEmbedded() {
        String provider = null;
        try {
            provider = AuthTabProviders.findProvider(this, authUri);
        } catch (Throwable ignored) {
        }
        if (provider != null) {
            boolean authTab = false;
            try {
                authTab = AuthTabProviders.hasAuthTabCategory(this, provider);
            } catch (Throwable ignored) {
            }
            diag("provider=" + provider + " authTab=" + authTab);
            try {
                launchAuthTab(authUri, expectedRedirectUri, provider, authTab);
                Log.i(TAG, "OAuth launched in provider " + provider);
                return;
            } catch (Throwable t) {
                Log.w(TAG, "AuthTab launch failed, falling back to WebView", t);
                diag("provider_launch_failed " + t.getClass().getSimpleName());
            }
        } else {
            diag("provider=null");
        }
        launchEmbeddedWebView(authUri);
    }

    private void launchAuthTab(Uri uri, Uri redirectUri, String provider, boolean authTab) {
        Intent authIntent = new Intent(Intent.ACTION_VIEW, uri);
        authIntent.addCategory(Intent.CATEGORY_BROWSABLE);
        authIntent.setPackage(provider);
        // Auth Tab extras are only sent to browsers that actually advertise
        // the Auth Tab category. Other browsers get a plain Custom Tab
        // launch (the same shape every CustomTabsIntent produces), because
        // some of them abort the launch when handed unknown auth extras.
        if (authTab) {
            authIntent.putExtra(AuthTabProviders.EXTRA_LAUNCH_AUTH_TAB, true);
            String scheme = redirectUri != null ? redirectUri.getScheme() : null;
            authIntent.putExtra(AuthTabProviders.EXTRA_REDIRECT_SCHEME,
                    scheme != null && !scheme.isEmpty() ? scheme : "fbconnect");
        }
        Bundle session = new Bundle();
        session.putBinder(AuthTabProviders.EXTRA_CUSTOM_TABS_SESSION, null);
        authIntent.putExtras(session);
        if (getPackageManager().resolveActivity(authIntent, 0) == null) {
            throw new ActivityNotFoundException(
                    "provider cannot handle auth intent: " + provider);
        }
        externalLaunchElapsedRealtime = SystemClock.elapsedRealtime();
        startActivityForResult(authIntent, REQUEST_AUTH_TAB);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_AUTH_TAB || callbackDispatched || isFinishing()) {
            return;
        }
        // The exported callback activity may have claimed the redirect while
        // Chrome was in the foreground; the session result wins over whatever
        // the browser returned.
        if (facebookFlow && virtualPackage != null
                && OAuthSessionStore.isCompleted(virtualPackage, USER_ID)) {
            settleFacebookSuccess(
                    OAuthSessionStore.getCompletedCallbackUri(virtualPackage, USER_ID));
            return;
        }
        Uri callbackUri = extractCallbackUri(data);
        long elapsedMs = externalLaunchElapsedRealtime > 0L
                ? SystemClock.elapsedRealtime() - externalLaunchElapsedRealtime
                : Long.MAX_VALUE;
        diag("provider_result code=" + resultCode + " elapsedMs=" + elapsedMs
                + " hasUri=" + (callbackUri != null));
        if (resultCode == RESULT_OK && callbackUri != null) {
            if (facebookFlow) {
                if (validateFacebookCallback(callbackUri)) {
                    settleFacebookSuccess(callbackUri);
                } else {
                    Log.w(TAG, "AuthTab Facebook callback rejected: "
                            + logSafe(callbackUri));
                    diag("callback_rejected " + logSafe(callbackUri));
                    if (!fallbackToWebViewIfAvailable("callback_rejected")) {
                        cancelFlow();
                    }
                }
            } else {
                settleGenericSuccess(callbackUri);
            }
            return;
        }
        // The browser handed control straight back without a callback. On
        // devices whose Auth Tab / Custom Tab handshake fails this happens
        // immediately after the launch. The embedded WebView is the known
        // working path, so a provider return without a callback falls back
        // to it instead of abandoning the login. (If the user deliberately
        // closed the browser, one back-press in the WebView cancels.)
        if (!fallbackToWebViewIfAvailable("provider_return_without_callback")) {
            cancelFlow();
        }
    }

    private Uri extractCallbackUri(Intent data) {
        if (data == null) {
            return null;
        }
        try {
            Uri uri = data.getData();
            if (uri != null) {
                return uri;
            }
        } catch (Throwable ignored) {
        }
        try {
            String extra = data.getStringExtra(FB_CUSTOM_TAB_EXTRA_URL);
            if (extra != null && !extra.isEmpty()) {
                return Uri.parse(extra);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private boolean validateFacebookCallback(Uri callbackUri) {
        try {
            OAuthSessionStore.Claim claim = OAuthSessionStore.claim(callbackUri);
            if (claim == null) {
                return false;
            }
            OAuthSessionStore.complete(claim.generation);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void onFacebookSessionCompleted() {
        if (isFinishing() || isDestroyed() || callbackDispatched) {
            return;
        }
        if (facebookFlow && virtualPackage != null
                && OAuthSessionStore.isCompleted(virtualPackage, USER_ID)) {
            settleFacebookSuccess(
                    OAuthSessionStore.getCompletedCallbackUri(virtualPackage, USER_ID));
        }
    }

    private boolean fallbackToWebViewIfAvailable(String reason) {
        if (webViewTried || authUri == null || isFinishing()) {
            return false;
        }
        Log.w(TAG, "Falling back to embedded WebView: " + reason);
        diag("fallback_webview reason=" + reason);
        launchEmbeddedWebView(authUri);
        return true;
    }

    private void diag(String msg) {
        try {
            java.io.File dir = getExternalFilesDir(null);
            if (dir == null) {
                dir = getFilesDir();
            }
            if (dir == null) {
                return;
            }
            java.io.File file = new java.io.File(dir, "mundo_oauth_diag.txt");
            if (file.length() > 64 * 1024) {
                file.delete();
            }
            java.io.FileWriter writer = new java.io.FileWriter(file, true);
            try {
                writer.write(System.currentTimeMillis() + " " + msg + "\n");
            } finally {
                writer.close();
            }
        } catch (Throwable ignored) {
        }
    }

    private void settleFacebookSuccess(Uri callbackUri) {
        if (callbackDispatched) {
            return;
        }
        callbackDispatched = true;
        diag("settle_success facebook");
        mainHandler.removeCallbacksAndMessages(null);
        if (callbackUri != null) {
            dispatchFacebookCallback(this, virtualPackage, callbackUri);
        }
        Intent result = new Intent(Intent.ACTION_VIEW, callbackUri);
        if (callbackUri != null) {
            result.putExtra(FB_CUSTOM_TAB_EXTRA_URL, callbackUri.toString());
        }
        setResult(RESULT_OK, result);
        finish();
        overridePendingTransition(0, 0);
    }

    private void settleGenericSuccess(Uri callbackUri) {
        if (callbackDispatched) {
            return;
        }
        callbackDispatched = true;
        mainHandler.removeCallbacksAndMessages(null);
        Intent result = new Intent(Intent.ACTION_VIEW, callbackUri);
        setResult(RESULT_OK, result);
        finish();
        overridePendingTransition(0, 0);
    }

    private void cancelFlow() {
        if (isFinishing()) {
            return;
        }
        diag("cancel_flow");
        if (facebookFlow && virtualPackage != null) {
            OAuthSessionStore.clear(virtualPackage, USER_ID);
            OAuthSessionStore.setCompletionListener(null);
        }
        setResult(RESULT_CANCELED);
        finish();
        overridePendingTransition(0, 0);
    }

    // ------------------------------------------------------------------
    // Embedded WebView fallback (only when no browser provider exists)
    // ------------------------------------------------------------------

    private void launchEmbeddedWebView(Uri uri) {
        webViewTried = true;
        try {
            LinearLayout root = new LinearLayout(this);
            root.setOrientation(LinearLayout.VERTICAL);
            root.setBackgroundColor(Color.parseColor("#121212"));

            progressBar = new ProgressBar(
                    this, null, android.R.attr.progressBarStyleHorizontal);
            progressBar.setIndeterminate(true);
            progressBar.setVisibility(View.GONE);
            root.addView(progressBar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            FrameLayout container = new FrameLayout(this);
            webView = new WebView(this);
            WebSettings settings = webView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setDatabaseEnabled(true);
            settings.setJavaScriptCanOpenWindowsAutomatically(true);
            settings.setSupportMultipleWindows(true);
            CookieManager cookieManager = CookieManager.getInstance();
            cookieManager.setAcceptCookie(true);
            cookieManager.setAcceptThirdPartyCookies(webView, true);
            cookieManager.flush();
            webView.setWebChromeClient(new WebChromeClient() {
                @Override
                public boolean onCreateWindow(WebView view, boolean isDialog,
                                              boolean isUserGesture, Message resultMsg) {
                    final WebView popup = new WebView(MundoOAuthBridgeActivity.this);
                    popup.setWebViewClient(new WebViewClient() {
                        @Override
                        public boolean shouldOverrideUrlLoading(
                                WebView popupView, WebResourceRequest request) {
                            Uri url = request != null ? request.getUrl() : null;
                            if (url != null && handleEmbeddedNavigation(url)) {
                                return true;
                            }
                            if (url != null && webView != null) {
                                webView.loadUrl(url.toString());
                            }
                            return true;
                        }

                        @SuppressWarnings("deprecation")
                        @Override
                        public boolean shouldOverrideUrlLoading(WebView popupView, String urlStr) {
                            Uri url = urlStr != null ? Uri.parse(urlStr) : null;
                            if (url != null && handleEmbeddedNavigation(url)) {
                                return true;
                            }
                            if (url != null && webView != null) {
                                webView.loadUrl(url.toString());
                            }
                            return true;
                        }
                    });
                    ((WebView.WebViewTransport) resultMsg.obj).setWebView(popup);
                    resultMsg.sendToTarget();
                    return true;
                }

                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    if (progressBar != null) {
                        progressBar.setVisibility(newProgress < 100 ? View.VISIBLE : View.GONE);
                    }
                }
            });
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(
                        WebView view, WebResourceRequest request) {
                    return handleEmbeddedNavigation(
                            request != null ? request.getUrl() : null);
                }

                @SuppressWarnings("deprecation")
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, String urlStr) {
                    return handleEmbeddedNavigation(
                            urlStr != null ? Uri.parse(urlStr) : null);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    flushCookies();
                }

                @SuppressWarnings("deprecation")
                @Override
                public void onReceivedError(WebView view, int errorCode,
                                            String description, String failingUrl) {
                    if (webRetryCount < 2 && failingUrl != null
                            && (failingUrl.startsWith("https://")
                            || failingUrl.startsWith("http://"))) {
                        webRetryCount++;
                        final String retryUrl = failingUrl;
                        mainHandler.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                if (!isFinishing() && !isDestroyed() && webView != null) {
                                    webView.loadUrl(retryUrl);
                                }
                            }
                        }, 500L);
                        return;
                    }
                    super.onReceivedError(view, errorCode, description, failingUrl);
                }
            });
            container.addView(webView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(container, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            setContentView(root);
            webView.loadUrl(uri.toString());
            diag("webview_shown");
        } catch (Throwable t) {
            Log.w(TAG, "Embedded WebView launch failed", t);
            diag("webview_failed " + t.getClass().getSimpleName());
            cancelFlow();
        }
    }

    private boolean handleEmbeddedNavigation(Uri uri) {
        if (uri == null || callbackDispatched) {
            return false;
        }
        String scheme = lower(uri.getScheme());
        if ("intent".equals(scheme)) {
            try {
                Intent parsed = Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME);
                if (parsed != null && parsed.getData() != null) {
                    uri = parsed.getData();
                    scheme = lower(uri.getScheme());
                }
            } catch (Throwable ignored) {
                return true;
            }
        }
        if ("http".equals(scheme) || "https".equals(scheme)
                || "about".equals(scheme) || "javascript".equals(scheme)
                || "data".equals(scheme) || "blob".equals(scheme)) {
            return false;
        }

        if (facebookFlow) {
            if (validateFacebookCallback(uri)) {
                deliverInterceptedCallback(uri);
                return true;
            }
            if (isFacebookCallbackScheme(scheme)
                    && isExpectedFacebookAuthority(uri)) {
                deliverInterceptedCallback(uri);
                return true;
            }
            return false;
        }

        if (isKnownOAuthCallbackScheme(scheme)) {
            deliverInterceptedCallback(uri);
            return true;
        }
        return false;
    }

    private boolean isFacebookCallbackScheme(String scheme) {
        if (scheme == null || scheme.isEmpty()) {
            return false;
        }
        scheme = lower(scheme);
        return "fbconnect".equals(scheme) || scheme.startsWith("fb")
                || scheme.startsWith("itopfacebook")
                || (expectedScheme != null && expectedScheme.equalsIgnoreCase(scheme));
    }

    private boolean isExpectedFacebookAuthority(Uri uri) {
        if (uri == null || virtualPackage == null) {
            return false;
        }
        String authority = lower(uri.getEncodedAuthority());
        return ("cct." + virtualPackage.toLowerCase(Locale.US)).equals(authority);
    }

    private static boolean isKnownOAuthCallbackScheme(String scheme) {
        if (scheme == null) {
            return false;
        }
        String s = lower(scheme);
        return s.equals("twittersdk") || s.equals("twitterkit") || s.equals("twitter")
                || s.equals("twitterauth") || s.equals("oauth-twitter") || s.equals("xauth")
                || s.equals("x") || s.equals("itoptwitter") || s.equals("itoptwitter1450")
                || s.equals("itopdiscord") || s.equals("itopdiscord1450")
                || s.equals("itopapple") || s.equals("itopapple1450")
                || s.equals("imobile1450") || s.equals("igproxy1450")
                || s.equals("tencent1106545419");
    }

    private void deliverInterceptedCallback(Uri callbackUri) {
        flushCookies();
        if (facebookFlow) {
            settleFacebookSuccess(callbackUri);
        } else {
            settleGenericSuccess(callbackUri);
        }
    }

    private void flushCookies() {
        try {
            CookieManager.getInstance().flush();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
            return;
        }
        cancelFlow();
    }

    @Override
    protected void onResume() {
        super.onResume();
        onFacebookSessionCompleted();
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        if (facebookFlow) {
            OAuthSessionStore.setCompletionListener(null);
        }
        if (webView != null) {
            try {
                webView.stopLoading();
                webView.destroy();
            } catch (Throwable ignored) {
            }
            webView = null;
        }
        super.onDestroy();
    }

    // ------------------------------------------------------------------
    // Guest dispatch
    // ------------------------------------------------------------------

    /**
     * Hands a validated Facebook callback to the guest SDK activity. The
     * guest's own CustomTabs activity must receive the redirect — delivering
     * it as a raw external VIEW intent is not enough, because the SDK looks
     * for its custom action / extra_url pair, or for a fresh VIEW delivered
     * to its CustomTabActivity.
     */
    public static boolean dispatchFacebookCallback(
            Context context, String targetPackage, Uri callbackUri) {
        if (context == null || callbackUri == null
                || targetPackage == null || targetPackage.trim().isEmpty()) {
            return false;
        }

        if (virtualActivityExists(context, targetPackage, FB_CUSTOM_TAB_MAIN_ACTIVITY)) {
            try {
                // Deliver the way the system (and the previously working
                // PM-relay path) delivered it: ACTION_VIEW with the callback
                // as data, plus the SDK extra_url for readers that look for
                // the CustomTabMainActivity protocol extras.
                Intent callback = new Intent(Intent.ACTION_VIEW, callbackUri);
                callback.setComponent(new ComponentName(
                        targetPackage, FB_CUSTOM_TAB_MAIN_ACTIVITY));
                callback.addCategory(Intent.CATEGORY_DEFAULT);
                callback.addCategory(Intent.CATEGORY_BROWSABLE);
                callback.putExtra(FB_CUSTOM_TAB_EXTRA_URL, callbackUri.toString());
                callback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                if (startViaStub(context, targetPackage, callback)) {
                    Log.i(TAG, "facebook stage=custom_tab_main_handoff delivered=true");
                    return true;
                }
            } catch (Throwable ignored) {
                Log.i(TAG, "facebook stage=custom_tab_main_handoff delivered=false");
            }
        }

        if (virtualActivityExists(context, targetPackage, FB_CUSTOM_TAB_ACTIVITY)) {
            try {
                Intent callback = new Intent(Intent.ACTION_VIEW, callbackUri);
                callback.setComponent(new ComponentName(
                        targetPackage, FB_CUSTOM_TAB_ACTIVITY));
                callback.addCategory(Intent.CATEGORY_DEFAULT);
                callback.addCategory(Intent.CATEGORY_BROWSABLE);
                callback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                if (startViaStub(context, targetPackage, callback)) {
                    Log.i(TAG, "facebook stage=custom_tab_activity_handoff delivered=true");
                    return true;
                }
            } catch (Throwable ignored) {
                Log.i(TAG, "facebook stage=custom_tab_activity_handoff delivered=false");
            }
        }

        if (virtualActivityExists(context, targetPackage, ITOP_CUSTOM_TAB_ACTIVITY)) {
            try {
                Intent callback = new Intent(Intent.ACTION_VIEW, callbackUri);
                callback.setComponent(new ComponentName(
                        targetPackage, ITOP_CUSTOM_TAB_ACTIVITY));
                callback.addCategory(Intent.CATEGORY_DEFAULT);
                callback.addCategory(Intent.CATEGORY_BROWSABLE);
                callback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                if (startViaStub(context, targetPackage, callback)) {
                    Log.i(TAG, "facebook stage=itop_custom_tab_handoff delivered=true");
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }

        // Generic fallback: whatever guest activity declares this redirect.
        try {
            Intent view = new Intent(Intent.ACTION_VIEW, callbackUri);
            view.addCategory(Intent.CATEGORY_DEFAULT);
            view.addCategory(Intent.CATEGORY_BROWSABLE);
            view.setPackage(targetPackage);
            List<ResolveInfo> matches =
                    context.getPackageManager().queryIntentActivities(view, 0);
            if (matches != null) {
                for (ResolveInfo info : matches) {
                    if (info == null || info.activityInfo == null) {
                        continue;
                    }
                    String activityName = info.activityInfo.name;
                    if (activityName == null || activityName.isEmpty()
                            || activityName.startsWith("com.featurestic.mundo.")) {
                        continue;
                    }
                    Intent callback = new Intent(Intent.ACTION_VIEW, callbackUri);
                    callback.setComponent(new ComponentName(targetPackage, activityName));
                    callback.addCategory(Intent.CATEGORY_DEFAULT);
                    callback.addCategory(Intent.CATEGORY_BROWSABLE);
                    callback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    if (startViaStub(context, targetPackage, callback)) {
                        Log.i(TAG, "facebook stage=resolved_view_handoff delivered=true");
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        Log.w(TAG, "facebook callback dispatch found no guest target");
        return false;
    }

    private static boolean virtualActivityExists(
            Context context, String packageName, String className) {
        // PM-independent check first: the guest registry parsed at bootstrap
        // lists every declared guest activity. PM resolution for guest
        // packages depends on the proxy being installed in the global
        // holder, which silently fails on some ROMs (the #13 regression).
        try {
            PackageInfo guestInfo = PackageState.guestPackageInfo;
            if (guestInfo != null && packageName.equals(guestInfo.packageName)
                    && guestInfo.activities != null) {
                for (ActivityInfo activityInfo : guestInfo.activities) {
                    if (activityInfo != null && className.equals(activityInfo.name)) {
                        return true;
                    }
                }
                return false;
            }
        } catch (Throwable ignored) {
        }
        try {
            ActivityInfo info = context.getPackageManager().getActivityInfo(
                    new ComponentName(packageName, className), 0);
            return info != null
                    && packageName.equals(info.packageName)
                    && className.equals(info.name);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean startViaStub(Context context, String targetPackage, Intent real) {
        try {
            int slot = Math.abs(targetPackage.hashCode()) % MundoEngine.STUB_COUNT;
            Intent stub = new Intent();
            stub.setClassName(context.getPackageName(),
                    "com.featurestic.mundo.manifest.MundoStubActivity$" + slot);
            stub.putExtra(MundoEngine.EXTRA_TARGET_PKG, targetPackage);
            stub.putExtra(MundoEngine.EXTRA_REAL_INTENT, real);
            stub.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(stub);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String logSafe(Uri uri) {
        if (uri == null) {
            return "null";
        }
        try {
            return uri.getScheme() + "://" + uri.getEncodedAuthority();
        } catch (Throwable ignored) {
            return "?";
        }
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.US);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
