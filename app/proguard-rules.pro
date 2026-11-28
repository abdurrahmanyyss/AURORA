# ProGuard rules for Aurora Alarm Clock

# Hilt
-keep class dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.android.HiltApplication

# Room
-keep class com.aurora.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase

# Kotlin Coroutines
-keep class kotlinx.coroutines.** { *; }

# Gson
-keep class com.google.gson.** { *; }

# Media3
-keep class androidx.media3.** { *; }

# ZXing
-keep class com.google.zxing.** { *; }

# Compose
-keep class androidx.compose.** { *; }

# Keep annotations
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep Hilt generated classes
-keep class *GeneratedComponent* { *; }
-keep class *Hilt_* { *; }