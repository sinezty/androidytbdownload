# Proguard rules
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# youtubedl-android & native wrappers
-keep class com.yausername.youtubedl_android.** { *; }
-keep class com.yausername.ffmpeg.** { *; }
-keep class org.apache.commons.** { *; }
-dontwarn org.apache.commons.**

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Models
-keep class com.baris.musicdownloader.data.model.** { *; }

