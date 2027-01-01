/*
 * Decompiled with CFR 0.152.
 */
package top.bienvenido.date_24323;

import java.net.Authenticator;
import java.net.PasswordAuthentication;

public final class \u5c42\u7ea7
extends Authenticator {
    public final /* synthetic */ String \u8d4b\u80fd;
    public final /* synthetic */ char[] \u6293\u624b;

    public \u5c42\u7ea7(String string, char[] cArray) {
        this.\u8d4b\u80fd = string;
        this.\u6293\u624b = cArray;
    }

    @Override
    public final PasswordAuthentication getPasswordAuthentication() {
        if (((Authenticator)((Object)string)).getRequestorType() == Authenticator.RequestorType.PROXY) {
            \u5c42\u7ea7 \u5c42\u7ea72 = string;
            String string = \u5c42\u7ea72.\u8d4b\u80fd;
            return new PasswordAuthentication(string, \u5c42\u7ea72.\u6293\u624b);
        }
        return super.getPasswordAuthentication();
    }
}

