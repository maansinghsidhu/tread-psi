# Keep kotlinx.serialization serializers & models for Garage Backup and AI JSON parsing
-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.northfield.treadpsi.domain.model.**$$serializer { *; }
-keepclassmembers class com.northfield.treadpsi.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.treadpsi.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class com.northfield.treadpsi.data.ai.**$$serializer { *; }
-keepclasseswithmembers class com.northfield.treadpsi.data.ai.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room entities, DAOs, and Database
-keep class com.northfield.treadpsi.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Credential Manager & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn com.google.android.gms.**

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Jetpack Glance AppWidget
-keep class com.northfield.treadpsi.widget.** { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver

# Enum values used in Room TypeConverters / Serialization
-keepclassmembers enum com.northfield.treadpsi.** { *; }
