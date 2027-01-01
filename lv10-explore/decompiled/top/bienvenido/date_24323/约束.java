/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.content.Intent
 *  android.content.pm.ComponentInfo
 *  android.content.pm.PackageParser$IntentInfo
 *  android.content.pm.PackageParser$Package
 *  android.content.pm.ResolveInfo
 *  kotlin.jvm.functions.Function2
 */
package top.bienvenido.date_24323;

import android.content.Intent;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageParser;
import android.content.pm.ResolveInfo;
import java.util.List;
import kotlin.jvm.functions.Function2;
import top.bienvenido.date_24323.\u5171\u4eab;
import top.bienvenido.date_24323.\u5236\u7ea6;
import top.bienvenido.date_24323.\u6d41\u5931;
import top.bienvenido.date_24323.\u7834\u5c40;
import top.bienvenido.date_24323.\u7834\u9898;

public final class \u7ea6\u675f
implements \u6d41\u5931 {
    public final \u7834\u9898 \u8d4b\u80fd;
    public final \u7834\u9898 \u6293\u624b;
    public final \u5236\u7ea6 \u4e2d\u53f0;
    public final \u7834\u5c40 \u95ed\u73af;

    public \u7ea6\u675f(PackageParser.Package package_) {
        \u7834\u5c40 \u7834\u5c402;
        \u5236\u7ea6 \u5236\u7ea62;
        \u7834\u9898 \u7834\u98982;
        \u7834\u9898 \u7834\u98983;
        \u5171\u4eab \u5171\u4eab2 = \u7834\u98983;
        \u7834\u98983 = new \u7834\u9898(this, package_.activities);
        this.\u8d4b\u80fd = \u5171\u4eab2;
        \u5171\u4eab2 = \u7834\u98982;
        \u7834\u98982 = new \u7834\u9898(this, package_.receivers);
        this.\u6293\u624b = \u5171\u4eab2;
        \u5171\u4eab2 = \u5236\u7ea62;
        \u5236\u7ea62 = new \u5236\u7ea6(this, package_.services);
        this.\u4e2d\u53f0 = \u5171\u4eab2;
        \u5171\u4eab2 = \u7834\u5c402;
        \u7834\u5c402 = new \u7834\u5c40(this, package_.providers);
        this.\u95ed\u73af = \u5171\u4eab2;
    }

    public static final ResolveInfo \u8d4b\u80fd(\u7ea6\u675f \u7ea6\u675f2, ComponentInfo componentInfo, Function2 function2, PackageParser.IntentInfo intentInfo, int n, int n2) {
        ResolveInfo resolveInfo;
        if (!componentInfo.enabled && (n & 0x200) == 0) {
            return null;
        }
        \u7ea6\u675f2 = resolveInfo;
        resolveInfo = new ResolveInfo();
        if ((n & 0x40) != 0) {
            ((ResolveInfo)\u7ea6\u675f2).filter = intentInfo;
        }
        ((ResolveInfo)\u7ea6\u675f2).match = n2;
        ((ResolveInfo)\u7ea6\u675f2).nonLocalizedLabel = intentInfo.nonLocalizedLabel;
        ((ResolveInfo)\u7ea6\u675f2).priority = intentInfo.getPriority();
        ((ResolveInfo)\u7ea6\u675f2).icon = intentInfo.icon;
        ((ResolveInfo)\u7ea6\u675f2).labelRes = intentInfo.labelRes;
        ((ResolveInfo)\u7ea6\u675f2).isDefault = intentInfo.hasDefault;
        function2.invoke((Object)\u7ea6\u675f2, (Object)componentInfo);
        return \u7ea6\u675f2;
    }

    @Override
    public final List \u4e2d\u53f0(Intent intent, String string, int n) {
        \u7834\u9898 \u7834\u98982 = ((\u7ea6\u675f)((Object)\u7834\u98982)).\u8d4b\u80fd;
        \u7834\u98982.getClass();
        boolean bl = (n & 0x10000) != 0;
        return \u7834\u98982.\u8d4b\u80fd(intent, string, bl, n);
    }

    @Override
    public final List \u8d4b\u80fd(Intent intent, String string, int n) {
        \u7834\u9898 \u7834\u98982 = ((\u7ea6\u675f)((Object)\u7834\u98982)).\u6293\u624b;
        \u7834\u98982.getClass();
        boolean bl = (n & 0x10000) != 0;
        return \u7834\u98982.\u8d4b\u80fd(intent, string, bl, n);
    }

    @Override
    public final List \u6293\u624b(Intent intent, String string, int n) {
        \u5236\u7ea6 \u5236\u7ea62 = ((\u7ea6\u675f)((Object)\u5236\u7ea62)).\u4e2d\u53f0;
        \u5236\u7ea62.getClass();
        boolean bl = (n & 0x10000) != 0;
        return \u5236\u7ea62.\u8d4b\u80fd(intent, string, bl, n);
    }

    @Override
    public final List \u95ed\u73af(Intent intent, String string, int n) {
        \u7834\u5c40 \u7834\u5c402 = ((\u7ea6\u675f)((Object)\u7834\u5c402)).\u95ed\u73af;
        \u7834\u5c402.getClass();
        boolean bl = (n & 0x10000) != 0;
        return \u7834\u5c402.\u8d4b\u80fd(intent, string, bl, n);
    }
}

