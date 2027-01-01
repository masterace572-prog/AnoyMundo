/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.Activity
 *  android.content.Context
 *  android.content.Intent
 *  android.graphics.drawable.Animatable
 *  android.graphics.drawable.Drawable
 *  android.os.Bundle
 *  android.util.DisplayMetrics
 *  android.util.TypedValue
 *  android.view.View
 *  android.view.ViewGroup$LayoutParams
 *  android.widget.FrameLayout
 *  android.widget.FrameLayout$LayoutParams
 *  kotlin.Metadata
 *  kotlin.jvm.internal.Intrinsics
 *  kotlin.text.StringsKt
 */
package top.bienvenido.mundo.manifest;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import java.lang.invoke.LambdaMetafactory;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import top.bienvenido.date_24323.\u516c\u5173;
import top.bienvenido.date_24323.\u5185\u5377;
import top.bienvenido.date_24323.\u5916\u5305;
import top.bienvenido.date_24323.\u62bd\u8c61;

@Metadata(mv={2, 2, 0}, k=1, d1={"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\u0007\u00a2\u0006\u0004\b\u0002\u0010\u0003\u00a8\u0006\u0004"}, d2={"Ltop/bienvenido/mundo/manifest/MundoSplashLauncher;", "Landroid/app/Activity;", "<init>", "()V", "mundo"}, xi=48)
public final class MundoSplashLauncher
extends Activity {
    public static final void \u8d4b\u80fd(String string, String string2) {
        \u516c\u5173 \u516c\u51732 = \u516c\u5173.\u6293\u624b;
        if (string2 == null || string2.length() == 0) {
            string2 = "0";
        }
        \u516c\u51732.getClass();
        \u516c\u5173.\u8d4b\u80fd(null, string, string2);
    }

    public final void onCreate(Bundle bundle) {
        MundoSplashLauncher mundoSplashLauncher = this;
        super.onCreate(bundle);
        mundoSplashLauncher.\u8d4b\u80fd(mundoSplashLauncher.getIntent());
    }

    public final void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null) {
            this.\u8d4b\u80fd(intent);
            return;
        }
        this.finish();
    }

    public final void onPause() {
        MundoSplashLauncher mundoSplashLauncher = this;
        super.onPause();
        mundoSplashLauncher.finish();
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public final void \u8d4b\u80fd(Intent var1_1) {
        try {
            var2_2 = var1_1.getStringExtra("mundo_base_string");
            if (var2_2 != null) {
            }
            ** GOTO lbl-1000
        }
        catch (Exception v0) {
            return;
        }
        {
            if (StringsKt.isBlank((CharSequence)var2_2)) ** GOTO lbl-1000
        }
        try {
            var3_3 = (\u5185\u5377)\u5916\u5305.\u8d4b\u80fd.\u8d4b\u80fd(var2_2.hashCode());
        }
        catch (Exception v1) {
            var3_3 = null;
        }
        if (var3_3 == null) ** GOTO lbl-1000
        {
            block25: {
                if (\u62bd\u8c61.\u6f0f\u6597) {
                    this /* !! */ .getWindow().getAttributes().layoutInDisplayCutoutMode = 1;
                }
                if (var3_3.\u6293\u624b != null) break block25;
                this /* !! */ .getWindow().getDecorView().setBackground(var3_3.\u8d4b\u80fd);
                ** GOTO lbl-1000
            }
            var4_7 = (int)TypedValue.applyDimension((int)1, (float)20.0f, (DisplayMetrics)this /* !! */ .getResources().getDisplayMetrics());
            {
                var5_8 = var3_3.\u6293\u624b;
            }
        }
        var6_9 = v2;
        {
            new FrameLayout((Context)this /* !! */ ).setLayoutParams((ViewGroup.LayoutParams)new FrameLayout.LayoutParams(-1, -1));
            var7_10 = (Integer)var5_8.getSecond();
            var8_11 = (Integer)var5_8.getThird();
        }
        var9_12 = v3;
        {
            v4 = var3_3;
            v5 = var9_12;
            var9_12((Context)this /* !! */ );
            var3_4 = var4_7 * 14;
        }
        {
            v6 = var3_4;
            new FrameLayout.LayoutParams(v6, v6).gravity = 17;
            v5.setLayoutParams((ViewGroup.LayoutParams)new FrameLayout.LayoutParams(v6, v6));
            var3_5 = v4.\u8d4b\u80fd;
        }
        {
            v3.setImageDrawable(var3_5);
            if (var3_5 instanceof Animatable) {
                ((Animatable)var3_5).start();
            }
            if (var8_11 != null && !Intrinsics.areEqual((Object)var8_11, (Object)var7_10) && var8_11 != 0) {
                var9_12.setBackgroundColor(var8_11.intValue());
            }
            var6_9.addView((View)var9_12);
            var3_5 = (Drawable)var5_8.getFirst();
            if (var3_5 == null) ** GOTO lbl57
        }
        var5_8 = v7;
        {
            v8 = var3_5;
            v9 = var5_8;
            v10 = v9;
            v9((Context)this /* !! */ );
            var3_6 = var4_7 * 10;
        }
        {
            new FrameLayout.LayoutParams((int)var3_6, (int)(v11 * 4)).gravity = 81;
        }
        {
            v12.bottomMargin = var4_7 * 3;
            v10.setLayoutParams((ViewGroup.LayoutParams)v12);
            v7.setBackground(v8);
            if (\u62bd\u8c61.\u4e2d\u53f0) {
                var5_8.forceHasOverlappingRendering(false);
            }
            var6_9.addView((View)var5_8);
lbl57:
            // 2 sources

            if (var7_10 != null) {
                var6_9.setBackgroundColor(var7_10.intValue());
            } else {
                var6_9.setBackground(this /* !! */ .getWindow().getDecorView().getBackground());
            }
            this /* !! */ .setContentView((View)var6_9);
        }
lbl-1000:
        // 3 sources

        {
            v13 = this /* !! */ ;
            this /* !! */  = var1_1.getStringExtra("mundo_base_bundle");
            v13.getWindow().getDecorView().findViewById(0x1020002).post((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u8d4b\u80fd(java.lang.String java.lang.String ), ()V)((String)var2_2, (String)this /* !! */ ));
        }
        return;
lbl-1000:
        // 2 sources

        {
            this /* !! */ .finish();
            return;
        }
    }
}

