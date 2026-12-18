# Keep kotlinx.serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class com.paisatrack.app.data.backup.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.paisatrack.app.** { *; }

# Room entities
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
