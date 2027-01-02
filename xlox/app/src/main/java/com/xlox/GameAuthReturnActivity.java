package com.xlox;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.xlox.utils.GameLoginRouter;
import com.xlox.utils.GameWebCallbackBridge;
import com.xlox.utils.GameWebPolicy;
import com.xlox.utils.GameWebTrace;

import net_62v.external.MetaActivityManager;
import net_62v.external.MetaPackageManager;

import java.util.List;

/**
 * Translucent return trampoline for non-AAR OAuth custom schemes opened in a
 * real browser / Custom Tab (such as X/Twitter iTOP, Discord, and Google).
 *
 * <p>Delivers verified callback URIs straight through the live same-UID
 * {@link GameWebCallbackBridge} inside the virtual BGMI process, avoiding
 * {@code MundoIntermediary}'s silent drop of bare non-{@code fbconnect}
 * {@code ACTION_VIEW} intents. No tokens, paths, or query values are logged
 * or persisted, and grant flags/parcelables are never copied.</p>
 */
public final class GameAuthReturnActivity extends Activity {
    private static final String TAG = "GameAuthReturn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean delivered = handleReturn(getIntent());
        closeTrampoline(delivered);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        boolean delivered = handleReturn(intent);
        closeTrampoline(delivered);
    }

    private void closeTrampoline(boolean delivered) {
        if (delivered) {
            finishAffinity();
        } else {
            finish();
        }
        overridePendingTransition(0, 0);
    }

    private boolean handleReturn(Intent intent) {
        if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction())) return false;
        Uri data = intent.getData();
        if (data == null || data.isOpaque() || data.getEncodedUserInfo() != null
                || data.getEncodedAuthority() == null || data.getEncodedAuthority().isEmpty()) {
            return false;
        }
        String scheme = data.getScheme();
        String raw = data.toString();
        if (!GameWebPolicy.isExternalReturnScheme(scheme) || !GameWebPolicy.mayBeCallback(raw)) {
            return false;
        }

        String summary = GameWebPolicy.callbackSummary(raw);
        String keys = GameWebPolicy.callbackKeyNames(raw);
        Bundle safeExtras = toPrimitiveBundle(intent);
        IBinder bridge = GameWebCallbackBridge.getPendingHostBridge();
        GameWebTrace.append(this, "extcb:" + summary + ":b=" + (bridge != null ? 1 : 0)
                + (keys.isEmpty() ? "" : ":k=" + keys));

        int bridgeStatus = -1;
        if (bridge != null) {
            bridgeStatus = GameWebCallbackBridge.deliver(bridge, data, null, safeExtras, false);
            if (bridgeStatus == GameWebCallbackBridge.STATUS_DIRECT_DELIVERED
                    || bridgeStatus == GameWebCallbackBridge.STATUS_ACTIVITY
                    || bridgeStatus == GameWebCallbackBridge.STATUS_APP) {
                Log.i(TAG, "External OAuth return delivered in guest process");
                GameWebTrace.append(this, "extbs=" + bridgeStatus + ":via=bridge");
                GameWebCallbackBridge.markExternalReturnHandled();
                bringGameToFront(bridge);
                return true;
            }
            Log.w(TAG, "Guest bridge status=" + bridgeStatus);
        }

        if (bridgeStatus == GameWebCallbackBridge.STATUS_NO_HANDLER) {
            GameWebTrace.append(this, "extbs=" + bridgeStatus + ":via=nohandler");
            return false;
        }

        ComponentName target = resolveGuestHandler(data);
        if (target != null) {
            try {
                Intent scoped = new Intent(Intent.ACTION_VIEW, data);
                scoped.setComponent(target);
                scoped.addCategory(Intent.CATEGORY_DEFAULT);
                scoped.addCategory(Intent.CATEGORY_BROWSABLE);
                copyPrimitiveExtras(intent, scoped);
                scoped.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                MetaActivityManager.launchIntent(scoped, GameLoginRouter.USER);
                Log.i(TAG, "External OAuth return delivered via direct virtual launch");
                GameWebTrace.append(this, "extbs=" + bridgeStatus + ":via=direct");
                GameWebCallbackBridge.markExternalReturnHandled();
                return true;
            } catch (RuntimeException ignored) {
                Log.w(TAG, "Direct external OAuth return unavailable");
            }
        }
        GameWebTrace.append(this, "extbs=" + bridgeStatus + ":via=none");
        return false;
    }

    /** Brings the waiting virtual BGMI task in front of the Custom Tab immediately. */
    private void bringGameToFront(IBinder bridge) {
        int taskId = GameWebCallbackBridge.getGuestTaskId(bridge);
        if (taskId > 0) {
            try {
                android.app.ActivityManager am =
                        (android.app.ActivityManager) getSystemService(android.content.Context.ACTIVITY_SERVICE);
                if (am != null) {
                    am.moveTaskToFront(taskId, 0);
                    GameWebTrace.append(this, "fg=t" + taskId);
                    return;
                }
            } catch (RuntimeException | Error ignored) {
                // Fall back to container foregrounding below.
            }
        }
        try {
            if (MetaActivityManager.isAppRunning(GameLoginRouter.GAME, GameLoginRouter.USER)) {
                MetaActivityManager.launchActivityExistingAppProcess(GameLoginRouter.GAME, GameLoginRouter.USER);
                GameWebTrace.append(this, "fg=proc");
            }
        } catch (RuntimeException ignored) {
            GameWebTrace.append(this, "fg=none");
        }
    }

    private ComponentName resolveGuestHandler(Uri uri) {
        Intent[] probes = new Intent[]{
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_BROWSABLE)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
                        .addCategory(Intent.CATEGORY_DEFAULT),
                new Intent(Intent.ACTION_VIEW, uri).setPackage(GameLoginRouter.GAME)
        };
        int[] flagOrder = new int[]{PackageManager.MATCH_DEFAULT_ONLY, 0};
        for (int flags : flagOrder) {
            for (Intent probe : probes) {
                try {
                    List<ResolveInfo> list = GameWebCallbackBridge.queryVirtualActivities(probe, null, flags);
                    if (list != null) {
                        for (ResolveInfo resolve : list) {
                            if (resolve != null && GameWebCallbackBridge.isEligibleHandler(resolve.activityInfo)) {
                                return new ComponentName(resolve.activityInfo.packageName, resolve.activityInfo.name);
                            }
                        }
                    }
                } catch (RuntimeException ignored) {
                    // Fall through to resolveActivityInfo.
                }
            }
        }
        for (Intent probe : probes) {
            try {
                ActivityInfo info = MetaPackageManager.resolveActivityInfo(probe);
                if (GameWebCallbackBridge.isEligibleHandler(info)) {
                    return new ComponentName(info.packageName, info.name);
                }
            } catch (RuntimeException ignored) {
                // Continue.
            }
        }
        return null;
    }

    private static Bundle toPrimitiveBundle(Intent source) {
        Bundle extras = source.getExtras();
        if (extras == null) return null;
        Bundle out = new Bundle();
        for (String key : extras.keySet()) {
            if (key == null || key.startsWith("android.") || key.startsWith("androidx.")
                    || "browser_fallback_url".equals(key)) continue;
            Object obj = extras.get(key);
            if (obj instanceof String) out.putString(key, (String) obj);
            else if (obj instanceof Boolean) out.putBoolean(key, ((Boolean) obj).booleanValue());
            else if (obj instanceof Integer) out.putInt(key, ((Integer) obj).intValue());
            else if (obj instanceof Long) out.putLong(key, ((Long) obj).longValue());
        }
        return out.isEmpty() ? null : out;
    }

    private static void copyPrimitiveExtras(Intent source, Intent target) {
        Bundle extras = source.getExtras();
        if (extras == null) return;
        for (String key : extras.keySet()) {
            if (key == null || key.startsWith("android.") || key.startsWith("androidx.")
                    || "browser_fallback_url".equals(key)) continue;
            Object obj = extras.get(key);
            if (obj instanceof String) target.putExtra(key, (String) obj);
            else if (obj instanceof Boolean) target.putExtra(key, ((Boolean) obj).booleanValue());
            else if (obj instanceof Integer) target.putExtra(key, ((Integer) obj).intValue());
            else if (obj instanceof Long) target.putExtra(key, ((Long) obj).longValue());
        }
    }
}
