// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine;

import android.app.Application;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;

import com.featurestic.mundo.core.MundoEngine;
import com.featurestic.mundo.core.MundoInstrumentation;
import com.featurestic.mundo.core.GameNetworkOptimizer;
import com.featurestic.mundo.core.MundoDisplayProfile;
import com.featurestic.mundo.core.MundoNative;
import com.featurestic.mundo.engine.nativebridge.NativeCore;
import com.featurestic.mundo.auth.GuestRuntimeState;
import com.featurestic.mundo.manifest.MundoStubActivity;

import com.featurestic.mundo.supervisor.MundoKeepAliveService;

import net_62v.external.IMundoProcessCallback;
import net_62v.external.MetaCore;

import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import dalvik.system.PathClassLoader;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Bootstraps a guest APK inside the host process.
 *
 * <p>Flow:</p>
 * <ol>
 *   <li>Apply hidden-API exemptions and install the framework Binder proxies.</li>
 *   <li>Create sandbox data directories and initialize optional native VFS.</li>
 *   <li>Build a {@link PathClassLoader} over the guest APK source directory and
 *       shared libraries.</li>
 *   <li>Rewrite the guest {@link ApplicationInfo} / {@code LoadedApk} data
 *       paths so the framework sees the sandbox, not the real app data.</li>
 *   <li>Instantiate the guest {@link Application} through the live host
 *       {@code Instrumentation}, attach it to the {@code LoadedApk} and call
 *       {@code onCreate()}.</li>
 *   <li>Install {@link MundoInstrumentation} and re-launch a final stub that
 *       the instrumentation resolves to the guest's real Activity.</li>
 * </ol>
 */
public final class VirtualProcessBootstrap {

    private static final String TAG = "MundoRuntime";

    private static final int GET_PACKAGE_FLAGS = PackageManager.GET_ACTIVITIES
            | PackageManager.GET_META_DATA | PackageManager.MATCH_DISABLED_COMPONENTS;

    /** bootstrap() failed; the stub must report the failure and finish. */
    public static final int BOOTSTRAP_FAILED = 0;
    /** bootstrap() spawned the final stub; this stub finishes quietly. */
    public static final int BOOTSTRAP_SPAWNED_FINAL = 1;
    /** This stub is the final stub hosting the guest activity; it stays. */
    public static final int BOOTSTRAP_STAY = 2;

    private static volatile boolean sBootstrapped;
    private static volatile String sBootstrappedPackage = "";
    private static volatile Application sVirtualApplication;
    private static volatile Context sProcessContext;
    private static volatile PathClassLoader sVirtualClassLoader;
    private static volatile File sRealExternalStorageDirectory;

    private VirtualProcessBootstrap() {
    }

    public static Application getVirtualApplication() {
        return sVirtualApplication;
    }

    public static Context getProcessContext() {
        return sProcessContext;
    }

    public static PathClassLoader getVirtualClassLoader() {
        return sVirtualClassLoader;
    }

    /**
     * Entry point called from {@link MundoStubActivity#onCreate(Bundle)}.
     *
     * @return {@link #BOOTSTRAP_STAY} if this stub hosts the guest activity
     * and should stay alive, {@link #BOOTSTRAP_SPAWNED_FINAL} if the final
     * stub was spawned and this stub should finish quietly, or
     * {@link #BOOTSTRAP_FAILED} on failure.
     */
    public static synchronized int bootstrap(MundoStubActivity stub, String targetPkg,
                                                 String sourceDir, String nativeLibDir,
                                                 int userId, Intent realIntent) {
        if (stub == null || targetPkg == null || targetPkg.trim().isEmpty()) {
            return BOOTSTRAP_FAILED;
        }
        final String guestPkg = targetPkg.trim();
        sProcessContext = stub.getApplicationContext() != null
                ? stub.getApplicationContext() : stub;
        GuestRuntimeState.guestContext = sProcessContext;

        // Sandbox directories. Guest internal data stays in the host sandbox:
        //   files/mundo_sandbox/user_<N>/<guest>
        MundoEngine.ensureSandboxDataDir(guestPkg, userId);
        File dataDir = MundoEngine.obtainAppDataDir(guestPkg, userId);
        try {
            stub.getExternalFilesDir(null);
            stub.getExternalCacheDir();
            stub.getObbDir();
        } catch (Throwable ignored) {
        }
        // Shared-storage root for guest OBB/data mirrors:
        //   /storage/emulated/0/SdCard/Android/obb/<guest>
        //   /storage/emulated/0/SdCard/Android/data/<guest>
        // Cache the real external storage root before the native Environment
        // redirect is installed (after that, getExternalStorageDirectory()
        // resolves to the SdCard root).
        if (sRealExternalStorageDirectory == null) {
            sRealExternalStorageDirectory = MundoEngine.getRealExternalStorageDirectory();
        }
        File realExternalRoot = sRealExternalStorageDirectory != null
                ? sRealExternalStorageDirectory : Environment.getExternalStorageDirectory();
        File hostExternalRoot = new File(realExternalRoot, MundoEngine.EXTERNAL_SDCARD_DIR_NAME);
        if (!hostExternalRoot.exists()) {
            hostExternalRoot.mkdirs();
        }
        MundoEngine.setExternalRootDirectory(hostExternalRoot.getAbsolutePath());
        NativeCore.setExternalStorageRoot(hostExternalRoot.getAbsolutePath());
        MundoEngine.cleanupOrphanHostObbTree();
        MundoEngine.migrateLegacyExternalData(guestPkg, userId);
        MundoEngine.ensureAppExternalSandboxDirs(guestPkg, userId);
        MundoEngine.prepareGuestObbAsync(guestPkg);
        File obbDir = MundoEngine.obtainAppObbDir(guestPkg);
        File externalDataDir = MundoEngine.obtainAppExternalStorageDir(guestPkg, userId);
        Log.i(TAG, "Shared storage root=" + hostExternalRoot.getAbsolutePath()
                + " obb=" + obbDir.getAbsolutePath()
                + " data=" + externalDataDir.getAbsolutePath());

        // Optional native layer (path redirection / hidden API help).
        // Exemption must be applied BEFORE the native hooks look up hidden
        // UnixFileSystem/Linux methods on Android 16.
        HiddenApiExemptions.exempt();
        if (MundoNative.isLoaded()) {
            try {
                MundoNative.nativeInit(stub.getPackageName(), guestPkg,
                        dataDir.getAbsolutePath(), obbDir.getAbsolutePath());
                MundoNative.noteVfsHooksInstalled(MundoNative.nativeInstallVfsHooks());
            } catch (Throwable t) {
                Log.w(TAG, "nativeInit failed", t);
            }
        }
        HiddenApiExemptions.exempt();
        BinderHooks.install(stub, guestPkg, userId);
        GameNetworkOptimizer.prewarmAsync();

        boolean alreadyBootstrapped = sBootstrapped && guestPkg.equals(sBootstrappedPackage);
        if (!alreadyBootstrapped) {
            final boolean previousBootstrapped = sBootstrapped;
            final String previousPackage = sBootstrappedPackage;
            sBootstrapped = true;
            try {
                // Apply the display/device profile before the guest
                // Application is created so its earliest capability checks
                // (device model, refresh rate) already see the unlock.
                MundoDisplayProfile.applyForGuest(stub, guestPkg);
                bootstrapProcess(stub, guestPkg, sourceDir, nativeLibDir, dataDir);
                sBootstrappedPackage = guestPkg;
            } catch (Throwable t) {
                Log.e(TAG, "bootstrapProcess failed for " + guestPkg, t);
                if (!previousBootstrapped) {
                    MundoDisplayProfile.restore();
                }
                sBootstrapped = previousBootstrapped;
                sBootstrappedPackage = previousPackage;
                return BOOTSTRAP_FAILED;
            }
        }
        // Re-apply on every bootstrap (idempotent while applied): after a
        // force-stop the profile was restored, but this process stays
        // bootstrapped, so a same-process relaunch would otherwise run
        // the guest without the display/device profile.
        MundoDisplayProfile.applyForGuest(stub, guestPkg);
        // Covers the loader's launch path (splash intent -> stub bootstrap),
        // which never passes through launchVirtualApp: without this the
        // session ran with no background protection at all.
        MundoKeepAliveService.start(stub);
        return launchFinalStub(stub, guestPkg, sourceDir, nativeLibDir, userId,
                realIntent, alreadyBootstrapped);
    }

    private static void bootstrapProcess(MundoStubActivity stub, String guestPkg,
                                         String sourceDir, String nativeLibDir,
                                         File dataDir) throws Exception {
        PackageInfo info = loadPackageInfo(stub, guestPkg, sourceDir);
        if (info == null || info.applicationInfo == null) {
            throw new IllegalStateException("Unable to load PackageInfo for " + guestPkg);
        }
        ApplicationInfo appInfo = info.applicationInfo;
        String source = sourceDir != null && !sourceDir.isEmpty()
                ? sourceDir : firstNonEmpty(appInfo.publicSourceDir, appInfo.sourceDir);
        if (source == null || source.isEmpty()) {
            throw new IllegalStateException("Guest APK source path unavailable for " + guestPkg);
        }
        String nativeDir = nativeLibDir != null && !nativeLibDir.isEmpty()
                ? nativeLibDir : appInfo.nativeLibraryDir;
        appInfo.sourceDir = source;
        appInfo.publicSourceDir = source;
        if (nativeDir != null && !nativeDir.isEmpty()) {
            appInfo.nativeLibraryDir = nativeDir;
        }
        PackageState.updatePackageInfo(info);

        StringBuilder classPath = new StringBuilder(source);
        String[] shared = appInfo.sharedLibraryFiles;
        if (shared != null) {
            for (String path : shared) {
                if (path != null && !path.isEmpty()) {
                    classPath.append(File.pathSeparator).append(path);
                }
            }
        }
        File legacy = new File("/system/framework/org.apache.http.legacy.jar");
        if (legacy.exists() && classPath.indexOf("org.apache.http.legacy.jar") < 0) {
            classPath.append(File.pathSeparator).append(legacy.getAbsolutePath());
        }

        ClassLoader parent = stub.getClassLoader() != null
                ? stub.getClassLoader().getParent() : ClassLoader.getSystemClassLoader();
        PathClassLoader loader;
        if (Build.VERSION.SDK_INT >= 26) {
            loader = new PathClassLoader(classPath.toString(), nativeDir, parent);
        } else {
            loader = new PathClassLoader(classPath.toString(), parent);
        }
        sVirtualClassLoader = loader;
        bindLoadedApkAndApplication(stub, appInfo, loader, dataDir, source);
        notifyProcessCreated(guestPkg);
    }

    private static PackageInfo loadPackageInfo(MundoStubActivity stub, String guestPkg,
                                               String sourceDir) {
        PackageManager pm = stub.getPackageManager();
        try {
            return pm.getPackageInfo(guestPkg, GET_PACKAGE_FLAGS);
        } catch (Throwable directError) {
            // Fall back to parsing the APK file for archive apps registered by path.
            try {
                if (sourceDir != null && !sourceDir.isEmpty()) {
                    PackageInfo archive = pm.getPackageArchiveInfo(sourceDir, GET_PACKAGE_FLAGS);
                    if (archive != null && archive.applicationInfo != null) {
                        archive.applicationInfo.sourceDir = sourceDir;
                        archive.applicationInfo.publicSourceDir = sourceDir;
                        return archive;
                    }
                }
            } catch (Throwable parseError) {
                Log.e(TAG, "getPackageArchiveInfo failed", parseError);
            }
            Log.e(TAG, "getPackageInfo failed for " + guestPkg, directError);
            return null;
        }
    }

    private static void bindLoadedApkAndApplication(MundoStubActivity stub,
                                                    ApplicationInfo appInfo,
                                                    ClassLoader loader,
                                                    File dataDir,
                                                    String sourceDir) throws Exception {
        Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
        Method currentMethod = activityThreadClass.getDeclaredMethod("currentActivityThread");
        currentMethod.setAccessible(true);
        Object activityThread = currentMethod.invoke(null);
        if (activityThread == null) {
            throw new IllegalStateException("ActivityThread.currentActivityThread() is null");
        }

        String sandboxPath = dataDir.getAbsolutePath();
        appInfo.dataDir = sandboxPath;
        appInfo.deviceProtectedDataDir = sandboxPath;
        try {
            Field credential = findField(ApplicationInfo.class, "credentialProtectedDataDir");
            if (credential != null) {
                credential.setAccessible(true);
                credential.set(appInfo, sandboxPath);
            }
        } catch (Throwable ignored) {
        }

        Class<?> compatClass = Class.forName("android.content.res.CompatibilityInfo");
        Field defaultCompat = compatClass.getDeclaredField("DEFAULT_COMPATIBILITY_INFO");
        defaultCompat.setAccessible(true);
        Object compatInfo = defaultCompat.get(null);

        Method getPackageInfoNoCheck = activityThreadClass.getDeclaredMethod(
                "getPackageInfoNoCheck", ApplicationInfo.class, compatClass);
        getPackageInfoNoCheck.setAccessible(true);
        Object loadedApk = getPackageInfoNoCheck.invoke(activityThread, appInfo, compatInfo);

        Context appContext = stub;
        if (loadedApk != null) {
            String[] fileFields = {"mDataDirFile", "mDeviceProtectedDataDirFile",
                    "mCredentialProtectedDataDirFile"};
            for (String fieldName : fileFields) {
                try {
                    Field field = findField(loadedApk.getClass(), fieldName);
                    if (field != null) {
                        field.setAccessible(true);
                        field.set(loadedApk, dataDir);
                    }
                } catch (Throwable ignored) {
                }
            }
            try {
                Field dataDirField = findField(loadedApk.getClass(), "mDataDir");
                if (dataDirField != null) {
                    dataDirField.setAccessible(true);
                    dataDirField.set(loadedApk, sandboxPath);
                }
            } catch (Throwable ignored) {
            }
            Field classLoaderField = findField(loadedApk.getClass(), "mClassLoader");
            if (classLoaderField != null) {
                classLoaderField.setAccessible(true);
                classLoaderField.set(loadedApk, loader);
            }
            Field mPackagesField = activityThreadClass.getDeclaredField("mPackages");
            mPackagesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> packages = (Map<String, Object>) mPackagesField.get(activityThread);
            if (packages != null) {
                packages.put(appInfo.packageName, new WeakReference<>(loadedApk));
            }

            Context created = createAppContext(activityThreadClass, activityThread, loadedApk, stub);
            if (created != null) {
                appContext = created;
            }
            BinderHooks.applyHostIdentity(appContext);

            try {
                Field instrumentationField =
                        activityThreadClass.getDeclaredField("mInstrumentation");
                instrumentationField.setAccessible(true);
                Instrumentation instrumentation =
                        (Instrumentation) instrumentationField.get(activityThread);
                if (instrumentation != null) {
                    String applicationClassName = appInfo.className == null
                            || appInfo.className.isEmpty()
                            ? "android.app.Application" : appInfo.className;
                    Application app = instrumentation.newApplication(loader,
                            applicationClassName, appContext);
                    if (app != null) {
                        wrapApplicationBase(app);
                        try {
                            Field mApplication = findField(loadedApk.getClass(), "mApplication");
                            if (mApplication != null) {
                                mApplication.setAccessible(true);
                                mApplication.set(loadedApk, app);
                            }
                        } catch (Throwable ignored) {
                        }
                        sVirtualApplication = app;
                        GuestRuntimeState.guestApplication = app;
                        GuestRuntimeState.guestContext = appContext;
                        GuestRuntimeState.installGoogleSignInCallback();
                        MundoInstrumentation.install(activityThread, loader, app,
                                stub.getPackageName(), appInfo.packageName, sourceDir);
                        Log.i(TAG, "Calling guest Application.onCreate()");
                        app.onCreate();
                        Log.i(TAG, "Guest Application.onCreate() completed");
                    } else {
                        Log.e(TAG, "Instrumentation.newApplication returned null");
                    }
                }
            } catch (Throwable t) {
                Log.e(TAG, "newApplication/onCreate failed", t);
            }
        }

        if (sVirtualApplication == null) {
            // Keep the instrumentation swapped even when Application creation failed,
            // so a later launch can still try to resolve guest activities.
            GuestRuntimeState.guestApplication = null;
            GuestRuntimeState.guestContext = appContext;
            GuestRuntimeState.installGoogleSignInCallback();
            MundoInstrumentation.install(activityThread, loader, null,
                    stub.getPackageName(), appInfo.packageName, sourceDir);
        }
    }

    private static void wrapApplicationBase(Application app) {
        if (app == null) {
            return;
        }
        try {
            Context base = app.getBaseContext();
            if (base != null && !(base instanceof VirtualStorageContext)) {
                Field mBase = findField(app.getClass(), "mBase");
                if (mBase != null) {
                    mBase.setAccessible(true);
                    mBase.set(app, new VirtualStorageContext(base));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "wrapApplicationBase failed", t);
        }
    }

    private static Context createAppContext(Class<?> activityThreadClass, Object activityThread,
                                            Object loadedApk, Context fallback) {
        try {
            Method create = Class.forName("android.app.ContextImpl").getDeclaredMethod(
                    "createAppContext", activityThreadClass, loadedApk.getClass());
            create.setAccessible(true);
            Object context = create.invoke(null, activityThread, loadedApk);
            if (context instanceof Context) {
                Log.i(TAG, "Created ContextImpl for " + PackageState.guestPackage);
                return (Context) context;
            }
        } catch (Throwable t) {
            Log.w(TAG, "createAppContext failed, using host context", t);
        }
        return fallback;
    }

    private static void notifyProcessCreated(String guestPkg) {
        IMundoProcessCallback lifecycle = MetaCore.getProcessLifecycleCallback();
        if (lifecycle != null) {
            try {
                lifecycle.onCreate(guestPkg, guestPkg);
            } catch (Throwable ignored) {
            }
        }
        for (Object callback : MundoEngine.getCallbacks()) {
            if (callback instanceof IMundoProcessCallback && callback != lifecycle) {
                try {
                    ((IMundoProcessCallback) callback).onCreate(guestPkg, guestPkg);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static int launchFinalStub(MundoStubActivity stub, String guestPkg,
                                           String sourceDir, String nativeLibDir,
                                           int userId, Intent realIntent,
                                           boolean wasBootstrapped) {
        Intent current = stub.getIntent();
        boolean alreadyFinal = current != null
                && current.getBooleanExtra(MundoEngine.EXTRA_FINAL_STUB, false);
        if (alreadyFinal && wasBootstrapped) {
            // The final stub reached onCreate() even though the virtual loader was
            // already active. Avoid an endless relaunch loop.
            Log.w(TAG, "Final stub fell back to stub activity; not relaunching");
            return BOOTSTRAP_STAY;
        }

        Intent launch = realIntent;
        if (launch == null) {
            try {
                launch = stub.getPackageManager().getLaunchIntentForPackage(guestPkg);
            } catch (Throwable ignored) {
            }
        }
        if (launch == null) {
            Log.e(TAG, "No launch Intent available for " + guestPkg);
            return alreadyFinal ? BOOTSTRAP_STAY : BOOTSTRAP_FAILED;
        }

        // Use a different proxy slot than the bootstrap stub: stubs share one
        // task and reusing the same component would deliver onNewIntent to the
        // currently finishing stub instead of launching a new activity.
        int slot = (Math.abs(guestPkg.hashCode()) + 1) % MundoEngine.STUB_COUNT;
        Intent next = new Intent();
        next.setClassName(stub.getPackageName(),
                "com.featurestic.mundo.manifest.MundoStubActivity$P" + slot);
        next.putExtra(MundoEngine.EXTRA_TARGET_PKG, guestPkg);
        next.putExtra(MundoEngine.EXTRA_SOURCE_DIR, sourceDir);
        next.putExtra(MundoEngine.EXTRA_NATIVE_LIB_DIR, nativeLibDir);
        next.putExtra(MundoEngine.EXTRA_USER_ID, userId);
        next.putExtra(MundoEngine.EXTRA_REAL_INTENT, launch);
        next.putExtra(MundoEngine.EXTRA_FINAL_STUB, true);
        next.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            stub.startActivity(next);
            return BOOTSTRAP_SPAWNED_FINAL;
        } catch (Throwable t) {
            Log.e(TAG, "launchFinalStub failed", t);
            return BOOTSTRAP_FAILED;
        }
    }

    private static int countChildren(File dir) {
        if (dir == null) {
            return -1;
        }
        File[] children = dir.listFiles();
        return children != null ? children.length : -1;
    }

    private static String firstNonEmpty(String a, String b) {
        if (a != null && !a.isEmpty()) {
            return a;
        }
        return b;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
