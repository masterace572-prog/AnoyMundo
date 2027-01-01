/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.accounts.IAccountAuthenticator
 *  android.accounts.IAccountAuthenticatorResponse
 *  android.accounts.IAccountManagerResponse
 *  android.content.Intent
 *  android.os.Bundle
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.accounts.IAccountAuthenticator;
import android.accounts.IAccountAuthenticatorResponse;
import android.accounts.IAccountManagerResponse;
import android.content.Intent;
import android.os.Bundle;
import top.bienvenido.date_24323.\u5f00\u573a\u5b50;
import top.bienvenido.date_24323.\u5f15\u7206\u70b9;
import top.bienvenido.date_24323.\u611f\u77e5\u5ea6;
import top.bienvenido.date_24323.\u683c\u5c40;
import top.bienvenido.date_24323.\u7ec4\u5408\u62f3;

public final class \u573a\u666f
extends \u5f00\u573a\u5b50 {
    public final /* synthetic */ Account \u540c\u6b65;
    public final /* synthetic */ String \u5bf9\u9f50;
    public final /* synthetic */ Bundle \u5bf9\u6807;
    public final /* synthetic */ boolean \u8fed\u4ee3;
    public final /* synthetic */ boolean \u4f18\u5316;

    public \u573a\u666f(IAccountManagerResponse iAccountManagerResponse, boolean bl, Account account, String string, Bundle bundle, boolean bl2, boolean bl3, String string2, String string3) {
        this.\u540c\u6b65 = account;
        this.\u5bf9\u9f50 = string;
        this.\u5bf9\u6807 = bundle;
        this.\u8fed\u4ee3 = bl2;
        this.\u4f18\u5316 = bl3;
        super(iAccountManagerResponse, string2, bl, false, string3, false, false);
    }

    @Override
    public final void \u5bf9\u9f50() {
        block7: {
            block6: {
                IAccountAuthenticator iAccountAuthenticator;
                try {
                    iAccountAuthenticator = this.\u7ed9\u5230;
                    if (iAccountAuthenticator == null) break block6;
                }
                catch (Exception exception) {}
                IAccountAuthenticator iAccountAuthenticator2 = iAccountAuthenticator;
                \u573a\u666f \u573a\u666f2 = this;
                \u573a\u666f \u573a\u666f3 = \u573a\u666f2;
                \u573a\u666f \u573a\u666f4 = \u573a\u666f2;
                iAccountAuthenticator = \u573a\u666f2.\u540c\u6b65;
                String string = \u573a\u666f4.\u5bf9\u9f50;
                Bundle bundle = \u573a\u666f3.\u5bf9\u6807;
                iAccountAuthenticator2.getAuthToken((IAccountAuthenticatorResponse)this, (Account)iAccountAuthenticator, string, bundle);
                return;
                break block7;
            }
            return;
        }
    }

    @Override
    public final void onResult(Bundle bundle) {
        if (bundle != null) {
            String string = bundle.getString("authtoken");
            if (string != null) {
                Bundle bundle2 = bundle;
                String string2 = bundle2.getString("authAccount");
                String string3 = bundle2.getString("accountType");
                if (string3 != null && string3.length() != 0 && string2 != null && string2.length() != 0) {
                    Object object;
                    if (!this.\u8fed\u4ee3) {
                        Account account;
                        object = account;
                        account = new Account(string2, string3);
                        \u683c\u5c40.\u6293\u624b.\u6293\u624b((Account)object, this.\u5bf9\u9f50, string);
                    }
                    long l = bundle.getLong("android.accounts.expiry", 0L);
                    if (this.\u8fed\u4ee3 && l > System.currentTimeMillis()) {
                        object = \u683c\u5c40.\u6293\u624b;
                        Account account = this.\u540c\u6b65;
                        Account account2 = object;
                        object = this.\u5bf9\u9f50;
                        account2.getClass();
                        if (account != null && object != null) {
                            Object object2 = \u683c\u5c40.\u4e2d\u53f0.\u4e2d\u53f0;
                            object2.getClass();
                            if (System.currentTimeMillis() <= l) {
                                \u7ec4\u5408\u62f3 \u7ec4\u5408\u62f32;
                                \u611f\u77e5\u5ea6 \u611f\u77e5\u5ea62;
                                \u5f15\u7206\u70b9 \u5f15\u7206\u70b92 = object2;
                                object2 = \u611f\u77e5\u5ea62;
                                \u611f\u77e5\u5ea62 = new \u611f\u77e5\u5ea6(account, (String)object);
                                object = \u7ec4\u5408\u62f32;
                                \u7ec4\u5408\u62f32 = new \u7ec4\u5408\u62f3(string, l);
                                \u5f15\u7206\u70b92.\u8d4b\u80fd.\u8d4b\u80fd((\u611f\u77e5\u5ea6)object2, (\u7ec4\u5408\u62f3)object);
                            }
                        }
                    }
                } else {
                    this.onError(5, "the type and name should not be empty");
                    return;
                }
            }
            if ((Intent)bundle.getParcelable("intent") != null && this.\u4f18\u5316 && !this.\u8fed\u4ee3) {
                \u5f00\u573a\u5b50.\u8d4b\u80fd(bundle);
            }
        }
        super.onResult(bundle);
    }
}

