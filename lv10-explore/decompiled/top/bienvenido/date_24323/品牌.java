/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.ConditionVariable
 */
package top.bienvenido.date_24323;

import android.os.ConditionVariable;
import top.bienvenido.date_24323.\u5dee\u5f02\u5316;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u6fc0\u6d3b;

public final class \u54c1\u724c {
    public final String \u8d4b\u80fd;
    public final String \u6293\u624b;
    public final String \u4e2d\u53f0;
    public final boolean \u95ed\u73af;
    public final int \u843d\u5730;
    public final int \u6f0f\u6597;
    public boolean \u6c89\u6dc0;
    public \u6fc0\u6d3b \u7ed9\u5230;
    public int \u5e73\u53f0;
    public final ConditionVariable \u54cd\u5e94;
    public final \u5dee\u5f02\u5316 \u540c\u6b65;
    public final \u6241\u5e73\u5316 \u5bf9\u9f50;
    public final \u5dee\u5f02\u5316 \u5bf9\u6807;
    public final \u5dee\u5f02\u5316 \u8fed\u4ee3;

    public \u54c1\u724c(String string, String string2, String string3, boolean bl, int n, int n2) {
        \u5dee\u5f02\u5316 \u5dee\u5f02\u53162;
        \u5dee\u5f02\u5316 \u5dee\u5f02\u53163;
        \u6241\u5e73\u5316 \u6241\u5e73\u53162;
        \u5dee\u5f02\u5316 \u5dee\u5f02\u53164;
        ConditionVariable conditionVariable;
        ((\u54c1\u724c)object).\u8d4b\u80fd = string;
        ((\u54c1\u724c)object).\u6293\u624b = string2;
        ((\u54c1\u724c)object).\u4e2d\u53f0 = string3;
        ((\u54c1\u724c)object).\u95ed\u73af = bl;
        ((\u54c1\u724c)object).\u843d\u5730 = n;
        ((\u54c1\u724c)object).\u6f0f\u6597 = n2;
        ((\u54c1\u724c)object).\u6c89\u6dc0 = true;
        Object object = conditionVariable;
        conditionVariable = new ConditionVariable();
        v1.\u54cd\u5e94 = object;
        object = \u5dee\u5f02\u53164;
        \u5dee\u5f02\u53164 = new \u5dee\u5f02\u5316();
        v1.\u540c\u6b65 = object;
        object = \u6241\u5e73\u53162;
        \u6241\u5e73\u53162 = new \u6241\u5e73\u5316(0);
        v1.\u5bf9\u9f50 = object;
        object = \u5dee\u5f02\u53163;
        \u5dee\u5f02\u53163 = new \u5dee\u5f02\u5316();
        v1.\u5bf9\u6807 = object;
        object = \u5dee\u5f02\u53162;
        \u5dee\u5f02\u53162 = new \u5dee\u5f02\u5316();
        v1.\u8fed\u4ee3 = object;
    }
}

