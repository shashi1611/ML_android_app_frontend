# Project-specific R8 / ProGuard rules.
# Most libraries (Firebase, Play services, AdMob, Glide, OkHttp, Facebook, Lottie)
# ship their own consumer rules, so only app-specific rules are needed here.

# Keep line numbers so Crashlytics stack traces stay readable
# (the Crashlytics Gradle plugin uploads the mapping file automatically).
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ---------- Retrofit ----------
# Generic signatures and annotations are read via reflection.
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault

# Keep the API interface and its annotated methods.
-keep interface com.prasthaan.dusterai.ApiService { *; }

# R8 full mode strips generic types from Call/Response, which breaks
# Retrofit's return-type parsing ("Class cannot be cast to ParameterizedType").
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

-dontwarn retrofit2.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn kotlin.Unit

# ---------- Gson ----------
# Response models are filled by Gson via reflection; keep their fields.
-keep class com.prasthaan.dusterai.PencilSketchGenerationResponse { *; }
-keep class com.prasthaan.dusterai.RestoreImageResponse { *; }
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer
-keep,allowobfuscation,allowshrinking class com.google.gson.reflect.TypeToken
-keep,allowobfuscation,allowshrinking class * extends com.google.gson.reflect.TypeToken
-dontwarn sun.misc.**

# ---------- OkHttp ----------
# Optional TLS providers OkHttp probes for at runtime; not bundled on Android.
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
