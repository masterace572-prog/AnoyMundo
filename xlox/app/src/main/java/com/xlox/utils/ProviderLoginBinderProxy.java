package com.xlox.utils;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

import com.xlox.BuildConfig;
import com.xlox.GameWebLoginActivity;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-process intercept for provider sign-in Custom Tabs.
 *
 * Facebook/X SDKs launch Custom Tabs locked to the resolved browser
 * package (for example com.android.chrome). Once such an intent
 * reaches the system it can only open that browser, which is the
 * reported "login opens in Chrome" failure, and neither chooser
 * priority nor manifest filters can preempt a package-locked intent.
 * Every activity start in this process funnels through the activity
 * manager, so wrapping its singletons lets the loader rewrite
 * provider auth entries to its own contained WebView before any
 * browser is involved. Modern Android routes starts through
 * IActivityTaskManager ("activity_task"), older paths through
 * IActivityManager ("activity"), so both are wrapped, plus the
 * ServiceManager binder cache for uncached lookups.
 * ProviderLoginInstrumentation adds the same rewrite one funnel
 * earlier (execStartActivity) for paths where the container core
 * captured the real service before this wrap.
 *
 * On-device evidence (Android 17) showed all layers installed in
 * the guest process yet zero provider intents reaching them: the
 * container core captures the real service objects when it installs
 * its own proxies, bypassing singletons wrapped earlier, and its
 * handler translates guest intents before delegating. The wrap
 * therefore always takes the outermost singleton slot, and a guard
 * thread re-asserts it (and the instrumentation slot) every second
 * for the life of the process. All other calls delegate untouched.
 * The swaps are fully reflective, so they do not depend on
 * hidden-API signatures staying stable across platform versions.
 * Installs are idempotent and silent on failure; the
 * service-interpreter hook and manifest catcher remain as earlier
 * layers.
 *
 * Install outcomes, intercept hits and last-seen HTTPS hosts are
 * summarized by statusSummary() for the loader support diagnostics
 * (host and class simple names only, never paths, queries or
 * tokens) and persisted to a small status file so the host process
 * support sheet can show the guest process state as well.
 */
public final class ProviderLoginBinderProxy {
    private static final String TAG = "ProviderLogin";
    private static final String STATUS_FILE = "login_fix_status.txt";
    private static volatile String amsStatus = "none";
    private static volatile String atmStatus = "none";
    private static volatile String instrStatus = "none";
    private static volatile String lastHost = "-";
    private static volatile String lastViewHost = "-";
    private static volatile String lastSeenHost = "-";
    private static volatile String lastAction = "-";
    private static volatile String lastScheme = "-";
    private static volatile String lastCompPkg = "-";
    private static volatile String instrChain = "-";
    private static volatile String atmChain = "-";
    private static volatile Context appContext;
    private static volatile boolean pollStarted;
    private static final AtomicInteger hits = new AtomicInteger();
    private static final AtomicInteger starts = new AtomicInteger();
    private static final AtomicInteger wraps = new AtomicInteger();

    private ProviderLoginBinderProxy() { }

    /** Wraps both activity-manager services; safe to call repeatedly. */
    public static void installOnce() {
        installLayers();
        startReassertThread();
    }

    /** Same as installOnce(), plus enables cross-process status persistence. */
    public static void installOnce(Context context) {
        if (context != null) appContext = context.getApplicationContext();
        installLayers();
        startReassertThread();
        persist();
    }

    private static synchronized boolean installLayers() {
        amsStatus = wrapService("activity", "android.app.IActivityManager",
                "android.app.ActivityManagerNative");
        atmStatus = wrapService("activity_task", "android.app.IActivityTaskManager",
                "android.app.ActivityTaskManager");
        instrStatus = ProviderLoginInstrumentation.installOnce();
        boolean changed = isChangeStatus(amsStatus) || isChangeStatus(atmStatus)
                || "installed".equals(instrStatus);
        if (changed) wraps.incrementAndGet();
        captureChainNames();
        return changed;
    }

    private static boolean isChangeStatus(String status) {
        return "both".equals(status) || "singleton".equals(status) || "cache".equals(status);
    }

    /**
     * The container core and the guest SDK install their own proxies
     * after this loader's init callbacks, silently replacing the
     * wraps above. A quiet guard thread re-asserts every layer once
     * a second (and re-chains the service interpreters during the
     * init window) so the intercept is in place whenever the user
     * actually taps sign-in. Thread failures never affect the game.
     */
    private static void startReassertThread() {
        synchronized (ProviderLoginBinderProxy.class) {
            if (pollStarted) return;
            pollStarted = true;
        }
        Thread guard = new Thread(new Runnable() {
            @Override
            public void run() {
                int poll = 0;
                while (true) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        return;
                    }
                    poll++;
                    try {
                        boolean changed = installLayers();
                        if (poll == 3 || poll == 10 || poll == 30 || poll == 90) {
                            try {
                                GameWebRouting.reassert();
                            } catch (Throwable ignored) {
                                // Interpreter layer only; other layers still apply.
                            }
                            changed = true;
                        }
                        if (changed) persist();
                    } catch (Throwable ignored) {
                        // Guard must never disturb the game process.
                    }
                }
            }
        }, "ProviderLoginGuard");
        guard.setDaemon(true);
        guard.start();
    }

    /**
     * One-line diagnostic state for logs and the support sheet. When
     * a context is given, the persisted cross-process status (which
     * may come from the guest process) wins over this process state.
     */
    public static String statusSummary(Context context) {
        if (context != null) {
            String persisted = readPersisted(context);
            if (persisted != null && !persisted.isEmpty()) return persisted;
        }
        return inMemorySummary();
    }

    private static String inMemorySummary() {
        return "ams=" + amsStatus + " atm=" + atmStatus + " instr=" + instrStatus
                + " hits=" + hits.get() + " last=" + lastHost + " view=" + lastViewHost
                + " starts=" + starts.get() + " execs=" + ProviderLoginInstrumentation.execCount()
                + " seen=" + lastAction + "/" + lastScheme + "/" + lastSeenHost + "/" + lastCompPkg
                + " re=" + wraps.get()
                + " ichain=" + instrChain + " achain=" + atmChain;
    }

    private static void captureChainNames() {
        try {
            Class<?> threadClass = Class.forName("android.app.ActivityThread");
            Field field = threadClass.getDeclaredField("mInstrumentation");
            field.setAccessible(true);
            Object thread = threadClass.getMethod("currentActivityThread").invoke(null);
            Object inst = thread == null ? null : field.get(thread);
            if (inst != null) instrChain = instrumentationChain(inst);
        } catch (Throwable ignored) {
            // Diagnostics only.
        }
        try {
            Class<?> holder = Class.forName("android.app.ActivityTaskManager");
            Class<?> iface = Class.forName("android.app.IActivityTaskManager");
            for (Field field : holder.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())
                        || !"android.util.Singleton".equals(field.getType().getName())) continue;
                field.setAccessible(true);
                Object singleton = field.get(null);
                if (singleton == null) continue;
                Object current = singleton.getClass().getMethod("get").invoke(singleton);
                if (current != null) {
                    atmChain = serviceChain(current, iface);
                    break;
                }
            }
        } catch (Throwable ignored) {
            // Diagnostics only.
        }
    }

    /** Outermost-first simple names (depth-capped) of an instrumentation chain. */
    private static String instrumentationChain(Object outermost) {
        StringBuilder out = new StringBuilder();
        Object current = outermost;
        for (int depth = 0; depth < 4 && current != null; depth++) {
            if (out.length() > 0) out.append('>');
            out.append(simpleName(current.getClass()));
            if (current instanceof ProviderLoginInstrumentation) break;
            Object next = null;
            for (Field candidate : allInstanceFields(current.getClass())) {
                try {
                    candidate.setAccessible(true);
                    Object value = candidate.get(current);
                    if (value instanceof android.app.Instrumentation
                            && value != current) {
                        next = value;
                        break;
                    }
                } catch (Throwable ignored) {
                    // Try the next candidate field.
                }
            }
            current = next;
        }
        return out.length() == 0 ? "-" : out.toString();
    }

    /** Outer proxy, handler and delegate simple names for a service chain. */
    private static String serviceChain(Object current, Class<?> iface) {
        StringBuilder out = new StringBuilder(simpleName(current.getClass()));
        if (Proxy.isProxyClass(current.getClass())) {
            InvocationHandler handler = Proxy.getInvocationHandler(current);
            out.append('>').append(simpleName(handler.getClass()));
            for (Field candidate : allInstanceFields(handler.getClass())) {
                try {
                    candidate.setAccessible(true);
                    Object value = candidate.get(handler);
                    if (value != null && iface.isInstance(value)) {
                        out.append('>').append(simpleName(value.getClass()));
                        break;
                    }
                } catch (Throwable ignored) {
                    // Try the next candidate field.
                }
            }
        }
        return out.toString();
    }

    private static String simpleName(Class<?> type) {
        String name = type.getSimpleName();
        if (name == null || name.isEmpty()) name = type.getName();
        StringBuilder out = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            out.append(c == '>' || c == '+' || c == ' ' || c == '=' ? '_' : c);
        }
        return out.toString();
    }

    private static String readPersisted(Context context) {
        FileInputStream in = null;
        try {
            File file = new File(context.getFilesDir(), STATUS_FILE);
            if (!file.isFile()) return null;
            in = new FileInputStream(file);
            byte[] buffer = new byte[(int) Math.min(Math.max(file.length(), 1), 4096)];
            int read = in.read(buffer);
            if (read <= 0) return null;
            return new String(buffer, 0, read, StandardCharsets.UTF_8).trim();
        } catch (Exception ignored) {
            return null;
        } finally {
            if (in != null) {
                try { in.close(); } catch (Exception ignored) { }
            }
        }
    }

    static void persist() {
        Context context = appContext;
        if (context == null) return;
        OutputStream out = null;
        try {
            File file = new File(context.getFilesDir(), STATUS_FILE);
            out = new FileOutputStream(file, false);
            String line = "proc=" + processName() + " pid=" + Process.myPid()
                    + " " + inMemorySummary();
            out.write(line.getBytes(StandardCharsets.UTF_8));
            out.flush();
        } catch (Exception ignored) {
            // Diagnostics only; never disturb the login path for a status file.
        } finally {
            if (out != null) {
                try { out.close(); } catch (Exception ignored) { }
            }
        }
    }

    private static String processName() {
        try {
            // Application.getProcessName() needs API 28; reach it
            // reflectively so older platforms degrade to "-".
            Method getName = Application.class.getMethod("getProcessName");
            Object name = getName.invoke(null);
            if (name instanceof String) return (String) name;
        } catch (Throwable ignored) {
            // Diagnostics only.
        }
        return "-";
    }

    private static String wrapService(String service, String ifaceName, String holderName) {
        try {
            Class<?> iface = Class.forName(ifaceName);
            int singleton = wrapSingletons(holderName, iface);
            int cache = swapBinderCache(service, ifaceName, iface);
            boolean wrapped = (singleton & 1) != 0;
            boolean swapped = (cache & 1) != 0;
            if (wrapped && swapped) return "both";
            if (wrapped) return "singleton";
            if (swapped) return "cache";
            if ((singleton & 2) != 0 || (cache & 2) != 0) return "already";
            return "failed";
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The platform refused this layer; the others still apply.
            return "failed";
        }
    }

    /** Wraps every static Singleton in the holder whose service is this interface. */
    private static int wrapSingletons(String holderName, Class<?> iface) {
        Class<?> holder;
        try {
            holder = Class.forName(holderName);
        } catch (ReflectiveOperationException ignored) {
            return 0;
        }
        int flags = 0;
        ClassLoader loader = iface.getClassLoader();
        for (Field field : holder.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())
                    || !"android.util.Singleton".equals(field.getType().getName())) continue;
            try {
                field.setAccessible(true);
                Object singleton = field.get(null);
                if (singleton == null) continue;
                Method get = singleton.getClass().getMethod("get");
                Object current = get.invoke(singleton);
                if (current == null || !iface.isInstance(current)) continue;
                if (isOurs(current)) {
                    flags |= 2;
                    continue;
                }
                // Always become the outermost singleton layer. The
                // container core's handler sits between the singleton
                // and its delegate and translates guest intents before
                // delegating, so sitting inside its delegate field
                // (the earlier surgery) only ever sees already-
                // translated stub intents. Outermost placement sees
                // the original start; the guard thread restores it
                // within a second when the core replaces it again.
                Object proxy = Proxy.newProxyInstance(loader,
                        new Class<?>[] { iface }, new Handler(current));
                Field instanceField = findField(singleton.getClass(), "mInstance");
                instanceField.setAccessible(true);
                instanceField.set(singleton, proxy);
                flags |= 1;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Try the next candidate field.
            }
        }
        return flags;
    }

    static List<Field> allInstanceFields(Class<?> type) {
        List<Field> out = new ArrayList<>();
        Class<?> cursor = type;
        while (cursor != null && cursor != Object.class) {
            for (Field field : cursor.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers())) out.add(field);
            }
            cursor = cursor.getSuperclass();
        }
        return out;
    }

    /**
     * Replaces the cached binder so future uncached service lookups
     * resolve to our interface proxy via queryLocalInterface.
     * Returns 1 when swapped, 2 when ours was already cached.
     */
    private static int swapBinderCache(String service, String ifaceName, Class<?> iface)
            throws ReflectiveOperationException {
        Class<?> serviceManager = Class.forName("android.os.ServiceManager");
        Method getService = serviceManager.getMethod("getService", String.class);
        Object realBinder = getService.invoke(null, service);
        if (!(realBinder instanceof IBinder)) return 0;
        if (isOursBinder(realBinder)) return 2;
        Class<?> stub = Class.forName(ifaceName + "$Stub");
        Method asInterface = stub.getMethod("asInterface", IBinder.class);
        Object realIface = asInterface.invoke(null, realBinder);
        if (realIface == null || !iface.isInstance(realIface)) return 0;
        ClassLoader loader = iface.getClassLoader();
        Object ifaceProxy = Proxy.newProxyInstance(loader,
                new Class<?>[] { iface }, new Handler(realIface));
        Object binderProxy = Proxy.newProxyInstance(loader,
                new Class<?>[] { IBinder.class },
                new BinderHandler((IBinder) realBinder, ifaceProxy, ifaceName));
        int flags = 0;
        for (Field field : serviceManager.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())
                    || !Map.class.isAssignableFrom(field.getType())) continue;
            try {
                field.setAccessible(true);
                Object cache = field.get(null);
                if (cache instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, IBinder> map = (Map<String, IBinder>) cache;
                    map.put(service, (IBinder) binderProxy);
                    flags |= 1;
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Try the next candidate cache field.
            }
        }
        return flags;
    }

    private static boolean isOurs(Object current) {
        return Proxy.isProxyClass(current.getClass())
                && Proxy.getInvocationHandler(current) instanceof Handler;
    }

    private static boolean isOursBinder(Object binder) {
        return Proxy.isProxyClass(binder.getClass())
                && Proxy.getInvocationHandler(binder) instanceof BinderHandler;
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Class<?> cursor = type;
        while (cursor != null) {
            try {
                return cursor.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                cursor = cursor.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    /**
     * Provider auth entries become contained loader WebView starts.
     * Guest-targeted intents (explicit game component or package) and
     * every non-auth intent pass through unchanged. Shared by the
     * binder proxies and the instrumentation intercept.
     */
    static Intent redirectProviderLogin(Intent intent) {
        recordSeen(intent);
        if (intent == null || !Intent.ACTION_VIEW.equals(intent.getAction())) return intent;
        Uri uri = intent.getData();
        if (uri != null && "https".equalsIgnoreCase(uri.getScheme())) {
            String seenHost = uri.getHost();
            if (seenHost != null) lastViewHost = seenHost;
        }
        ComponentName component = intent.getComponent();
        if (component != null && GameLoginRouter.GAME.equals(component.getPackageName())) return intent;
        if (GameLoginRouter.GAME.equals(intent.getPackage())) return intent;
        String targetPackage = component != null ? component.getPackageName() : intent.getPackage();
        if (uri == null || !(GameWebPolicy.isAuthenticationEntry(uri.toString())
                || GameWebPolicy.isLockedExternalWeb(intent.getAction(), uri.toString(),
                        targetPackage))) return intent;
        String host = uri.getHost();
        if (host != null) lastHost = host;
        hits.incrementAndGet();
        persist();
        Intent contained = new Intent();
        contained.setComponent(new ComponentName(BuildConfig.APPLICATION_ID,
                GameWebLoginActivity.class.getName()));
        contained.setAction(GameWebPolicy.ACTION);
        contained.setData(uri);
        contained.setFlags(intent.getFlags() | Intent.FLAG_ACTIVITY_NEW_TASK);
        return contained;
    }

    /**
     * Records the shape (action, scheme, host, target package only;
     * never path, query or extras) of the last externally-visible
     * start so one device tap shows exactly how the login intent
     * arrives: policy miss vs funnel bypass. Game-internal starts
     * (guest component, no data) are not recorded.
     */
    private static void recordSeen(Intent intent) {
        if (intent == null) return;
        try {
            Uri uri = intent.getData();
            String host = uri == null ? null : uri.getHost();
            ComponentName component = intent.getComponent();
            String compPkg = component != null ? component.getPackageName() : intent.getPackage();
            if (host == null && GameLoginRouter.GAME.equals(compPkg)) return;
            lastAction = sanitize(intent.getAction());
            lastScheme = uri == null ? "-" : sanitize(uri.getScheme());
            lastSeenHost = host == null ? "-" : host;
            lastCompPkg = compPkg == null ? "-" : sanitize(compPkg);
        } catch (Throwable ignored) {
            // Diagnostics only.
        }
    }

    private static String sanitize(String value) {
        if (value == null || value.isEmpty()) return "-";
        StringBuilder out = new StringBuilder(Math.min(value.length(), 48));
        for (int i = 0; i < value.length() && out.length() < 48; i++) {
            char c = value.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '_' || c == '-';
            out.append(ok ? c : '_');
        }
        return out.length() == 0 ? "-" : out.toString();
    }

    private static final class Handler implements InvocationHandler {
        private final Object delegate;

        Handler(Object delegate) {
            this.delegate = delegate;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Object[] forwarded = args;
            if (method.getName().startsWith("startActivity")) starts.incrementAndGet();
            if (args != null && method.getName().startsWith("startActivity")) {
                for (int i = 0; i < args.length; i++) {
                    if (args[i] instanceof Intent) {
                        Intent resolved = redirectProviderLogin((Intent) args[i]);
                        if (resolved != args[i]) {
                            forwarded = args.clone();
                            forwarded[i] = resolved;
                            Log.i(TAG, "Sign-in page kept inside the loader");
                        }
                        break;
                    }
                }
            }
            try {
                return method.invoke(delegate, forwarded);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }

    /** Binder proxy whose local interface is our service proxy. */
    private static final class BinderHandler implements InvocationHandler {
        private final IBinder delegate;
        private final Object localInterface;
        private final String descriptor;

        BinderHandler(IBinder delegate, Object localInterface, String descriptor) {
            this.delegate = delegate;
            this.localInterface = localInterface;
            this.descriptor = descriptor;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("queryLocalInterface".equals(method.getName()) && args != null
                    && args.length == 1 && descriptor.equals(args[0])) {
                return localInterface;
            }
            try {
                return method.invoke(delegate, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }
}
