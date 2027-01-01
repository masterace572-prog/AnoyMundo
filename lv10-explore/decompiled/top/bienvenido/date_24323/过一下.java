/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.accounts.IAccountAuthenticator
 *  android.accounts.IAccountAuthenticatorResponse
 *  android.accounts.IAccountManagerResponse
 *  android.os.Bundle
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.accounts.IAccountAuthenticator;
import android.accounts.IAccountAuthenticatorResponse;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import top.bienvenido.date_24323.\u5f00\u573a\u5b50;
import top.bienvenido.date_24323.\u683c\u5c40;

public final class \u8fc7\u4e00\u4e0b
extends \u5f00\u573a\u5b50 {
    public final Account \u540c\u6b65;

    public \u8fc7\u4e00\u4e0b(IAccountManagerResponse iAccountManagerResponse, Account account, boolean bl) {
        \u8fc7\u4e00\u4e0b \u8fc7\u4e00\u4e0b2 = object;
        Account account2 = account;
        Object object = account2.type;
        String string = account2.name;
        super(iAccountManagerResponse, (String)object, bl, true, string, false, false);
        \u8fc7\u4e00\u4e0b2.\u540c\u6b65 = account;
    }

    @Override
    public final void \u5bf9\u9f50() {
        IAccountAuthenticator iAccountAuthenticator = this.\u7ed9\u5230;
        if (iAccountAuthenticator != null) {
            iAccountAuthenticator.getAccountRemovalAllowed((IAccountAuthenticatorResponse)this, this.\u540c\u6b65);
            return;
        }
    }

    @Override
    public final void onResult(Bundle bundle) {
        if (bundle != null && bundle.containsKey("booleanResult") && !bundle.containsKey("intent")) {
            \u683c\u5c40 \u683c\u5c402;
            if (bundle.getBoolean("booleanResult")) {
                \u683c\u5c402 = \u683c\u5c40.\u6293\u624b;
                \u683c\u5c402.getClass();
                \u683c\u5c40.\u95ed\u73af(this.\u540c\u6b65);
            }
            if ((\u683c\u5c402 = this.\u540c\u6b65()) != null) {
                try {
                    \u683c\u5c402.onResult(bundle);
                }
                catch (Exception exception) {}
            }
        }
        super.onResult(bundle);
    }
}

