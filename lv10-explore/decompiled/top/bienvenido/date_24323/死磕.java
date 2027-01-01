/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.LinkProperties
 *  android.net.ProxyInfo
 *  kotlin.collections.CollectionsKt
 */
package top.bienvenido.date_24323;

import android.net.LinkProperties;
import android.net.ProxyInfo;
import java.lang.reflect.Method;
import java.net.URI;
import java.util.List;
import kotlin.collections.CollectionsKt;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u6b7b\u78d5
extends \u89e6\u53d1 {
    public final \u81ea\u6d3d \u6293\u624b = \u771f\u9999.\u8d4b\u80fd(LinkProperties.class, "mHttpProxy");

    @Override
    public final Object \u8d4b\u80fd(Object object, Method object2, Object[] objectArray) {
        if ((object = super.\u8d4b\u80fd(object, (Method)object2, objectArray)) != null) {
            object2 = \u6c34\u4f4d.\u7ed9\u5230;
            if (((String)object2).length() > 0 && object instanceof LinkProperties) {
                Object object3;
                \u81ea\u6d3d \u81ea\u6d3d2;
                Object object4;
                try {
                    object4 = object;
                    \u81ea\u6d3d2 = ((\u6b7b\u78d5)((Object)uRI)).\u6293\u624b;
                    object3 = object;
                    URI uRI = URI.create((String)object2);
                }
                catch (Exception exception) {}
                \u81ea\u6d3d2.\u8d4b\u80fd(object3, (Object)ProxyInfo.buildDirectProxy((String)uRI.getHost(), (int)uRI.getPort(), (List)CollectionsKt.listOf((Object[])new String[]{"*.cn", "localhost", "127.*", "[::1]", "0.0.0.0", "[::0]"})));
                return object4;
            }
            return object;
        }
        return null;
    }
}

