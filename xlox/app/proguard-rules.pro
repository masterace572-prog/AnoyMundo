# Native bridge: JNI resolves these classes and methods by name.
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}
# Java floating mode: the native side also resolves ESPView's DrawLine /
# DrawRect / DrawText / ... methods by name through reflection, so the whole
# overlay package must keep its names.
-keep class com.xlox.jfloat.** { *; }
-keep class com.xlox.BoxApplication { *; }
-keep class com.xlox.LogAct { *; }
-keep class com.xlox.MAct { *; }
-keep class com.xlox.utils.Downtwo { *; }

# Virtual-container SDK (prebuilt AAR): reflection and JNI throughout.
-keep class net_62v.** { *; }
-keep class top.bienvenido.** { *; }
-dontwarn net_62v.**
-dontwarn top.bienvenido.**

# zip4j optional crypto paths.
-dontwarn net.lingala.zip4j.**

# Lottie parses res/raw JSON reflectively-free, but keep its model enums
# stable across shrinking (recommended by lottie-android).
-dontwarn com.airbnb.lottie.**
