// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;

import com.featurestic.mundo.core.MundoEngine;
import com.featurestic.mundo.engine.PackageState;

import java.util.List;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Optional deep-link relay activity. External {@code mundo://...} VIEW intents
 * are forwarded to the active virtual package, wrapped in a stub launch.
 */
public class MundoIntermediaryActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        if (intent != null && intent.getData() != null) {
            Uri data = intent.getData();
            setResult(RESULT_OK, new Intent().setData(data));
            String activePackage = MundoEngine.getActivePackage();
            if (activePackage == null || activePackage.isEmpty()) {
                activePackage = PackageState.guestPackage;
            }
            if (activePackage != null && !activePackage.isEmpty()) {
                try {
                    PackageManager pm = getPackageManager();
                    Intent view = new Intent(Intent.ACTION_VIEW, data);
                    view.setPackage(activePackage);
                    List<ResolveInfo> matches = pm.queryIntentActivities(view, 0);
                    boolean relayed = false;
                    if (matches != null && !matches.isEmpty()
                            && matches.get(0).activityInfo != null) {
                        Intent real = new Intent(Intent.ACTION_VIEW, data);
                        real.setComponent(new ComponentName(activePackage,
                                matches.get(0).activityInfo.name));
                        real.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                        int slot = Math.abs(activePackage.hashCode()) % 8;
                        Intent stub = new Intent();
                        stub.setClassName(getPackageName(),
                                "com.featurestic.mundo.manifest.MundoStubActivity$P" + slot);
                        stub.putExtra("mundo_real_intent", real);
                        stub.putExtra("mundo_target_pkg", activePackage);
                        stub.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(stub);
                        relayed = true;
                    }
                    if (!relayed) {
                        MundoOAuthBridgeActivity.dispatchFacebookCallback(
                                this, activePackage, data);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        finish();
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
