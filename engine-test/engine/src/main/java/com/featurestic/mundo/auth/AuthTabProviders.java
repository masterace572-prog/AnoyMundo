// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.auth;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.net.Uri;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Minimal, dependency-free AndroidX Auth Tab capability detection.
 *
 * <p>The engine must not depend on a transitive androidx.browser artifact,
 * so this helper only speaks the public protocol/category strings and
 * selects a real browser that advertises Auth Tab support and can handle
 * the requested HTTPS URL.</p>
 *
 * <p>Facebook web login is intentionally Chrome-first. When stable Chrome
 * is installed and can handle the exact Facebook URL, the bridge launches
 * Chrome so the user can reuse the Facebook session already owned by
 * Chrome. The engine never reads or copies Chrome/Facebook cookies.</p>
 */
public final class AuthTabProviders {
    public static final String EXTRA_LAUNCH_AUTH_TAB =
            "androidx.browser.auth.extra.LAUNCH_AUTH_TAB";
    public static final String EXTRA_REDIRECT_SCHEME =
            "androidx.browser.auth.extra.REDIRECT_SCHEME";
    public static final String EXTRA_CUSTOM_TABS_SESSION =
            "android.support.customtabs.extra.SESSION";

    private static final String ACTION_CUSTOM_TABS_CONNECTION =
            "android.support.customtabs.action.CustomTabsService";
    private static final String CATEGORY_AUTH_TAB =
            "androidx.browser.auth.category.AuthTab";
    private static final String CHROME_STABLE_PACKAGE = "com.android.chrome";

    private AuthTabProviders() {
    }

    public static boolean isFacebookHost(Uri uri) {
        if (uri == null) {
            return false;
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty()) {
            return false;
        }
        host = host.toLowerCase(Locale.US);
        return host.equals("facebook.com") || host.endsWith(".facebook.com")
                || host.equals("fb.com") || host.endsWith(".fb.com")
                || host.contains("facebook.com");
    }

    public static String findProvider(Context context, Uri authUri) {
        if (context == null || authUri == null
                || !"https".equalsIgnoreCase(authUri.getScheme())) {
            return null;
        }

        PackageManager pm = context.getPackageManager();
        if (pm == null) {
            return null;
        }

        // Facebook must use the real Chrome profile when possible so an
        // existing Chrome Facebook login is naturally reused by the browser
        // itself. This branch is Facebook-only; other providers keep the
        // generic selection below.
        if (isFacebookHost(authUri)
                && supportsAuthTabProvider(pm, CHROME_STABLE_PACKAGE, authUri)) {
            return CHROME_STABLE_PACKAGE;
        }

        String defaultBrowser = resolveDefaultBrowser(pm, authUri);
        Set<String> seen = new HashSet<>();
        String firstAuthTab = null;
        String defaultCustomTab = null;
        String firstCustomTab = null;

        try {
            Intent serviceIntent = new Intent(ACTION_CUSTOM_TABS_CONNECTION);
            List<ResolveInfo> services = pm.queryIntentServices(
                    serviceIntent, PackageManager.GET_RESOLVED_FILTER);
            if (services != null) {
                for (ResolveInfo info : services) {
                    ServiceInfo serviceInfo = info == null ? null : info.serviceInfo;
                    IntentFilter filter = info == null ? null : info.filter;
                    if (serviceInfo == null || serviceInfo.packageName == null
                            || !seen.add(serviceInfo.packageName)) {
                        continue;
                    }

                    String pkg = serviceInfo.packageName;
                    if (!canHandleAuthUrl(pm, pkg, authUri)) {
                        continue;
                    }

                    boolean hasAuthTab = filter != null && filter.hasCategory(CATEGORY_AUTH_TAB);
                    if (hasAuthTab) {
                        if (pkg.equals(defaultBrowser)) {
                            return pkg;
                        }
                        if (firstAuthTab == null) {
                            firstAuthTab = pkg;
                        }
                    } else {
                        if (pkg.equals(defaultBrowser) && defaultCustomTab == null) {
                            defaultCustomTab = pkg;
                        }
                        if (CHROME_STABLE_PACKAGE.equals(pkg) && firstCustomTab == null) {
                            firstCustomTab = pkg;
                        } else if (firstCustomTab == null) {
                            firstCustomTab = pkg;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        if (firstAuthTab != null) {
            return firstAuthTab;
        }
        if (defaultCustomTab != null) {
            return defaultCustomTab;
        }
        if (firstCustomTab != null) {
            return firstCustomTab;
        }
        if (defaultBrowser != null && !"android".equals(defaultBrowser)
                && canHandleAuthUrl(pm, defaultBrowser, authUri)) {
            return defaultBrowser;
        }
        if (canHandleAuthUrl(pm, CHROME_STABLE_PACKAGE, authUri)) {
            return CHROME_STABLE_PACKAGE;
        }
        return null;
    }

    public static boolean hasAuthTabCategory(Context context, String provider) {
        if (context == null || provider == null || provider.trim().isEmpty()) {
            return false;
        }
        try {
            PackageManager pm = context.getPackageManager();
            if (pm == null) {
                return false;
            }
            Intent serviceIntent = new Intent(ACTION_CUSTOM_TABS_CONNECTION);
            serviceIntent.setPackage(provider);
            List<ResolveInfo> services = pm.queryIntentServices(
                    serviceIntent, PackageManager.GET_RESOLVED_FILTER);
            if (services != null) {
                for (ResolveInfo info : services) {
                    if (info != null && info.serviceInfo != null
                            && provider.equals(info.serviceInfo.packageName)
                            && info.filter != null
                            && info.filter.hasCategory(CATEGORY_AUTH_TAB)) {
                        return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean isSupportedProvider(Context context, String provider, Uri authUri) {
        if (context == null || provider == null || provider.trim().isEmpty()) {
            return false;
        }
        String selected = findProvider(context, authUri);
        if (provider.equals(selected)) {
            return true;
        }

        try {
            return supportsAuthTabProvider(
                    context.getPackageManager(), provider, authUri);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean supportsAuthTabProvider(
            PackageManager pm, String provider, Uri authUri) {
        if (pm == null || provider == null || provider.trim().isEmpty()
                || authUri == null || !"https".equalsIgnoreCase(authUri.getScheme())) {
            return false;
        }

        try {
            Intent serviceIntent = new Intent(ACTION_CUSTOM_TABS_CONNECTION);
            serviceIntent.setPackage(provider);
            List<ResolveInfo> services = pm.queryIntentServices(
                    serviceIntent, PackageManager.GET_RESOLVED_FILTER);
            if (services == null) {
                return false;
            }
            for (ResolveInfo info : services) {
                ServiceInfo serviceInfo = info == null ? null : info.serviceInfo;
                if (serviceInfo != null
                        && provider.equals(serviceInfo.packageName)
                        && canHandleAuthUrl(pm, provider, authUri)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return !"android".equals(provider) && canHandleAuthUrl(pm, provider, authUri);
    }

    private static String resolveDefaultBrowser(PackageManager pm, Uri authUri) {
        try {
            Intent view = authViewIntent(authUri);
            ResolveInfo info = pm.resolveActivity(view, PackageManager.MATCH_DEFAULT_ONLY);
            return info != null && info.activityInfo != null
                    ? info.activityInfo.packageName : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean canHandleAuthUrl(PackageManager pm, String pkg, Uri authUri) {
        try {
            Intent view = authViewIntent(authUri);
            view.setPackage(pkg);
            ResolveInfo info = pm.resolveActivity(view, PackageManager.MATCH_DEFAULT_ONLY);
            return info != null && info.activityInfo != null
                    && pkg.equals(info.activityInfo.packageName);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static Intent authViewIntent(Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.addCategory(Intent.CATEGORY_BROWSABLE);
        return intent;
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
