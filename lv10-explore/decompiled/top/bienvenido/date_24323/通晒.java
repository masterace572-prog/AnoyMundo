/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.android.internal.net.VpnConfig
 */
package top.bienvenido.date_24323;

import com.android.internal.net.VpnConfig;
import top.bienvenido.date_24323.\u5206\u5c42;
import top.bienvenido.date_24323.\u5236\u9ad8\u70b9;
import top.bienvenido.date_24323.\u53ef\u7528\u6027;
import top.bienvenido.date_24323.\u56de\u8df3;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u7eb5\u5411;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8fc1\u79fb;
import top.bienvenido.date_24323.\u9020\u5e02;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u901a\u6652
extends \u96c6\u6210 {
    public static final \u901a\u6652 \u6293\u624b = new \u901a\u6652();

    @Override
    public final void \u8d4b\u80fd() {
        \u89e6\u8fbe \u89e6\u8fbe2;
        Object object = \u672c\u6211.\u4e2d\u53f0;
        this.\u8d4b\u80fd = object;
        boolean bl = \u62bd\u8c61.\u5e73\u53f0;
        if (bl) {
            String[] stringArray = new String[3];
            object = stringArray;
            stringArray[0] = "people";
            stringArray[1] = "vibrator_manager";
            stringArray[2] = "game";
            this.\u8d4b\u80fd((String)object);
            object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("domain_verification", this.\u8d4b\u80fd, null);
            if (object != null) {
                Object object2 = object;
                object = \u672c\u6211.\u7ed9\u5230;
                object2.\u8d4b\u80fd.\u8d4b\u80fd(-692070383, object);
            }
            if ((object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("permission_checker", this.\u8d4b\u80fd, null)) != null) {
                String[] stringArray2 = object;
                int[] nArray = new int[2];
                object = nArray;
                nArray[0] = 686218487;
                nArray[1] = 742313225;
                stringArray2.\u8d4b\u80fd((int[])object, \u672c\u6211.\u95ed\u73af);
            }
        } else {
            \u6d1e\u81ea\u8eab.\u8d4b\u80fd("vibrator", (\u89e6\u8fbe)object, null);
        }
        if (\u62bd\u8c61.\u8d4b\u80fd) {
            String[] stringArray = new String[2];
            object = stringArray;
            stringArray[0] = "graphicsstats";
            stringArray[1] = "usagestats";
            this.\u8d4b\u80fd((String)object);
            if (\u62bd\u8c61.\u6293\u624b) {
                String[] stringArray3 = new String[2];
                object = stringArray3;
                stringArray3[0] = "fingerprint";
                stringArray3[1] = "netstats";
                this.\u8d4b\u80fd((String)object);
                if (\u62bd\u8c61.\u4e2d\u53f0) {
                    \u6d1e\u81ea\u8eab.\u8d4b\u80fd("hardware_properties", this.\u8d4b\u80fd, null);
                    if (\u62bd\u8c61.\u843d\u5730) {
                        \u6d1e\u81ea\u8eab.\u8d4b\u80fd("companiondevice", this.\u8d4b\u80fd, null);
                        object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("device_identifiers", this.\u8d4b\u80fd, null);
                        if (object != null) {
                            \u79c1\u57df \u79c1\u57df2;
                            String[] stringArray4 = object;
                            int[] nArray = new int[3];
                            object = nArray;
                            nArray[0] = 509696967;
                            nArray[1] = 790175978;
                            nArray[2] = -75128768;
                            Object object3 = object;
                            object = \u9020\u5e02.\u8d4b\u80fd;
                            \u89e6\u8fbe2 = \u79c1\u57df2;
                            \u79c1\u57df2 = new \u79c1\u57df(object);
                            stringArray4.\u8d4b\u80fd((int[])object3, \u89e6\u8fbe2);
                        }
                        if ((object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("storagestats", this.\u8d4b\u80fd, null)) != null) {
                            \u56de\u8df3 \u56de\u8df32;
                            Object object4 = object;
                            object = \u56de\u8df32;
                            \u56de\u8df32 = new \u56de\u8df3();
                            object4.\u8d4b\u80fd.\u8d4b\u80fd(421238612, object);
                        }
                        if (\u62bd\u8c61.\u6f0f\u6597) {
                            String[] stringArray5 = new String[2];
                            object = stringArray5;
                            stringArray5[0] = "slice";
                            stringArray5[1] = "crossprofileapps";
                            this.\u8d4b\u80fd((String)object);
                            if (\u62bd\u8c61.\u6c89\u6dc0) {
                                String[] stringArray6 = new String[3];
                                object = stringArray6;
                                stringArray6[0] = "role";
                                stringArray6[1] = "face";
                                stringArray6[2] = "uri_grants";
                                this.\u8d4b\u80fd((String)object);
                                if (\u62bd\u8c61.\u7ed9\u5230) {
                                    \u6d1e\u81ea\u8eab.\u8d4b\u80fd("auth", this.\u8d4b\u80fd, null);
                                    object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("permissionmgr", this.\u8d4b\u80fd, null);
                                    if (object != null) {
                                        if (\u62bd\u8c61.\u5bf9\u6807) {
                                            \u5206\u5c42 \u5206\u5c422;
                                            \u89e6\u8fbe2 = \u5206\u5c422;
                                            \u5206\u5c422 = new \u5206\u5c42();
                                            object.\u8d4b\u80fd.\u8d4b\u80fd(-1036552793, \u89e6\u8fbe2);
                                        }
                                        Object object5 = object;
                                        object = \u8fc1\u79fb.\u8d4b\u80fd;
                                        object5.\u8d4b\u80fd.\u8d4b\u80fd(686218487, object);
                                    }
                                    if ((object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("vpn_management", this.\u8d4b\u80fd, null)) != null) {
                                        \u7eb5\u5411 \u7eb5\u54112;
                                        Object object6;
                                        try {
                                            object6 = object;
                                        }
                                        catch (Throwable throwable) {}
                                        object = \u7eb5\u54112;
                                        Class<VpnConfig> clazz = VpnConfig.class;
                                        \u5236\u9ad8\u70b9 \u5236\u9ad8\u70b92 = new \u5236\u9ad8\u70b9((Object)\u53ef\u7528\u6027.\u8d4b\u80fd);
                                        \u7eb5\u54112 = new \u7eb5\u5411(clazz, \u5236\u9ad8\u70b92, "top.bienvenido.mundo.manifest.MundoService$Companion$STUB");
                                        int n = -1710356229;
                                        object6.\u8d4b\u80fd.\u8d4b\u80fd(n, object);
                                    }
                                    if (bl) {
                                        \u6d1e\u81ea\u8eab.\u8d4b\u80fd("legacy_permission", this.\u8d4b\u80fd, null);
                                        if (\u62bd\u8c61.\u54cd\u5e94) {
                                            \u6d1e\u81ea\u8eab.\u8d4b\u80fd("locale", this.\u8d4b\u80fd, null);
                                            object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("safety_center", this.\u8d4b\u80fd, null);
                                            if (object != null) {
                                                Object object7 = object;
                                                object = \u672c\u6211.\u6c89\u6dc0;
                                                object7.\u8d4b\u80fd.\u8d4b\u80fd(-487933456, object);
                                            }
                                            if (\u62bd\u8c61.\u540c\u6b65) {
                                                String[] stringArray7 = new String[2];
                                                object = stringArray7;
                                                stringArray7[0] = "grammatical_inflection";
                                                stringArray7[1] = "credential";
                                                this.\u8d4b\u80fd((String)object);
                                                if (\u62bd\u8c61.\u5bf9\u6807) {
                                                    \u6d1e\u81ea\u8eab.\u8d4b\u80fd("advanced_protection", this.\u8d4b\u80fd, null);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (\u62bd\u8c61.\u5347\u7ea7) {
            object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd(\u62bd\u8c61.\u8ddf\u8fdb && bl ? "phone_honor" : "phone_huawei", this.\u8d4b\u80fd, null);
            if (object != null) {
                \u79c1\u57df \u79c1\u57df3;
                Object object8 = object;
                object = \u9020\u5e02.\u6293\u624b;
                \u89e6\u8fbe2 = \u79c1\u57df3;
                \u79c1\u57df3 = new \u79c1\u57df(object);
                object8.\u8d4b\u80fd.\u8d4b\u80fd(-258390536, \u89e6\u8fbe2);
            }
            if (bl) {
                \u6d1e\u81ea\u8eab.\u8d4b\u80fd("HwMagicWindowService", this.\u8d4b\u80fd, null);
                return;
            }
        }
    }
}

