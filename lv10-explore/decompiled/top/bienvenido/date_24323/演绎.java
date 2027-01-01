/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u753b\u997c;

public final class \u6f14\u7ece {
    public int[] \u8d4b\u80fd;
    public int[] \u6293\u624b;
    public int \u4e2d\u53f0;

    public \u6f14\u7ece() {
        Object object = \u4e0b\u6c89.\u8d4b\u80fd;
        v0.\u8d4b\u80fd = \u4e0b\u6c89.\u8d4b\u80fd;
        v0.\u6293\u624b = (int[])object;
        v0.\u4e2d\u53f0 = 0;
    }

    public final void \u8d4b\u80fd(int n, int n2) {
        int[] nArray = this.\u8d4b\u80fd;
        int n3 = this.\u4e2d\u53f0;
        int n4 = \u753b\u997c.\u8d4b\u80fd(this.\u8d4b\u80fd, n3, n);
        if (n4 >= 0) {
            this.\u6293\u624b[n4] = n2;
            return;
        }
        n4 ^= 0xFFFFFFFF;
        int n5 = n3 + 1;
        if (n5 <= nArray.length) {
            int n6 = n4 + 1;
            int n7 = n3 - n4;
            System.arraycopy(nArray, n4, nArray, n6, n7);
            nArray[n4] = n;
        } else {
            int[] nArray2 = new int[(n3 | 1) << 1];
            int[] nArray3 = nArray2;
            System.arraycopy(nArray, 0, nArray3, 0, n4);
            nArray2[n4] = n;
            n = n4 + 1;
            int n8 = nArray.length - n4;
            System.arraycopy(nArray, n4, nArray3, n, n8);
            nArray = nArray3;
        }
        \u6f14\u7ece \u6f14\u7ece2 = this;
        \u6f14\u7ece2.\u8d4b\u80fd = nArray;
        int[] nArray4 = \u6f14\u7ece2.\u6293\u624b;
        if (n5 <= \u6f14\u7ece2.\u6293\u624b.length) {
            int n9 = n4 + 1;
            System.arraycopy(nArray4, n4, nArray4, n9, n3 -= n4);
            nArray4[n4] = n2;
        } else {
            int[] nArray5 = new int[(n3 | 1) << 1];
            nArray = nArray5;
            System.arraycopy(nArray4, 0, nArray, 0, n4);
            nArray5[n4] = n2;
            int n10 = n4 + 1;
            n2 = nArray4.length - n4;
            System.arraycopy(nArray4, n4, nArray, n10, n2);
            nArray4 = nArray;
        }
        \u6f14\u7ece \u6f14\u7ece3 = this;
        \u6f14\u7ece3.\u6293\u624b = nArray4;
        \u6f14\u7ece3.\u4e2d\u53f0 = n5;
    }
}

