/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.net.Uri
 *  android.os.Bundle
 */
package top.bienvenido.date_24323;

import android.net.Uri;
import android.os.Bundle;
import java.util.Locale;

public abstract class \u9020\u52bf {
    public static String \u8d4b\u80fd(String string) {
        int n = 0;
        char c = '\u0000';
        for (int i = 0; i < string.length(); ++i) {
            char c2 = string.charAt(i);
            if (c2 == '\'' || c2 == '\"') {
                if (c == '\u0000') {
                    c = c2;
                } else if (c == c2) {
                    c = '\u0000';
                }
            }
            if (c != '\u0000') continue;
            if (c2 == '(') {
                ++n;
                continue;
            }
            if (c2 != ')') continue;
            --n;
        }
        if (n != 0) {
            StringBuilder stringBuilder;
            StringBuilder stringBuilder2 = stringBuilder;
            int n2 = string.length();
            stringBuilder2(Math.abs(n) + n2);
            stringBuilder.append(string);
            while (n > 0) {
                stringBuilder2.append(')');
                --n;
            }
            while (n < 0) {
                stringBuilder2.insert(0, '(');
                ++n;
            }
            return stringBuilder2.toString();
        }
        return string;
    }

    public static void \u8d4b\u80fd(Uri object, Bundle bundle) {
        if ((object = object.getQueryParameter("limit")) != null && !((String)object).isEmpty()) {
            bundle.putString("android:query-arg-sql-limit", (String)object);
            return;
        }
    }

    public static void \u8d4b\u80fd(Bundle object) {
        String string = object.getString("android:query-arg-sql-selection");
        int n = string != null ? string.toUpperCase(Locale.ROOT).indexOf(" GROUP BY ") : -1;
        if (n != -1) {
            Bundle bundle = object;
            object = string.substring(0, n);
            object = \u9020\u52bf.\u8d4b\u80fd((String)object);
            string = \u9020\u52bf.\u8d4b\u80fd(string.substring(n + 10));
            bundle.putString("android:query-arg-sql-selection", (String)object);
            bundle.putString("android:query-arg-sql-group-by", string);
            return;
        }
    }

    public static void \u6293\u624b(Bundle object) {
        String string = object.getString("android:query-arg-sql-sort-order");
        int n = string != null ? string.toUpperCase(Locale.ROOT).indexOf(" LIMIT ") : -1;
        if (n != -1) {
            Bundle bundle = object;
            object = string.substring(0, n);
            string = string.substring(n + 7);
            bundle.putString("android:query-arg-sql-sort-order", (String)object);
            bundle.putString("android:query-arg-sql-limit", string);
            return;
        }
    }
}

