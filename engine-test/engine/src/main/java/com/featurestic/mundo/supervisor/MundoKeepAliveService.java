package com.featurestic.mundo.supervisor;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;

import com.featurestic.mundo.core.MundoEngine;

/**
 * Foreground keep-alive for the virtual game session. While a guest app is
 * launched, this service raises the host process importance so Android does
 * not kill the in-process guest when the user switches away, and holds a
 * partial wake lock so guest network/media work is not frozen in the
 * background. Stopped when the last guest activity is destroyed or the app
 * is force-stopped through the engine.
 */
public final class MundoKeepAliveService extends Service {

    private static final String TAG = "MundoKeepAlive";
    private static final String CHANNEL_ID = "mundo_running";
    private static final int NOTIFICATION_ID = 61001;
    private static final long WAKELOCK_TIMEOUT_MS = 4L * 60L * 60L * 1000L;

    private PowerManager.WakeLock wakeLock;

    // Screen-aware wake lock: held while the device is in active use, but
    // released when the screen goes off. The foreground-service importance
    // alone keeps the process alive during CPU suspend; a continuously
    // held partial wake lock with the screen off only drains battery and
    // heats low-end devices for no gameplay benefit.
    private final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent != null ? intent.getAction() : null;
            if (Intent.ACTION_SCREEN_OFF.equals(action)) {
                releaseWakeLock();
            } else if (Intent.ACTION_SCREEN_ON.equals(action)) {
                acquireWakeLock();
            }
        }
    };

    public static void start(Context context) {
        if (context == null) {
            return;
        }
        try {
            Intent intent = new Intent(context, MundoKeepAliveService.class);
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "keep-alive start failed", t);
        }
    }

    public static void stop(Context context) {
        if (context == null) {
            return;
        }
        try {
            context.stopService(new Intent(context, MundoKeepAliveService.class));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            startForeground(NOTIFICATION_ID, buildNotification());
        } catch (Throwable t) {
            Log.w(TAG, "startForeground failed, retrying minimal notification", t);
            try {
                startForeground(NOTIFICATION_ID, minimalNotification());
            } catch (Throwable ignored) {
                // Never let notification setup kill the host process.
            }
        }
        acquireWakeLock();
        registerScreenReceiver();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        acquireWakeLock();
        return START_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        // The game task was swiped away from recents: end the session
        // cleanly instead of lingering as an orphan foreground service.
        try {
            String active = MundoEngine.getActivePackage();
            if (active != null && !active.isEmpty()) {
                MundoEngine.forceStopApp(active, 0);
            }
        } catch (Throwable ignored) {
        }
        stopSelf();
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        unregisterScreenReceiver();
        releaseWakeLock();
        if (Build.VERSION.SDK_INT >= 24) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        } else {
            stopForeground(true);
        }
        super.onDestroy();
    }

    private void registerScreenReceiver() {
        try {
            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_SCREEN_ON);
            filter.addAction(Intent.ACTION_SCREEN_OFF);
            registerReceiver(screenReceiver, filter);
        } catch (Throwable ignored) {
        }
    }

    private void unregisterScreenReceiver() {
        try {
            unregisterReceiver(screenReceiver);
        } catch (Throwable ignored) {
        }
    }

    private void ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < 26) {
            return;
        }
        try {
            NotificationManager nm =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null && nm.getNotificationChannel(CHANNEL_ID) == null) {
                NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                        "Virtual game running", NotificationManager.IMPORTANCE_LOW);
                channel.setShowBadge(false);
                nm.createNotificationChannel(channel);
            }
        } catch (Throwable ignored) {
        }
    }

    private void acquireWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            if (pm == null) {
                return;
            }
            if (wakeLock == null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Mundo:KeepAlive");
                wakeLock.setReferenceCounted(false);
            }
            wakeLock.acquire(WAKELOCK_TIMEOUT_MS);
        } catch (Throwable ignored) {
        }
    }

    private void releaseWakeLock() {
        try {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }
        } catch (Throwable ignored) {
        }
        wakeLock = null;
    }

    private Notification minimalNotification() {
        ensureNotificationChannel();
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        return builder.setSmallIcon(android.R.drawable.stat_sys_upload)
                .setContentTitle("Virtual game")
                .setOngoing(true)
                .build();
    }

    private Notification buildNotification() {
        ensureNotificationChannel();
        String title = null;
        try {
            CharSequence label = getPackageManager().getApplicationLabel(getApplicationInfo());
            title = label != null ? label.toString() : null;
        } catch (Throwable ignored) {
        }
        // Framework icon only: the host launcher icon can be an
        // adaptive-icon XML, which is not a valid notification small icon
        // and can crash startForeground on some builds/OEMs.
        int smallIcon = android.R.drawable.stat_sys_upload;
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        builder.setSmallIcon(smallIcon)
                .setContentTitle(title != null && !title.isEmpty() ? title : "Virtual game")
                .setContentText("Virtual game is running in the background")
                .setOngoing(true)
                .setOnlyAlertOnce(true);
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launch != null) {
                int flags = PendingIntent.FLAG_UPDATE_CURRENT
                        | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
                builder.setContentIntent(PendingIntent.getActivity(
                        this, NOTIFICATION_ID, launch, flags));
            }
        } catch (Throwable ignored) {
        }
        return builder.build();
    }
}
