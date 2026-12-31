// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public final class GoogleAuthWebClient extends WebViewClient {
    public final /* synthetic */ MundoGoogleAuthActivity ownerActivity;

    public GoogleAuthWebClient(MundoGoogleAuthActivity ownerActivity) {
        this.ownerActivity = ownerActivity;
    }

    @Override // android.webkit.WebViewClient
    public final void onPageFinished(WebView webView, String str) {
        super.onPageFinished(webView, str);
        this.ownerActivity.a(str);
    }

    @Override // android.webkit.WebViewClient
    public final boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest webResourceRequest) {
        return this.ownerActivity.a((webResourceRequest == null || webResourceRequest.getUrl() == null) ? "" : webResourceRequest.getUrl().toString());
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
