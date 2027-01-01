// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.core;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.os.Build;

import java.net.InetAddress;
import java.security.Security;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * Small networking helper used by the host application to keep TLS/DNS latency
 * low for virtual games. It is completely optional and can be disabled with
 * {@link #setEnabled(boolean)}.
 */
public final class GameNetworkOptimizer {

    private static final int WIFI_MODE_FULL_LOW_LATENCY = 4;

    private static volatile Context sApp;
    private static volatile boolean sEnabled = true;
    private static volatile int sTargetFps = 120;
    private static WifiManager.WifiLock sWifiLock;
    private static final AtomicBoolean sInitialized = new AtomicBoolean(false);
    private static final AtomicBoolean sPrewarmed = new AtomicBoolean(false);

    private static final String[] PREWARM_HOSTS = {
            "accounts.google.com", "oauth2.googleapis.com", "www.googleapis.com",
            "m.facebook.com", "graph.facebook.com", "api.twitter.com", "x.com",
            "discord.com", "discordapp.com", "accounts.krafton.com", "auth.garena.com"
    };

    private static final ExecutorService DNS_POOL = Executors.newFixedThreadPool(3,
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable runnable) {
                    Thread thread = new Thread(runnable, "Mundo-DnsTurbo");
                    thread.setDaemon(true);
                    return thread;
                }
            });

    private GameNetworkOptimizer() {
    }

    public static synchronized void acquireWifiLock() {
        Context context = sApp;
        if (!sEnabled || context == null || sWifiLock != null) {
            return;
        }
        try {
            WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            if (wifiManager != null) {
                int mode = Build.VERSION.SDK_INT >= 29 ? WIFI_MODE_FULL_LOW_LATENCY : 3;
                sWifiLock = wifiManager.createWifiLock(mode, "MundoLowLatency");
                sWifiLock.acquire();
            }
        } catch (Throwable ignored) {
        }
    }

    public static int getTargetFps() {
        return sTargetFps;
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        if (context.getApplicationContext() != null) {
            context = context.getApplicationContext();
        }
        sApp = context;
        if (!sEnabled || !sInitialized.compareAndSet(false, true)) {
            return;
        }
        try {
            Security.setProperty("networkaddress.cache.ttl", "600");
            Security.setProperty("networkaddress.cache.negative.ttl", "0");
        } catch (Throwable ignored) {
        }
        try {
            System.setProperty("http.keepAlive", "true");
            System.setProperty("http.maxConnections", "32");
            System.setProperty("http.keepAliveDuration", "300000");
        } catch (Throwable ignored) {
        }
        tuneForActiveNetwork(sApp);
    }

    /**
     * DNS pre-warm, deferred from {@link #init} to the first guest launch
     * (called from virtual-process bootstrap): low-end devices no longer
     * pay eleven DNS lookups during loader start-up, while login hosts are
     * still warm before the guest reaches its login screens.
     */
    public static void prewarmAsync() {
        if (!sEnabled || !sPrewarmed.compareAndSet(false, true)) {
            return;
        }
        for (final String host : PREWARM_HOSTS) {
            DNS_POOL.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        InetAddress.getAllByName(host);
                    } catch (Throwable ignored) {
                    }
                }
            });
        }
    }

    public static boolean isOnMobileData(Context context) {
        return "NET_MOBILE".equals(getNetworkType(context));
    }

    public static synchronized void releaseWifiLock() {
        WifiManager.WifiLock lock = sWifiLock;
        if (lock != null) {
            try {
                if (lock.isHeld()) {
                    lock.release();
                }
            } catch (Throwable ignored) {
            }
            sWifiLock = null;
        }
    }

    public static void setEnabled(boolean enabled) {
        sEnabled = enabled;
        if (!enabled) {
            releaseWifiLock();
        }
    }

    public static void setTargetFps(int fps) {
        if (fps >= 110) {
            sTargetFps = 120;
        } else if (fps >= 80) {
            sTargetFps = 90;
        } else {
            sTargetFps = 60;
        }
    }

    public static void tuneForActiveNetwork(Context context) {
        if (context == null) {
            return;
        }
        String type = getNetworkType(context);
        try {
            if ("NET_MOBILE".equals(type)) {
                Security.setProperty("networkaddress.cache.ttl", "60");
                Security.setProperty("networkaddress.cache.negative.ttl", "0");
                System.setProperty("http.keepAliveDuration", "180000");
            } else if ("NET_WIFI".equals(type)) {
                Security.setProperty("networkaddress.cache.ttl", "600");
                Security.setProperty("networkaddress.cache.negative.ttl", "0");
                System.setProperty("http.keepAliveDuration", "300000");
                acquireWifiLock();
            }
        } catch (Throwable ignored) {
        }
    }

    public static String getNetworkType(Context context) {
        if (context == null) {
            return "NET_UNKNOWN";
        }
        try {
            ConnectivityManager cm =
                    (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) {
                return "NET_UNKNOWN";
            }
            NetworkCapabilities capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
            if (capabilities == null) {
                return "NET_UNKNOWN";
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                return "NET_WIFI";
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                return "NET_MOBILE";
            }
            if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) {
                return "NET_ETHERNET";
            }
        } catch (Throwable ignored) {
        }
        return "NET_UNKNOWN";
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
