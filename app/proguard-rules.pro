# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# --- kotlinx.serialization ---
# Per the official guidance (https://github.com/Kotlin/kotlinx.serialization/blob/master/docs/serialization-guide.md#android)
# for consumers running R8/ProGuard: the generated $serializer companions used for our
# Retrofit DTOs need to survive minification.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class com.materialdesign.lumity_app_android.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class com.materialdesign.lumity_app_android.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.materialdesign.lumity_app_android.data.remote.dto.**$$serializer { *; }