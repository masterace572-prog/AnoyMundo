/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ParceledListSlice
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.content.pm.ParceledListSlice;
import java.util.List;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u786e\u8ba4;
import top.bienvenido.date_24323.\u8bc1\u8a00;

public abstract class \u660e\u786e {
    public static final Function1 \u8d4b\u80fd;

    static {
        Function1 function1;
        if (\u62bd\u8c61.\u6f0f\u6597) {
            function1 = \u8bc1\u8a00.\u8d4b\u80fd;
        } else {
            \u786e\u8ba4 \u786e\u8ba42;
            function1 = \u786e\u8ba42;
            \u786e\u8ba42 = new \u786e\u8ba4();
        }
        \u8d4b\u80fd = function1;
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static List \u8d4b\u80fd(Object object) {
        try {
            if (object instanceof ParceledListSlice) return (List)\u8d4b\u80fd.invoke(object);
            return (List)object;
        }
        catch (Throwable throwable) {
            return null;
        }
    }

    public static ParceledListSlice \u8d4b\u80fd(List list) {
        try {
            return new ParceledListSlice(list);
        }
        catch (Throwable throwable) {
            return null;
        }
    }
}

