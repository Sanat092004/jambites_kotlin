# Keep kotlinx.serialization runtime classes and companion objects
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.sanat.jambites.**$$serializer { *; }
-keepclassmembers class com.sanat.jambites.** {
    *** Companion;
}
-keepclasseswithmembers class com.sanat.jambites.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room entities / generated code
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# MapLibre native/JNI classes
-keep class org.maplibre.** { *; }
-dontwarn org.maplibre.**
