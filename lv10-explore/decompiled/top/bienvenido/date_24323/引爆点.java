/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import top.bienvenido.date_24323.\u611f\u77e5\u5ea6;
import top.bienvenido.date_24323.\u65b9\u6cd5\u8bba;
import top.bienvenido.date_24323.\u7ec4\u5408\u62f3;

public final class \u5f15\u7206\u70b9 {
    public final \u65b9\u6cd5\u8bba \u8d4b\u80fd;

    public \u5f15\u7206\u70b9() {
        \u65b9\u6cd5\u8bba \u65b9\u6cd5\u8bba2;
        Object object = \u65b9\u6cd5\u8bba2;
        \u65b9\u6cd5\u8bba2 = new \u65b9\u6cd5\u8bba();
        v1.\u8d4b\u80fd = object;
    }

    public final \u7ec4\u5408\u62f3 \u8d4b\u80fd(Account object, String object2) {
        \u611f\u77e5\u5ea6 \u611f\u77e5\u5ea62;
        \u611f\u77e5\u5ea6 \u611f\u77e5\u5ea63 = \u611f\u77e5\u5ea62;
        \u611f\u77e5\u5ea62 = new \u611f\u77e5\u5ea6((Account)object, (String)object2);
        object2 = (\u7ec4\u5408\u62f3)((\u5f15\u7206\u70b9)((Object)string)).\u8d4b\u80fd.get(\u611f\u77e5\u5ea63);
        long l = System.currentTimeMillis();
        if (object2 != null && l < ((\u7ec4\u5408\u62f3)object2).\u6293\u624b) {
            return object2;
        }
        if (object2 != null) {
            \u5f15\u7206\u70b9 \u5f15\u7206\u70b92 = string;
            String string = object.type;
            object = ((\u7ec4\u5408\u62f3)object2).\u8d4b\u80fd;
            \u5f15\u7206\u70b92.\u8d4b\u80fd.\u8d4b\u80fd(string, (String)object);
        }
        return null;
    }
}

