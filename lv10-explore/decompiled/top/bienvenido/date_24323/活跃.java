/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.media.session.MediaSession$Token
 *  android.os.Parcel
 *  android.os.Parcelable$Creator
 *  kotlin.Unit
 *  kotlin.jvm.functions.Function1
 */
package top.bienvenido.date_24323;

import android.media.session.MediaSession;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Map;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u53ef\u63a7;
import top.bienvenido.date_24323.\u56f4\u7ed5;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u8170\u90e8;
import top.bienvenido.date_24323.\u81ea\u6d3d;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u96c6\u6210;

public final class \u6d3b\u8dc3
extends \u96c6\u6210 {
    public static final \u6d3b\u8dc3 \u6293\u624b = new \u6d3b\u8dc3();

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final Unit \u8d4b\u80fd(\u81ea\u6d3d \u81ea\u6d3d2, MediaSession.Token token) {
        try {
            Object object = \u81ea\u6d3d2.\u8d4b\u80fd(token);
            if (object == null) {
                return Unit.INSTANCE;
            }
            \u81ea\u6d3d2.\u8d4b\u80fd((Object)token, \u56f4\u7ed5.\u8d4b\u80fd(object, \u672c\u6211.\u4e2d\u53f0));
            return Unit.INSTANCE;
        }
        catch (Exception exception) {}
        return Unit.INSTANCE;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    @Override
    public final void \u8d4b\u80fd() {
        \u8170\u90e8 \u8170\u90e82;
        \u53ef\u63a7 \u53ef\u63a72;
        \u6d3b\u8dc3 \u6d3b\u8dc32 = object;
        Object object = \u672c\u6211.\u4e2d\u53f0;
        \u6d3b\u8dc32.\u8d4b\u80fd = object;
        if ((object = \u6d1e\u81ea\u8eab.\u8d4b\u80fd("media_session", (\u89e6\u8fbe)object, null)) == null) {
            return;
        }
        Object object2 = object;
        object = \u53ef\u63a72;
        \u53ef\u63a72 = new \u53ef\u63a7();
        ((\u51fa\u51fb)object2).\u8d4b\u80fd.\u8d4b\u80fd(-63461894, object);
        object = arg_0 -> \u6d3b\u8dc3.\u8d4b\u80fd(\u771f\u9999.\u8d4b\u80fd(MediaSession.Token.class, "mBinder"), arg_0);
        Object object3 = \u771f\u9999.\u8d4b\u80fd(MediaSession.Token.class, "CREATOR");
        \u8170\u90e8 \u8170\u90e83 = \u8170\u90e82;
        \u8170\u90e82 = new \u8170\u90e8((Parcelable.Creator)((\u81ea\u6d3d)object3).\u8d4b\u80fd(null), (Function1)object);
        ((\u81ea\u6d3d)object3).\u8d4b\u80fd((Object)null, (Object)\u8170\u90e83);
        object = null;
        if (\u62bd\u8c61.\u54cd\u5e94) {
            object = \u771f\u9999.\u4e2d\u53f0(Parcel.class, "sPairedCreators");
            if (\u62bd\u8c61.\u540c\u6b65 && object == null) {
                return;
            }
        }
        if (object == null) {
            object = \u771f\u9999.\u4e2d\u53f0(Parcel.class, "mCreators");
        }
        if (object == null) return;
        Object object4 = object;
        synchronized (object4) {
            Throwable throwable2;
            block8: {
                try {
                    object3 = ((Map)object4).values().iterator();
                    while (object3.hasNext()) {
                        ((Map)object3.next()).clear();
                    }
                }
                catch (Throwable throwable2) {
                    break block8;
                }
                return;
            }
            // ** MonitorExit[this] (shouldn't be in output)
            throw throwable2;
        }
    }
}

