/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.AttributionSource
 *  android.content.ComponentName
 *  android.os.Parcelable
 *  android.os.WorkSource
 */
package top.bienvenido.date_24323;

import android.content.AttributionSource;
import android.content.ComponentName;
import android.os.Parcelable;
import android.os.WorkSource;
import java.lang.constant.Constable;
import top.bienvenido.date_24323.\u516c\u57df;
import top.bienvenido.date_24323.\u53d8\u8fc1;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u89e6\u53d1;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u672c\u6211 {
    public static final \u89e6\u8fbe \u8d4b\u80fd;
    public static final \u53d8\u8fc1 \u6293\u624b;
    public static final \u89e6\u53d1 \u4e2d\u53f0;
    public static final \u79c1\u57df \u95ed\u73af;
    public static final \u79c1\u57df \u843d\u5730;
    public static final \u79c1\u57df \u6f0f\u6597;
    public static final \u79c1\u57df \u6c89\u6dc0;
    public static final \u79c1\u57df \u7ed9\u5230;
    public static final \u516c\u57df \u5e73\u53f0;
    public static final \u516c\u57df \u54cd\u5e94;

    static {
        ComponentName componentName;
        \u89e6\u53d1 \u89e6\u53d12;
        \u8d4b\u80fd = new \u89e6\u8fbe();
        \u6293\u624b = new \u53d8\u8fc1();
        \u89e6\u53d1 \u89e6\u53d13 = \u89e6\u53d12;
        \u4e2d\u53f0 = new \u89e6\u53d1();
        Constable constable = 0;
        \u95ed\u73af = new \u79c1\u57df(constable);
        constable = 1;
        \u843d\u5730 = new \u79c1\u57df(constable);
        constable = Boolean.TRUE;
        \u6f0f\u6597 = new \u79c1\u57df(constable);
        constable = Boolean.FALSE;
        \u6c89\u6dc0 = new \u79c1\u57df(constable);
        \u7ed9\u5230 = new \u79c1\u57df(null);
        constable = componentName;
        String string = \u98ce\u53e3.\u6293\u624b;
        componentName = new ComponentName(string, string);
        \u5e73\u53f0 = new \u516c\u57df(\u89e6\u53d13, ComponentName.class, (Parcelable)constable);
        \u54cd\u5e94 = new \u516c\u57df(\u89e6\u53d13, WorkSource.class, null);
    }

    public static \u89e6\u8fbe \u8d4b\u80fd(\u53d8\u8fc1 \u53d8\u8fc12) {
        if (\u62bd\u8c61.\u5e73\u53f0) {
            return new \u516c\u57df(\u53d8\u8fc12, AttributionSource.class, (Parcelable)\u98ce\u53e3.\u8d4b\u80fd.getAttributionSource());
        }
        return \u53d8\u8fc12;
    }
}

