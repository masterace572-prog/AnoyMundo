// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.os.Message;
import android.webkit.WebChromeClient;
import android.webkit.WebView;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public final class OAuthWebChromeClient extends WebChromeClient {
    public final /* synthetic */ MundoOAuthWebActivity ownerActivity;

    public OAuthWebChromeClient(MundoOAuthWebActivity ownerActivity) {
        this.ownerActivity = ownerActivity;
    }

    @Override // android.webkit.WebChromeClient
    public final boolean onCreateWindow(WebView webView, boolean z, boolean z2, Message message) {
        WebView webView2 = new WebView(this.ownerActivity);
        webView2.setWebViewClient(new OAuthPopupWebClient(this));
        ((WebView.WebViewTransport) message.obj).setWebView(webView2);
        message.sendToTarget();
        return true;
    }

    @Override // android.webkit.WebChromeClient
    public final void onProgressChanged(WebView webView, int i) {
        this.ownerActivity.b.setProgress(i);
        this.ownerActivity.b.setVisibility(i >= 100 ? 8 : 0);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
