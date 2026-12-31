// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.webkit.WebChromeClient;
import android.webkit.WebView;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
public final class GoogleAuthWebChromeClient extends WebChromeClient {
    public final /* synthetic */ MundoGoogleAuthActivity ownerActivity;

    public GoogleAuthWebChromeClient(MundoGoogleAuthActivity ownerActivity) {
        this.ownerActivity = ownerActivity;
    }

    @Override // android.webkit.WebChromeClient
    public final void onProgressChanged(WebView webView, int i) {
        this.ownerActivity.b.setVisibility(i < 100 ? 0 : 8);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
