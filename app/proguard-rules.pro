# Only app code that the system or a library instantiates by name is kept. Everything else, including the
# @Serializable DTOs and routes and the Room entities and DAOs, is shrunk, obfuscated and optimized: the generated
# serializers and Room implementations reference those classes directly, and the libraries ship the rules for them.

# Started by name from WorkManager and by the system from the manifest.
-keep class com.trianglz.movieapp.work.UpdateCachedMovieWorker { *; }
-keep class com.trianglz.movieapp.fcm.AppFirebaseMessagingService { *; }

# Enums are read back by name (valueOf, persisted names).
-keepclassmembers enum com.trianglz.movieapp.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Readable stack traces from release builds (retrace with mapping.txt).
-keepattributes SourceFile,LineNumberTable,Signature,InnerClasses,EnclosingMethod,*Annotation*
-renamesourcefileattribute SourceFile

# Library classes found through ServiceLoader at runtime. Everything else the libraries need comes from the
# consumer rules they ship (Room, WorkManager, kotlinx.serialization, Ktor, OkHttp, Koin, Compose, Firebase).
-keep class io.ktor.client.engine.okhttp.OkHttpEngineContainer { *; }
-keep class coil3.network.ktor3.KtorNetworkFetcherServiceLoaderTarget { *; }

# Optional OkHttp TLS providers and logging bindings are absent on Android.
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.slf4j.**

# Release builds drop verbose and debug logging, including the calls made by libraries.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
