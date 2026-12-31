// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public final class OAuthWebClient extends WebViewClient {
    public final /* synthetic */ MundoOAuthWebActivity ownerActivity;

    public OAuthWebClient(MundoOAuthWebActivity ownerActivity) {
        this.ownerActivity = ownerActivity;
    }

    @Override // android.webkit.WebViewClient
    public final boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest webResourceRequest) {
        return this.ownerActivity.a(webResourceRequest.getUrl());
    }

    @Override // android.webkit.WebViewClient
    public final boolean shouldOverrideUrlLoading(WebView webView, String str) {
        return str != null && this.ownerActivity.a(Uri.parse(str));
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
