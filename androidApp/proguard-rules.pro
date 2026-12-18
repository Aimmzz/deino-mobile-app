# Aturan R8 untuk build release. Sebagian besar pustaka (Room, Ktor, Koin, kotlinx.serialization,
# Compose) sudah membawa aturannya sendiri; di sini hanya tambahan yang perlu.

# Rute navigasi dan model API memakai kotlinx.serialization.
-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers @kotlinx.serialization.Serializable class com.deino.** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.deino.**$$serializer { *; }

# Ktor memuat engine lewat ServiceLoader.
-dontwarn org.slf4j.**
-dontwarn io.ktor.**
