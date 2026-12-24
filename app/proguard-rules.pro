# ==============================================================================
# Virtue Habit Tracker - Production R8 Shrink & Anti-Reverse-Engineering Rules
# ==============================================================================

# 1. Aggressive Obfuscation & Package Flattening
# Collapse internal package names into a single obfuscated package so static
# analysis (jadx/apktool) cannot easily reconstruct domain/data/sync architecture.
-repackageclasses 'o'
-allowaccessmodification

# Preserve line numbers for Google Play Console crash de-obfuscation (via mapping.txt)
# while hiding actual Kotlin source filenames from reverse engineers.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# 2. Strip All Android Logging in Release Builds
# Guarantees zero diagnostic, sync-key, or exception logs survive in production APKs.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
}

# 3. Minimal Reflection Keeps Only
# Enum constant names are persisted in Room and Firestore and resolved via valueOf().
# Room DAOs/entities and all other domain models are NOT kept so they are fully obfuscated;
# Room's own consumer ProGuard rules preserve generated *_Impl classes automatically.
-keep enum com.kryphralabs.virtue.habittracker.domain.model.** { *; }

# Keep Firebase Auth & Firestore SDK reflection entrypoints.
-keepnames class com.google.firebase.** { *; }
-dontwarn com.google.errorprone.annotations.**
