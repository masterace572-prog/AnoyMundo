/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

public abstract class \u753b\u997c {
    public static int \u8d4b\u80fd(int[] nArray, int n, int n2) {
        int n3 = n;
        n = 0;
        int n4 = n3 - 1;
        while (n <= n4) {
            int n5 = n + n4 >>> 1;
            int n6 = nArray[n5];
            if (n6 < n2) {
                n = n5 + 1;
                continue;
            }
            if (n6 > n2) {
                n4 = n5 - 1;
                continue;
            }
            return n5;
        }
        return ~n;
    }
}

