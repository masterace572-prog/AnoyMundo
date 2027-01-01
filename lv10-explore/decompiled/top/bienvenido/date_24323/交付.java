/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u4ea4\u4ed8
extends \u89e6\u8fbe {
    public static final Map \u8d4b\u80fd(Object[] object, \u589e\u957f \u589e\u957f2) {
        Object object2 = object[0];
        object2 = object2 != null ? object2.toString() : null;
        object = object[1];
        object = object != null ? object.toString() : null;
        return \u589e\u957f2.\u54cd\u5e94((String)object2, (String)object);
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        Map map = (Map)\u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u4ea4\u4ed8.\u8d4b\u80fd(objectArray, arg_0));
        if (map == null) {
            return new LinkedHashMap();
        }
        return map;
    }
}

