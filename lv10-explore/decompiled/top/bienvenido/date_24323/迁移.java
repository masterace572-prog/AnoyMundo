/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import java.lang.reflect.Method;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u53d8\u8fc1;
import top.bienvenido.date_24323.\u5e73\u53f0\u5316;
import top.bienvenido.date_24323.\u6c34\u4f4d;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public final class \u8fc1\u79fb
extends \u53d8\u8fc1 {
    public static final \u8fc1\u79fb \u8d4b\u80fd;
    public static final \u5e73\u53f0\u5316 \u6293\u624b;

    static {
        \u5e73\u53f0\u5316 \u5e73\u53f0\u53162;
        \u8d4b\u80fd = new \u8fc1\u79fb();
        int n = 20;
        int[] nArray = new int[20];
        int[] nArray2 = nArray;
        nArray[0] = 52602690;
        nArray2[1] = -2062386608;
        nArray2[2] = -895673731;
        nArray2[3] = -139251669;
        nArray2[4] = -244555749;
        nArray2[5] = -1726932149;
        nArray2[6] = 1903902114;
        nArray2[7] = 542441041;
        nArray2[8] = -223469635;
        nArray2[9] = 434482434;
        nArray2[10] = -406040016;
        nArray2[11] = 1365911975;
        nArray2[12] = 36778333;
        nArray2[13] = -5573545;
        nArray2[14] = -751646898;
        nArray2[15] = 691260818;
        nArray2[16] = 710297143;
        nArray2[17] = 175802396;
        nArray2[18] = 1344438003;
        nArray2[19] = 1011607;
        \u5e73\u53f0\u5316 \u5e73\u53f0\u53163 = \u5e73\u53f0\u53162;
        \u5e73\u53f0\u53162 = new \u5e73\u53f0\u5316(n);
        for (int i = 0; i < n; ++i) {
            try {
                \u5e73\u53f0\u53163.\u8d4b\u80fd(nArray2[i]);
            }
            catch (Exception exception) {
                \u5e73\u53f0\u5316 \u5e73\u53f0\u53164;
                \u5e73\u53f0\u53163 = \u5e73\u53f0\u53164;
                \u5e73\u53f0\u53164 = new \u5e73\u53f0\u5316(0);
                break;
            }
            continue;
        }
        \u6293\u624b = \u5e73\u53f0\u53163;
    }

    @Override
    public final Object \u8d4b\u80fd(Object object, Method method, Object[] objectArray) {
        block10: {
            boolean bl;
            String string;
            block13: {
                block12: {
                    block11: {
                        try {
                            string = (String)\u89e6\u8fbe.\u8d4b\u80fd(objectArray, String.class);
                            if (string == null) break block10;
                        }
                        catch (Exception exception) {}
                        String string2 = string;
                        \u5e73\u53f0\u5316 \u5e73\u53f0\u53162 = \u6293\u624b;
                        int n = string2.hashCode();
                        if (\u753b\u997c.\u8d4b\u80fd(\u5e73\u53f0\u53162.\u8d4b\u80fd, \u5e73\u53f0\u53162.\u6293\u624b, n) >= 0) break block11;
                        if (!StringsKt.startsWith$default((String)string, (String)"com.google.android.", (boolean)false, (int)2, null)) break block12;
                    }
                    bl = true;
                    break block13;
                }
                bl = false;
            }
            if (!bl) {
                if (!StringsKt.startsWith$default((String)string, (String)\u6c34\u4f4d.\u6293\u624b, (boolean)false, (int)2, null)) break block10;
            }
            String cfr_ignored_0 = "Assume application obtained permission -> " + string;
            return 0;
        }
        return super.\u8d4b\u80fd(object, method, objectArray);
    }
}

