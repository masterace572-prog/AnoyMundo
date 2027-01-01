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

public final class \u6709\u98ce\u9669
extends \u5f00\u573a\u5b50 {
    public final Account \u540c\u6b65;
    public final String[] \u5bf9\u9f50;

    public \u6709\u98ce\u9669(IAccountManagerResponse iAccountManagerResponse, Account account, String[] stringArray) {
        \u6709\u98ce\u9669 \u6709\u98ce\u96692 = object;
        Account account2 = account;
        Object object = account2.type;
        String string = account2.name;
        super(iAccountManagerResponse, (String)object, false, true, string, false, false);
        \u6709\u98ce\u96692.\u540c\u6b65 = account;
        \u6709\u98ce\u96692.\u5bf9\u9f50 = stringArray;
    }

    @Override
    public final void \u5bf9\u9f50() {
        block6: {
            block5: {
                IAccountAuthenticator iAccountAuthenticator;
                try {
                    iAccountAuthenticator = this.\u7ed9\u5230;
                    if (iAccountAuthenticator == null) break block5;
                }
                catch (Exception exception) {}
                IAccountAuthenticator iAccountAuthenticator2 = iAccountAuthenticator;
                \u6709\u98ce\u9669 \u6709\u98ce\u96692 = this;
                \u6709\u98ce\u9669 \u6709\u98ce\u96693 = \u6709\u98ce\u96692;
                iAccountAuthenticator = \u6709\u98ce\u96692.\u540c\u6b65;
                String[] stringArray = \u6709\u98ce\u96693.\u5bf9\u9f50;
                iAccountAuthenticator2.hasFeatures((IAccountAuthenticatorResponse)this, (Account)iAccountAuthenticator, stringArray);
                return;
                break block6;
            }
            return;
        }
        this.onError(1, "remote exception");
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void onResult(Bundle var1_1) {
        if ((this /* !! */  = this /* !! */ .\u540c\u6b65()) == null) return;
        if (var1_1 != null) ** GOTO lbl-1000
        try {
            this /* !! */ .onError(5, "null bundle");
            return;
        }
        catch (Exception v0) {
            return;
        }
lbl-1000:
        // 1 sources

        {
            v1 = this /* !! */ ;
        }
        {
            v2 = new Bundle();
            this /* !! */  = "booleanResult";
            v2.putBoolean((String)this /* !! */ , var1_1.getBoolean("booleanResult", false));
            v1.onResult(v2);
            return;
        }
    }
}

