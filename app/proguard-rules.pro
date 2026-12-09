# ProGuard / R8 rules for release builds
-keepattributes *Annotation*
-keep class kotlinx.serialization.** { *; }
