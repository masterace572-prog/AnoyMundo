// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.manifest;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.featurestic.mundo.core.MundoStreamproofGuard;
import com.featurestic.mundo.engine.VirtualProcessBootstrap;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Proxy Activity family declared in the host manifest.
 *
 * <p>The virtual engine first launches one of {@code P0..P7} (selected from
 * the guest package hash). This stub bootstraps the guest process, then
 * launches a final stub whose intent is resolved by
 * {@link com.featurestic.mundo.core.MundoInstrumentation} to the guest's real
 * Activity class.</p>
 */
public class MundoStubActivity extends Activity {

    public static class P0 extends MundoStubActivity {
    }

    public static class P1 extends MundoStubActivity {
    }

    public static class P2 extends MundoStubActivity {
    }

    public static class P3 extends MundoStubActivity {
    }

    public static class P4 extends MundoStubActivity {
    }

    public static class P5 extends MundoStubActivity {
    }

    public static class P6 extends MundoStubActivity {
    }

    public static class P7 extends MundoStubActivity {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        if (intent == null) {
            finish();
            return;
        }
        if (intent.getBooleanExtra("mundo_preload_only", false)) {
            finish();
            return;
        }
        String targetPkg = intent.getStringExtra("mundo_target_pkg");
        String sourceDir = intent.getStringExtra("mundo_source_dir");
        String nativeLibDir = intent.getStringExtra("mundo_native_lib_dir");
        int userId = intent.getIntExtra("mundo_user_id", 0);
        Intent realIntent = getRealIntent(intent);
        if (targetPkg == null || targetPkg.isEmpty()) {
            showStartFailure();
            finish();
            return;
        }
        int bootstrapResult = VirtualProcessBootstrap.bootstrap(this, targetPkg, sourceDir,
                nativeLibDir, userId, realIntent);
        if (bootstrapResult == VirtualProcessBootstrap.BOOTSTRAP_FAILED) {
            showStartFailure();
            finish();
        } else if (bootstrapResult == VirtualProcessBootstrap.BOOTSTRAP_SPAWNED_FINAL) {
            // The final stub was spawned; finish quietly (no failure toast).
            finish();
        }
        // BOOTSTRAP_STAY: this stub hosts the guest activity; stay alive.
    }

    private void showStartFailure() {
        try {
            android.widget.Toast.makeText(this,
                    "Virtual engine failed to start the game",
                    android.widget.Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (MundoStreamproofGuard.isEnabled()) {
            MundoStreamproofGuard.applyNow(this);
        }
    }

    private static Intent getRealIntent(Intent intent) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                return intent.getParcelableExtra("mundo_real_intent", Intent.class);
            }
            return (Intent) intent.getParcelableExtra("mundo_real_intent");
        } catch (Throwable ignored) {
            return null;
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
