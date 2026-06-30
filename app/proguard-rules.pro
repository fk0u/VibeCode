# VibeCode ProGuard Rules

# Keep JavaScript interface methods for WebView bridge
-keepclassmembers class com.vibecode.app.ui.component.editor.MonacoBridge {
    @android.webkit.JavascriptInterface <methods>;
}

# JGit rules — keep necessary reflection
-keep class org.eclipse.jgit.** { *; }
-dontwarn org.eclipse.jgit.**
-dontwarn org.slf4j.**

# Keep Kotlin serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep data classes used with serialization
-keep,includedescriptorclasses class com.vibecode.app.domain.model.**$$serializer { *; }
-keepclassmembers class com.vibecode.app.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.vibecode.app.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
