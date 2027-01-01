// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.core;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Environment;
import android.os.IBinder;
import android.util.Log;
import android.view.ContextThemeWrapper;

import com.featurestic.mundo.engine.BinderHooks;
import com.featurestic.mundo.engine.VirtualStorageContext;
import com.featurestic.mundo.auth.GoogleSignInHelper;
import com.featurestic.mundo.auth.FacebookWebViewViewportFix;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Instrumentation shim installed into {@code ActivityThread.mInstrumentation}.
 *
 * <p>It swaps the guest APK's resources, Application and base-context identity
 * into each virtual Activity, restores the real guest intent in place of the
 * stub launch intent, and instantiates the real guest Activity class when a
 * wrapped stub launch reaches {@code ActivityThread}.</p>
 */
public final class MundoInstrumentation extends Instrumentation {

    private static final String TAG = "MundoInst";
    private static final String EXTRA_REAL_INTENT = "mundo_real_intent";
    private static final int FLAG_ACTIVITY_NO_ANIMATION = 0x00010000;

    private final Instrumentation base;
    private final ClassLoader virtualLoader;
    private final Application virtualApp;
    private final String hostPkg;
    private final String targetPkg;
    private final String sourceDir;
    private volatile boolean guestPathsLogged;
    private volatile boolean vfsHooksInstalled;
    private static volatile Method sExecStartActivityMethod;
    private static volatile AssetManager sCachedAssetManager;
    private static volatile String sCachedAssetSourceDir;
    private static volatile Field sWrapperResourcesField;
    private static volatile Field sWrapperThemeField;
    private static volatile Field sActivityApplicationField;
    private static volatile Field sWrapperBaseField;
    private static volatile Field sBaseResourcesField;
    private static volatile Class<?> sBaseResourcesFieldClass;
    private static volatile Field sPkgInfoField;
    private static volatile Class<?> sPkgInfoFieldClass;

    public MundoInstrumentation(Instrumentation base, ClassLoader virtualLoader,
                                Application virtualApp, String hostPkg,
                                String targetPkg, String sourceDir) {
        this.base = base;
        this.virtualLoader = virtualLoader;
        this.virtualApp = virtualApp;
        this.hostPkg = hostPkg;
        this.targetPkg = targetPkg;
        this.sourceDir = sourceDir;
    }

    /** Replaces mInstrumentation on the current ActivityThread (idempotent). */
    public static void install(Object activityThread, ClassLoader virtualLoader,
                               Application virtualApp, String hostPkg,
                               String targetPkg, String sourceDir) {
        if (activityThread == null) {
            return;
        }
        try {
            Field field = activityThread.getClass().getDeclaredField("mInstrumentation");
            field.setAccessible(true);
            Instrumentation current = (Instrumentation) field.get(activityThread);
            if (current instanceof MundoInstrumentation) {
                MundoInstrumentation existing = (MundoInstrumentation) current;
                if (existing.virtualLoader == virtualLoader
                        && equals(existing.targetPkg, targetPkg)
                        && equals(existing.sourceDir, sourceDir)) {
                    return;
                }
                // A different guest is being bootstrapped in this process.
                // Re-wrap the original host Instrumentation, not our old shim.
                current = existing.base;
            }
            if (current == null) {
                current = new Instrumentation();
            }
            field.set(activityThread, new MundoInstrumentation(current, virtualLoader,
                    virtualApp, hostPkg, targetPkg, sourceDir));
            Log.i(TAG, "Installed MundoInstrumentation for " + targetPkg + " host=" + hostPkg);
        } catch (Throwable t) {
            Log.e(TAG, "install failed", t);
        }
    }

    private static boolean equals(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override
    public void callActivityOnCreate(Activity activity, Bundle savedInstanceState) {
        boolean guestActivity = activity != null && virtualLoader != null
                && activity.getClass().getClassLoader() == virtualLoader;
        if (guestActivity) {
            attachVirtualResources(activity);
            if (virtualApp != null) {
                bindVirtualApplication(activity);
            }
            restoreRealIntent(activity);
            MundoDisplayProfile.onGuestForeground(targetPkg);
        } else if (activity != null) {
            MundoDisplayProfile.onHostForeground();
        }
        if (MundoStreamproofGuard.isEnabled() && activity != null) {
            MundoStreamproofGuard.applyNow(activity);
        }
        if (activity != null && virtualLoader != null && !guestPathsLogged
                && activity.getClass().getClassLoader() == virtualLoader) {
            guestPathsLogged = true;
            logGuestPaths(activity);
        }
        if (guestActivity) {
            MundoDisplayProfile.applyToActivity(activity);
        }
        base.callActivityOnCreate(activity, savedInstanceState);
        if (guestActivity) {
            MundoEngine.registerGuestActivity(activity, targetPkg);
            try {
                FacebookWebViewViewportFix.applyIfNeeded(activity);
            } catch (Throwable ignored) {
            }
        }
        installVfsHooksOnce();
    }

    @Override
    public void callActivityOnDestroy(Activity activity) {
        if (activity != null) {
            MundoEngine.unregisterGuestActivity(activity);
        }
        base.callActivityOnDestroy(activity);
    }

    @Override
    public void callActivityOnStart(Activity activity) {
        if (activity != null && virtualLoader != null
                && activity.getClass().getClassLoader() == virtualLoader) {
            MundoDisplayProfile.onGuestForeground(targetPkg);
        } else if (activity != null) {
            MundoDisplayProfile.onHostForeground();
        }
        base.callActivityOnStart(activity);
    }

    @Override
    public void callActivityOnPause(Activity activity) {
        base.callActivityOnPause(activity);
        if (activity != null && virtualLoader != null
                && activity.getClass().getClassLoader() == virtualLoader) {
            // Guest paused: host UI coming forward must see the real
            // device identity again (loader header, device sheets).
            MundoDisplayProfile.onHostForeground();
        }
    }

    @Override
    public void callActivityOnResume(Activity activity) {
        boolean guestActivity = activity != null && virtualLoader != null
                && activity.getClass().getClassLoader() == virtualLoader;
        if (guestActivity) {
            MundoDisplayProfile.onGuestForeground(targetPkg);
        } else if (activity != null) {
            MundoDisplayProfile.onHostForeground();
        }
        installVfsHooksOnce();
        base.callActivityOnResume(activity);
        if (guestActivity) {
            // Re-request on resume: guest screens may reset the window's
            // preferred mode while navigating.
            MundoDisplayProfile.applyToActivity(activity);
        }
        if (MundoStreamproofGuard.isEnabled() && activity != null) {
            MundoStreamproofGuard.applyNow(activity);
        }
    }

    @Override
    public Activity newActivity(ClassLoader classLoader, String className, Intent intent)
            throws InstantiationException, IllegalAccessException, ClassNotFoundException {
        if (isGuestLaunch(intent) && virtualLoader != null) {
            Intent real = getRealIntent(intent);
            if (real != null && real.getComponent() != null) {
                String realClass = real.getComponent().getClassName();
                try {
                    return (Activity) virtualLoader.loadClass(realClass).newInstance();
                } catch (Throwable t) {
                    Log.e(TAG, "newActivity failed for " + realClass, t);
                }
            }
        }
        return base.newActivity(classLoader, className, intent);
    }

    /**
     * Only final stubs and guest-wrapped starts carry a real guest activity to
     * instantiate. The initial bootstrap stub also carries the launch intent as
     * EXTRA_REAL_INTENT, but must stay a stub so it can bootstrap the guest.
     */
    private static boolean isGuestLaunch(Intent intent) {
        if (intent == null || !intent.hasExtra(EXTRA_REAL_INTENT)) {
            return false;
        }
        return intent.getBooleanExtra(MundoEngine.EXTRA_FINAL_STUB, false)
                || intent.getBooleanExtra(MundoEngine.EXTRA_GUEST_LAUNCH, false);
    }

    /**
     * Wraps Activity.startActivity calls targeting the guest package so the
     * framework launches one of our stubs instead. Other intents pass through.
     */
    // No @Override: execStartActivity is a package-private hidden API absent
    // from the public SDK stub, so @Override fails against compileSdk 34.
    public Instrumentation.ActivityResult execStartActivity(Context who, IBinder contextThread,
                                            IBinder token, Activity target, Intent intent,
                                            int requestCode, Bundle options) {
        Intent dispatch = intent;
        if (intent != null && !intent.hasExtra(EXTRA_REAL_INTENT)) {
            ComponentName component = intent.getComponent();
            String pkg = component != null ? component.getPackageName() : intent.getPackage();
            if (isGoogleSignInIntent(intent, pkg, component)) {
                Intent google = new Intent();
                google.setClassName(hostPkg,
                        "com.featurestic.mundo.manifest.MundoGoogleAuthActivity");
                google.putExtra("mundo_google_target_pkg", targetPkg);
                try {
                    GoogleSignInHelper.captureClientIdFromIntent(intent);
                    GoogleSignInHelper.a(intent, targetPkg, hostPkg);
                    String clientId = GoogleSignInHelper.a;
                    if (clientId != null && !clientId.isEmpty()) {
                        google.putExtra("mundo_google_server_client_id", clientId);
                    }
                    String scopes = GoogleSignInHelper.a();
                    if (scopes != null && !scopes.isEmpty()) {
                        google.putExtra("mundo_google_scopes", scopes);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "Google sign-in intent preparation failed", t);
                }
                dispatch = google;
                Log.i(TAG, "execStartActivity routed Google Sign-In to MundoGoogleAuthActivity");
            } else if (targetPkg != null && targetPkg.equals(pkg)) {
                int slot = Math.abs(targetPkg.hashCode()) % 8;
                Intent wrapper = new Intent();
                wrapper.setClassName(hostPkg,
                        "com.featurestic.mundo.manifest.MundoStubActivity$P" + slot);
                wrapper.putExtra(EXTRA_REAL_INTENT, intent);
                wrapper.putExtra(MundoEngine.EXTRA_GUEST_LAUNCH, true);
                wrapper.addFlags(FLAG_ACTIVITY_NO_ANIMATION);
                dispatch = wrapper;
            } else if ("android.intent.action.VIEW".equals(intent.getAction())
                    && intent.getData() != null) {
                String scheme = intent.getData().getScheme();
                String host = intent.getData().getHost();
                if (("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                        && isOAuthHost(host)) {
                    Intent oauth = new Intent();
                    oauth.setClassName(hostPkg,
                            "com.featurestic.mundo.manifest.MundoOAuthBridgeActivity");
                    oauth.putExtra("mundo_oauth_url", intent.getDataString());
                    oauth.putExtra("mundo_target_pkg", targetPkg);
                    oauth.putExtra("mundo_oauth_request_code", requestCode);
                    dispatch = oauth;
                    Log.i(TAG, "execStartActivity routed OAuth URL to MundoOAuthBridgeActivity: " + host);
                }
            }
        }
        try {
            return (Instrumentation.ActivityResult) execStartActivityMethod()
                    .invoke(base, who, contextThread, token, target,
                            dispatch, Integer.valueOf(requestCode), options);
        } catch (Throwable t) {
            Log.e(TAG, "execStartActivity invoke failed", t);
            return null;
        }
    }

    private void logGuestPaths(Activity activity) {
        try {
            File ext = Environment.getExternalStorageDirectory();
            String pkg = activity.getPackageName();
            File obbDir = activity.getObbDir();
            File dataDir = activity.getExternalFilesDir(null);
            File probe = new File(new File(new File(ext, "Android/obb"), pkg),
                    "main.21735.com.pubg.imobile.obb");
            File obbProbe = new File(obbDir, "main.21735.com.pubg.imobile.obb");
            String reflEnv;
            String guestK;
            try {
                Method envGet = Environment.class.getDeclaredMethod("getExternalStorageDirectory");
                envGet.setAccessible(true);
                reflEnv = String.valueOf(envGet.invoke(null));
            } catch (Throwable t) {
                reflEnv = "ERR:" + t;
            }
            try {
                Class<?> j4d = Class.forName("j4.d", false, activity.getClass().getClassLoader());
                Method k = j4d.getDeclaredMethod("k", Context.class);
                k.setAccessible(true);
                guestK = String.valueOf(k.invoke(null, activity));
            } catch (Throwable t) {
                guestK = "ERR:" + t;
            }
            Log.i(TAG, "Guest ctx pkg=" + pkg
                    + " ext=" + ext
                    + " reflEnv=" + reflEnv
                    + " guestK=" + guestK
                    + " obbDir=" + obbDir
                    + " dataDir=" + dataDir
                    + " probeExists=" + probe.exists()
                    + " probeLen=" + probe.length()
                    + " probeRead=" + probe.canRead()
                    + " obbProbeExists=" + obbProbe.exists()
                    + " obbProbeLen=" + obbProbe.length()
                    + " obbProbeRead=" + obbProbe.canRead());
            try {
                com.featurestic.mundo.engine.nativebridge.NativeCore.debugLog(
                        "GuestCtx pkg=" + pkg + " ext=" + ext + " reflEnv=" + reflEnv
                                + " guestK=" + guestK + " obbDir=" + obbDir
                                + " dataDir=" + dataDir + " probeExists=" + probe.exists()
                                + " probeLen=" + probe.length() + " probeRead=" + probe.canRead()
                                + " obbProbeExists=" + obbProbe.exists()
                                + " obbProbeLen=" + obbProbe.length()
                                + " obbProbeRead=" + obbProbe.canRead());
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            Log.w(TAG, "logGuestPaths failed", t);
        }
    }

    private static Method execStartActivityMethod() throws Exception {
        Method method = sExecStartActivityMethod;
        if (method == null) {
            synchronized (MundoInstrumentation.class) {
                method = sExecStartActivityMethod;
                if (method == null) {
                    method = Instrumentation.class.getDeclaredMethod("execStartActivity",
                            Context.class, IBinder.class, IBinder.class,
                            Activity.class, Intent.class, Integer.TYPE, Bundle.class);
                    method.setAccessible(true);
                    sExecStartActivityMethod = method;
                }
            }
        }
        return method;
    }

    private void installVfsHooksOnce() {
        if (vfsHooksInstalled || !MundoNative.isLoaded()) {
            return;
        }
        vfsHooksInstalled = true;
        try {
            MundoNative.noteVfsHooksInstalled(MundoNative.nativeInstallVfsHooks());
        } catch (Throwable ignored) {
        }
    }

    private static AssetManager cachedAssetManager(String forSourceDir) throws Exception {
        AssetManager cached = sCachedAssetManager;
        if (cached != null && forSourceDir.equals(sCachedAssetSourceDir)) {
            return cached;
        }
        synchronized (MundoInstrumentation.class) {
            cached = sCachedAssetManager;
            if (cached != null && forSourceDir.equals(sCachedAssetSourceDir)) {
                return cached;
            }
            AssetManager created = AssetManager.class.getDeclaredConstructor().newInstance();
            Method addAssetPath = AssetManager.class.getDeclaredMethod("addAssetPath",
                    String.class);
            addAssetPath.setAccessible(true);
            addAssetPath.invoke(created, forSourceDir);
            sCachedAssetManager = created;
            sCachedAssetSourceDir = forSourceDir;
            return created;
        }
    }

    private static Field wrapperResourcesField() throws Exception {
        Field field = sWrapperResourcesField;
        if (field == null) {
            synchronized (MundoInstrumentation.class) {
                field = sWrapperResourcesField;
                if (field == null) {
                    field = ContextThemeWrapper.class.getDeclaredField("mResources");
                    field.setAccessible(true);
                    sWrapperResourcesField = field;
                }
            }
        }
        return field;
    }

    private static Field wrapperThemeField() throws Exception {
        Field field = sWrapperThemeField;
        if (field == null) {
            synchronized (MundoInstrumentation.class) {
                field = sWrapperThemeField;
                if (field == null) {
                    field = ContextThemeWrapper.class.getDeclaredField("mTheme");
                    field.setAccessible(true);
                    sWrapperThemeField = field;
                }
            }
        }
        return field;
    }

    private static Field activityApplicationField() throws Exception {
        Field field = sActivityApplicationField;
        if (field == null) {
            synchronized (MundoInstrumentation.class) {
                field = sActivityApplicationField;
                if (field == null) {
                    field = Activity.class.getDeclaredField("mApplication");
                    field.setAccessible(true);
                    sActivityApplicationField = field;
                }
            }
        }
        return field;
    }

    private static Field wrapperBaseField() throws Exception {
        Field field = sWrapperBaseField;
        if (field == null) {
            synchronized (MundoInstrumentation.class) {
                field = sWrapperBaseField;
                if (field == null) {
                    field = ContextWrapper.class.getDeclaredField("mBase");
                    field.setAccessible(true);
                    sWrapperBaseField = field;
                }
            }
        }
        return field;
    }

    private static Field baseResourcesField(Class<?> type) {
        Field field = sBaseResourcesField;
        if (field != null && sBaseResourcesFieldClass == type) {
            return field;
        }
        synchronized (MundoInstrumentation.class) {
            if (sBaseResourcesField != null && sBaseResourcesFieldClass == type) {
                return sBaseResourcesField;
            }
            Field found = findField(type, "mResources");
            if (found != null) {
                found.setAccessible(true);
            }
            sBaseResourcesField = found;
            sBaseResourcesFieldClass = type;
            return found;
        }
    }

    private static Field cachedPackageInfoField(Class<?> type) {
        Field field = sPkgInfoField;
        if (field != null && sPkgInfoFieldClass == type) {
            return field;
        }
        synchronized (MundoInstrumentation.class) {
            if (sPkgInfoField != null && sPkgInfoFieldClass == type) {
                return sPkgInfoField;
            }
            Field found = findField(type, "mPackageInfo");
            if (found != null) {
                found.setAccessible(true);
            }
            sPkgInfoField = found;
            sPkgInfoFieldClass = type;
            return found;
        }
    }

    private void attachVirtualResources(Activity activity) {
        if (sourceDir == null || sourceDir.isEmpty()) {
            return;
        }
        try {
            AssetManager assetManager = cachedAssetManager(sourceDir);
            Context rawBase = VirtualStorageContext.unwrap(activity.getBaseContext());
            Resources baseResources = rawBase.getResources();
            Resources resources = new Resources(assetManager,
                    baseResources.getDisplayMetrics(), baseResources.getConfiguration());
            Field baseResourcesField = baseResourcesField(rawBase.getClass());
            if (baseResourcesField != null) {
                baseResourcesField.set(rawBase, resources);
            }
            try {
                wrapperResourcesField().set(activity, resources);
                wrapperThemeField().set(activity, null);
            } catch (Throwable t) {
                Log.e(TAG, "ContextThemeWrapper mResources set failed", t);
            }
        } catch (Throwable t) {
            Log.e(TAG, "attachVirtualResources failed", t);
        }
    }

    private void bindVirtualApplication(Activity activity) {
        try {
            activityApplicationField().set(activity, virtualApp);
        } catch (Throwable ignored) {
        }
        try {
            Context baseContext = virtualApp.getBaseContext();
            if (baseContext == null) {
                return;
            }
            Context rawAppBase = VirtualStorageContext.unwrap(baseContext);
            Object base = wrapperBaseField().get(activity);
            if (base == null) {
                return;
            }
            if (base instanceof VirtualStorageContext) {
                base = VirtualStorageContext.unwrap((Context) base);
            }
            try {
                Field packageInfoField = cachedPackageInfoField(base.getClass());
                if (packageInfoField != null) {
                    Object packageInfo = packageInfoField.get(rawAppBase);
                    if (packageInfo != null) {
                        packageInfoField.set(base, packageInfo);
                    }
                }
            } catch (Throwable ignored) {
            }
            setStringField(base, "mBasePackageName", targetPkg);
            setStringField(base, "mOpPackageName", hostPkg);
            if (base instanceof android.content.Context) {
                BinderHooks.applyHostIdentity((android.content.Context) base);
            }
            try {
                Field classLoaderField = findField(base.getClass(), "mClassLoader");
                if (classLoaderField != null) {
                    classLoaderField.setAccessible(true);
                    classLoaderField.set(base, virtualLoader);
                }
            } catch (Throwable ignored) {
            }
            String[] dirFields = {"mDatabasesDir", "mFilesDir", "mCacheDir",
                    "mPreferencesDir", "mNoBackupFilesDir", "mCodeCacheDir"};
            for (String dirField : dirFields) {
                try {
                    Field field = findField(base.getClass(), dirField);
                    if (field != null) {
                        field.setAccessible(true);
                        field.set(base, null);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (base instanceof Context) {
                wrapperBaseField().set(activity, new VirtualStorageContext((Context) base));
            }
        } catch (Throwable ignored) {
        }
    }

    private void restoreRealIntent(Activity activity) {
        Intent intent = activity.getIntent();
        if (intent == null || !intent.hasExtra(EXTRA_REAL_INTENT)) {
            return;
        }
        intent.setExtrasClassLoader(virtualLoader);
        Intent real = getRealIntent(intent);
        if (real == null) {
            return;
        }
        real.setExtrasClassLoader(virtualLoader);
        try {
            Bundle extras = real.getExtras();
            if (extras != null) {
                extras.setClassLoader(virtualLoader);
                Object config = extras.get("config");
                if (config instanceof Bundle) {
                    ((Bundle) config).setClassLoader(virtualLoader);
                }
            }
        } catch (Throwable ignored) {
        }
        activity.setIntent(real);
        ComponentName component = real.getComponent();
        if (component != null) {
            try {
                Field mComponent = Activity.class.getDeclaredField("mComponent");
                mComponent.setAccessible(true);
                mComponent.set(activity, component);
            } catch (Throwable ignored) {
            }
            try {
                ActivityInfo info = activity.getPackageManager()
                        .getActivityInfo(component, 128);
                Field mActivityInfo = Activity.class.getDeclaredField("mActivityInfo");
                mActivityInfo.setAccessible(true);
                mActivityInfo.set(activity, info);
                if (info.screenOrientation != -1) {
                    activity.setRequestedOrientation(info.screenOrientation);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private boolean isGoogleSignInIntent(Intent intent, String pkg,
                                         ComponentName component) {
        if (intent == null) {
            return false;
        }
        if (component == null) {
            component = intent.getComponent();
        }
        String className = (component == null || component.getClassName() == null)
                ? "" : component.getClassName();
        // The guest's own bundled SignInHubActivity must launch inside the
        // guest process: its onActivityResult saves the signed-in account.
        // It fires the real GMS intent itself, which we intercept on the
        // next hop. Only a GMS-package SignInHubActivity is hijacked here.
        if (className.endsWith("SignInHubActivity")
                && targetPkg != null && targetPkg.equals(pkg)) {
            return false;
        }
        String action = intent.getAction();
        if (action != null) {
            String lowerAct = action.toLowerCase(Locale.US);
            if (lowerAct.contains("google_sign_in")
                    || lowerAct.contains("gms.auth.api.signin")
                    || lowerAct.contains("choose_account")
                    || lowerAct.contains("gms.games.sign_in")
                    || lowerAct.startsWith("com.google.android.gms.auth.")) {
                return true;
            }
            // Generic sign-in actions are only hijacked when they do not
            // target a guest-internal activity.
            boolean guestInternal = component != null && targetPkg != null
                    && targetPkg.equals(pkg);
            if (!guestInternal && lowerAct.contains("signin")) {
                return true;
            }
        }
        String lowerCls = className.toLowerCase(Locale.US);
        if ("com.google.android.gms".equals(pkg)
                && (lowerCls.contains("signin") || lowerCls.contains("accountpicker")
                || lowerCls.contains("chooseaccount"))) {
            return true;
        }
        boolean gmsPkg = "com.google.android.gms".equals(pkg)
                || (pkg != null && pkg.startsWith("com.google.android.gms.auth"));
        return gmsPkg && (className.contains("SignIn") || className.contains("Auth")
                || className.contains("GoogleSignIn")
                || className.contains(".auth.api.signin")
                || lowerCls.contains("accountpicker"));
    }

    private static boolean isOAuthHost(String host) {
        if (host == null || host.isEmpty()) {
            return false;
        }
        String lower = host.toLowerCase();
        return lower.contains("facebook.com") || lower.contains("fb.com")
                || lower.contains("twitter.com") || lower.equals("x.com")
                || lower.endsWith(".x.com") || lower.contains("globh.com")
                || lower.contains("krafton.com") || lower.contains("discord.com")
                || lower.contains("discordapp.com") || lower.contains("appleid.apple.com")
                || lower.contains("vk.com") || lower.contains("accounts.google.com")
                || lower.contains("line.me") || lower.contains("kakao.com")
                || lower.contains("tiktok.com") || lower.contains("whatsapp.com")
                || lower.contains("wa.me") || lower.contains("api.whatsapp.com")
                || lower.contains("web.whatsapp.com") || lower.contains("otpless.com");
    }

    private static Intent getRealIntent(Intent intent) {
        try {
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                return intent.getParcelableExtra(EXTRA_REAL_INTENT, Intent.class);
            }
            return (Intent) intent.getParcelableExtra(EXTRA_REAL_INTENT);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void setStringField(Object target, String name, String value) {
        try {
            Field field = findField(target.getClass(), name);
            if (field != null) {
                field.setAccessible(true);
                field.set(target, value);
            }
        } catch (Throwable ignored) {
        }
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
