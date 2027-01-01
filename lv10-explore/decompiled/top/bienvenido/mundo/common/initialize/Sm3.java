/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.mundo.common.initialize;

import java.nio.charset.StandardCharsets;

public final class Sm3 {
    private static final int[] Initial = new int[]{1937774191, 1226093241, 388252375, -628488704, -1452330820, 372324522, -477237683, -1325724082};
    private static final char[] Hex = "0123456789abcdef".toCharArray();

    private Sm3() {
    }

    public static String Digest(String string) {
        int n;
        int n2;
        int n3;
        byte[] byArray = string.getBytes(StandardCharsets.UTF_8);
        int n4 = (byArray.length + 9 + 63) / 64;
        byte[] byArray2 = new byte[n4 * 64];
        System.arraycopy(byArray, 0, byArray2, 0, byArray.length);
        byArray2[byArray.length] = -128;
        long l = (long)byArray.length * 8L;
        for (int i = 0; i < 8; ++i) {
            byArray2[byArray2.length - 1 - i] = (byte)(l >>> i * 8);
        }
        int[] nArray = (int[])Initial.clone();
        int[] nArray2 = new int[68];
        for (int i = 0; i < byArray2.length; i += 64) {
            for (n3 = 0; n3 < 16; ++n3) {
                n2 = i + n3 * 4;
                nArray2[n3] = (byArray2[n2] & 0xFF) << 24 | (byArray2[n2 + 1] & 0xFF) << 16 | (byArray2[n2 + 2] & 0xFF) << 8 | byArray2[n2 + 3] & 0xFF;
            }
            for (n3 = 16; n3 < 68; ++n3) {
                n2 = nArray2[n3 - 16] ^ nArray2[n3 - 9] ^ Integer.rotateLeft(nArray2[n3 - 3], 15);
                nArray2[n3] = Sm3.PermuteOne(n2) ^ Integer.rotateLeft(nArray2[n3 - 13], 7) ^ nArray2[n3 - 6];
            }
            n3 = nArray[0];
            n2 = nArray[1];
            n = nArray[2];
            int n5 = nArray[3];
            int n6 = nArray[4];
            int n7 = nArray[5];
            int n8 = nArray[6];
            int n9 = nArray[7];
            for (int j = 0; j < 64; ++j) {
                int n10 = j < 16 ? 2043430169 : 2055708042;
                int n11 = Integer.rotateLeft(Integer.rotateLeft(n3, 12) + n6 + Integer.rotateLeft(n10, j), 7);
                int n12 = n11 ^ Integer.rotateLeft(n3, 12);
                int n13 = j < 16 ? n3 ^ n2 ^ n : n3 & n2 | n3 & n | n2 & n;
                int n14 = j < 16 ? n6 ^ n7 ^ n8 : n6 & n7 | ~n6 & n8;
                int n15 = n13 + n5 + n12 + (nArray2[j] ^ nArray2[j + 4]);
                int n16 = n14 + n9 + n11 + nArray2[j];
                n5 = n;
                n = Integer.rotateLeft(n2, 9);
                n2 = n3;
                n3 = n15;
                n9 = n8;
                n8 = Integer.rotateLeft(n7, 19);
                n7 = n6;
                n6 = Sm3.PermuteZero(n16);
            }
            nArray[0] = nArray[0] ^ n3;
            nArray[1] = nArray[1] ^ n2;
            nArray[2] = nArray[2] ^ n;
            nArray[3] = nArray[3] ^ n5;
            nArray[4] = nArray[4] ^ n6;
            nArray[5] = nArray[5] ^ n7;
            nArray[6] = nArray[6] ^ n8;
            nArray[7] = nArray[7] ^ n9;
        }
        char[] cArray = new char[64];
        for (n3 = 0; n3 < nArray.length; ++n3) {
            n2 = nArray[n3];
            for (n = 0; n < 8; ++n) {
                cArray[n3 * 8 + n] = Hex[n2 >>> 28 - n * 4 & 0xF];
            }
        }
        return new String(cArray);
    }

    private static int PermuteZero(int n) {
        return n ^ Integer.rotateLeft(n, 9) ^ Integer.rotateLeft(n, 17);
    }

    private static int PermuteOne(int n) {
        return n ^ Integer.rotateLeft(n, 15) ^ Integer.rotateLeft(n, 23);
    }
}

