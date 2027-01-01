/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.util.Iterator;
import java.util.Map;
import top.bienvenido.date_24323.\u5f00\u62d3;
import top.bienvenido.date_24323.\u7075\u6d3b;

public final class \u6301\u7eed
implements Iterator,
Map.Entry {
    public final int \u8d4b\u80fd;
    public int \u6293\u624b;
    public final /* synthetic */ \u7075\u6d3b \u4e2d\u53f0;

    public \u6301\u7eed(\u7075\u6d3b \u7075\u6d3b2) {
        \u6301\u7eed \u6301\u7eed2 = this;
        this.\u4e2d\u53f0 = \u7075\u6d3b2;
        \u6301\u7eed2.\u8d4b\u80fd = ((\u5f00\u62d3)\u7075\u6d3b2).\u6293\u624b.\u4e2d\u53f0 - 1;
        \u6301\u7eed2.\u6293\u624b = -1;
    }

    @Override
    public final boolean hasNext() {
        return this.\u6293\u624b < this.\u8d4b\u80fd;
    }

    public final Object getKey() {
        \u6301\u7eed \u6301\u7eed2 = \u7075\u6d3b2;
        \u7075\u6d3b \u7075\u6d3b2 = \u6301\u7eed2.\u4e2d\u53f0;
        return ((\u5f00\u62d3)\u7075\u6d3b2).\u6293\u624b.\u6293\u624b[\u6301\u7eed2.\u6293\u624b << 1];
    }

    public final Object getValue() {
        \u6301\u7eed \u6301\u7eed2 = \u7075\u6d3b2;
        \u7075\u6d3b \u7075\u6d3b2 = \u6301\u7eed2.\u4e2d\u53f0;
        return ((\u5f00\u62d3)\u7075\u6d3b2).\u6293\u624b.\u6293\u624b[(\u6301\u7eed2.\u6293\u624b << 1) + 1];
    }

    public final Object setValue(Object object) {
        \u6301\u7eed \u6301\u7eed2 = \u7075\u6d3b2;
        \u7075\u6d3b \u7075\u6d3b2 = \u6301\u7eed2.\u4e2d\u53f0;
        int n = \u6301\u7eed2.\u6293\u624b << 1 | 1;
        Object[] objectArray = ((\u5f00\u62d3)\u7075\u6d3b2).\u6293\u624b.\u6293\u624b;
        objectArray[n] = object;
        return ((\u5f00\u62d3)\u7075\u6d3b2).\u6293\u624b.\u6293\u624b[n];
    }

    public final Object next() {
        \u6301\u7eed \u6301\u7eed2 = this;
        ++\u6301\u7eed2.\u6293\u624b;
        return \u6301\u7eed2;
    }
}

