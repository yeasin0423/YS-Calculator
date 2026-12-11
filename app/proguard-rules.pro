# R8 rules for the release build.
#
# The app itself needs almost nothing here: Compose, Kotlin and the AndroidX libraries ship their own
# consumer rules, and nothing in this project reflects on its own class names. The file exists so
# there is an obvious place to put a rule if that ever changes - and because `proguardFiles(...)` in
# app/build.gradle.kts points at it.
#
# Keep the entry point that the manifest names. AGP already keeps activities, but stating it makes
# the intent explicit and survives a future `-repackageclasses`.
-keep class com.ys.calculator.MainActivity { <init>(); }

# BuildConfig.VERSION_NAME / VERSION_CODE are read by the Appearance page. R8 would inline them, but
# keeping the class makes the constant available to anything that ever reads it reflectively.
-keep class com.ys.calculator.BuildConfig { *; }

# Kotlin coroutines' service loader entry: R8's full mode drops the resource unless told otherwise,
# and without it Dispatchers.Main falls back to a slower path.
-keepclassmembers class kotlinx.coroutines.internal.MainDispatcherFactory { *; }

# Strip the logging calls from the release build: they cost string building on the main thread even
# when logcat is not being read.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
