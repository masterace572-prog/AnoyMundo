// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.R;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.featurestic.mundo.core.MundoEngine;
import java.util.List;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public class MundoOAuthWebActivity extends Activity {
    public WebView a;
    public ProgressBar b;

    public final /* synthetic */ void a(View view) {
        setResult(0);
        finish();
    }

    @Override // android.app.Activity
    public final void onBackPressed() {
        WebView webView = this.a;
        if (webView != null && webView.canGoBack()) {
            this.a.goBack();
        } else {
            setResult(0);
            super.onBackPressed();
        }
    }

    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        String stringExtra = getIntent() != null ? getIntent().getStringExtra("mundo_oauth_url") : null;
        if (stringExtra == null && getIntent() != null && getIntent().getData() != null) {
            stringExtra = getIntent().getDataString();
        }
        if (stringExtra == null || stringExtra.isEmpty()) {
            setResult(0);
            finish();
            return;
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(Color.parseColor("#111318"));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setBackgroundColor(Color.parseColor("#1A1D24"));
        linearLayout2.setPadding(24, 16, 24, 16);
        linearLayout2.setGravity(16);
        TextView textView = new TextView(this);
        textView.setText("Account Sign In");
        textView.setTextColor(-1);
        textView.setTextSize(16.0f);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button button = new Button(this);
        button.setText("Close");
        button.setTextColor(-1);
        button.setBackgroundColor(Color.parseColor("#2B303B"));
        button.setOnClickListener(new View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MundoOAuthWebActivity.this.a(view);
            }
        });
        linearLayout2.addView(button);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        ProgressBar progressBar = new ProgressBar(this, null, R.attr.progressBarStyleHorizontal);
        this.b = progressBar;
        progressBar.setMax(100);
        linearLayout.addView(this.b, new LinearLayout.LayoutParams(-1, 8));
        WebView webView = new WebView(this);
        this.a = webView;
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setSupportMultipleWindows(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setMixedContentMode(2);
        CookieManager.getInstance().setAcceptThirdPartyCookies(this.a, true);
        CookieManager.getInstance().setAcceptCookie(true);
        this.a.setWebChromeClient(new OAuthWebChromeClient(this));
        this.a.setWebViewClient(new OAuthWebClient(this));
        linearLayout.addView(this.a, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        setContentView(linearLayout);
        Log.i("MundoOAuth", "Loading OAuth URL: ".concat(stringExtra));
        this.a.loadUrl(stringExtra);
    }

    @Override // android.app.Activity
    public final void onDestroy() {
        WebView webView = this.a;
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }

    public final boolean a(Uri uri) {
        String scheme;
        if (uri == null || (scheme = uri.getScheme()) == null) {
            return false;
        }
        String lowerCase = scheme.toLowerCase();
        if ("http".equals(lowerCase) || "https".equals(lowerCase) || "about".equals(lowerCase) || "javascript".equals(lowerCase)) {
            return false;
        }
        Log.i("MundoOAuth", "Intercepted OAuth callback scheme=" + lowerCase);
        Intent intent = new Intent();
        intent.setData(uri);
        setResult(-1, intent);
        String stringExtra = getIntent() != null ? getIntent().getStringExtra("mundo_target_pkg") : null;
        if (stringExtra == null || stringExtra.isEmpty()) {
            stringExtra = MundoEngine.getActivePackage();
        }
        boolean relayed = false;
        if (stringExtra != null && !stringExtra.isEmpty()) {
            try {
                PackageManager packageManager = getPackageManager();
                Intent intent2 = new Intent("android.intent.action.VIEW", uri);
                intent2.setPackage(stringExtra);
                List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(intent2, 0);
                if (listQueryIntentActivities != null && !listQueryIntentActivities.isEmpty()) {
                    ResolveInfo resolveInfo = listQueryIntentActivities.get(0);
                    if (resolveInfo.activityInfo != null) {
                        Intent intent3 = new Intent("android.intent.action.VIEW", uri);
                        intent3.setComponent(new ComponentName(stringExtra, resolveInfo.activityInfo.name));
                        intent3.addFlags(603979776);
                        int iAbs = Math.abs(stringExtra.hashCode()) % 8;
                        Intent intent4 = new Intent();
                        intent4.setClassName(getPackageName(), "com.featurestic.mundo.manifest.MundoStubActivity$P" + iAbs);
                        intent4.putExtra("mundo_real_intent", intent3);
                        intent4.putExtra("mundo_target_pkg", stringExtra);
                        intent4.addFlags(268435456);
                        startActivity(intent4);
                        relayed = true;
                        Log.i("MundoOAuth", "Relayed OAuth callback to " + resolveInfo.activityInfo.name);
                    }
                }
            } catch (Throwable th) {
                Log.e("MundoOAuth", "relayToVirtualCallbackActivity failed", th);
            }
            if (!relayed) {
                // PM-proxy resolution can silently return nothing for guest
                // packages (the #13 regression); deliver via the guest
                // registry / known Facebook components instead of dropping
                // the login callback.
                try {
                    MundoOAuthBridgeActivity.dispatchFacebookCallback(this, stringExtra, uri);
                } catch (Throwable ignored) {
                }
            }
        }
        finish();
        return true;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
