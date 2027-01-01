/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.util.AbstractMap;
import java.util.Set;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u5f00\u62d3;
import top.bienvenido.date_24323.\u753b\u997c;

public final class \u515c\u5e95
extends AbstractMap {
    public int[] \u8d4b\u80fd;
    public Object[] \u6293\u624b;
    public int \u4e2d\u53f0;
    public final \u5f00\u62d3 \u95ed\u73af = new \u5f00\u62d3(this);

    public \u515c\u5e95(int n) {
        this.\u8d4b\u80fd = \u4e0b\u6c89.\u8d4b\u80fd;
        this.\u6293\u624b = \u4e0b\u6c89.\u4e2d\u53f0;
    }

    @Override
    public final void clear() {
        \u515c\u5e95 \u515c\u5e952 = this;
        \u515c\u5e952.\u8d4b\u80fd = \u4e0b\u6c89.\u8d4b\u80fd;
        \u515c\u5e952.\u6293\u624b = \u4e0b\u6c89.\u4e2d\u53f0;
        \u515c\u5e952.\u4e2d\u53f0 = 0;
    }

    @Override
    public final boolean containsKey(Object object) {
        int n = object != null ? object.hashCode() : 0;
        return \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, this.\u4e2d\u53f0, n) >= 0;
    }

    @Override
    public final Object get(Object object) {
        int n = object != null ? object.hashCode() : 0;
        if ((n = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, this.\u4e2d\u53f0, n)) >= 0) {
            return this.\u6293\u624b[n << 1 | 1];
        }
        return null;
    }

    @Override
    public final Object put(Object objectArray, Object object) {
        int n;
        int n2 = objectArray != null ? objectArray.hashCode() : 0;
        int n3 = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, this.\u4e2d\u53f0, n2);
        if (n3 >= 0) {
            int n4 = n3 << 1 | 1;
            objectArray = this.\u6293\u624b;
            objectArray[n4] = object;
            return this.\u6293\u624b[n4];
        }
        int n5 = this.\u4e2d\u53f0;
        Object[] objectArray2 = this.\u8d4b\u80fd;
        if (n5 >= this.\u8d4b\u80fd.length) {
            int n6 = n5 | 1;
            this.\u8d4b\u80fd = objectArray2 = new int[n6 << 1];
            this.\u6293\u624b = new Object[n6 << 2];
            n = objectArray2.length;
            System.arraycopy(objectArray2, 0, objectArray2, 0, n);
            objectArray2 = this.\u6293\u624b;
            n = this.\u6293\u624b.length;
            System.arraycopy(this.\u6293\u624b, 0, objectArray2, 0, n);
        }
        \u515c\u5e95 \u515c\u5e952 = this;
        Object[] objectArray3 = \u515c\u5e952.\u6293\u624b;
        objectArray2 = \u515c\u5e952.\u8d4b\u80fd;
        n = ~n3;
        int n7 = n << 1;
        if (n < n5) {
            int n8 = n + 1;
            int n9 = n5 - n;
            System.arraycopy(objectArray2, n, objectArray2, n8, n9);
            System.arraycopy(objectArray3, n7, objectArray3, n8 <<= 1, n9 <<= 1);
        }
        objectArray2[n] = n2;
        objectArray3[n7] = objectArray;
        objectArray3[n7 | 1] = object;
        this.\u4e2d\u53f0 = n5 + 1;
        return null;
    }

    @Override
    public final Object remove(Object object) {
        int n = object != null ? object.hashCode() : 0;
        if ((n = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, this.\u4e2d\u53f0, n)) >= 0) {
            \u515c\u5e95 \u515c\u5e952 = this;
            Object[] objectArray = \u515c\u5e952.\u6293\u624b;
            int n2 = n << 1;
            Object object2 = \u515c\u5e952.\u6293\u624b[n2 | 1];
            int n3 = \u515c\u5e952.\u4e2d\u53f0;
            if (n3 <= 1) {
                this.clear();
                return object2;
            }
            int[] nArray = this.\u8d4b\u80fd;
            if (--n3 < this.\u8d4b\u80fd.length >> 2) {
                int[] nArray2 = new int[n3];
                this.\u8d4b\u80fd = nArray2;
                this.\u6293\u624b = new Object[n3 << 1];
                if (n > 0) {
                    System.arraycopy(nArray, 0, nArray2, 0, n);
                    System.arraycopy(objectArray, 0, this.\u6293\u624b, 0, n2);
                }
                if (n < n3) {
                    int n4 = n + 1;
                    nArray2 = this.\u8d4b\u80fd;
                    int n5 = n3 - n;
                    System.arraycopy(nArray, n4, nArray2, n, n5);
                    n = n4 << 1;
                    Object[] objectArray2 = this.\u6293\u624b;
                    int n6 = n5 << 1;
                    System.arraycopy(objectArray, n, objectArray2, n2, n6);
                }
            } else {
                if (n < n3) {
                    int n7 = n + 1;
                    int n8 = n3 - n;
                    System.arraycopy(nArray, n7, nArray, n, n8);
                    n = n7 << 1;
                    int n9 = n8 << 1;
                    System.arraycopy(objectArray, n, objectArray, n2, n9);
                }
                int n10 = n3 << 1;
                objectArray[n10] = null;
                objectArray[n10 | 1] = null;
            }
            this.\u4e2d\u53f0 = n3;
            return object2;
        }
        return null;
    }

    @Override
    public final int size() {
        return this.\u4e2d\u53f0;
    }

    @Override
    public final Set entrySet() {
        return this.\u95ed\u73af.\u8d4b\u80fd;
    }
}

