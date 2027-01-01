/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.os.IBinder
 *  android.os.ServiceManager
 */
package top.bienvenido.date_24323;

import android.os.IBinder;
import android.os.ServiceManager;
import java.util.Map;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6d1e\u81ea\u8eab;
import top.bienvenido.date_24323.\u89e6\u8fbe;

public abstract class \u96c6\u6210 {
    public \u89e6\u8fbe \u8d4b\u80fd = \u672c\u6211.\u8d4b\u80fd;

    public abstract void \u8d4b\u80fd();

    /*
     * Loose catch block
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    public final \u51fa\u51fb \u8d4b\u80fd(String string, Object object) {
        IBinder iBinder;
        block8: {
            \u89e6\u8fbe \u89e6\u8fbe2 = ((\u96c6\u6210)((Object)\u89e6\u8fbe2)).\u8d4b\u80fd;
            try {
                Map map = \u6d1e\u81ea\u8eab.\u6293\u624b;
            }
            catch (Exception exception) {
                return null;
            }
            iBinder = ServiceManager.getService((String)string);
            if (iBinder != null) break block8;
            // MONITOREXIT : map
            return null;
        }
        // MONITOREXIT : map
        return \u6d1e\u81ea\u8eab.\u8d4b\u80fd(string, \u89e6\u8fbe2, iBinder, object);
        catch (Throwable throwable) {
            // MONITOREXIT : map
            throw throwable;
        }
    }

    public final void \u8d4b\u80fd(String ... stringArray) {
        \u89e6\u8fbe \u89e6\u8fbe2 = ((\u96c6\u6210)((Object)\u89e6\u8fbe2)).\u8d4b\u80fd;
        String string = null;
        int n = stringArray.length;
        for (int i = 0; i < n; ++i) {
            try {
                \u6d1e\u81ea\u8eab.\u8d4b\u80fd(stringArray[i], \u89e6\u8fbe2, string);
            }
            catch (Exception exception) {}
            continue;
            break;
        }
    }
}

