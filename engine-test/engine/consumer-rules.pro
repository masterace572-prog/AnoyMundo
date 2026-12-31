# Keep manifest-declared engine components.
-keep class com.featurestic.mundo.manifest.MundoStubActivity { *; }
-keep class com.featurestic.mundo.manifest.MundoStubActivity$P0 { *; }
-keep class com.featurestic.mundo.manifest.MundoStubActivity$P1 { *; }
-keep class com.featurestic.mundo.manifest.MundoStubActivity$P2 { *; }
-keep class com.featurestic.mundo.manifest.MundoStubActivity$P3 { *; }
-keep class com.featurestic.mundo.manifest.MundoStubActivity$P4 { *; }
-keep class com.featurestic.mundo.manifest.MundoStubActivity$P5 { *; }
-keep class com.featurestic.mundo.manifest.MundoStubActivity$P6 { *; }
-keep class com.featurestic.mundo.manifest.MundoStubActivity$P7 { *; }
-keep class com.featurestic.mundo.manifest.MundoIntermediaryActivity { *; }
-keep class com.featurestic.mundo.supervisor.MundoSupervisorProvider { *; }

# JNI bridge and public SDK entry points.
-keep class com.featurestic.mundo.core.MundoNative { *; }
-keep class net_62v.external.** { *; }

# Engine classes are referenced from reflection/manifest components.
-keep class com.featurestic.mundo.core.** { *; }
-keep class com.featurestic.mundo.engine.** { *; }

# Manifest components referenced by name + auth flows (test copy).
-keep class com.featurestic.mundo.manifest.** { *; }
-keep class com.featurestic.mundo.auth.** { *; }

# Optional annotation classes referenced by transitive dependencies (Okio etc.).
# The compiled Mundo AAR silenced missing-class errors with a blanket
# -dontwarn * in its proguard.txt; the extracted engine needs the explicit
# dontwarns for the same referenced-but-optional classes.
-dontwarn javax.annotation.**
-dontwarn org.jetbrains.annotations.**
-dontwarn kotlin.**

-keep class com.featurestic.mundo.supervisor.MundoKeepAliveService { *; }
