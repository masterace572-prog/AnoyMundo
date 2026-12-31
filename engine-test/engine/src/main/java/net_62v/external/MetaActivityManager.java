// reverse by :- ZervexTeam Baap Of Featurestic xhut
package net_62v.external;

import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

import com.featurestic.mundo.core.GameNetworkOptimizer;
import com.featurestic.mundo.core.MundoEngine;
import com.featurestic.mundo.supervisor.MundoKeepAliveService;

import java.util.ArrayList;
import java.util.List;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/** Public facade for launching and querying virtual applications. */
public final class MetaActivityManager {

    private MetaActivityManager() {
    }

    public static void acquirePreloadNextProcess() {
        MundoEngine.preloadNextProcess();
    }

    public static void initialize() {
        MundoEngine.preloadNextProcess();
    }

    public static List<ActivityManager.RunningAppProcessInfo> getRunningProcessInfo(
            String filter) {
        ArrayList<ActivityManager.RunningAppProcessInfo> result = new ArrayList<>();
        Context context = MundoEngine.getHostContext();
        if (context != null) {
            try {
                ActivityManager am =
                        (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
                if (am != null && am.getRunningAppProcesses() != null) {
                    for (ActivityManager.RunningAppProcessInfo info : am.getRunningAppProcesses()) {
                        String processName = info.processName;
                        if (processName != null
                                && (filter == null || processName.contains(filter))) {
                            result.add(info);
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return result;
    }

    public static boolean isAppRunning(String packageName) {
        // In-process engine: the guest has no OS process entry, so the
        // compiled SDK's process-list answer is replaced by the virtual
        // session state (tracked guest activities / guest Application).
        // Without this, callers polling "did the game start" always saw
        // "not running" and reported a launch failure.
        if (MundoEngine.isGuestSessionActive(packageName)) {
            return true;
        }
        List<ActivityManager.RunningAppProcessInfo> info = getRunningProcessInfo(packageName);
        return info != null && !info.isEmpty();
    }

    public static void killAllApps() {
        String active = MundoEngine.getActivePackage();
        if (active != null && !active.isEmpty()) {
            MundoEngine.forceStopApp(active, 0);
        }
        MundoKeepAliveService.stop(MundoEngine.getHostContext());
        GameNetworkOptimizer.releaseWifiLock();
    }

    public static void killAppByPkg(String packageName) {
        if (packageName == null) {
            return;
        }
        // In-process engine: there is no guest process to kill; stopping
        // the virtual app means finishing its activities (the same
        // observable result as the compiled SDK's process kill).
        if (packageName.equals(MundoEngine.getActivePackage())) {
            MundoEngine.forceStopApp(packageName, 0);
            return;
        }
        Context context = MundoEngine.getHostContext();
        if (context == null) {
            return;
        }
        try {
            ActivityManager am =
                    (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                am.killBackgroundProcesses(packageName);
            }
        } catch (Throwable ignored) {
        }
        MundoKeepAliveService.stop(MundoEngine.getHostContext());
        GameNetworkOptimizer.releaseWifiLock();
    }

    public static void launchApp(String packageName) {
        MundoEngine.launchVirtualApp(MundoEngine.getHostContext(), packageName, 0);
    }

    public static void launchApp(String packageName, String userId) {
        int user;
        try {
            user = Integer.parseInt(userId);
        } catch (Throwable ignored) {
            user = 0;
        }
        MundoEngine.launchVirtualApp(MundoEngine.getHostContext(), packageName, user);
    }

    public static void launchAppWithSplash(Context context, String packageName) {
        MundoEngine.launchVirtualApp(context, packageName, 0);
    }

    public static void launchIntent(Intent intent) {
        Context context = MundoEngine.getHostContext();
        if (context == null || intent == null) {
            return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    private static int parseUser(String userId) {
        try {
            return Integer.parseInt(userId);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /** Compiled-SDK contract: user-aware running check (user 0 only here). */
    public static boolean isAppRunning(String packageName, String userId) {
        return isAppRunning(packageName);
    }

    /** Compiled-SDK contract: launch an intent inside the virtual user. */
    public static void launchIntent(Intent intent, String userId) {
        if (intent == null) {
            return;
        }
        int user = parseUser(userId);
        String pkg = intent.getPackage();
        if (pkg == null && intent.getComponent() != null) {
            pkg = intent.getComponent().getPackageName();
        }
        Context context = MundoEngine.getHostContext();
        if (pkg != null && MundoEngine.isAppInstalled(pkg, user)) {
            MundoEngine.launchVirtualApp(context, pkg, user, intent);
            return;
        }
        if (context != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }

    /** Compiled-SDK contract: foreground the already-running virtual app. */
    public static void launchActivityExistingAppProcess(String packageName, String userId) {
        if (packageName == null) {
            return;
        }
        if (isAppRunning(packageName)) {
            MundoEngine.launchVirtualApp(
                    MundoEngine.getHostContext(), packageName, parseUser(userId));
        }
    }

    /**
     * Compiled-SDK contract: build the splash/stub launch intent for a
     * virtual app without starting it. Mirrors MundoEngine.launchVirtualApp.
     */
    public static Intent obtainSplashLaunchIntent(String packageName, Context context) {
        Context ctx = context != null ? context : MundoEngine.getHostContext();
        if (ctx == null || packageName == null) {
            return null;
        }
        MundoEngine.VirtualAppRecord record = MundoEngine.getAppRecord(packageName, 0);
        if (record == null && MundoEngine.cloneOrLinkHostApp(packageName, 0)) {
            record = MundoEngine.getAppRecord(packageName, 0);
        }
        if (record == null) {
            return null;
        }
        try {
            Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(packageName);
            int slot = Math.abs(packageName.hashCode()) % MundoEngine.STUB_COUNT;
            Class<?> stub = Class.forName(
                    "com.featurestic.mundo.manifest.MundoStubActivity$P" + slot);
            Intent intent = new Intent(ctx, stub);
            intent.putExtra(MundoEngine.EXTRA_TARGET_PKG, packageName);
            intent.putExtra(MundoEngine.EXTRA_SOURCE_DIR, record.sourceDir);
            intent.putExtra(MundoEngine.EXTRA_NATIVE_LIB_DIR, record.nativeLibDir);
            intent.putExtra(MundoEngine.EXTRA_USER_ID, 0);
            if (launch != null) {
                intent.putExtra(MundoEngine.EXTRA_REAL_INTENT, launch);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            return intent;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
