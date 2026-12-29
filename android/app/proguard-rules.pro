# Keep kotlinx.serialization metadata for Supabase models and auth UserSession
-keepattributes *Annotation*, InnerClasses, Signature
-keep,includedescriptorclasses class com.tijar.app.**$$serializer { *; }
-keepclassmembers class com.tijar.app.** {
    *** Companion;
}
-keepclasseswithmembers class com.tijar.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Supabase Kotlin SDK & Ktor reflection safety
-dontwarn io.github.jan.supabase.**
-dontwarn io.ktor.**
-keep class io.github.jan.supabase.auth.user.** { *; }
