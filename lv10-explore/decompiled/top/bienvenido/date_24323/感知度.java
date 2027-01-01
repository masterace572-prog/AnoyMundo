/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import java.util.Objects;

public final class \u611f\u77e5\u5ea6 {
    public final Account \u8d4b\u80fd;
    public final String \u6293\u624b;

    public \u611f\u77e5\u5ea6(Account account, String string) {
        this.\u8d4b\u80fd = account;
        this.\u6293\u624b = string;
    }

    public final boolean equals(Object object) {
        if (object instanceof \u611f\u77e5\u5ea6) {
            object = (\u611f\u77e5\u5ea6)object;
            return Objects.equals(this.\u8d4b\u80fd, ((\u611f\u77e5\u5ea6)object).\u8d4b\u80fd) && Objects.equals(this.\u6293\u624b, ((\u611f\u77e5\u5ea6)object).\u6293\u624b);
        }
        return false;
    }

    public final int hashCode() {
        return this.\u8d4b\u80fd.hashCode() ^ this.\u6293\u624b.hashCode();
    }
}

