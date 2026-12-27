# AmpForge R8 Full Mode Keep Rules

-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Kotlinx Serialization
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keepattributes SourceFile,LineNumberTable
-keep,includedescriptorclasses class com.northfield.ampforge.**$$serializer { *; }
-keepclassmembers class com.northfield.ampforge.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.ampforge.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database Entities & DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic, Auth & Firestore DTOs
-keep class com.northfield.ampforge.data.remote.** { *; }
-keep class com.northfield.ampforge.data.ai.** { *; }
-keep class com.google.firebase.ai.** { *; }
-dontwarn com.google.firebase.ai.**

# Jetpack Glance AppWidget & Quick Settings Tile
-keep class com.northfield.ampforge.widget.** { *; }
-keep class com.northfield.ampforge.tile.** { *; }

# Credential Manager / Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
