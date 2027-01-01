/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import kotlin.jvm.internal.Intrinsics;

public abstract class \u5206\u53d1 {
    public static String \u8d4b\u80fd(String string) {
        return "mundo@" + string + "@";
    }

    public static String \u8d4b\u80fd(String string, String string2) {
        if (Intrinsics.areEqual((Object)string2, (Object)"default_channel")) {
            return string2;
        }
        return \u5206\u53d1.\u8d4b\u80fd(string) + string2;
    }
}

