package com.pubgm.utils;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import java.io.File;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.List;

public class SecurityUtils {

    // Hardcoded allowed signature hash (SHA-256)
    private static final String ALLOWED_SIGNATURE = "C6288994EE727D59DD2B3CE0E5DD206E0FF815BAC13AFD7F611420DEE89A2FA7";

    /**
     * Integrity check: ONLY the signature check is enforced.
     *
     * Root / emulator / debugger checks are deliberately NOT used here.
     * ZERO is a virtual-container (mundo) loader — the huge majority of its
     * users run on rooted devices or inside containers, so blocking root /
     * emulator caused the app to close itself right after opening
     * ("Security Violation" → finishAffinity) for exactly the people it is
     * built for, and made every pasted panel key look "invalid".
     *
     * The signature check still guards against the APK being resigned /
     * tampered with. The real licensing enforcement happens server-side
     * on the panel (/connect: key + device + expiry + token), so the app
     * does not need to gate on device state.
     */
    public static boolean checkIntegrity(Context context) {
        return checkSignature(context);
    }

    private static boolean checkSignature(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(
                    context.getPackageName(), PackageManager.GET_SIGNATURES);
            for (Signature signature : packageInfo.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA-256");
                md.update(signature.toByteArray());
                byte[] digest = md.digest();
                StringBuilder sb = new StringBuilder();
                for (byte b : digest) {
                    sb.append(String.format("%02X", b));
                }
                if (sb.toString().equals(ALLOWED_SIGNATURE)) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    private static boolean isRooted() {
        String[] paths = {
            "/system/app/Superuser.apk", "/sbin/su", "/system/bin/su", "/system/xbin/su",
            "/data/local/xbin/su", "/data/local/bin/su", "/system/sd/xbin/su",
            "/system/bin/failsafe/su", "/data/local/su", "/su/bin/su"
        };
        for (String path : paths) {
            if (new File(path).exists()) return true;
        }
        return false;
    }

    private static boolean isDebuggerAttached() {
        return android.os.Debug.isDebuggerConnected();
    }

    private static boolean isEmulator() {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.contains("sdk_google")
                || Build.PRODUCT.contains("google_sdk")
                || Build.PRODUCT.contains("sdk")
                || Build.PRODUCT.contains("sdk_x86")
                || Build.PRODUCT.contains("vbox86p")
                || Build.PRODUCT.contains("emulator")
                || Build.PRODUCT.contains("simulator");
    }
}
