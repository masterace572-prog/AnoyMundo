/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Context
 *  android.content.pm.ActivityInfo
 *  android.content.pm.ApplicationInfo
 *  android.content.res.Resources$Theme
 *  android.graphics.drawable.AdaptiveIconDrawable
 *  android.graphics.drawable.Drawable
 *  android.util.TypedValue
 *  kotlin.Triple
 */
package top.bienvenido.date_24323;

import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import kotlin.Triple;
import top.bienvenido.date_24323.\u5185\u5377;
import top.bienvenido.date_24323.\u6241\u5e73\u5316;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u76ae\u5b9e;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u84dd\u6d77;
import top.bienvenido.date_24323.\u8fb9\u754c;
import top.bienvenido.date_24323.\u964d\u7ea7;
import top.bienvenido.date_24323.\u98ce\u53e3;

public abstract class \u5916\u5305 {
    public static \u6241\u5e73\u5316 \u8d4b\u80fd;
    public static final \u81ea\u6d3d \u6293\u624b;

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(boolean var0, Context var1_2, String var2_3, ApplicationInfo var3_4, \u6241\u5e73\u5316 var4_5) {
        if (var0) ** GOTO lbl-1000
        try {
            v0 = var1_2.createPackageContext(var2_3, 3);
        }
        catch (Exception v1) {
            return;
        }
lbl4:
        // 2 sources

        while (true) {
            var0_1 /* !! */  = v0;
            ** GOTO lbl18
            break;
        }
lbl-1000:
        // 1 sources

        {
            v2 = \u5916\u5305.\u6293\u624b;
            v3 = var1_2;
            var0_1 /* !! */  = Integer.valueOf(0);
            v4 = new Object[2];
        }
        var1_2 = v4;
        {
            v4[0] = var3_4;
            v4[1] = var0_1 /* !! */ ;
            v0 = (Context)v2.\u8d4b\u80fd((Object)v3, var1_2);
            ** continue;
lbl18:
            // 1 sources

            var0_1 /* !! */  = \u5916\u5305.\u8d4b\u80fd(var0_1 /* !! */ );
            if (var0_1 /* !! */  != null) ** GOTO lbl-1000
            return;
        }
lbl-1000:
        // 1 sources

        {
            v5 = var4_5;
            v6 = v5;
            v7 = v5;
            v8 = var2_3;
            ** synchronized (var4_5)
        }
lbl-1000:
        // 1 sources

        {
            v6.\u8d4b\u80fd(v8.hashCode(), var0_1 /* !! */ );
            {
                catch (Throwable v9) {
                    throw v9;
                }
                // ** MonitorExit[v7] (shouldn't be in output)
                return;
            }
        }
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u6293\u624b() {
        var0 = v0;
        try {
            \u5916\u5305.\u8d4b\u80fd = new \u6241\u5e73\u5316(0);
            var1_1 = \u98ce\u53e3.\u8d4b\u80fd;
            var2_2 = \u8fb9\u754c.\u6293\u624b.\u6293\u624b().iterator();
lbl6:
            // 2 sources

            while (true) {
                if (var2_2.hasNext() == false) return;
                var3_3 = (String)var2_2.next();
                var4_4 /* !! */  = \u8fb9\u754c.\u6293\u624b;
                break;
            }
        }
        catch (Exception v1) {
            return;
        }
        {
            var4_4 /* !! */ .getClass();
        }
        {
            var5_5 = \u8fb9\u754c.\u4e2d\u53f0.containsKey(var3_3);
            var4_4 /* !! */  = var5_5 != false ? var4_4 /* !! */ .\u6293\u624b(var3_3, 0) : null;
        }
        {
            v2 = var5_5;
            v3 = var1_1;
        }
        {
            \u964d\u7ea7.\u6293\u624b.execute((Runnable)LambdaMetafactory.metafactory(null, null, null, ()V, \u8d4b\u80fd(boolean android.content.Context java.lang.String android.content.pm.ApplicationInfo top.bienvenido.date_24323.\u6241\u5e73\u5316 ), ()V)((boolean)v2, (Context)v3, (String)var3_3, (ApplicationInfo)var4_4 /* !! */ , (\u6241\u5e73\u5316)var0));
            ** continue;
        }
    }

    static {
        \u76ae\u5b9e \u76ae\u5b9e2;
        \u8d4b\u80fd = new \u6241\u5e73\u5316(0);
        Method method = Context.class.getDeclaredMethod("createApplicationContext", ApplicationInfo.class, Integer.TYPE);
        method.setAccessible(true);
        \u81ea\u6d3d \u81ea\u6d3d2 = \u76ae\u5b9e2;
        try {
            \u76ae\u5b9e2 = new \u76ae\u5b9e(method);
        }
        catch (Exception exception) {
            \u81ea\u6d3d2 = \u81ea\u6d3d.\u8d4b\u80fd;
        }
        \u6293\u624b = \u81ea\u6d3d2;
    }

    public static void \u8d4b\u80fd() {
        \u964d\u7ea7.\u6293\u624b.execute(\u5916\u5305::\u6293\u624b);
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static \u5185\u5377 \u8d4b\u80fd(Resources.Theme object, TypedValue typedValue) {
        Triple triple;
        \u5185\u5377 \u5185\u53772;
        Drawable drawable;
        Drawable drawable2;
        block10: {
            int n;
            block9: {
                try {
                    if (!object.resolveAttribute(16844333, typedValue, true)) return null;
                    int n2 = typedValue.resourceId;
                    if (n2 == 0) {
                        return null;
                    }
                    drawable2 = object.getDrawable(n2);
                    if (drawable2 == null) {
                        return null;
                    }
                    if (object.resolveAttribute(16844335, typedValue, true) && (n = typedValue.resourceId) != 0) break block9;
                    drawable = null;
                    break block10;
                }
                catch (Exception exception) {
                    return null;
                }
            }
            drawable = object.getDrawable(n);
        }
        Integer n = object.resolveAttribute(16844332, typedValue, true) ? Integer.valueOf(typedValue.data) : null;
        object = (!\u62bd\u8c61.\u843d\u5730 || !(drawable2 instanceof AdaptiveIconDrawable)) && object.resolveAttribute(16844336, typedValue, true) ? Integer.valueOf(typedValue.data) : null;
        \u5185\u5377 \u5185\u53773 = \u5185\u53772;
        \u5185\u5377 \u5185\u53774 = \u5185\u53772;
        typedValue = triple;
        triple = new Triple((Object)drawable, (Object)n, object);
        \u5185\u53773(drawable2, (Triple)typedValue);
        return \u5185\u53774;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static \u5185\u5377 \u8d4b\u80fd(Context context) {
        TypedValue typedValue;
        block11: {
            int n;
            TypedValue typedValue2;
            int n2;
            try {
                ActivityInfo activityInfo = \u84dd\u6d77.\u8d4b\u80fd(context.getPackageName());
                if (activityInfo == null) {
                    return null;
                }
                n2 = activityInfo.getThemeResource();
                if (n2 == 0) return null;
                context = context.getResources().newTheme();
            }
            catch (Exception exception) {
                return null;
            }
            context.applyStyle(n2, true);
            typedValue = typedValue2;
            typedValue2 = new TypedValue();
            if (!context.resolveAttribute(16842836, typedValue, true) || (n = typedValue.resourceId) == 0) break block11;
            int n3 = typedValue.type;
            if (n3 >= 28 && n3 <= 31) break block11;
            Drawable drawable = context.getDrawable(n);
            if (drawable == null) break block11;
            return new \u5185\u5377(drawable, null);
        }
        if (!\u62bd\u8c61.\u5e73\u53f0) return null;
        return \u5916\u5305.\u8d4b\u80fd((Resources.Theme)context, typedValue);
    }
}

