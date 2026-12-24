-keep class com.balaadithya123.app1.data.** { *; }

# kotlinx.serialization keeps generated serializers reachable
-keepattributes *Annotation*, InnerClasses, Signature, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Google sign-in through Credential Manager (release builds are minified)
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }
