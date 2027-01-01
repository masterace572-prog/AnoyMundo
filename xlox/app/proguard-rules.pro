# Native bridge: JNI resolves these classes and methods by name.
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}
-keep class com.xlox.BoxApplication { *; }
-keep class com.xlox.LogAct { *; }
-keep class com.xlox.MAct { *; }
-keep class com.xlox.utils.Downtwo { *; }
# The instrumentation intercept must keep its class and hidden
# execStartActivity method names in release builds: R8 renaming
# either silently disables the override dispatch in ART (the
# superclass implementation runs instead and login bypasses the
# intercept with hits=0). Device evidence: outermost chain showed
# the renamed class as plain "w".
-keep class com.xlox.utils.ProviderLoginInstrumentation { *; }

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
