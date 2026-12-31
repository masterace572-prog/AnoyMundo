// reverse by :- ZervexTeam Baap Of Featurestic xhut
package com.featurestic.mundo.engine.nativebridge;

import java.lang.reflect.Method;

// reverse by :- ZervexTeam Baap Of Featurestic xhut
/** Reflection helpers used by the native JNI method hook. */
public final class MethodUtils {

    private MethodUtils() {
    }

    public static String getDesc(Method method) {
        if (method == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder("(");
        Class<?>[] params = method.getParameterTypes();
        if (params != null) {
            for (Class<?> param : params) {
                appendDescriptor(builder, param);
            }
        }
        builder.append(')');
        appendDescriptor(builder, method.getReturnType());
        return builder.toString();
    }

    public static String getDeclaringClass(Method method) {
        return method == null || method.getDeclaringClass() == null
                ? ""
                : method.getDeclaringClass().getName().replace('.', '/');
    }

    public static String getMethodName(Method method) {
        return method == null ? "" : method.getName();
    }

    private static void appendDescriptor(StringBuilder builder, Class<?> type) {
        if (type == null) {
            builder.append('V');
            return;
        }
        if (type.isArray()) {
            builder.append('[');
            appendDescriptor(builder, type.getComponentType());
            return;
        }
        if (!type.isPrimitive()) {
            builder.append('L').append(type.getName().replace('.', '/')).append(';');
            return;
        }
        if (type == void.class) {
            builder.append('V');
        } else if (type == boolean.class) {
            builder.append('Z');
        } else if (type == byte.class) {
            builder.append('B');
        } else if (type == char.class) {
            builder.append('C');
        } else if (type == short.class) {
            builder.append('S');
        } else if (type == int.class) {
            builder.append('I');
        } else if (type == long.class) {
            builder.append('J');
        } else if (type == float.class) {
            builder.append('F');
        } else if (type == double.class) {
            builder.append('D');
        } else {
            builder.append('V');
        }
    }
}
// reverse by :- ZervexTeam Baap Of Featurestic xhut
