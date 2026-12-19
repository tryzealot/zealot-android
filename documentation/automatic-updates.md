# Automatic prompts and in-app updates

> These features are available in the stable SDK. For the minimal setup, use
> the [README quickstart](../README.md#quickstart). To exercise the complete
> flow, start with the [sample app](development.md#run-the-sample).

Call `enableUpdatePrompts()` once from your main Activity. Zealot performs the
check when the Activity is in the foreground and displays a card with
expandable release notes when a release is available. **Open update** opens the
release link via Android. On return, Zealot checks again and skips a repeat
prompt for the build just opened during that Activity's lifetime.

```kotlin
val updates = Zealot.create(this)
    .setEndpoint("https://zealot.example.com")
    .setChannelKey("your-channel-key")
    .enableUpdatePrompts()

// Call this from your optional "Check for updates" action.
updates.checkNow()
```

The same methods work in Java and in the Android Activity of a Flutter app.
Call them on the main thread. Zealot removes the prompt when the Activity is
destroyed. Call `close()` to stop prompts sooner or before attaching another
channel or configuration to the same Activity.

**Later** suppresses automatic prompts for that build and channel for the
current app process, including when the app returns from the background.
A cold launch allows automatic prompts again. An explicit `checkNow()` can
show the deferred release during the same session. After the first successful
check, another automatic check can run when the Activity resumes at least an
hour later.
A manual check can also report that the app is current or the check failed.
On the update sheet, Back and a tap outside the sheet also defer an available
update for the current session.

## Download APKs in the app

Enable this for builds you distribute through Zealot. For a Google Play
distribution, use the [Play update mechanism](https://developer.android.com/guide/playcore/in-app-updates).

```kotlin
val updates = Zealot.create(this)
    .setEndpoint("https://zealot.example.com")
    .setChannelKey("your-channel-key")
    .enableUpdatePrompts(downloadUpdates = true)
```

Declare WorkManager in the Gradle configuration for the variants that use
in-app downloads so lint can resolve the service class. If the app already
depends on WorkManager, use its existing dependency. Zealot uses
`androidx.work:work-runtime:2.10.5`.

WorkManager contributes `FOREGROUND_SERVICE` to the merged manifest even when
in-app downloads are disabled. Declare the additional permissions below only
in the variants distributed through Zealot. If the app already configures
WorkManager's foreground service, include `dataSync` alongside its existing
service types.

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">
    <uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
    <application>
        <service
            android:name="androidx.work.impl.foreground.SystemForegroundService"
            android:foregroundServiceType="dataSync"
            tools:node="merge" />
    </application>
</manifest>
```

Read `updates.downloadsEnabled` (`getDownloadsEnabled()` in Java) to check
whether the opt-in took effect. For Google Play installs, incomplete manifest
setup or an uninitialized WorkManager, Zealot logs the reason under the
`Zealot` tag and keeps the release-link prompts available.
The property reports capability for the attached prompt session. Android can
still require permission at installation time. Individual releases may open
in a browser, for example when their URL exceeds WorkManager's input limit.

If you want progress in the notification shade on Android 13 and later,
declare `android.permission.POST_NOTIFICATIONS` and request it in your app.
Users can still follow or cancel the download from the sheet when notifications
are disabled.

Use a signed universal APK of up to 512 MiB served over HTTPS. If a channel
requires browser login, the sheet offers to open the release link. If the app
initializes WorkManager itself, complete that setup before enabling APK updates.
The SDK includes the R8 rules for the download worker and the WorkManager database.
Checks use the configured OkHttp client. Background APK downloads use their
own client and the app's Android network security configuration.

| Step | What the user sees |
| --- | --- |
| Download | Progress and a cancel action. One WorkManager job runs per server and channel. |
| Continue in background | The compact button shows the download percentage when the file size is known. Tap it to reopen the sheet. Back and a tap outside also minimize the sheet. Notifications show progress when allowed. |
| Ready to install | Zealot checks the application ID, exact newer version code, and signer compatibility with the installed app. The validated APK can be reused after a restart for up to seven days. |
| Allow installation | Android may require the user to allow installations from the app in Settings. Return to the app and tap Install. |
| Install | Android asks for confirmation. Cancelling this dialog keeps the downloaded APK for a later attempt. |

Before handing the APK to Android, the SDK checks the package name, the
expected newer version code and signer compatibility. It does not compare the
downloaded bytes with a server-provided digest. Android enforces its own
signature and installation rules.

If a successful check finds a different build or an empty release list, Zealot
discards the outdated APK. A failed check keeps the validated download available
for installation. Closing the screen before Android shows its confirmation
releases the installer session and keeps the APK for retry.

See [customization](customization.md#update-sheet) for the bottom sheet's
colors, typography, and language.

## Manage the startup check yourself

Use `createStartupCheck()` if you want Zealot's built-in dialog and prefer to
forward lifecycle events yourself. Keep one helper per Activity. It stops
checking after a successful result and can retry a failure on the next resume.

```kotlin
class MainActivity : Activity() {
    private val updateCheck by lazy {
        Zealot.create(this)
            .setEndpoint("https://zealot.example.com")
            .setChannelKey("your-channel-key")
            .createStartupCheck()
    }

    override fun onPostResume() {
        super.onPostResume()
        updateCheck.onResume()
    }

    override fun onPause() {
        updateCheck.onPause()
        super.onPause()
    }
}
```

Pausing cancels a pending check and its queued results. Pass a callback to
`createStartupCheck(callback)` if you need the result on the main thread. An
available release uses the configured presenter or Zealot's built-in dialog.
