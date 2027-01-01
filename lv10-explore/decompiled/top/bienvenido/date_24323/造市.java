/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.telephony.SubscriptionInfo
 *  kotlin.Pair
 *  kotlin.TuplesKt
 *  kotlin.collections.CollectionsKt
 */
package top.bienvenido.date_24323;

import android.telephony.SubscriptionInfo;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Random;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u62a4\u57ce\u6cb3;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u8d77\u98de;

public final class \u9020\u5e02 {
    public static final String \u8d4b\u80fd;
    public static final String \u6293\u624b;
    public static final ArrayList \u4e2d\u53f0;

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static {
        Object object;
        block18: {
            Object[] objectArray;
            int n;
            StringBuilder stringBuilder;
            SecureRandom secureRandom;
            int n2;
            SecureRandom secureRandom2;
            StringBuilder stringBuilder2;
            Object object2 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
            CharSequence charSequence = stringBuilder2;
            stringBuilder2 = new StringBuilder();
            int n3 = 36;
            SecureRandom secureRandom3 = secureRandom2;
            secureRandom2 = new SecureRandom();
            for (n2 = 0; n2 < 16; ++n2) {
                charSequence.append(((String)object2).charAt(secureRandom3.nextInt(n3)));
            }
            \u8d4b\u80fd = charSequence.toString();
            object2 = secureRandom;
            charSequence = (new String[]{"35133133", "86576905", "86811305", "86538206", "35619596", "86415006", "86953506", "86866106"})[new SecureRandom().nextInt(8)];
            StringBuilder stringBuilder3 = stringBuilder;
            stringBuilder = new StringBuilder((String)charSequence);
            for (n = 0; n < 6; ++n) {
                stringBuilder3.append(((Random)object2).nextInt(10));
            }
            object2 = stringBuilder3.toString();
            int n4 = 0;
            n2 = 0;
            for (n = 0; n < 14; ++n) {
                if (n % 2 == 0) {
                    n4 = ((String)object2).charAt(n) + n4 - 48;
                    continue;
                }
                int n5 = (((String)object2).charAt(n) - 48) * 2;
                if (n5 < 10) {
                    n2 += n5;
                    continue;
                }
                n2 = n2 + 1 + n5 - 10;
            }
            char c = (n4 + n2) % 10;
            c = c == '\u0000' ? (char)'0' : (char)((char)(58 - c));
            StringBuilder stringBuilder4 = stringBuilder3;
            stringBuilder4.append(c);
            \u6293\u624b = stringBuilder4.toString();
            try {
                block19: {
                    if (!\u62bd\u8c61.\u6293\u624b) break block18;
                    object = new SubscriptionInfo[1];
                    n = 0;
                    stringBuilder3 = (SubscriptionInfo)\u62a4\u57ce\u6cb3.\u6293\u624b.allocateInstance(SubscriptionInfo.class);
                    Pair pair = TuplesKt.to((Object)"mDisplayName", (Object)"Three.62v.net");
                    String string = \u8d4b\u80fd;
                    Pair pair2 = TuplesKt.to((Object)"mIccId", (Object)string);
                    Object object3 = TuplesKt.to((Object)"mCarrierName", (Object)"Three.62v.net");
                    Pair[] pairArray = TuplesKt.to((Object)"mNumber", (Object)String.valueOf(System.currentTimeMillis()));
                    Pair pair3 = TuplesKt.to((Object)"mCountryIso", (Object)"826");
                    Pair[] pairArray2 = new Pair[5];
                    Pair[] pairArray3 = pairArray2;
                    pairArray2[0] = pair;
                    pairArray2[1] = pair2;
                    pairArray2[2] = object3;
                    pairArray2[3] = pairArray;
                    pairArray2[4] = pair3;
                    int n6 = 5;
                    for (int i = 0; i < n6; ++i) {
                        Pair pair4 = pairArray3[i];
                        object3 = (String)pair4.getFirst();
                        pairArray = pair4.getSecond();
                        new \u8d77\u98de((String)object3).\u6293\u624b.\u8d4b\u80fd((Object)stringBuilder3, (Object)pairArray);
                    }
                    if (!\u62bd\u8c61.\u6c89\u6dc0) break block19;
                    Pair pair5 = TuplesKt.to((Object)"mGroupOwner", (Object)"");
                    string = TuplesKt.to((Object)"mCardString", (Object)string);
                    String string2 = "mEhplmns";
                    Object object4 = \u4e0b\u6c89.\u95ed\u73af;
                    object3 = TuplesKt.to((Object)string2, (Object)object4);
                    object4 = TuplesKt.to((Object)"mHplmns", (Object)object4);
                    Pair[] pairArray4 = new Pair[4];
                    pairArray = pairArray4;
                    try {
                        pairArray4[0] = pair5;
                        pairArray4[1] = string;
                        pairArray4[2] = object3;
                        pairArray4[3] = object4;
                        int n7 = 4;
                        for (int i = 0; i < n7; ++i) {
                            Pair pair6 = pairArray[i];
                            object4 = (String)pair6.getFirst();
                            object3 = pair6.getSecond();
                            new \u8d77\u98de((String)object4).\u6293\u624b.\u8d4b\u80fd((Object)stringBuilder3, object3);
                        }
                    }
                    catch (Exception exception) {}
                }
                Object[] objectArray2 = object;
                objectArray = object;
            }
            catch (Throwable throwable) {}
            objectArray2[n] = stringBuilder3;
            object = CollectionsKt.arrayListOf((Object[])objectArray);
        }
        object = null;
        \u4e2d\u53f0 = object;
    }
}

