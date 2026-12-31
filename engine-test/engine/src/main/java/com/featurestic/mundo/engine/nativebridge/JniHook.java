// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine.nativebridge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/**
 * JNI-hook infrastructure used by the native layer to redirect framework
 * native methods (Binder.getCallingUid, UnixFileSystem, VMClassLoader).
 *
 * <p>The native code reads the offsets between {@link #NATIVE_OFFSET} and
 * {@link #NATIVE_OFFSET_2}, and between {@link #nativeOffset()} and
 * {@link #nativeOffset2()}, to locate the ART method/field layout. Keep these
 * declarations grouped and contiguous as they are here.</p>
 */
public final class JniHook {

    public static final int NATIVE_OFFSET = 0;
    public static final int NATIVE_OFFSET_2 = 0;

    private JniHook() {
    }

    public static native void nativeOffset();

    public static native void nativeOffset2();

    public static native void setAccessible(Class<?> clazz, Method method);

    public static native void setAccessible(Class<?> clazz, Field field);
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
