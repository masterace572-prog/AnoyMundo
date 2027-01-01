/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.Unit
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.Unit;
import top.bienvenido.date_24323.\u589e\u957f;
import top.bienvenido.date_24323.\u751f\u6001;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u95ed\u73af
extends \u89e6\u8fbe {
    public static final Unit \u8d4b\u80fd(Object[] object, \u589e\u957f \u589e\u957f2) {
        Object object2 = object[0];
        object2 = object2 != null ? object2.toString() : null;
        object = object[1];
        object = object != null ? object.toString() : null;
        \u589e\u957f2.\u8d4b\u80fd((String)object2, (String)object);
        return Unit.INSTANCE;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        return \u751f\u6001.\u843d\u5730.\u8d4b\u80fd(arg_0 -> \u95ed\u73af.\u8d4b\u80fd(objectArray, arg_0));
    }
}

