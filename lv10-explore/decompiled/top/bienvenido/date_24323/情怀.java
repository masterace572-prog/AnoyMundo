/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.pm.ComponentInfo
 *  android.content.pm.ParceledListSlice
 *  kotlin.collections.CollectionsKt
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.content.pm.ComponentInfo;
import android.content.pm.ParceledListSlice;
import java.lang.invoke.LambdaMetafactory;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u4e0b\u6e38;
import top.bienvenido.date_24323.\u6269\u5c55;
import top.bienvenido.date_24323.\u62c9\u65b0;
import top.bienvenido.date_24323.\u660e\u786e;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u94f8\u9020;

public final class \u60c5\u6000
extends \u89e6\u8fbe {
    public static final List \u8d4b\u80fd(Object[] object, \u94f8\u9020 \u94f8\u90202) {
        Object object2 = object[0];
        object2 = object2 != null ? object2.toString() : null;
        object = object[3];
        object = object != null ? object.toString() : null;
        return \u94f8\u90202.\u5e73\u53f0((String)object2, (String)object);
    }

    /*
     * WARNING - Removed back jump from a try to a catch block - possible behaviour change.
     * Unable to fully structure code
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final Object \u8d4b\u80fd(Object var1_1, Method var2_2, Object[] var3_3) {
        block10: {
            try {
                this = (List)\u4e0b\u6e38.\u843d\u5730.\u8d4b\u80fd((Function1)LambdaMetafactory.metafactory(null, null, null, (Ljava/lang/Object;)Ljava/lang/Object;, \u8d4b\u80fd(java.lang.Object[] top.bienvenido.date_24323.\u94f8\u9020 ), (Ltop/bienvenido/date_24323/\u94f8\u9020;)Ljava/util/List;)((Object[])var3_3));
                if (this == null) {
                    this = Collections.EMPTY_LIST;
                }
                if ((var1_1 = \u660e\u786e.\u8d4b\u80fd(var2_2.invoke(var1_1, var3_3))) != null) ** GOTO lbl9
            }
            catch (Exception v0) {}
            var1_1 = Collections.EMPTY_LIST;
lbl9:
            // 2 sources

            this = CollectionsKt.plus((Collection)this, (Iterable)var1_1);
            var1_1 = this.iterator();
            break block10;
            if (ParceledListSlice.class.isAssignableFrom(var2_2.getReturnType())) {
                v1 /* !! */  = \u62c9\u65b0.\u8d4b\u80fd;
                return v1 /* !! */ ;
            }
            v1 /* !! */  = Collections.EMPTY_LIST;
            return v1 /* !! */ ;
        }
        while (var1_1.hasNext()) {
            \u6269\u5c55.\u8d4b\u80fd(((ComponentInfo)var1_1.next()).applicationInfo);
        }
        {
            if (ParceledListSlice.class.isAssignableFrom(var2_2.getReturnType()) == false) return this;
            return \u660e\u786e.\u8d4b\u80fd((List)this);
        }
    }
}

