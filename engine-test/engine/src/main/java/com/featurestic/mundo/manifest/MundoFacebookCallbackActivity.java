// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import com.featurestic.mundo.auth.OAuthSessionStore;

/**
 * Exported landing pad for Facebook browser-login redirects
 * ({@code fbconnect://cct.<guest-package>...} and the itopfacebook schemes).
 *
 * <p>When Facebook login runs in Chrome/a Custom Tab, Chrome finishes by
 * opening the app-specific redirect scheme. This activity claims the
 * callback against the short-lived session the bridge registered when the
 * login started: only a callback matching the expected scheme/authority
 * (and state, when present) is accepted, so arbitrary apps cannot inject
 * fake login results into the guest. A claimed callback completes the
 * session; the still-alive bridge then dispatches it into the guest SDK.
 * If the bridge is gone (process restart while Chrome was open), this
 * activity dispatches directly.</p>
 */
public class MundoFacebookCallbackActivity extends Activity {
    private static final String TAG = "MundoFbCallback";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        Uri uri = intent != null ? intent.getData() : null;
        if (uri == null) {
            finish();
            return;
        }
        try {
            OAuthSessionStore.attachContext(getApplicationContext());
            OAuthSessionStore.Claim claim = OAuthSessionStore.claim(uri);
            if (claim != null) {
                boolean bridgeAlive = OAuthSessionStore.hasCompletionListener();
                OAuthSessionStore.complete(claim.generation);
                if (!bridgeAlive) {
                    MundoOAuthBridgeActivity.dispatchFacebookCallback(
                            this, claim.virtualPackage, claim.callbackUri);
                }
                Log.i(TAG, "facebook callback claimed pkg=" + claim.virtualPackage
                        + " bridgeAlive=" + bridgeAlive);
            } else {
                Log.w(TAG, "facebook callback rejected (no matching session): "
                        + uri.getScheme() + "://" + uri.getEncodedAuthority());
            }
        } catch (Throwable t) {
            Log.w(TAG, "facebook callback handling failed", t);
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
