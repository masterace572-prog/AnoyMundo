package com.xlox;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.xlox.utils.GameWebPolicy;

/**
 * Last-resort catch for provider auth pages the in-game routing hook could
 * not keep inside the loader (for example a Custom Tab that escaped to the
 * host browser chooser). The manifest filters match only provider OAuth
 * entry paths on provider hosts; anything else is ignored. The request is
 * validated again before the contained loader WebView is opened, so this
 * adds no surface beyond the already-contained provider login page.
 */
public final class ProviderLoginCatcherActivity extends Activity {
    private static final String TAG = "ProviderLoginCatch";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent intent = getIntent();
        String url = intent == null ? null : intent.getDataString();
        if (intent != null && Intent.ACTION_VIEW.equals(intent.getAction())
                && GameWebPolicy.isAuthenticationEntry(url)) {
            startActivity(new Intent()
                    .setComponent(new ComponentName(this, GameWebLoginActivity.class.getName()))
                    .setAction(GameWebPolicy.ACTION)
                    .setData(intent.getData())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } else {
            Log.i(TAG, "Ignoring non-provider web request");
        }
        finish();
    }
}
