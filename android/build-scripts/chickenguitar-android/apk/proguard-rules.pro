-dontwarn media.sound.**
-dontwarn javax.naming.**
-dontwarn org.conscrypt.**
-dontwarn org.apache.commons.compress.archivers.zip.ZipFile
-dontwarn org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream

# Keep Firebase / Play Services classes used via reflection to avoid R8 stripping
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class com.google.firestore.** { *; }
-keepattributes *Annotation*

# Keep generic java.util.Map subclasses and their methods (defensive)
-keepclassmembers class * {
    public java.util.Map map*;
}
