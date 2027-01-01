/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.accounts.Account
 *  android.os.Bundle
 *  android.os.IBinder
 */
package top.bienvenido.date_24323;

import android.accounts.Account;
import android.os.Bundle;
import android.os.IBinder;
import top.bienvenido.date_24323.\u683c\u5c40;
import top.bienvenido.mundo.common.ext.MundoAccountResponse;

public final class \u89c4\u6a21
extends MundoAccountResponse {
    public final /* synthetic */ IBinder \u8d4b\u80fd;

    public \u89c4\u6a21(IBinder iBinder) {
        this.\u8d4b\u80fd = iBinder;
    }

    @Override
    public final void onResult(Bundle parcelableArray) {
        if ((parcelableArray = parcelableArray.getParcelableArray("accounts")) == null) {
            return;
        }
        int n = parcelableArray.length;
        Account[] accountArray = new Account[n];
        for (int i = 0; i < n; ++i) {
            accountArray[i] = parcelableArray[i];
        }
        \u89c4\u6a21 \u89c4\u6a212 = \u683c\u5c402;
        \u683c\u5c40 \u683c\u5c402 = \u683c\u5c40.\u6293\u624b;
        IBinder iBinder = \u89c4\u6a212.\u8d4b\u80fd;
        \u683c\u5c402.getClass();
        \u683c\u5c40.\u8d4b\u80fd(iBinder, accountArray);
    }

    @Override
    public final void onError(int n, String string) {
    }
}

