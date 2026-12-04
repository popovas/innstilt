# R8 shrinks and renames the code in release builds. Kept as they are: what is found by name at runtime.
# (Capacitor's own rules already keep every @CapacitorPlugin class and its @PluginMethod methods.)

# Methods JavaScript calls into a WebView (Capacitor's bridge, the in-app browser's Vy-form bridges)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Background check: WorkManager creates it from its class name, also after an app update
-keep class app.innstilt.TrainWatch { <init>(android.content.Context, androidx.work.WorkerParameters); }

# Readable crash reports in Play Console (the mapping file travels inside the bundle)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
