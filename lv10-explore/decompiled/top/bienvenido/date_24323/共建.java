/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.servertransaction.ClientTransaction
 *  android.app.servertransaction.ClientTransactionItem
 *  android.app.servertransaction.LaunchActivityItem
 *  android.app.servertransaction.NewIntentItem
 *  android.os.Parcelable$Creator
 *  kotlin.Unit
 *  kotlin.collections.CollectionsKt
 *  kotlin.jvm.functions.Function1
 *  kotlin.jvm.functions.Function2
 *  kotlin.jvm.internal.Ref$ObjectRef
 */
package top.bienvenido.date_24323;

import android.app.servertransaction.ClientTransaction;
import android.app.servertransaction.ClientTransactionItem;
import android.app.servertransaction.LaunchActivityItem;
import android.app.servertransaction.NewIntentItem;
import android.os.Parcelable;
import java.lang.reflect.Method;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref;
import top.bienvenido.date_24323.\u4e0b\u6c89;
import top.bienvenido.date_24323.\u4f53\u611f;
import top.bienvenido.date_24323.\u52a0\u6301;
import top.bienvenido.date_24323.\u52a0\u901f;
import top.bienvenido.date_24323.\u611f\u77e5;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u652f\u63f4;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u8170\u90e8;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u5171\u5efa
extends \u96c6\u6210 {
    public static final \u5171\u5efa \u6293\u624b = new \u5171\u5efa();

    public static final Unit \u8d4b\u80fd(Ref.ObjectRef objectRef, LaunchActivityItem launchActivityItem) {
        try {
            LaunchActivityItem launchActivityItem2 = launchActivityItem;
            ((Function2)objectRef.element).invoke((Object)launchActivityItem2, (Object)launchActivityItem2.getActivityToken());
        }
        catch (Throwable throwable) {}
        return Unit.INSTANCE;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final Unit \u8d4b\u80fd(Function1 object, Ref.ObjectRef objectRef, Function1 function1, ClientTransaction clientTransaction) {
        Object object2;
        block6: {
            try {
                object = (List)object.invoke((Object)clientTransaction);
                if (object == null) return Unit.INSTANCE;
                object = CollectionsKt.firstOrNull((List)object);
                if (object == null) {
                    return Unit.INSTANCE;
                }
                if (!(object instanceof LaunchActivityItem)) break block6;
                object2 = ((Function2)objectRef.element).invoke(object, (Object)clientTransaction.getActivityToken());
                return Unit.INSTANCE;
            }
            catch (Throwable throwable) {
                return Unit.INSTANCE;
            }
        }
        if (!(object instanceof NewIntentItem)) return Unit.INSTANCE;
        object2 = function1.invoke(object);
        return Unit.INSTANCE;
    }

    @Override
    public final void \u8d4b\u80fd() {
        \u4f53\u611f \u4f53\u611f2;
        Ref.ObjectRef objectRef;
        \u611f\u77e5 \u611f\u77e52;
        boolean bl = \u62bd\u8c61.\u5bf9\u9f50;
        if (!bl && \u62bd\u8c61.\u540c\u6b65) {
            try {
                Method method = ClientTransactionItem.class.getDeclaredMethod("getActivityToken", \u4e0b\u6c89.\u6293\u624b);
                method.setAccessible(true);
                bl = method.getReturnType().isInterface();
            }
            catch (Throwable throwable) {
                bl = false;
            }
        }
        Object object = \u771f\u9999.\u8d4b\u80fd(LaunchActivityItem.class, "mIntent");
        Object object2 = \u771f\u9999.\u8d4b\u80fd(LaunchActivityItem.class, "mInfo");
        Object object3 = \u771f\u9999.\u8d4b\u80fd(LaunchActivityItem.class, "mReferrer");
        Object object4 = \u611f\u77e52;
        \u611f\u77e52 = new \u611f\u77e5((\u81ea\u6d3d)object, (\u81ea\u6d3d)object2, (\u81ea\u6d3d)object3);
        object = objectRef;
        objectRef = new Ref.ObjectRef();
        if (\u62bd\u8c61.\u5e73\u53f0) {
            \u652f\u63f4 \u652f\u63f42;
            object2 = \u652f\u63f42;
            \u652f\u63f42 = new \u652f\u63f4((Ref.ObjectRef)object, (\u611f\u77e5)object4);
            object4 = object2;
        }
        ((Ref.ObjectRef)object).element = object4;
        Object object5 = \u771f\u9999.\u8d4b\u80fd(NewIntentItem.class, "mIntents");
        object2 = \u4f53\u611f2;
        \u4f53\u611f2 = new \u4f53\u611f((\u81ea\u6d3d)object5);
        if (bl) {
            \u8170\u90e8 \u8170\u90e82;
            \u8170\u90e8 \u8170\u90e83;
            object5 = arg_0 -> \u5171\u5efa.\u8d4b\u80fd((Ref.ObjectRef)object, arg_0);
            object = \u771f\u9999.\u8d4b\u80fd(LaunchActivityItem.class, "CREATOR");
            object3 = \u8170\u90e83;
            \u8170\u90e83 = new \u8170\u90e8((Parcelable.Creator)((\u81ea\u6d3d)object).\u8d4b\u80fd(null), (Function1)object5);
            ((\u81ea\u6d3d)object).\u8d4b\u80fd((Object)null, object3);
            object5 = \u771f\u9999.\u8d4b\u80fd(NewIntentItem.class, "CREATOR");
            object = \u8170\u90e82;
            \u8170\u90e82 = new \u8170\u90e8((Parcelable.Creator)((\u81ea\u6d3d)object5).\u8d4b\u80fd(null), (Function1)object2);
            ((\u81ea\u6d3d)object5).\u8d4b\u80fd((Object)null, object);
        } else {
            \u8170\u90e8 \u8170\u90e84;
            if (\u62bd\u8c61.\u7ed9\u5230) {
                object5 = \u52a0\u6301.\u8d4b\u80fd;
            } else {
                \u52a0\u901f \u52a0\u901f2;
                object5 = \u52a0\u901f2;
                \u52a0\u901f2 = new \u52a0\u901f();
            }
            object5 = arg_0 -> \u5171\u5efa.\u8d4b\u80fd((Function1)object5, (Ref.ObjectRef)object, (Function1)object2, arg_0);
            object = \u771f\u9999.\u8d4b\u80fd(ClientTransaction.class, "CREATOR");
            object2 = \u8170\u90e84;
            \u8170\u90e84 = new \u8170\u90e8((Parcelable.Creator)((\u81ea\u6d3d)object).\u8d4b\u80fd(null), (Function1)object5);
            ((\u81ea\u6d3d)object).\u8d4b\u80fd((Object)null, object2);
        }
    }
}

