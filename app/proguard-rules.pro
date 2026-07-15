# QR Master ProGuard rules

# Room
-keepclassmembers class * extends androidx.room.RoomDatabase {
    public static ** INSTANCE;
}
-keep class com.qrmaster.app.data.model.** { *; }

# Google AdMob
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.gms.** { *; }
-dontwarn com.google.android.gms.**
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Google Play Services
-keep class com.google.android.gms.common.** { *; }
-keep class com.google.android.gms.dynamic.** { *; }
-keep class com.google.android.gms.internal.** { *; }

# AdMob SDK
-keep class com.google.ads.** { *; }
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.gms.ads.formats.** { *; }
-keep class com.google.android.gms.ads.nativead.** { *; }
-keep class com.google.android.gms.ads.reward.** { *; }
-keep class com.google.android.gms.ads.rewardedinterstitial.** { *; }
-keep class com.google.android.gms.ads.appopen.** { *; }
-keep class com.google.android.gms.ads.interstitial.** { *; }

# Keep R8 from stripping ad-related classes
-keep,allowobfuscation class * extends com.google.android.gms.ads.AdListener
-keep,allowobfuscation class * extends com.google.android.gms.ads.AdView
-keep,allowobfuscation class * extends com.google.android.gms.ads.InterstitialAd
