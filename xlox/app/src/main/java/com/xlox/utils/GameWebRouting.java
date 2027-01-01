package com.xlox.utils;

import android.content.ComponentName;
import android.content.Intent;
import android.util.Log;

import com.xlox.BuildConfig;
import com.xlox.GameWebLoginActivity;

import net_62v.external.MetaCore;

/** Installed only in the virtual game's process callback, never in the host UI. */
public final class GameWebRouting {
    private static final String TAG = "GameWebRouting";
    private static final String[] SERVICES = {"activity", "activity_task"};
    // These seven method hashes are handled by the ORIGINAL AAR's activity
    // interpreter. Use the public chaining API, not a patched AAR/reflection hook.
    private static final String[] METHODS = {"startActivity", "startActivityAsUser", "startActivityAndWait",
            "startActivityWithConfig", "startActivityAsCaller", "startActivityWithFeature", "startActivityAsUserWithFeature"};
    private static final java.util.Set<String> installed = new java.util.HashSet<>();
    private static boolean finalized;

    private GameWebRouting() { }

    public static synchronized void install() {
        for (String service : SERVICES) {
            for (String method : METHODS) {
                String key = service + ":" + method;
                if (installed.contains(key)) continue;
                GameWebCallRouter router = new GameWebCallRouter(GameWebRouting::redirect);
                try {
                    if (router.install(handler -> MetaCore.addServiceInterpreter(service, method, handler))) {
                        installed.add(key);
                    }
                } catch (RuntimeException ignored) {
                    // Never log exception text: Android may include Intent data.
                    Log.w(TAG, "A game web routing hook was unavailable");
                }
            }
        }
        Log.i(TAG, "In-container web routing handlers installed: " + installed.size());
    }

    public static synchronized void refreshAfterInitialization() {
        if (finalized) return;
        finalized = true;
        // If SDK initialization replaced an early method table, chain the final
        // one too. At most one extra layer; the private action is never rerouted.
        installed.clear();
        install();
    }

    private static Object redirect(Object argument) {
        if (!(argument instanceof Intent)) return null;
        Intent original = (Intent) argument;
        Intent web = original;
        if (Intent.ACTION_CHOOSER.equals(original.getAction())) {
            try {
                web = original.getParcelableExtra(Intent.EXTRA_INTENT);
            } catch (RuntimeException ignored) {
                return null;
            }
            if (web == null) return null;
        }
        if (!GameWebPolicy.contain(web.getAction(), web.getDataString(), null)) return null;
        // Every authentication entry — Facebook, Twitter/X and
        // generic OAuth alike — opens in the loader's own web
        // login screen, the one path that completes on device.
        // The game's embedded handler is no longer preferred:
        // inside the container it cannot reach provider apps
        // (the Facebook dialog path failed there), so that whole
        // branch is gone. An explicit outside-browser or game
        // target is replaced the same way, never handed back.
        Log.i(TAG, "Keeping a game web request inside the loader");
        return new Intent().setComponent(new ComponentName(BuildConfig.APPLICATION_ID, GameWebLoginActivity.class.getName()))
                .setAction(GameWebPolicy.ACTION).setData(web.getData())
                .setFlags(original.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK);
    }
}
