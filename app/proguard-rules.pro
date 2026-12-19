# Lektionen und Fortschritt werden mit kotlinx.serialization gelesen.
# Die Bibliothek bringt eigene Regeln mit; diese hier sichern die Modellklassen zusätzlich ab.
-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers @kotlinx.serialization.Serializable class app.hablapana.core.** {
    static ** Companion;
    static ** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class app.hablapana.core.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class app.hablapana.core.**$$serializer { *; }

# Lesbarere Absturzberichte
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
