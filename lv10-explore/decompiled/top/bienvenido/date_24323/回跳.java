/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.usage.StorageStats
 */
package top.bienvenido.date_24323;

import android.app.usage.StorageStats;
import java.lang.reflect.Method;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.date_24323.\u89e6\u53d1;

public final class \u56de\u8df3
extends \u89e6\u53d1 {
    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        if ((this = super.\u8d4b\u80fd(object, method, objectArray)) != null) return this;
        try {}
        catch (Throwable throwable) {
            return null;
        }
        return \u62a4\u57ce\u6cb3.\u6293\u624b.allocateInstance(StorageStats.class);
    }
}

