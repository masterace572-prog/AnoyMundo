package com.xlox;

import android.annotation.SuppressLint;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.text.TextUtils;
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

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.xlox.ui.Ui;
import com.xlox.utils.GameWebNavigator;
import com.xlox.utils.GameWebPolicy;

/**
 * The loader's own login browser, used for Facebook web login when
 * the cloned Facebook app is switched off. It is a plain in-app
 * WebView surface (Close button + read-only address line, no
 * external browser involved): popup windows opened by the provider
 * dialog are hosted inside this activity, and auth returns
 * (fbconnect schemes and BGMI's verified https host) are handed
 * straight back to the virtual game instead of loading here.
 *
 * Twitter and generic web logins keep using the cloned Via helper,
 * which is the path that demonstrably completes logins on device.
 * Only the scheme of a return is ever logged by the delivery path;
 * URLs here are shown to the user but never written to the log.
 */
public class LoginBrowserActivity extends AppCompatActivity {

    public static final String EXTRA_URL = "url";

    private static final String TAG = "LoginBrowser";

    private FrameLayout container;
    private WebView web;
    private WebView popupWebView;
    private TextView address;
    private TextView error;
    private LinearProgressIndicator progress;
    private boolean returned;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        GameWebLoginActivity.prepareWebView();
        buildContent();
        Ui.edgeToEdge(this);

        String target = getIntent() == null ? null : getIntent().getStringExtra(EXTRA_URL);
        if (target == null || !GameWebPolicy.isWebPage(target)) {
            showError(R.string.game_web_interrupted);
            return;
        }
        address.setText(GameWebPolicy.displayUrl(target));
        web.loadUrl(target);
    }

    private void buildContent() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ContextCompat.getColor(this, R.color.background));
        Ui.onInsets(root, (bars, bottom, ime) -> root.setPadding(0, bars.top, 0, bottom));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(dp(8), dp(6), dp(8), dp(6));

        MaterialButton close = new MaterialButton(this);
        close.setText(R.string.game_web_close);
        close.setSingleLine(true);
        close.setOnClickListener(v -> finish());
        bar.addView(close, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        address = new TextView(this);
        address.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        address.setSingleLine(true);
        address.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        address.setPadding(dp(12), 0, dp(4), 0);
        LinearLayout.LayoutParams addressParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        addressParams.gravity = android.view.Gravity.CENTER_VERTICAL;
        bar.addView(address, addressParams);
        root.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        progress = new LinearProgressIndicator(this);
        progress.setVisibility(View.INVISIBLE);
        root.addView(progress, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        error = new TextView(this);
        error.setTextColor(ContextCompat.getColor(this, R.color.danger));
        error.setPadding(dp(16), dp(10), dp(16), dp(10));
        error.setVisibility(View.GONE);
        root.addView(error, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        container = new FrameLayout(this);
        root.addView(container, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        web = new WebView(this);
        configureWebView(web, false);
        container.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        setContentView(root);
        getOnBackPressedDispatcher().addCallback(this,
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (popupWebView != null) {
                            destroyPopup();
                        } else if (web != null && web.canGoBack()) {
                            web.goBack();
                        } else {
                            finish();
                        }
                    }
                });
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView(WebView view, boolean popup) {
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        // Facebook refuses its login dialog to the stock WebView UA
        // ("; wv" / "Version/4.0") with an error page before any
        // login; strip those tokens so the dialog loads like a
        // real browser page.
        String ua = settings.getUserAgentString();
        if (ua != null && ua.contains("; wv")) {
            settings.setUserAgentString(ua.replace("; wv)", ")")
                    .replace("Version/4.0 ", ""));
        }
        // Provider sign-in dialogs open popup windows; host them
        // inside this screen instead of dropping them.
        settings.setSupportMultipleWindows(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            settings.setSafeBrowsingEnabled(true);
        }
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(view, true);

        view.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView v, int value) {
                if (v == web) {
                    progress.setVisibility(value < 100 ? View.VISIBLE : View.INVISIBLE);
                    progress.setProgressCompat(value, false);
                }
            }

            @Override
            public boolean onCreateWindow(WebView v, boolean isDialog,
                                          boolean isUserGesture, Message resultMsg) {
                if (isFinishing() || isDestroyed() || popupWebView != null) return false;
                WebView popup = new WebView(LoginBrowserActivity.this);
                configureWebView(popup, true);
                popupWebView = popup;
                container.addView(popup, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
                WebView.WebViewTransport transport =
                        (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(popup);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public void onCloseWindow(WebView window) {
                if (window == popupWebView) destroyPopup();
            }
        });

        view.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, String url) {
                return handleNavigation(v, url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v,
                                                     WebResourceRequest request) {
                if (!request.isForMainFrame()) {
                    String scheme = request.getUrl().getScheme();
                    return !("https".equalsIgnoreCase(scheme) || "about".equals(scheme)
                            || "data".equals(scheme) || "blob".equals(scheme));
                }
                return handleNavigation(v, request.getUrl().toString());
            }

            @Override
            public void onPageStarted(WebView v, String url, Bitmap icon) {
                if (v == web) address.setText(GameWebPolicy.displayUrl(url));
                error.setVisibility(View.GONE);
            }

            @Override
            public void onReceivedSslError(WebView v, SslErrorHandler handler,
                                           android.net.http.SslError sslError) {
                handler.cancel();
                showError(R.string.net_ssl);
            }

            @Override
            public void onReceivedError(WebView v, int code, String description,
                                        String failingUrl) {
                if (v == web) showError(R.string.game_web_failed);
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest request,
                                        WebResourceError failure) {
                if (v == web && request.isForMainFrame()) {
                    showError(R.string.game_web_failed);
                }
            }
        });
    }

    /** true means consumed here. Never throws into the WebView client. */
    private boolean handleNavigation(WebView source, String url) {
        try {
            if (returned || isDestroyed() || isFinishing()) return true;
            if (GameWebPolicy.isGameWebReturn(url)) {
                // The Facebook return lands on BGMI's verified https
                // App Link host; loading it here would strand the
                // login in the browser, so hand it to the game.
                handleReturn(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                return true;
            }
            GameWebNavigator.Decision decision = GameWebNavigator.navigate(url,
                    new GameWebNavigator.Callbacks() {
                        @Override
                        public boolean forwardToGame(String value) {
                            try {
                                Intent candidate = value.startsWith("intent:")
                                        ? Intent.parseUri(value, Intent.URI_INTENT_SCHEME)
                                        : new Intent(Intent.ACTION_VIEW, Uri.parse(value));
                                return deliverToGame(candidate);
                            } catch (Throwable ignored) {
                                return false;
                            }
                        }

                        @Override
                        public String httpsFallback(String value) {
                            try {
                                return Intent.parseUri(value, Intent.URI_INTENT_SCHEME)
                                        .getStringExtra("browser_fallback_url");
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
                    if (decision.fallback != null) source.loadUrl(decision.fallback);
                    return true;
                default:
                    break;
            }
            showError(R.string.game_web_return_failed);
            return true;
        } catch (Throwable ignored) {
            if (!isDestroyed() && !isFinishing()) {
                showError(R.string.game_web_return_failed);
            }
            return true;
        }
    }

    private boolean handleReturn(Intent candidate) {
        boolean ok = deliverToGame(candidate);
        if (!ok) showError(R.string.game_web_return_failed);
        return true;
    }

    private boolean deliverToGame(Intent candidate) {
        boolean ok = false;
        try {
            ok = GameWebLoginActivity.deliverReturn(this, candidate);
        } catch (Throwable ignored) {
            ok = false;
        }
        if (ok) {
            returned = true;
            finish();
        }
        return ok;
    }

    private void destroyPopup() {
        WebView popup = popupWebView;
        popupWebView = null;
        if (popup == null) return;
        try {
            container.removeView(popup);
            popup.stopLoading();
            popup.setWebChromeClient(null);
            popup.setWebViewClient(null);
            popup.destroy();
        } catch (Throwable ignored) {
            // Best-effort teardown; finishing owns the final state.
        }
    }

    private void showError(int resId) {
        if (isDestroyed() || isFinishing()) return;
        error.setText(resId);
        error.setVisibility(View.VISIBLE);
    }

    private int dp(int value) {
        float scale = getResources().getDisplayMetrics().density;
        return Math.round(value * scale);
    }

    @Override
    protected void onDestroy() {
        destroyPopup();
        if (web != null) {
            try {
                container.removeView(web);
                web.stopLoading();
                web.setWebChromeClient(null);
                web.setWebViewClient(null);
                web.destroy();
            } catch (Throwable ignored) {
                // Best-effort teardown.
            }
            web = null;
        }
        super.onDestroy();
    }
}
