# ProGuard rules for mysdk

-dontwarn com.facebook.infer.annotation.Nullsafe$Mode
-dontwarn com.facebook.infer.annotation.Nullsafe

# Retrofit
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes Signature
-keepattributes Exceptions
-keepattributes *Annotation*
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeInvisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes RuntimeInvisibleParameterAnnotations
-keepattributes EnclosingMethod

-keepclasseswithmembers class * {
    @retrofit2.* <methods>;
}
-keepclasseswithmembers interface * {
    @retrofit2.* <methods>;
}

-dontnote retrofit2.Platform
-dontwarn retrofit2.Platform$Java8

# Glide
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep public class * extends com.bumptech.glide.AppGlideModule*
-keep class com.bumptech.glide.GeneratedAppGlideModuleImpl*{ *;}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder { *; }
-keep class com.bumptech.glide.annotation.GlideModule

# Gson
-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# SDK Internal Classes
-keep class com.addsdemo.mysdk.ADPrefrences.** { *; }
-keep class com.addsdemo.mysdk.retrofit.** { *; }
-keep class com.addsdemo.mysdk.utils.** { *; }
-keep class com.addsdemo.mysdk.utils.QuizModel.** { *; }
-keep class com.addsdemo.mysdk.model.** { *; }

# Firebase KTX and Remote Config
-dontwarn com.google.firebase.ktx.Firebase
-dontwarn com.google.firebase.remoteconfig.ktx.**
-keep class com.google.firebase.ktx.** { *; }
-keep class com.google.firebase.remoteconfig.ktx.** { *; }
-keep class com.google.firebase.remoteconfig.** { *; }

# OSGi and OpenTelemetry (transitive dependencies)
-dontwarn org.osgi.**
-dontwarn io.opentelemetry.**

# Huawei and iZooto
-dontwarn com.huawei.**
-keep class com.huawei.** { *; }
-dontwarn com.izooto.**
-keep class com.izooto.** { *; }

# Ad SDKs
-keep class com.google.android.gms.ads.** { *; }
-keep class com.facebook.ads.** { *; }
-keep class com.unity3d.ads.** { *; }
