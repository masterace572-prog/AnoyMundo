/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.ActivityThread
 *  android.content.pm.PackageManager
 *  android.os.Handler
 *  android.permission.PermissionManager
 */
package top.bienvenido.date_24323;

import android.app.ActivityThread;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.permission.PermissionManager;
import java.util.Collections;
import top.bienvenido.date_24323.\u4ea7\u4e1a;
import top.bienvenido.date_24323.\u4eba\u6027;
import top.bienvenido.date_24323.\u4ef7\u503c;
import top.bienvenido.date_24323.\u5171\u60c5;
import top.bienvenido.date_24323.\u51fa\u51fb;
import top.bienvenido.date_24323.\u52a1\u5b9e;
import top.bienvenido.date_24323.\u5730\u57df;
import top.bienvenido.date_24323.\u5751\u4f4d;
import top.bienvenido.date_24323.\u57cb\u70b9;
import top.bienvenido.date_24323.\u5957\u8def;
import top.bienvenido.date_24323.\u5c0f\u767d;
import top.bienvenido.date_24323.\u5e55\u5e18;
import top.bienvenido.date_24323.\u60c5\u6000;
import top.bienvenido.date_24323.\u62bd\u8c61;
import top.bienvenido.date_24323.\u62c9\u65b0;
import top.bienvenido.date_24323.\u6307\u6807;
import top.bienvenido.date_24323.\u6355\u83b7;
import top.bienvenido.date_24323.\u670d\u52a1;
import top.bienvenido.date_24323.\u672c\u6211;
import top.bienvenido.date_24323.\u6807\u51c6;
import top.bienvenido.date_24323.\u697c\u5c42;
import top.bienvenido.date_24323.\u6bb5\u4f4d;
import top.bienvenido.date_24323.\u73a9\u5bb6;
import top.bienvenido.date_24323.\u76c8\u5229;
import top.bienvenido.date_24323.\u771f\u9999;
import top.bienvenido.date_24323.\u793e\u7fa4;
import top.bienvenido.date_24323.\u798f\u5229;
import top.bienvenido.date_24323.\u79c1\u57df;
import top.bienvenido.date_24323.\u7ea2\u5305;
import top.bienvenido.date_24323.\u7ec8\u7aef;
import top.bienvenido.date_24323.\u8111\u6d1e;
import top.bienvenido.date_24323.\u89c4\u8303;
import top.bienvenido.date_24323.\u89e6\u8fbe;
import top.bienvenido.date_24323.\u8d77\u98de;
import top.bienvenido.date_24323.\u8f7d\u4f53;
import top.bienvenido.date_24323.\u8fc1\u79fb;
import top.bienvenido.date_24323.\u906e\u7f69;
import top.bienvenido.date_24323.\u96c6\u6210;
import top.bienvenido.date_24323.\u98ce\u53e3;
import top.bienvenido.date_24323.\u98ce\u9669;

public final class \u5e74\u6846
extends \u96c6\u6210 {
    public static final \u5e74\u6846 \u6293\u624b = new \u5e74\u6846();

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    public static final void \u8d4b\u80fd(\u5e74\u6846 object, Object[] objectArray) {
        block5: {
            object.getClass();
            try {
                object = objectArray[1];
                int n = object instanceof Number ? ((Number)object).intValue() : 0;
                if ((n & 0x400000) == 0) return;
                if (!(object instanceof Long)) break block5;
                objectArray[1] = ((Number)object).longValue() & 0xFFFFFFFFFFBFFFFFL;
                return;
            }
            catch (Exception exception) {
                return;
            }
        }
        if (!(object instanceof Integer)) return;
        objectArray[1] = ((Number)object).intValue() & 0xFFBFFFFF;
    }

    /*
     * Unable to fully structure code
     * Could not resolve type clashes
     */
    @Override
    public final void \u8d4b\u80fd() {
        block24: {
            block22: {
                block23: {
                    this.\u8d4b\u80fd = \u672c\u6211.\u6293\u624b;
                    var1_1 = ActivityThread.getPackageManager();
                    if (var1_1 == null || (this = this.\u8d4b\u80fd("package", var1_1)) == null) {
                        return;
                    }
                    var1_1 = this.\u95ed\u73af;
                    \u771f\u9999.\u8d4b\u80fd(ActivityThread.class, "sPackageManager", var1_1);
                    var1_1 = \u8fc1\u79fb.\u8d4b\u80fd;
                    this.\u8d4b\u80fd.\u8d4b\u80fd(686218487, var1_1);
                    var1_1 = v0;
                    v0 = new \u5171\u60c5(\u5c0f\u767d.\u8d4b\u80fd);
                    this.\u8d4b\u80fd.\u8d4b\u80fd(871155123, var1_1);
                    var1_1 = v1;
                    v1 = new \u5171\u60c5(\u6807\u51c6.\u8d4b\u80fd);
                    this.\u8d4b\u80fd.\u8d4b\u80fd(1207111861, var1_1);
                    var1_1 = v2;
                    v2 = new \u89c4\u8303();
                    this.\u8d4b\u80fd.\u8d4b\u80fd(1326102014, var1_1);
                    var1_1 = v3;
                    v3 = new \u5171\u60c5(\u793e\u7fa4.\u8d4b\u80fd);
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-1039974701, var1_1);
                    var1_1 = v4;
                    v4 = new \u5171\u60c5(\u4ea7\u4e1a.\u8d4b\u80fd);
                    this.\u8d4b\u80fd.\u8d4b\u80fd(1725989837, var1_1);
                    var1_1 = v5;
                    v5 = new \u52a1\u5b9e(\u8f7d\u4f53.\u8d4b\u80fd);
                    this.\u8d4b\u80fd.\u8d4b\u80fd(1600494599, var1_1);
                    var1_1 = v6;
                    v6 = new \u52a1\u5b9e(\u670d\u52a1.\u8d4b\u80fd);
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-150905391, var1_1);
                    var1_1 = v7;
                    v7 = new \u5730\u57df();
                    this.\u8d4b\u80fd.\u8d4b\u80fd(268353758, var1_1);
                    var1_1 = v8;
                    v8 = new \u6307\u6807();
                    var2_2 = \u62bd\u8c61.\u5347\u7ea7;
                    if (var2_2 && \u62bd\u8c61.\u6c89\u6dc0 && !\u62bd\u8c61.\u8ddf\u8fdb) {
                        var3_4 /* !! */  = v9;
                        v9 = new \u76c8\u5229((\u6307\u6807)var1_1);
                        var1_1 = var3_4 /* !! */ ;
                    }
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-1710913560, var1_1);
                    var1_1 = v10;
                    v10 = new \u7ec8\u7aef();
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-1550050946, var1_1);
                    var1_1 = v11;
                    v11 = new \u5e55\u5e18();
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-432049674, var1_1);
                    var1_1 = v12;
                    v12 = new \u906e\u7f69();
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-59811990, var1_1);
                    v13 = new int[13];
                    var1_1 = v13;
                    v13[0] = 263663077;
                    v13[1] = 653544665;
                    v13[2] = 1321112681;
                    v13[3] = -125888630;
                    v13[4] = -1017315255;
                    v13[5] = 1036223380;
                    v13[6] = -2055791732;
                    v13[7] = -2120318040;
                    v13[8] = 1647146784;
                    v13[9] = 1762051604;
                    v13[10] = 689134333;
                    v13[11] = 1556563560;
                    v13[12] = 1543304065;
                    var3_4 /* !! */  = \u672c\u6211.\u4e2d\u53f0;
                    this.\u8d4b\u80fd((int[])var1_1, var3_4 /* !! */ );
                    v14 = new int[2];
                    var1_1 = v14;
                    v14[0] = 1051878911;
                    v14[1] = 1784040466;
                    var4_7 = \u672c\u6211.\u6f0f\u6597;
                    this.\u8d4b\u80fd((int[])var1_1, (\u89e6\u8fbe)var4_7);
                    v15 = new int[3];
                    var1_1 = v15;
                    v15[0] = 125212131;
                    v15[1] = -254077928;
                    v15[2] = -1463700733;
                    var4_7 = \u672c\u6211.\u95ed\u73af;
                    this.\u8d4b\u80fd((int[])var1_1, (\u89e6\u8fbe)var4_7);
                    if (!\u62bd\u8c61.\u8d4b\u80fd) break block24;
                    v16 = new int[2];
                    var1_1 = v16;
                    v16[0] = 964371846;
                    v16[1] = -1655019925;
                    var4_7 = \u62bd\u8c61.\u4e2d\u53f0 ? \u62c9\u65b0.\u8d4b\u80fd : Collections.EMPTY_LIST;
                    var5_8 = v17;
                    v17 = new \u79c1\u57df(var4_7);
                    this.\u8d4b\u80fd((int[])var1_1, var5_8);
                    if (!\u62bd\u8c61.\u6f0f\u6597) break block24;
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-2055791732, var3_4 /* !! */ );
                    if (var2_2) {
                        try {
                            \u6bb5\u4f4d.\u6293\u624b.getClass();
                        }
                        catch (Exception v18) {}
                        v19 = \u6bb5\u4f4d.\u4e2d\u53f0;
                        var1_1 = "mPreloadHandler";
                        var1_1 = new \u8d77\u98de((String)var1_1).\u6293\u624b.\u8d4b\u80fd(v19);
                        ** if (!(var1_1 instanceof Handler)) goto lbl107
lbl-1000:
                        // 1 sources

                        {
                            ((Handler)var1_1).sendEmptyMessage(0);
                        }
                        {
                        }
                    }
lbl107:
                    // 5 sources

                    if (!\u62bd\u8c61.\u7ed9\u5230) break block24;
                    var1_1 = v20;
                    v20 = new \u57cb\u70b9();
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-1354875218, var1_1);
                    var1_1 = v21;
                    v21 = new \u8111\u6d1e();
                    v22 = var2_3 /* !! */  = PackageManager.class;
                    v21.\u8d4b\u80fd(v22, "sPackageInfoCache");
                    v21.\u8d4b\u80fd(var2_3 /* !! */ , "sApplicationInfoCache");
                    var2_3 /* !! */  = PermissionManager.class;
                    v23 = var2_3 /* !! */ ;
                    v21.\u8d4b\u80fd(v23, "sPackageNamePermissionCache");
                    v21.\u8d4b\u80fd(var2_3 /* !! */ , "sPermissionCache");
                    if (!\u62bd\u8c61.\u5e73\u53f0) break block22;
                    var3_5 = \u62bd\u8c61.\u5bf9\u6807;
                    if (!var3_5) ** GOTO lbl129
                    var1_1.\u8d4b\u80fd(var2_3 /* !! */ , "sPermissionRequestStateCache");
lbl129:
                    // 2 sources

                    var2_3 /* !! */  = \u98ce\u53e3.\u8d4b\u80fd.getPackageManager().getClass();
                    if (!var3_5) break block23;
                    v24 = "sGetPackagesForUidCache";
lbl133:
                    // 2 sources

                    while (true) {
                        var3_6 = v24;
                        ** GOTO lbl140
                        break;
                    }
                }
                try {
                    v24 = "mGetPackagesForUidCache";
                    ** continue;
lbl140:
                    // 1 sources

                    var1_1.\u8d4b\u80fd(var2_3 /* !! */ , var3_6);
                }
                catch (Exception v25) {}
            }
            if (\u62bd\u8c61.\u5e73\u53f0) {
                var1_1 = v26;
                v26 = new \u5751\u4f4d();
                this.\u8d4b\u80fd.\u8d4b\u80fd(-945173823, var1_1);
                var1_1 = \u672c\u6211.\u843d\u5730;
                this.\u8d4b\u80fd.\u8d4b\u80fd(-132294875, var1_1);
                if (\u62bd\u8c61.\u54cd\u5e94) {
                    var1_1 = v27;
                    v27 = new \u697c\u5c42();
                    this.\u8d4b\u80fd.\u8d4b\u80fd(-1854171575, var1_1);
                }
            }
        }
        var1_1 = \u672c\u6211.\u843d\u5730;
        this.\u8d4b\u80fd.\u8d4b\u80fd(-548994423, var1_1);
        var1_1 = v28;
        v28 = new \u7ea2\u5305();
        this.\u8d4b\u80fd.\u8d4b\u80fd(-109758974, var1_1);
        var1_1 = v29;
        v29 = new \u98ce\u9669();
        this.\u8d4b\u80fd.\u8d4b\u80fd(-297395415, var1_1);
        var1_1 = v30;
        v30 = new \u4ef7\u503c();
        this.\u8d4b\u80fd.\u8d4b\u80fd(1374193809, var1_1);
        var1_1 = v31;
        v31 = new \u4eba\u6027();
        this.\u8d4b\u80fd.\u8d4b\u80fd(-564624472, var1_1);
        var1_1 = v32;
        v32 = new \u73a9\u5bb6();
        this.\u8d4b\u80fd.\u8d4b\u80fd(1786110784, var1_1);
        var1_1 = v33;
        v33 = new \u798f\u5229();
        this.\u8d4b\u80fd.\u8d4b\u80fd(-1530208819, var1_1);
        var1_1 = v34;
        v34 = new \u5957\u8def();
        this.\u8d4b\u80fd.\u8d4b\u80fd(-1280559169, var1_1);
        var1_1 = v35;
        v35 = new \u60c5\u6000();
        this.\u8d4b\u80fd.\u8d4b\u80fd(1700882705, var1_1);
        \u6355\u83b7.\u8d4b\u80fd.\u8d4b\u80fd((\u51fa\u51fb)this);
    }
}

