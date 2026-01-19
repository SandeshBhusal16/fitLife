# ====================================================================================
# FitLife ProGuard Rules
# ====================================================================================

# Keep line numbers for better crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ====================================================================================
# Firebase
# ====================================================================================

# Firebase Authentication
-keepattributes Signature
-keepattributes *Annotation*

# Firebase Firestore
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.android.gms.** { *; }

# Keep Firestore model classes
-keepclassmembers class com.aayushKumarDev.fitlife.data.model.** {
    *;
}

# Firebase Crashlytics
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception
-keep class com.crashlytics.** { *; }
-dontwarn com.crashlytics.**

# ====================================================================================
# Hilt / Dagger
# ====================================================================================

-keepclasseswithmembers class * {
    @dagger.* <methods>;
}
-keepclasseswithmembers class * {
    @javax.inject.* <methods>;
}
-keepclasseswithmembers class * {
    @dagger.hilt.* <methods>;
}
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ComponentSupplier { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# ====================================================================================
# Kotlin Coroutines
# ====================================================================================

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keepclassmembers class kotlin.coroutines.SafeContinuation {
    volatile <fields>;
}
-dontwarn kotlinx.coroutines.**

# ====================================================================================
# Kotlin Serialization (if used)
# ====================================================================================

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# ====================================================================================
# OkHttp / Retrofit (if used later)
# ====================================================================================

-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# ====================================================================================
# Jetpack Compose
# ====================================================================================

-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Keep Compose compiler metadata
-keepclassmembers class * {
    @androidx.compose.runtime.Composable <methods>;
}

# ====================================================================================
# AndroidX / Jetpack
# ====================================================================================

-keep class androidx.lifecycle.** { *; }
-keep class androidx.navigation.** { *; }
-dontwarn androidx.**

# ====================================================================================
# Data Classes / Models
# ====================================================================================

# Keep all data model classes (needed for Firestore serialization)
-keep class com.aayushKumarDev.fitlife.data.model.User { *; }
-keep class com.aayushKumarDev.fitlife.data.model.Routine { *; }
-keep class com.aayushKumarDev.fitlife.data.model.Exercise { *; }
-keep class com.aayushKumarDev.fitlife.data.model.ChecklistItem { *; }

# Keep enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ====================================================================================
# Sealed Classes
# ====================================================================================

-keep class com.aayushKumarDev.fitlife.domain.model.Result { *; }
-keep class com.aayushKumarDev.fitlife.domain.model.Result$* { *; }
-keep class com.aayushKumarDev.fitlife.ui.state.UiState { *; }
-keep class com.aayushKumarDev.fitlife.ui.state.UiState$* { *; }
-keep class com.aayushKumarDev.fitlife.ui.state.UiEvent { *; }
-keep class com.aayushKumarDev.fitlife.ui.state.UiEvent$* { *; }
-keep class com.aayushKumarDev.fitlife.ui.navigation.Route { *; }
-keep class com.aayushKumarDev.fitlife.ui.navigation.Route$* { *; }

# ====================================================================================
# General Android
# ====================================================================================

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep Parcelable implementations
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator CREATOR;
}

# Keep Serializable implementations
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    !static !transient <fields>;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ====================================================================================
# Debugging (remove in production if needed)
# ====================================================================================

# Uncomment to see what ProGuard is removing
#-printusage unused.txt
#-printseeds seeds.txt

# ====================================================================================
# Suppress Warnings
# ====================================================================================

-dontwarn java.lang.invoke.StringConcatFactory
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
