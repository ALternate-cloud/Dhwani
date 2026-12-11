# Keep line numbers for readable crash stack traces while obfuscating names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.example.spotifly.**$$serializer { *; }
-keepclassmembers class com.example.spotifly.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.spotifly.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# App models & Navigation3 keys
-keep class com.example.spotifly.model.** { *; }
-keep class com.example.spotifly.NavigationKeys { *; }
-keep class com.example.spotifly.NavigationKeys$** { *; }

# Keep AndroidManifest components and native/JNI hooks
-keep class com.example.spotifly.MainActivity { *; }
-keep class com.example.spotifly.service.MusicPlaybackService { *; }
-keep class com.example.spotifly.lycsync.DhwaniOverlayService { *; }
-keep class com.example.spotifly.lycsync.DhwaniLockActivity { *; }
-keep class com.example.spotifly.widget.NowPlayingWidgetProvider { *; }

# OkHttp / Conscrypt optional warnings
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
