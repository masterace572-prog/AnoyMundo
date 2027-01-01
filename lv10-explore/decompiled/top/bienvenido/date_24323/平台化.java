/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u753b\u997c;

public final class \u5e73\u53f0\u5316 {
    public int[] \u8d4b\u80fd;
    public int \u6293\u624b;

    public \u5e73\u53f0\u5316(int n) {
        if (n == 0) {
            this.\u8d4b\u80fd = \u4e0b\u6c89.\u8d4b\u80fd;
            return;
        }
        this.\u8d4b\u80fd = new int[n];
    }

    public final boolean \u8d4b\u80fd(int n) {
        int n2 = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, this.\u6293\u624b, n);
        if (n2 < 0) {
            int n3 = this.\u6293\u624b;
            int[] nArray = this.\u8d4b\u80fd;
            int n4 = ~n2;
            if (n3 + 1 <= nArray.length) {
                int n5 = n4 + 1;
                int n6 = n3 - n4;
                System.arraycopy(nArray, n4, nArray, n5, n6);
                nArray[n4] = n;
            } else {
                int[] nArray2 = new int[(n3 | 1) << 1];
                int[] nArray3 = nArray2;
                System.arraycopy(nArray, 0, nArray3, 0, n4);
                nArray2[n4] = n;
                n = n4 + 1;
                int n7 = nArray.length - n4;
                System.arraycopy(nArray, n4, nArray3, n, n7);
                nArray = nArray3;
            }
            this.\u8d4b\u80fd = nArray;
            this.\u6293\u624b = n3 + 1;
            return true;
        }
        return false;
    }
}

