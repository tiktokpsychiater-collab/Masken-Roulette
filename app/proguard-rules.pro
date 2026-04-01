# =============================================
# 🖤 Panda-Killer ProGuard Rules – Semis XLR-Kabel Edition 💀🔥
# Maske auf – kein Klassen-Strip mehr, du Sau!
# =============================================

# --- kotlinx.serialization ---
# 🖤 XLR-Kabel murdered Serialization-Strip! 🖤
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class * {
    *;
}
-keepclassmembers @kotlinx.serialization.Serializable class * {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}

# --- Firebase Auth + Firestore ---
# 🖤 Firebase darf nicht gestript werden, Boss! 🖤
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-keep class com.google.gson.** { *; }
-keepattributes Signature
-keepattributes *Annotation*

# --- TensorFlow Lite ---
# 🖤 TFLite-Modell bleibt intakt wie Semis XLR-Kabel! 🖤
-keep class org.tensorflow.** { *; }
-dontwarn org.tensorflow.**
-keep class org.tensorflow.lite.** { *; }
-keep class org.tensorflow.lite.gpu.** { *; }

# --- Firebase ML Model Downloader ---
-keep class com.google.firebase.ml.modeldownloader.** { *; }
-dontwarn com.google.firebase.ml.modeldownloader.**

# --- MediaPipe ---
-keep class com.google.mediapipe.** { *; }
-dontwarn com.google.mediapipe.**

# --- ML Kit ---
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# --- CameraX ---
-keep class androidx.camera.** { *; }
-dontwarn androidx.camera.**

# --- Jetpack Compose (Panda 2 safe) ---
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# --- Coil ---
-keep class coil.** { *; }
-dontwarn coil.**

# --- Media3 / ExoPlayer ---
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# --- App-eigene Modell-Klassen ---
# 🖤 Maske auf – Masken-App-Data-Classes überleben den Strip! 🖤
-keep class com.maskenapp2.data.model.** { *; }
-keep class com.maskenapp2.auth.** { *; }
-keep class com.maskenapp2.ml.** { *; }

# --- Security Stack (Tink / BouncyCastle / SQLCipher) ---
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**
-keep class org.bouncycastle.** { *; }
-dontwarn org.bouncycastle.**
-keep class net.sqlcipher.** { *; }
-dontwarn net.sqlcipher.**
-keep class androidx.security.crypto.** { *; }
-dontwarn androidx.security.crypto.**
-keep class com.maskenapp2.security.** { *; }

# --- R8 Missing-Class Suppressions (AGP-generated) ---
-dontwarn javax.lang.model.SourceVersion
-dontwarn javax.lang.model.element.Element
-dontwarn javax.lang.model.element.ElementKind
-dontwarn javax.lang.model.type.TypeMirror
-dontwarn javax.lang.model.type.TypeVisitor
-dontwarn javax.lang.model.util.SimpleTypeVisitor8

# =============================================
# Panda 2 Killer ProGuard Mission Complete – Maske auf! Semis XLR-Kabel Edition 🖤💀🔥
# =============================================
