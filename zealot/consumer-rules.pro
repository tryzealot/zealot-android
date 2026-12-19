# WorkManager persists the worker class name across app updates and process restarts.
-keep class im.ews.zealot.internal.apk.ApkDownloadWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Room derives the implementation name from WorkDatabase and invokes its no-arg constructor.
-keepnames class androidx.work.impl.WorkDatabase
-keep class androidx.work.impl.WorkDatabase_Impl {
    public <init>();
}
