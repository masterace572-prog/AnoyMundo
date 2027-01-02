package com.xlox.utils;

import java.net.URI;
import java.net.URISyntaxException;

/** URL decisions only; no provider tokens are parsed, logged, or persisted. */
public final class GameWebPolicy {
    public static final String ACTION = "com.xlox.action.GAME_WEB_LOGIN";

    private GameWebPolicy() { }

    /** Any loadable web page (http/https with a host). */
    public static boolean isWebPage(String value) {
        return isHttps(value) || isHttp(value);
    }

    private static boolean isHttp(String value) {
        URI uri = parse(value);
        return uri != null && "http".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                && !uri.getHost().isEmpty() && uri.getRawUserInfo() == null && !uri.isOpaque();
    }

    /** Only pass GAME as verifiedVirtualPackage after resolving the actual virtual activity. */
    public static boolean contain(String action, String url, String verifiedVirtualPackage) {
        return GameLoginRouter.VIEW.equals(action)
                && !GameLoginRouter.GAME.equals(verifiedVirtualPackage) && isAuthenticationEntry(url);
    }

    private static final java.util.Set<String> BROWSER_PACKAGES = new java.util.HashSet<>(java.util.Arrays.asList(
            "com.android.chrome",
            "com.chrome.beta",
            "com.chrome.dev",
            "com.chrome.canary",
            "org.mozilla.firefox",
            "com.microsoft.emmx",
            "com.brave.browser",
            "com.sec.android.app.sbrowser",
            "com.opera.browser"
    ));

    /** True when the target package is a standalone external web browser. */
    public static boolean isBrowserPackage(String pkg) {
        return pkg != null && BROWSER_PACKAGES.contains(pkg.toLowerCase(java.util.Locale.US));
    }

    private static final java.util.Set<String> EXTERNAL_RETURN_SCHEMES = new java.util.HashSet<>(java.util.Arrays.asList(
            "itopfacebook", "itopfacebook1450",
            "itoptwitter", "itoptwitter1450",
            "itopx", "itopx1450",
            "itopdiscord", "itopdiscord1450",
            "itopgoogle", "itopgoogle1450",
            "itop1450", "twittersdk", "twitterkit",
            "com.pubg.imobile"
    ));

    /**
     * Providers such as X/Twitter (including iTOP's globh.com broker) and Google
     * reject or restrict password sign-in inside embedded WebViews; open them in
     * a real Custom Tab instead. Facebook stays in the verified in-app WebView.
     */
    public static boolean preferExternalBrowser(String value) {
        if (!isHttps(value)) return false;
        String host = hostOnly(value);
        return matchesHost(host, "globh.com")
                || matchesHost(host, "twitter.com")
                || matchesHost(host, "x.com")
                || "accounts.google.com".equals(host);
    }

    /** Exact allowlist for schemes handled by GameAuthReturnActivity (non-AAR schemes). */
    public static boolean isExternalReturnScheme(String scheme) {
        return scheme != null && EXTERNAL_RETURN_SCHEMES.contains(scheme.toLowerCase(java.util.Locale.US));
    }

    /** Only authentication entry URLs, not news/store/ordinary game links. Values of tokens are never read. */
    public static boolean isAuthenticationEntry(String value) {
        if (!isHttps(value)) return false;
        URI uri = parse(value);
        String host = uri.getHost().toLowerCase(java.util.Locale.US);
        String path = uri.getPath() == null ? "" : uri.getPath().toLowerCase(java.util.Locale.US);
        if (matchesHost(host, "facebook.com")
                && (path.matches("(?:/v\\d+\\.\\d+)?/dialog/oauth(?:/.*)?")
                || "/login.php".equals(path) || path.startsWith("/login/"))) {
            return true;
        }
        if ((matchesHost(host, "twitter.com") || matchesHost(host, "x.com"))
                && (path.startsWith("/oauth/") || path.startsWith("/i/oauth2/")
                || path.startsWith("/i/flow/login") || "/login".equals(path))) {
            return true;
        }
        if ((matchesHost(host, "discord.com") || matchesHost(host, "discordapp.com"))
                && (path.startsWith("/oauth2/") || path.startsWith("/api/oauth2/") || "/login".equals(path))) {
            return true;
        }
        if ((matchesHost(host, "intlgame.com") || matchesHost(host, "proximabeta.com")
                || matchesHost(host, "levelinfinite.com") || matchesHost(host, "krafton.com")
                || matchesHost(host, "globh.com") || matchesHost(host, "igamecj.com")
                || matchesHost(host, "battlegroundsmobileindia.com")
                || "msdk.qq.com".equals(host))
                && (path.contains("login") || path.contains("oauth") || path.contains("auth")
                || path.contains("comm") || path.contains("broker") || path.contains("pass"))) {
            return true;
        }
        if ("accounts.google.com".equals(host)
                && (path.startsWith("/o/oauth2/") || path.startsWith("/signin/"))) {
            return true;
        }
        if (path.matches(".*/(?:web[-_]?login|web[-_]?auth|oauth|oauth2|authorize|authenticate)(?:/.*)?")) return true;
        java.util.Set<String> keys = new java.util.HashSet<>();
        String query = uri.getRawQuery();
        if (query != null) {
            for (String part : query.split("&")) {
                String key = part.split("=", 2)[0];
                try {
                    keys.add(java.net.URLDecoder.decode(key, "UTF-8").toLowerCase(java.util.Locale.US));
                } catch (java.io.UnsupportedEncodingException | IllegalArgumentException ignored) {
                    return false;
                }
            }
        }
        boolean brokerHost = matchesHost(host, "globh.com") || matchesHost(host, "igamecj.com")
                || matchesHost(host, "intlgame.com") || matchesHost(host, "proximabeta.com")
                || matchesHost(host, "battlegroundsmobileindia.com");
        return keys.contains("oauth_token")
                || keys.contains("code_challenge")
                || (keys.contains("client_id") && keys.contains("redirect_uri")
                && (keys.contains("response_type") || keys.contains("state")))
                || (keys.contains("game_id") && (keys.contains("openid") || keys.contains("redirect_uri")))
                || (brokerHost && (keys.contains("game_id") || keys.contains("gameid")
                || keys.contains("channel") || keys.contains("channelid")
                || keys.contains("openid") || keys.contains("seq") || keys.contains("redirect_uri")));
    }

    /** Lowercase host only (never scheme, path, query, fragment, or userinfo). */
    public static String hostOnly(String value) {
        URI uri = parse(value);
        if (uri == null || uri.getHost() == null || uri.getRawUserInfo() != null) return "";
        return uri.getHost().toLowerCase(java.util.Locale.US);
    }

    private static boolean matchesHost(String host, String domain) {
        return host.equals(domain) || host.endsWith("." + domain);
    }

    public static boolean isHttps(String value) {
        URI uri = parse(value);
        return uri != null && "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                && !uri.getHost().isEmpty() && uri.getRawUserInfo() == null && !uri.isOpaque();
    }

    /** A display origin, never the secret-bearing path, query, fragment or userinfo. */
    public static String origin(String value) {
        URI uri = parse(value);
        if (!isHttps(value)) return "";
        return "https://" + uri.getHost() + (uri.getPort() < 0 || uri.getPort() == 443 ? "" : ":" + uri.getPort());
    }

    private static final java.util.Set<String> CALLBACK_KEY_NAMES = new java.util.HashSet<>(java.util.Arrays.asList(
            "code", "access_token", "oauth_token", "oauth_verifier", "id_token",
            "ticket", "openid", "token", "error", "error_code", "state", "sig", "session_key"
    ));

    /**
     * True for verified BGMI HTTPS App Link return URLs carrying OAuth result
     * parameters (query or fragment). Parameter values are never read or logged.
     */
    public static boolean isGameHttpsCallback(String value) {
        if (!isHttps(value)) return false;
        URI uri = parse(value);
        if (uri == null || uri.getHost() == null) return false;
        String host = uri.getHost().toLowerCase(java.util.Locale.US);
        if (!"h5.battlegroundsmobileindia.com".equals(host)) return false;
        return hasAnyKey(uri.getRawQuery(), CALLBACK_KEY_NAMES)
                || hasAnyKey(uri.getRawFragment(), CALLBACK_KEY_NAMES);
    }

    /** Safe scheme://host label only — never path, query, fragment, or userinfo. */
    public static String callbackSummary(String value) {
        if (value == null) return "";
        String candidate = value;
        if (candidate.startsWith("intent:")) {
            int schemeIdx = candidate.indexOf("scheme=");
            if (schemeIdx >= 0) {
                int end = candidate.indexOf(';', schemeIdx);
                String s = candidate.substring(schemeIdx + 7, end < 0 ? candidate.length() : end);
                if (s.matches("[a-zA-Z][a-zA-Z0-9+.\\-]{0,40}")) return s + "://intent";
            }
            return "intent://callback";
        }
        URI uri = parse(candidate);
        if (uri == null || uri.getScheme() == null) return "";
        String host = uri.getHost();
        if (host == null || host.isEmpty()) host = uri.getRawAuthority();
        if (host == null || host.isEmpty() || uri.getRawUserInfo() != null) return uri.getScheme() + "://";
        return uri.getScheme() + "://" + host;
    }

    /** Safe allowlisted OAuth parameter key names only — NEVER parameter values. */
    public static String callbackKeyNames(String value) {
        if (value == null) return "";
        URI uri = parse(value);
        if (uri == null) return "";
        java.util.Set<String> found = new java.util.TreeSet<>();
        collectKeys(uri.getRawQuery(), CALLBACK_KEY_NAMES, found);
        collectKeys(uri.getRawFragment(), CALLBACK_KEY_NAMES, found);
        StringBuilder sb = new StringBuilder();
        for (String key : found) {
            if (sb.length() > 0) sb.append(',');
            sb.append(key);
        }
        return sb.toString();
    }

    private static void collectKeys(String raw, java.util.Set<String> wanted, java.util.Set<String> out) {
        if (raw == null || raw.isEmpty()) return;
        for (String part : raw.split("&")) {
            String key = part.split("=", 2)[0];
            try {
                String decoded = java.net.URLDecoder.decode(key, "UTF-8").toLowerCase(java.util.Locale.US);
                if (wanted.contains(decoded)) out.add(decoded);
            } catch (java.io.UnsupportedEncodingException | IllegalArgumentException ignored) {
                return;
            }
        }
    }

    private static boolean hasAnyKey(String raw, java.util.Set<String> wanted) {
        java.util.Set<String> found = new java.util.HashSet<>();
        collectKeys(raw, wanted, found);
        return !found.isEmpty();
    }

    public static boolean mayBeCallback(String value) {
        URI uri = parse(value);
        if (uri == null || uri.getScheme() == null || uri.getRawUserInfo() != null) return false;
        String scheme = uri.getScheme().toLowerCase(java.util.Locale.US);
        // HTTPS App Links may also be resolved against the virtual game. Never
        // hand arbitrary local/JavaScript URLs to a game activity.
        return !("javascript".equals(scheme) || "data".equals(scheme) || "file".equals(scheme)
                || "content".equals(scheme) || "about".equals(scheme) || "blob".equals(scheme)
                || "intent".equals(scheme));
    }

    private static URI parse(String value) {
        if (value == null || value.length() > 32 * 1024) return null;
        try {
            return new URI(value);
        } catch (URISyntaxException e) {
            return null;
        }
    }
}
