# ==============================================================================
# R8 Release Optimization & Keep Rules (Google Play Production Build)
# ==============================================================================

# 1. Strip verbose/debug/info Log calls in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static boolean isLoggable(java.lang.String, int);
}

# 2. kotlinx.serialization — keep ONLY @Serializable classes, routes, and serializers
#    (lets R8 shrink/inline all non-serializable Companion objects & helpers)
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.gasdelivery.app.**$$serializer { *; }
-keep @kotlinx.serialization.Serializable class com.gasdelivery.app.** { *; }
-keepclassmembers @kotlinx.serialization.Serializable class com.gasdelivery.app.** {
    *** Companion;
}
-keepclasseswithmembers @kotlinx.serialization.Serializable class com.gasdelivery.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep sealed navigation route interface + subclasses used by Navigation Compose
-keep class com.gasdelivery.app.core.navigation.AppRoute** { *; }

# 3. MapLibre GL Native vector map keep rules
-dontwarn org.maplibre.**
-keep class org.maplibre.android.** { *; }
-keep class org.maplibre.geojson.** { *; }

# 4. Suppress harmless missing optional JVM/desktop platform warnings from OkHttp/Coil/Coroutines
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
