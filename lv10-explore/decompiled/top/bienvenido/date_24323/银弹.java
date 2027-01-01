/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.List;

public final class \u94f6\u5f39
extends ProxySelector {
    public final List \u8d4b\u80fd = Collections.singletonList(Proxy.NO_PROXY);
    public final List \u6293\u624b;

    public \u94f6\u5f39(Proxy proxy) {
        this.\u6293\u624b = Collections.singletonList(proxy);
    }

    public static void \u8d4b\u80fd(String string, String string2) {
        if (string != null) {
            System.setProperty("http.proxyHost", string);
            System.setProperty("https.proxyHost", string);
            System.setProperty("http.nonProxyHosts", "localhost|127.*|[::1]|0.0.0.0|[::0]");
            System.setProperty("https.nonProxyHosts", "localhost|127.*|[::1]|0.0.0.0|[::0]");
            System.setProperty("http.proxyPort", string2);
            System.setProperty("https.proxyPort", string2);
            return;
        }
        System.clearProperty("http.proxyHost");
        System.clearProperty("https.proxyHost");
        System.clearProperty("http.nonProxyHosts");
        System.clearProperty("https.nonProxyHosts");
        System.clearProperty("http.proxyPort");
        System.clearProperty("https.proxyPort");
    }

    @Override
    public final void connectFailed(URI uRI, SocketAddress socketAddress, IOException iOException) {
    }

    public final List select(URI object) {
        block20: {
            Object object2;
            block25: {
                block24: {
                    block21: {
                        char c;
                        block22: {
                            block23: {
                                if (object == null) {
                                    return ((\u94f6\u5f39)object3).\u8d4b\u80fd;
                                }
                                object2 = ((URI)object).getHost();
                                if (object2 == null) {
                                    return ((\u94f6\u5f39)object3).\u8d4b\u80fd;
                                }
                                if (object2.equalsIgnoreCase("localhost")) break block20;
                                c = object2.charAt(0);
                                if (c == '0') break block21;
                                if (c == '1') break block22;
                                if (c == ':') break block23;
                                if (c != '[') break block24;
                                if (!object2.equals("[::1]") && !object2.equals("[::0]")) break block25;
                                break block20;
                            }
                            if (!object2.equals("::1") && !object2.equals("::0")) break block25;
                            break block20;
                        }
                        if (!object2.startsWith("27.", 1) && !object2.startsWith("0.", 1) && !object2.startsWith("92.168.", 1) && !object2.startsWith("69.254.", 1)) break block24;
                        String string = object2;
                        c = string.charAt(string.length() - 1);
                        if (c < '0' || c > '9') break block25;
                        break block20;
                    }
                    if (object2.equals("0.0.0.0")) break block20;
                }
                if (object2.endsWith(".local") || object2.endsWith(".internal") || object2.endsWith(".lan") || object2.indexOf(46) == -1 && object2.indexOf(58) == -1) break block20;
            }
            if ((object = ((URI)object).getScheme()) == null) {
                return ((\u94f6\u5f39)object3).\u8d4b\u80fd;
            }
            if (!"https".equalsIgnoreCase((String)object) && !"http".equalsIgnoreCase((String)object)) {
                if ("ftp".equalsIgnoreCase((String)object)) {
                    boolean bl;
                    object = System.getProperty("ftp.nonProxyHosts");
                    if (object == null) {
                        bl = false;
                    } else {
                        StringBuilder stringBuilder;
                        StringBuilder stringBuilder2 = stringBuilder;
                        stringBuilder = new StringBuilder();
                        for (int i = 0; i < ((String)object).length(); ++i) {
                            char c = ((String)object).charAt(i);
                            if (c != '*') {
                                if (c != '.') {
                                    stringBuilder2.append(c);
                                    continue;
                                }
                                stringBuilder2.append("\\.");
                                continue;
                            }
                            stringBuilder2.append(".*");
                        }
                        bl = object2.matches(stringBuilder2.toString());
                    }
                    if (bl) {
                        return ((\u94f6\u5f39)object3).\u8d4b\u80fd;
                    }
                    Object object3 = "ftp.proxyPort";
                    int n = 80;
                    object2 = System.getProperty("ftp.proxyHost");
                    if (object2 != null && !object2.isEmpty()) {
                        Proxy proxy;
                        if ((object3 = System.getProperty((String)object3)) != null) {
                            try {
                                n = Integer.parseInt((String)object3);
                            }
                            catch (NumberFormatException numberFormatException) {}
                        }
                        object3 = proxy;
                        String string = object2;
                        object2 = Proxy.Type.HTTP;
                        proxy = new Proxy((Proxy.Type)((Object)object2), InetSocketAddress.createUnresolved(string, n));
                    } else {
                        object3 = null;
                    }
                    return Collections.singletonList(object3);
                }
                if ("socket".equalsIgnoreCase((String)object)) {
                    if (!((Object)((Object)((Proxy)((\u94f6\u5f39)object3).\u6293\u624b.get(0)).type())).equals((Object)Proxy.Type.SOCKS)) {
                        return ((\u94f6\u5f39)object3).\u8d4b\u80fd;
                    }
                    return ((\u94f6\u5f39)object3).\u6293\u624b;
                }
                return ((\u94f6\u5f39)object3).\u8d4b\u80fd;
            }
            return ((\u94f6\u5f39)object3).\u6293\u624b;
        }
        return ((\u94f6\u5f39)object3).\u8d4b\u80fd;
    }
}

