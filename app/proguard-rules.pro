# Optimize and compress release bytecode via R8
-allowaccessmodification
-repackageclasses 'o'

# Strip debug/verbose logging in release builds to reduce APK size
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
