/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  kotlin.Metadata
 *  kotlin.jvm.JvmStatic
 */
package top.bienvenido.mundo.common.initialize;

import java.io.Serializable;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import top.bienvenido.mundo.common.initialize.OfflineActivationServer;

@Metadata(mv={2, 2, 0}, k=1, d1={"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\u0010\b\n\u0002\b\u0005\b\u00c6\u0002\u0018\u00002\u00020\u0001J$\u0010\u0005\u001a\u0004\u0018\u00010\u00012\u0006\u0010\u0003\u001a\u00020\u00022\b\u0010\u0004\u001a\u0004\u0018\u00010\u0001H\u0087 \u00a2\u0006\u0004\b\u0005\u0010\u0006\u00a8\u0006\u0007"}, d2={"Ltop/bienvenido/mundo/common/initialize/MNative;", "", "", "code", "obj", "ioctl", "(ILjava/lang/Object;)Ljava/lang/Object;", "mundo"}, xi=48)
public final class MNative {
    public static final /* synthetic */ int \u8d4b\u80fd;

    @JvmStatic
    public static final native Object ioctl(int var0, Object var1);

    static {
        try {
            System.loadLibrary("ixord1fyrx8dy");
        }
        catch (Throwable throwable) {}
    }

    public static Object \u8d4b\u80fd(int n, Serializable serializable) {
        if (n == 15698) {
            MNative.ioctl(15700, OfflineActivationServer.GetUrl());
        }
        try {
            return MNative.ioctl(n, serializable);
        }
        catch (Throwable throwable) {
            return null;
        }
    }
}

