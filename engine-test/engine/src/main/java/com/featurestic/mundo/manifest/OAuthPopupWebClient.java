// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public final class OAuthPopupWebClient extends WebViewClient {
    public final /* synthetic */ OAuthWebChromeClient ownerChromeClient;

    public OAuthPopupWebClient(OAuthWebChromeClient ownerChromeClient) {
        this.ownerChromeClient = ownerChromeClient;
    }

    @Override // android.webkit.WebViewClient
    public final boolean shouldOverrideUrlLoading(WebView webView, WebResourceRequest webResourceRequest) {
        if (this.ownerChromeClient.ownerActivity.a(webResourceRequest.getUrl())) {
            return true;
        }
        this.ownerChromeClient.ownerActivity.a.loadUrl(webResourceRequest.getUrl().toString());
        return true;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
