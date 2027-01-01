/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

public abstract class \u8bb2\u6545\u4e8b {
    public static int[] \u8d4b\u80fd(int[] nArray, int n, int n2, int n3) {
        if (n + 1 <= nArray.length) {
            int[] nArray2 = nArray;
            int n4 = n;
            n = n2 + 1;
            int n5 = n4 - n2;
            System.arraycopy(nArray2, n2, nArray, n, n5);
            nArray2[n2] = n3;
            return nArray;
        }
        int[] nArray3 = new int[(n | 1) << 1];
        int n6 = n2;
        System.arraycopy(nArray, 0, nArray3, 0, n2);
        nArray3[n2] = n3;
        int n7 = n2 + 1;
        n2 = nArray.length - n2;
        System.arraycopy(nArray, n6, nArray3, n7, n2);
        return nArray3;
    }
}

