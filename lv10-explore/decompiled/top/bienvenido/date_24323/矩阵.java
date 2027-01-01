/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.accounts.IAccountAuthenticator
 *  android.accounts.IAccountAuthenticatorResponse
 *  android.accounts.IAccountManagerResponse
 *  android.os.Bundle
 *  kotlin.jvm.internal.Intrinsics
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.accounts.IAccountAuthenticator;
import android.accounts.IAccountAuthenticatorResponse;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import kotlin.jvm.internal.Intrinsics;
import top.bienvenido.date_24323.\u5f00\u573a\u5b50;
import top.bienvenido.date_24323.\u683c\u5c40;
import top.bienvenido.date_24323.\u8d4b\u80fd;

public final class \u77e9\u9635
extends \u5f00\u573a\u5b50 {
    public final /* synthetic */ Account \u540c\u6b65;
    public final /* synthetic */ Bundle \u5bf9\u9f50;

    public \u77e9\u9635(IAccountManagerResponse iAccountManagerResponse, Account account, Bundle bundle, String string, String string2) {
        this.\u540c\u6b65 = account;
        this.\u5bf9\u9f50 = bundle;
        super(iAccountManagerResponse, string, false, false, string2, false, false);
    }

    @Override
    public final void \u5bf9\u9f50() {
        IAccountAuthenticator iAccountAuthenticator = \u683c\u5c40.\u4e2d\u53f0.\u8d4b\u80fd.iterator();
        while (iAccountAuthenticator.hasNext()) {
            if (!Intrinsics.areEqual((Object)((\u8d4b\u80fd)iAccountAuthenticator.next()).\u8d4b\u80fd, (Object)this.\u540c\u6b65)) continue;
            iAccountAuthenticator = this.\u7ed9\u5230;
            if (iAccountAuthenticator == null) break;
            IAccountAuthenticator iAccountAuthenticator2 = iAccountAuthenticator;
            \u77e9\u9635 \u77e9\u96352 = this;
            iAccountAuthenticator = \u77e9\u96352.\u540c\u6b65;
            Bundle bundle = \u77e9\u96352.\u5bf9\u9f50;
            iAccountAuthenticator2.addAccountFromCredentials((IAccountAuthenticatorResponse)this, (Account)iAccountAuthenticator, bundle);
            return;
        }
    }
}

