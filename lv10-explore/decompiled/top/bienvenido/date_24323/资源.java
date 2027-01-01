/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.IClipboardManagerExt
 *  system.ext.loader.core.ExtCreator
 *  system.ext.loader.core.ExtRegistry
 */
package top.bienvenido.date_24323;

import android.content.IClipboardManagerExt;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import system.ext.loader.core.ExtCreator;
import system.ext.loader.core.ExtRegistry;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u6d6e\u5c42;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u8d44\u6e90
extends \u96c6\u6210 {
    public static final \u8d44\u6e90 \u6293\u624b = new \u8d44\u6e90();

    public static final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return new \u6d6e\u5c42();
    }

    @Override
    public final void \u8d4b\u80fd() {
        if (\u62bd\u8c61.\u54cd\u5e94) {
            ExtRegistry.registerExt(IClipboardManagerExt.class, (ExtCreator)((ExtCreator)Proxy.newProxyInstance(IClipboardManagerExt.class.getClassLoader(), new Class[]{ExtCreator.class}, \u8d44\u6e90::\u8d4b\u80fd)));
            return;
        }
        Object object = \u771f\u9999.\u6293\u624b("android.content.ClipboardManagerExtPlugin", "constructor");
        Constructor constructor = \u6d6e\u5c42.class.getDeclaredConstructor(\u4e0b\u6c89.\u6293\u624b);
        constructor.setAccessible(true);
        new \u8d77\u98de((String)"ctor").\u6293\u624b.\u8d4b\u80fd(object, (Object)constructor);
    }
}

