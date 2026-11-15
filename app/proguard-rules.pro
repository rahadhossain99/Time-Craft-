# Aggressive R8 shrinking and optimization for ultra-small Release APK (~1-2 MB)
-optimizationpasses 5
-allowaccessmodification

# Keep Services, BroadcastReceivers & AppWidgetProviders with full class names and constructors
-keep public class * extends android.accessibilityservice.AccessibilityService { *; }
-keep public class * extends android.app.Service { *; }
-keep public class * extends android.content.BroadcastReceiver { *; }
-keep public class * extends android.appwidget.AppWidgetProvider { *; }
-keep class com.example.widget.** { *; }
-keep class com.example.notification.** { *; }

# Keep Room Database Entities, DAOs & Generated Implementations
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep class com.example.data.** { *; }
-dontwarn androidx.room.paging.**

# Kotlin Coroutines & Compose rules
-dontwarn kotlinx.coroutines.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
