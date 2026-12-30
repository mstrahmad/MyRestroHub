# ProGuard & R8 Keep Rules for SmartResto POS

# Keep all models, repositories, and data classes in com.smartresto.personal
-keep class com.smartresto.personal.** { *; }
-keepclassmembers class com.smartresto.personal.** { *; }

# Keep Android components referenced in Manifest
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# Keep FileProvider
-keep class androidx.core.content.FileProvider { *; }

# Keep Material & AndroidX UI components
-keep class com.google.android.material.** { *; }
-keep class androidx.appcompat.** { *; }
-keep class androidx.cardview.** { *; }
-keep class androidx.recyclerview.** { *; }

# Suppress optimization warnings
-dontwarn java.util.concurrent.**
-dontwarn javax.annotation.**