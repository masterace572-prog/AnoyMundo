/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.util.Arrays;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u8bb2\u6545\u4e8b;

public final class \u6241\u5e73\u5316 {
    public int[] \u8d4b\u80fd;
    public Object[] \u6293\u624b;
    public int \u4e2d\u53f0;

    public \u6241\u5e73\u5316(int n) {
        if (n == 0) {
            \u6241\u5e73\u5316 \u6241\u5e73\u53162 = this;
            \u6241\u5e73\u53162.\u8d4b\u80fd = \u4e0b\u6c89.\u8d4b\u80fd;
            \u6241\u5e73\u53162.\u6293\u624b = \u4e0b\u6c89.\u4e2d\u53f0;
        } else {
            this.\u6293\u624b = new Object[n];
            this.\u8d4b\u80fd = new int[n];
        }
        this.\u4e2d\u53f0 = 0;
    }

    public final Object \u8d4b\u80fd(int n) {
        if ((n = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, this.\u4e2d\u53f0, n)) < 0) {
            return null;
        }
        return this.\u6293\u624b[n];
    }

    public final void \u8d4b\u80fd(int n, Object object) {
        int[] nArray = this.\u8d4b\u80fd;
        int n2 = this.\u4e2d\u53f0;
        int n3 = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, n2, n);
        if (n3 >= 0) {
            this.\u6293\u624b[n3] = object;
            return;
        }
        int n4 = ~n3;
        this.\u8d4b\u80fd = \u8bb2\u6545\u4e8b.\u8d4b\u80fd(nArray, n2, n4, n);
        n3 = n2 + 1;
        Object[] objectArray = this.\u6293\u624b;
        if (n3 <= objectArray.length) {
            int n5 = n2;
            n2 = n4 + 1;
            int n6 = n5 - n4;
            System.arraycopy(objectArray, n4, objectArray, n2, n6);
            objectArray[n4] = object;
        } else {
            Object[] objectArray2 = new Object[(n2 | 1) << 1];
            Object[] objectArray3 = objectArray2;
            System.arraycopy(objectArray, 0, objectArray3, 0, n4);
            objectArray2[n4] = object;
            int n7 = n4 + 1;
            int n8 = objectArray.length - n4;
            System.arraycopy(objectArray, n4, objectArray3, n7, n8);
            objectArray = objectArray3;
        }
        \u6241\u5e73\u5316 \u6241\u5e73\u53162 = this;
        \u6241\u5e73\u53162.\u6293\u624b = objectArray;
        \u6241\u5e73\u53162.\u4e2d\u53f0 = n3;
    }

    public final Object[] \u8d4b\u80fd() {
        return Arrays.copyOf(this.\u6293\u624b, this.\u4e2d\u53f0);
    }

    public final boolean \u6293\u624b(int n) {
        int[] nArray = this.\u8d4b\u80fd;
        int n2 = this.\u4e2d\u53f0;
        if ((n = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, n2, n)) < 0) {
            return false;
        }
        if (n2 == 1) {
            \u6241\u5e73\u5316 \u6241\u5e73\u53162 = this;
            \u6241\u5e73\u53162.\u4e2d\u53f0 = 0;
            \u6241\u5e73\u53162.\u8d4b\u80fd = \u4e0b\u6c89.\u8d4b\u80fd;
            \u6241\u5e73\u53162.\u6293\u624b = \u4e0b\u6c89.\u4e2d\u53f0;
            return true;
        }
        int n3 = --n2 - n;
        Object[] objectArray = this.\u6293\u624b;
        if (n2 < this.\u6293\u624b.length >> 2) {
            int n4 = n2;
            Object[] objectArray2 = new Object[n4];
            int[] nArray2 = new int[n4];
            if (n != 0) {
                System.arraycopy(objectArray, 0, objectArray2, 0, n);
                System.arraycopy(nArray, 0, nArray2, 0, n);
            }
            if (n3 != 0) {
                int n5 = n + 1;
                System.arraycopy(objectArray, n5, objectArray2, n, n3);
                System.arraycopy(nArray, n5, nArray2, n, n3);
            }
            \u6241\u5e73\u5316 \u6241\u5e73\u53163 = this;
            \u6241\u5e73\u53163.\u6293\u624b = objectArray2;
            \u6241\u5e73\u53163.\u8d4b\u80fd = nArray2;
        } else {
            if (n3 != 0) {
                int n6 = n + 1;
                System.arraycopy(objectArray, n6, objectArray, n, n3);
                System.arraycopy(nArray, n6, nArray, n, n3);
            }
            objectArray[n2] = null;
        }
        this.\u4e2d\u53f0 = n2;
        return true;
    }
}

