/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.content.IntentFilter
 *  android.net.Uri
 *  kotlin.text.StringsKt
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Set;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u5c01\u88c5;
import top.bienvenido.date_24323.\u5e73\u53f0\u5316;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u6536\u5272;
import top.bienvenido.date_24323.\u753b\u997c;
import top.bienvenido.date_24323.\u8bb2\u6545\u4e8b;

public abstract class \u5171\u4eab {
    public final \u6241\u5e73\u5316 \u8d4b\u80fd;
    public final \u6241\u5e73\u5316 \u6293\u624b;
    public final \u6241\u5e73\u5316 \u4e2d\u53f0;
    public final \u6241\u5e73\u5316 \u95ed\u73af;
    public final \u6241\u5e73\u5316 \u843d\u5730;
    public final \u6241\u5e73\u5316 \u6f0f\u6597;

    public \u5171\u4eab() {
        \u6241\u5e73\u5316 \u6241\u5e73\u53162;
        \u6241\u5e73\u5316 \u6241\u5e73\u53163;
        \u6241\u5e73\u5316 \u6241\u5e73\u53164;
        \u6241\u5e73\u5316 \u6241\u5e73\u53165;
        \u6241\u5e73\u5316 \u6241\u5e73\u53166;
        \u6241\u5e73\u5316 \u6241\u5e73\u53167;
        Object object = \u6241\u5e73\u53167;
        \u6241\u5e73\u53167 = new \u6241\u5e73\u5316(0);
        v1.\u8d4b\u80fd = object;
        object = \u6241\u5e73\u53166;
        \u6241\u5e73\u53166 = new \u6241\u5e73\u5316(0);
        v1.\u6293\u624b = object;
        object = \u6241\u5e73\u53165;
        \u6241\u5e73\u53165 = new \u6241\u5e73\u5316(0);
        v1.\u4e2d\u53f0 = object;
        object = \u6241\u5e73\u53164;
        \u6241\u5e73\u53164 = new \u6241\u5e73\u5316(0);
        v1.\u95ed\u73af = object;
        object = \u6241\u5e73\u53163;
        \u6241\u5e73\u53163 = new \u6241\u5e73\u5316(0);
        v1.\u843d\u5730 = object;
        object = \u6241\u5e73\u53162;
        \u6241\u5e73\u53162 = new \u6241\u5e73\u5316(0);
        v1.\u6f0f\u6597 = object;
    }

    public static void \u8d4b\u80fd(\u6241\u5e73\u5316 \u6241\u5e73\u53162, String string, IntentFilter intentFilter) {
        int n = string.hashCode();
        \u6241\u5e73\u5316 \u6241\u5e73\u53163 = (\u6241\u5e73\u5316)\u6241\u5e73\u53162.\u8d4b\u80fd(n);
        if (\u6241\u5e73\u53163 != null && \u6241\u5e73\u53163.\u6293\u624b(intentFilter.hashCode()) && \u6241\u5e73\u53163.\u4e2d\u53f0 == 0) {
            \u6241\u5e73\u53162.\u6293\u624b(n);
            return;
        }
    }

    public void \u8d4b\u80fd(IntentFilter intentFilter) {
        Object object;
        int n;
        Object[] objectArray;
        int n2;
        Iterator iterator = intentFilter.schemesIterator();
        Object object2 = ((\u5171\u4eab)((Object)\u6241\u5e73\u53163)).\u95ed\u73af;
        if (iterator == null) {
            n2 = 0;
        } else {
            int n3 = 0;
            while (iterator.hasNext()) {
                ++n3;
                int n4 = ((String)iterator.next()).hashCode();
                objectArray = \u6536\u5272.\u8d4b\u80fd;
                int[] nArray = ((\u6241\u5e73\u5316)object2).\u8d4b\u80fd;
                int n5 = ((\u6241\u5e73\u5316)object2).\u4e2d\u53f0;
                n = \u753b\u997c.\u8d4b\u80fd(((\u6241\u5e73\u5316)object2).\u8d4b\u80fd, n5, n4);
                if (n >= 0) {
                    object = ((\u6241\u5e73\u5316)object2).\u6293\u624b[n];
                } else {
                    int n6 = ~n;
                    ((\u6241\u5e73\u5316)object2).\u8d4b\u80fd = \u8bb2\u6545\u4e8b.\u8d4b\u80fd(nArray, n5, n6, n4);
                    ((\u6241\u5e73\u5316)object2).\u4e2d\u53f0 = n4 = n5 + 1;
                    object = objectArray.invoke();
                    objectArray = ((\u6241\u5e73\u5316)object2).\u6293\u624b;
                    if (n4 <= ((\u6241\u5e73\u5316)object2).\u6293\u624b.length) {
                        int n7 = n5;
                        n5 = n6 + 1;
                        n = n7 - n6;
                        System.arraycopy(objectArray, n6, objectArray, n5, n);
                        objectArray[n6] = object;
                    } else {
                        int n8 = n6;
                        Object[] objectArray2 = new Object[(n5 | 1) << 1];
                        Object[] objectArray3 = objectArray2;
                        System.arraycopy(objectArray, 0, objectArray3, 0, n6);
                        objectArray2[n6] = object;
                        int n9 = n6 + 1;
                        n6 = objectArray.length - n6;
                        System.arraycopy(objectArray, n8, objectArray3, n9, n6);
                        objectArray = objectArray3;
                    }
                    ((\u6241\u5e73\u5316)object2).\u6293\u624b = objectArray;
                }
                ((\u6241\u5e73\u5316)object).\u8d4b\u80fd(intentFilter.hashCode(), intentFilter);
            }
            n2 = n3;
        }
        int n10 = n2;
        n2 = ((\u5171\u4eab)((Object)\u6241\u5e73\u53163)).\u4e2d\u53f0(intentFilter);
        if (n10 == 0 && n2 == 0) {
            object2 = intentFilter.actionsIterator();
            \u6241\u5e73\u5316 \u6241\u5e73\u53162 = ((\u5171\u4eab)((Object)\u6241\u5e73\u53163)).\u843d\u5730;
            if (object2 != null) {
                while (object2.hasNext()) {
                    int n11 = ((String)object2.next()).hashCode();
                    objectArray = \u6536\u5272.\u8d4b\u80fd;
                    int[] nArray = \u6241\u5e73\u53162.\u8d4b\u80fd;
                    int n12 = \u6241\u5e73\u53162.\u4e2d\u53f0;
                    n = \u753b\u997c.\u8d4b\u80fd(\u6241\u5e73\u53162.\u8d4b\u80fd, n12, n11);
                    if (n >= 0) {
                        object = \u6241\u5e73\u53162.\u6293\u624b[n];
                    } else {
                        int n13 = ~n;
                        \u6241\u5e73\u53162.\u8d4b\u80fd = \u8bb2\u6545\u4e8b.\u8d4b\u80fd(nArray, n12, n13, n11);
                        \u6241\u5e73\u53162.\u4e2d\u53f0 = n11 = n12 + 1;
                        object = objectArray.invoke();
                        objectArray = \u6241\u5e73\u53162.\u6293\u624b;
                        if (n11 <= \u6241\u5e73\u53162.\u6293\u624b.length) {
                            int n14 = n12;
                            n12 = n13 + 1;
                            n = n14 - n13;
                            System.arraycopy(objectArray, n13, objectArray, n12, n);
                            objectArray[n13] = object;
                        } else {
                            int n15 = n13;
                            Object[] objectArray4 = new Object[(n12 | 1) << 1];
                            Object[] objectArray5 = objectArray4;
                            System.arraycopy(objectArray, 0, objectArray5, 0, n13);
                            objectArray4[n13] = object;
                            int n16 = n13 + 1;
                            n13 = objectArray.length - n13;
                            System.arraycopy(objectArray, n15, objectArray5, n16, n13);
                            objectArray = objectArray5;
                        }
                        \u6241\u5e73\u53162.\u6293\u624b = objectArray;
                    }
                    ((\u6241\u5e73\u5316)object).\u8d4b\u80fd(intentFilter.hashCode(), intentFilter);
                }
            }
        }
        if (n2 != 0) {
            Iterator iterator2 = intentFilter.actionsIterator();
            \u6241\u5e73\u5316 \u6241\u5e73\u53163 = ((\u5171\u4eab)((Object)\u6241\u5e73\u53163)).\u6f0f\u6597;
            if (iterator2 == null) {
                return;
            }
            while (iterator2.hasNext()) {
                int n17 = ((String)iterator2.next()).hashCode();
                Object[] objectArray6 = \u6536\u5272.\u8d4b\u80fd;
                int[] nArray = \u6241\u5e73\u53163.\u8d4b\u80fd;
                int n18 = \u6241\u5e73\u53163.\u4e2d\u53f0;
                int n19 = \u753b\u997c.\u8d4b\u80fd(\u6241\u5e73\u53163.\u8d4b\u80fd, n18, n17);
                if (n19 >= 0) {
                    object2 = \u6241\u5e73\u53163.\u6293\u624b[n19];
                } else {
                    int n20 = ~n19;
                    \u6241\u5e73\u53163.\u8d4b\u80fd = \u8bb2\u6545\u4e8b.\u8d4b\u80fd(nArray, n18, n20, n17);
                    \u6241\u5e73\u53163.\u4e2d\u53f0 = n17 = n18 + 1;
                    object2 = objectArray6.invoke();
                    objectArray6 = \u6241\u5e73\u53163.\u6293\u624b;
                    if (n17 <= \u6241\u5e73\u53163.\u6293\u624b.length) {
                        int n21 = n18;
                        n18 = n20 + 1;
                        n19 = n21 - n20;
                        System.arraycopy(objectArray6, n20, objectArray6, n18, n19);
                        objectArray6[n20] = object2;
                    } else {
                        int n22 = n20;
                        Object[] objectArray7 = new Object[(n18 | 1) << 1];
                        Object[] objectArray8 = objectArray7;
                        System.arraycopy(objectArray6, 0, objectArray8, 0, n20);
                        objectArray7[n20] = object2;
                        int n23 = n20 + 1;
                        n20 = objectArray6.length - n20;
                        System.arraycopy(objectArray6, n22, objectArray8, n23, n20);
                        objectArray6 = objectArray8;
                    }
                    \u6241\u5e73\u53163.\u6293\u624b = objectArray6;
                }
                ((\u6241\u5e73\u5316)object2).\u8d4b\u80fd(intentFilter.hashCode(), intentFilter);
            }
        }
    }

    public void \u8d4b\u80fd(\u5c01\u88c5 \u5c01\u88c52) {
        int n;
        Iterator iterator = \u5c01\u88c52.schemesIterator();
        Object object = ((\u5171\u4eab)((Object)\u6241\u5e73\u53163)).\u95ed\u73af;
        if (iterator == null) {
            n = 0;
        } else {
            int n2 = 0;
            while (iterator.hasNext()) {
                ++n2;
                \u5171\u4eab.\u8d4b\u80fd((\u6241\u5e73\u5316)object, (String)iterator.next(), \u5c01\u88c52);
            }
            n = n2;
        }
        int n3 = n;
        n = ((\u5171\u4eab)((Object)\u6241\u5e73\u53163)).\u95ed\u73af(\u5c01\u88c52);
        if (n3 == 0 && n == 0) {
            object = \u5c01\u88c52.actionsIterator();
            \u6241\u5e73\u5316 \u6241\u5e73\u53162 = ((\u5171\u4eab)((Object)\u6241\u5e73\u53163)).\u843d\u5730;
            if (object != null) {
                while (object.hasNext()) {
                    \u5171\u4eab.\u8d4b\u80fd(\u6241\u5e73\u53162, (String)object.next(), \u5c01\u88c52);
                }
            }
        }
        if (n != 0) {
            Iterator iterator2 = \u5c01\u88c52.actionsIterator();
            \u6241\u5e73\u5316 \u6241\u5e73\u53163 = ((\u5171\u4eab)((Object)\u6241\u5e73\u53163)).\u6f0f\u6597;
            if (iterator2 == null) {
                return;
            }
            while (iterator2.hasNext()) {
                \u5171\u4eab.\u8d4b\u80fd(\u6241\u5e73\u53163, (String)iterator2.next(), \u5c01\u88c52);
            }
        }
    }

    public final ArrayList \u8d4b\u80fd(Intent intent, String string, boolean bl, int n) {
        \u5e73\u53f0\u5316 \u5e73\u53f0\u53162;
        int n2;
        ArrayList arrayList;
        Intent intent2 = intent;
        String string2 = intent2.getScheme();
        ArrayList arrayList2 = arrayList;
        arrayList = new ArrayList();
        \u6241\u5e73\u5316 \u6241\u5e73\u53162 = null;
        \u6241\u5e73\u5316 \u6241\u5e73\u53163 = null;
        \u6241\u5e73\u5316 \u6241\u5e73\u53164 = null;
        \u6241\u5e73\u5316 \u6241\u5e73\u53165 = null;
        Object object = intent2.getAction();
        if (string != null && (n2 = StringsKt.indexOf$default((CharSequence)string, (char)'/', (int)0, (boolean)false, (int)6, null)) > 0) {
            if (n2 == 1 && string.charAt(0) == '*') {
                if (object != null) {
                    \u6241\u5e73\u53162 = (\u6241\u5e73\u5316)this.\u6f0f\u6597.\u8d4b\u80fd(((String)object).hashCode());
                }
            } else {
                String string3 = string;
                int n3 = StringsKt.take((String)string3, (int)n2).hashCode();
                \u6241\u5e73\u53163 = string3.length() == n2 + 2 && string.charAt(n2 + 1) == '*' ? (\u6241\u5e73\u5316)this.\u6293\u624b.\u8d4b\u80fd(n3) : (\u6241\u5e73\u5316)this.\u8d4b\u80fd.\u8d4b\u80fd(string.hashCode());
                \u5171\u4eab \u5171\u4eab2 = this;
                \u6241\u5e73\u53162 = (\u6241\u5e73\u5316)\u5171\u4eab2.\u4e2d\u53f0.\u8d4b\u80fd(n3);
                \u6241\u5e73\u53164 = (\u6241\u5e73\u5316)\u5171\u4eab2.\u4e2d\u53f0.\u8d4b\u80fd(42);
                \u6241\u5e73\u5316 \u6241\u5e73\u53166 = \u6241\u5e73\u53163;
                \u6241\u5e73\u53163 = \u6241\u5e73\u53162;
                \u6241\u5e73\u53162 = \u6241\u5e73\u53166;
            }
        }
        if (string2 != null) {
            \u6241\u5e73\u53165 = (\u6241\u5e73\u5316)this.\u95ed\u73af.\u8d4b\u80fd(string2.hashCode());
        } else if (string == null && object != null) {
            \u6241\u5e73\u53162 = (\u6241\u5e73\u5316)this.\u843d\u5730.\u8d4b\u80fd(((String)object).hashCode());
        }
        object = intent.getCategories();
        \u5e73\u53f0\u5316 \u5e73\u53f0\u53163 = \u5e73\u53f0\u53162;
        \u5e73\u53f0\u53162 = new \u5e73\u53f0\u5316(8);
        if (\u6241\u5e73\u53162 != null) {
            this.\u8d4b\u80fd(intent, (Set)object, bl, string, string2, \u6241\u5e73\u53162, arrayList2, n, \u5e73\u53f0\u53163);
        }
        if (\u6241\u5e73\u53163 != null) {
            this.\u8d4b\u80fd(intent, (Set)object, bl, string, string2, \u6241\u5e73\u53163, arrayList2, n, \u5e73\u53f0\u53163);
        }
        if (\u6241\u5e73\u53164 != null) {
            this.\u8d4b\u80fd(intent, (Set)object, bl, string, string2, \u6241\u5e73\u53164, arrayList2, n, \u5e73\u53f0\u53163);
        }
        if (\u6241\u5e73\u53165 != null) {
            this.\u8d4b\u80fd(intent, (Set)object, bl, string, string2, \u6241\u5e73\u53165, arrayList2, n, \u5e73\u53f0\u53163);
            return arrayList2;
        }
        return arrayList2;
    }

    public abstract int \u6293\u624b(IntentFilter var1);

    public boolean \u8d4b\u80fd(String string, IntentFilter intentFilter) {
        return true;
    }

    public abstract Object \u8d4b\u80fd(IntentFilter var1, int var2, int var3);

    public final int \u4e2d\u53f0(IntentFilter intentFilter) {
        Iterator iterator = intentFilter.typesIterator();
        if (iterator == null) {
            return 0;
        }
        int n = 0;
        while (iterator.hasNext()) {
            Object object;
            Object object2 = (String)iterator.next();
            ++n;
            int n2 = StringsKt.indexOf$default((CharSequence)object2, (char)'/', (int)0, (boolean)false, (int)6, null);
            if (n2 > 0) {
                object = StringsKt.take((String)object2, (int)n2).intern();
            } else {
                object = (String)object2 + "/*";
                String string = object;
                object = object2;
                object2 = string;
            }
            \u6241\u5e73\u5316 \u6241\u5e73\u53162 = this.\u8d4b\u80fd;
            int n3 = ((String)object2).hashCode();
            Object[] objectArray = \u6536\u5272.\u8d4b\u80fd;
            int[] nArray = \u6241\u5e73\u53162.\u8d4b\u80fd;
            int n4 = \u6241\u5e73\u53162.\u4e2d\u53f0;
            int n5 = \u753b\u997c.\u8d4b\u80fd(\u6241\u5e73\u53162.\u8d4b\u80fd, n4, n3);
            if (n5 >= 0) {
                object2 = \u6241\u5e73\u53162.\u6293\u624b[n5];
            } else {
                int n6 = ~n5;
                \u6241\u5e73\u53162.\u8d4b\u80fd = \u8bb2\u6545\u4e8b.\u8d4b\u80fd(nArray, n4, n6, n3);
                \u6241\u5e73\u53162.\u4e2d\u53f0 = n3 = n4 + 1;
                object2 = objectArray.invoke();
                Object[] objectArray2 = \u6241\u5e73\u53162.\u6293\u624b;
                if (n3 <= \u6241\u5e73\u53162.\u6293\u624b.length) {
                    int n7 = n4;
                    n4 = n6 + 1;
                    int n8 = n7 - n6;
                    System.arraycopy(objectArray2, n6, objectArray2, n4, n8);
                    objectArray2[n6] = object2;
                } else {
                    int n9 = n6;
                    Object[] objectArray3 = new Object[(n4 | 1) << 1];
                    Object[] objectArray4 = objectArray3;
                    System.arraycopy(objectArray2, 0, objectArray4, 0, n6);
                    objectArray3[n6] = object2;
                    int n10 = n6 + 1;
                    n6 = objectArray2.length - n6;
                    System.arraycopy(objectArray2, n9, objectArray4, n10, n6);
                    objectArray2 = objectArray4;
                }
                \u6241\u5e73\u53162.\u6293\u624b = objectArray2;
            }
            ((\u6241\u5e73\u5316)object2).\u8d4b\u80fd(intentFilter.hashCode(), intentFilter);
            object2 = n2 > 0 ? this.\u6293\u624b : this.\u4e2d\u53f0;
            n2 = ((String)object).hashCode();
            object = ((\u6241\u5e73\u5316)object2).\u8d4b\u80fd;
            int n11 = ((\u6241\u5e73\u5316)object2).\u4e2d\u53f0;
            int n12 = \u753b\u997c.\u8d4b\u80fd(((\u6241\u5e73\u5316)object2).\u8d4b\u80fd, n11, n2);
            if (n12 >= 0) {
                object2 = ((\u6241\u5e73\u5316)object2).\u6293\u624b[n12];
            } else {
                int n13 = ~n12;
                ((\u6241\u5e73\u5316)object2).\u8d4b\u80fd = \u8bb2\u6545\u4e8b.\u8d4b\u80fd((int[])object, n11, n13, n2);
                ((\u6241\u5e73\u5316)object2).\u4e2d\u53f0 = n2 = n11 + 1;
                Object object3 = objectArray.invoke();
                objectArray = ((\u6241\u5e73\u5316)object2).\u6293\u624b;
                if (n2 <= ((\u6241\u5e73\u5316)object2).\u6293\u624b.length) {
                    int n14 = n11;
                    n11 = n13 + 1;
                    n12 = n14 - n13;
                    System.arraycopy(objectArray, n13, objectArray, n11, n12);
                    objectArray[n13] = object3;
                } else {
                    int n15 = n13;
                    Object[] objectArray5 = new Object[(n11 | 1) << 1];
                    Object[] objectArray6 = objectArray5;
                    System.arraycopy(objectArray, 0, objectArray6, 0, n13);
                    objectArray5[n13] = object3;
                    int n16 = n13 + 1;
                    n13 = objectArray.length - n13;
                    System.arraycopy(objectArray, n15, objectArray6, n16, n13);
                    objectArray = objectArray6;
                }
                ((\u6241\u5e73\u5316)object2).\u6293\u624b = objectArray;
                object2 = object3;
            }
            ((\u6241\u5e73\u5316)object2).\u8d4b\u80fd(intentFilter.hashCode(), intentFilter);
        }
        return n;
    }

    public final int \u95ed\u73af(IntentFilter intentFilter) {
        Iterator iterator = intentFilter.typesIterator();
        if (iterator == null) {
            return 0;
        }
        int n = 0;
        while (iterator.hasNext()) {
            Object object;
            Object object2 = (String)iterator.next();
            ++n;
            int n2 = StringsKt.indexOf$default((CharSequence)object2, (char)'/', (int)0, (boolean)false, (int)6, null);
            if (n2 > 0) {
                object = StringsKt.take((String)object2, (int)n2).intern();
            } else {
                object = (String)object2 + "/*";
                String string = object;
                object = object2;
                object2 = string;
            }
            \u5171\u4eab.\u8d4b\u80fd(this.\u8d4b\u80fd, (String)object2, intentFilter);
            \u5171\u4eab.\u8d4b\u80fd(n2 > 0 ? this.\u6293\u624b : this.\u4e2d\u53f0, (String)object, intentFilter);
        }
        return n;
    }

    public final void \u8d4b\u80fd(Intent object, Set set, boolean bl, String string, String string2, \u6241\u5e73\u5316 \u6241\u5e73\u53162, ArrayList arrayList, int n, \u5e73\u53f0\u5316 \u5e73\u53f0\u53162) {
        Intent intent = object;
        object = intent.getAction();
        Uri uri = intent.getData();
        String string3 = intent.getPackage();
        int n2 = 0;
        while (n2 < \u6241\u5e73\u53162.\u4e2d\u53f0) {
            int n3;
            int n4;
            int n5;
            Object object2;
            if (!this.\u8d4b\u80fd(string3, (IntentFilter)(object2 = (IntentFilter)\u6241\u5e73\u53162.\u6293\u624b[n2++])) || (n5 = \u753b\u997c.\u8d4b\u80fd(\u5e73\u53f0\u53162.\u8d4b\u80fd, \u5e73\u53f0\u53162.\u6293\u624b, n4 = this.\u6293\u624b((IntentFilter)object2))) >= 0 || bl && !object2.hasCategory("android.intent.category.DEFAULT") || (n3 = object2.match((String)object, string, string2, uri, set, null)) < 0 || (object2 = this.\u8d4b\u80fd((IntentFilter)object2, n3, n)) == null) continue;
            \u5e73\u53f0\u5316 \u5e73\u53f0\u53163 = \u5e73\u53f0\u53162;
            arrayList.add(object2);
            int n6 = \u5e73\u53f0\u53163.\u6293\u624b;
            int[] nArray = \u5e73\u53f0\u53163.\u8d4b\u80fd;
            n3 = ~n5;
            int n7 = n6 + 1;
            if (n7 <= nArray.length) {
                int n8 = n6;
                n6 = n3 + 1;
                int n9 = n8 - n3;
                System.arraycopy(nArray, n3, nArray, n6, n9);
                nArray[n3] = n4;
            } else {
                int[] nArray2 = new int[(n6 | 1) << 1];
                int[] nArray3 = nArray2;
                System.arraycopy(nArray, 0, nArray3, 0, n3);
                nArray2[n3] = n4;
                n4 = n3 + 1;
                int n10 = nArray.length - n3;
                System.arraycopy(nArray, n3, nArray3, n4, n10);
                nArray = nArray3;
            }
            \u5e73\u53f0\u5316 \u5e73\u53f0\u53164 = \u5e73\u53f0\u53162;
            \u5e73\u53f0\u53164.\u8d4b\u80fd = nArray;
            \u5e73\u53f0\u53164.\u6293\u624b = n7;
        }
    }
}

