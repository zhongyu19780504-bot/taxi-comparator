# Add project specific ProGuard rules here.
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Keep data classes
-keep class com.taxicomparator.app.MainActivity$* { *; }

# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }
