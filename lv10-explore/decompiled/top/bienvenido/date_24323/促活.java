/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.accounts.IAccountAuthenticator
 *  android.accounts.IAccountAuthenticatorResponse
 *  android.accounts.IAccountManagerResponse
 *  android.os.Bundle
 *  android.os.Parcelable
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.accounts.IAccountAuthenticator;
import android.accounts.IAccountAuthenticatorResponse;
import android.accounts.IAccountManagerResponse;
import android.os.Bundle;
import android.os.Parcelable;
import java.util.ArrayList;
import top.bienvenido.date_24323.\u5f00\u573a\u5b50;
import top.bienvenido.date_24323.\u683c\u5c40;

public final class \u4fc3\u6d3b
extends \u5f00\u573a\u5b50 {
    public final String[] \u540c\u6b65;
    public Account[] \u5bf9\u9f50;
    public ArrayList \u5bf9\u6807;
    public int \u8fed\u4ee3;

    public \u4fc3\u6d3b(IAccountManagerResponse iAccountManagerResponse, String string, String[] stringArray) {
        super(iAccountManagerResponse, string, false, true, null, false, false);
        this.\u540c\u6b65 = stringArray;
    }

    @Override
    public final void \u5bf9\u9f50() {
        Account[] accountArray = accountArray3;
        Account[] accountArray2 = accountArray3;
        Account[] accountArray3 = \u683c\u5c40.\u6293\u624b.\u8ddf\u8fdb(accountArray3.\u8d4b\u80fd);
        accountArray.\u5bf9\u6807 = new ArrayList(accountArray3.length);
        accountArray2.\u5bf9\u9f50 = accountArray3;
        accountArray.\u8fed\u4ee3 = 0;
        accountArray2.\u5bf9\u6807();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void \u5bf9\u6807() {
        int n = \u4fc3\u6d3b2.\u8fed\u4ee3;
        Object[] objectArray = \u4fc3\u6d3b2.\u5bf9\u9f50;
        if (n >= \u4fc3\u6d3b2.\u5bf9\u9f50.length) {
            Bundle bundle;
            IAccountManagerResponse iAccountManagerResponse;
            Account[] accountArray;
            int n2;
            Object object = \u4fc3\u6d3b2.\u540c\u6b65();
            if (object == null) return;
            try {
                n2 = \u4fc3\u6d3b2.\u5bf9\u6807.size();
            }
            catch (Exception exception) {
                return;
            }
            {
                accountArray = new Account[n2];
                for (int i = 0; i < n2; ++i) {
                    accountArray[i] = \u4fc3\u6d3b2.\u5bf9\u6807.get(i);
                }
            }
            {
                iAccountManagerResponse = object;
            }
            \u4fc3\u6d3b \u4fc3\u6d3b2 = bundle;
            {
                \u4fc3\u6d3b2();
                object = "accounts";
                bundle.putParcelableArray((String)object, (Parcelable[])accountArray);
                iAccountManagerResponse.onResult((Bundle)\u4fc3\u6d3b2);
                return;
            }
        }
        IAccountAuthenticator iAccountAuthenticator = \u4fc3\u6d3b2.\u7ed9\u5230;
        if (iAccountAuthenticator == null) {
            return;
        }
        try {
            Account account = objectArray[n];
            objectArray = \u4fc3\u6d3b2.\u540c\u6b65;
            iAccountAuthenticator.hasFeatures((IAccountAuthenticatorResponse)\u4fc3\u6d3b2, account, (String[])objectArray);
            return;
        }
        catch (Exception exception) {
            \u4fc3\u6d3b2.onError(1, "remote exception");
            return;
        }
    }

    @Override
    public final void onResult(Bundle bundle) {
        if (bundle == null) {
            this.onError(5, "null bundle");
            return;
        }
        if (bundle.getBoolean("booleanResult", false)) {
            this.\u5bf9\u6807.add(this.\u5bf9\u9f50[this.\u8fed\u4ee3]);
        }
        \u4fc3\u6d3b \u4fc3\u6d3b2 = this;
        ++\u4fc3\u6d3b2.\u8fed\u4ee3;
        \u4fc3\u6d3b2.\u5bf9\u6807();
    }
}

