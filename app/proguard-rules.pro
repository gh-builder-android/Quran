# Keep readable crash stack traces
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod

# Keep ViewModel / AndroidViewModel constructors invoked via reflection by Compose viewModel()
-keep class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}
-keep class * extends androidx.lifecycle.ViewModel {
    public <init>();
}

# Keep WebView @JavascriptInterface bridge methods (used by VideoPlayerScreen YouTube player)
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class com.quran.arabic.bangla.ui.screens.VideoPlayerScreenKt** {
    @android.webkit.JavascriptInterface <methods>;
}

# Keep Android components referenced by Manifest, AlarmManager, AppWidget, and FCM
-keep public class com.quran.arabic.bangla.MainActivity
-keep public class com.quran.arabic.bangla.alarm.** extends android.app.Activity
-keep public class com.quran.arabic.bangla.alarm.** extends android.content.BroadcastReceiver
-keep public class com.quran.arabic.bangla.audio.** extends android.app.Service
-keep public class com.quran.arabic.bangla.notifications.** extends com.google.firebase.messaging.FirebaseMessagingService
-keep public class com.quran.arabic.bangla.notifications.** extends android.content.BroadcastReceiver
-keep public class com.quran.arabic.bangla.widget.** extends android.app.Activity
-keep public class com.quran.arabic.bangla.widget.** extends android.appwidget.AppWidgetProvider

# Keep WorkManager workers instantiated via reflection
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Suppress harmless optional/platform warnings from Kotlin & dependencies
-dontwarn kotlin.**
-dontwarn kotlinx.coroutines.**
-dontwarn javax.annotation.**
-dontwarn org.slf4j.**
