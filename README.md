# Float Launcher 1.0.1

[![Android](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)](#permissions)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)](#build-steps)
[![Tests](https://img.shields.io/badge/unit%20tests-195-brightgreen)](#build-steps)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)


Float Launcher gives an Android phone a floating-window style. It has two parts:

1. **App windows.** Open an app in a small, resizable window, or send it to one half of the screen (split screen).
2. **Floating mini tools.** A calculator, notes, a small browser and a timer/stopwatch that float over other apps.

It only uses what a normal app is allowed to do. It does not root the phone, and it does not read what is on other apps' screens.

- Package: `com.arpit.floatlauncher`
- Version: 1.0.1 (versionCode 2)
- Min Android: 8.0 (API 26). Target and compile: Android 14 (API 34).

## Download

Download the latest debug APK: [apk/float-launcher-v1.0.1-debug.apk](https://github.com/raja-lab500/float-launcher/raw/main/apk/float-launcher-v1.0.1-debug.apk). It is a debug build, so to sideload it, allow installs from unknown sources on your phone when Android asks.

Debug APK (v1.0.1): https://drive.google.com/file/d/19lduR-WjQGMWzckMB2MQJ3LQn5IcZTmc/view?usp=drivesdk

You can also build it yourself (see Build steps), or get the APK from the **Build APK** workflow run on the Actions tab. Allow installs from this source on your phone.

## Features

### Apps tab
- Lists the apps you can launch, with a search box. Favourites go to the top.
- **Window** asks Android to open an app in a floating (freeform) window. Its size and place follow your Settings. The app cannot tell whether Android really showed it floating, so the message says so. If the app opens full screen, use the ADB steps in Setup.
- **Split** puts the app into split screen, if the phone's split-screen helper is turned on (see Setup). If Android does not accept the command, the app says to open an app first and then tap Split.
- **Long-press an app's name** to copy an ADB command for that app (see the ADB steps below).

### Tools tab
- Opens up to four floating windows at once (one per tool).
- Each window has a title bar with: **–** (shrink to a small bubble), **□** (fill the screen, press again to go back), and **×** (close).
- Drag the title bar to move. Drag the bottom-right corner to resize. Windows snap to the screen edges (if turned on in Settings).
- **Calculator**: scientific keys, brackets, percent, factorial, square root, trig (degrees or radians), logs, history you can tap to reuse.
- **Notes**: several notes, saved as you type, with a simple checklist (tap a box to tick it).
- **Browser**: a small web window. Only web pages (http and https) load. JavaScript is off until you turn it on. It shows whether the page is secure (https). Local files and other app links are blocked.
- **Timer and stopwatch**: countdown with 1, 5, 10 and 25 minute presets, and a stopwatch with laps. A countdown alert uses a vibration and a notification.

### Setup tab
- A live checklist: draw over other apps, split-screen helper (optional), freeform windows, and notifications (Android 13 and up).
- The freeform row says "Turned on in Developer options" only when both freeform settings are on. If the phone has the feature but a setting is off, it says "To do". If the phone does not say, it says it cannot verify, and you can use the **Test freeform** button, which opens a small test window and reports what Android did with it.
- Buttons open the right settings page. A test button tries split screen once the helper is on.
- An **ADB card** with copy buttons for two one-time commands, and a short explanation of Wireless debugging.
- A help card with tips for Xiaomi, Redmi and POCO phones.

### Settings tab
- Default window size (small, medium, large or custom width and height).
- Where new windows appear (centre, left, right, top, bottom).
- Window transparency (40% to 100% opaque).
- Theme: dark, light, or follow the phone.
- Small vibration on taps, snap to screen edges, and remember window positions.
- About and limits.

## Permissions

| Permission | Why it is needed |
|---|---|
| `SYSTEM_ALERT_WINDOW` (Draw over other apps) | Shows the floating mini tool windows on top of other apps. You turn this on yourself in system settings. |
| `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_SPECIAL_USE` | Keeps the floating windows running while you use other apps. A small notification stays visible while they are open. |
| `POST_NOTIFICATIONS` (Android 13 and up) | Shows the timer-finished alert and the notification for the running floating windows. |
| `INTERNET` | Lets the Browser tool load web pages. Nothing else in the app uses the network. |
| `VIBRATE` | Small tap feedback and the timer alert. You can turn this off in Settings. |

The split-screen helper is an accessibility service. It is optional and is turned on by you in Accessibility settings. It can only trigger the system's split-screen action. It does not read screen content and does not perform gestures.

Float Launcher has no analytics, no ads and no account. The only network traffic is from the Browser tool.

## Freeform setup steps (general Android)

1. Open **Settings > About phone** and tap **Build number** seven times to turn on Developer options.
2. Open **Settings > Developer options**. Turn on **Freeform windows** (it may also be called **Enable freeform windows** or **Freeform window mode**). Also turn on **Force activities to be resizable** (or **Force activities to be resizeable**) and **Enable non-resizable in multi-window**, if you see them.
3. Restart the phone if it asks.
4. Open Float Launcher, go to **Setup**, and check that the freeform row says "Turned on in Developer options".

## ADB steps (one-time, needs a computer)

Some phones turn on the settings above but still open apps full screen. For those phones, a computer can send the settings and the window command over ADB (the Android developer tool). This needs a computer on the same network or a USB cable, and the phone's **Wireless debugging** or **USB debugging** turned on in Developer options.

1. In Setup, tap **Copy: turn on freeform windows** and **Copy: force apps to be resizable**. Paste each one into a terminal on the computer, one at a time, and press Enter.
2. To open one app in a floating window, long-press its name in the Apps tab and tap **Copy ADB freeform command**. Paste it into the terminal on the computer and press Enter.
3. The commands only work while the computer is connected to the phone with ADB.

## MIUI, HyperOS and Redmi / POCO steps

Menu names change between versions. These are the usual names.

1. **Settings > Apps > Manage apps > Float Launcher**.
2. Open **Other permissions** (or **Permissions**). Turn on **Display pop-up windows while running in the background** and **Draw over other apps**, if you see them.
3. Turn on **Show notifications**, and allow **Autostart** if you want the tools to come back after a restart.
4. In **Developer options**, turn on **Freeform windows** as above. Some versions also have a **Floating windows** setting. Turn it on if you see it.
5. Optional: lock Float Launcher in recent apps so the system does not close it.

If a page does not open, search the phone's settings for the name in the Setup tab.

## Build steps

Requirements: JDK 17, Android SDK with platform 34 and build tools, and the Gradle wrapper included in this project.

1. Copy the project folder. Add `local.properties` with `sdk.dir=/path/to/Android/Sdk` (Android Studio does this for you).
2. Run the tests and build the debug APK:

   ```
   ./gradlew testDebugUnitTest assembleDebug
   ```

3. The APK is at `app/build/outputs/apk/debug/app-debug.apk`. Install it on the phone and allow installs from this source.

The core logic has 195 unit tests. They run on the computer, without a phone.

## Limitations

- Freeform windows need phone support and the Developer options settings. Some apps refuse to resize and keep their own size.
- The app cannot see whether a window really floated. It can only ask Android. The Test freeform button is the only check, and it is for the test window only.
- Split screen only works through the helper, and only when the phone allows it.
- Floating tools cannot sit above the system's own screens (lock screen, system dialogs, some full-screen games).
- The floating tools stop when the phone closes the service (for example after a force stop). Open them again from the Tools tab.
- The Browser is basic. It has no tabs, bookmarks, downloads, or logins saved between visits, and it only loads http and https pages.
- Notes are stored on the phone in the app's private storage. They are not encrypted and are not backed up by this app.
- Timer alerts need the notification permission to show a notification. The vibration still works without it.
- Phone makers change these settings often, so some steps may look different on your phone.

## Status

**Untested on a real device.** The logic is covered by unit tests and the APK builds. Nothing has been run on a phone yet: not the freeform windows, not the ADB commands, not split screen, not the floating windows, and not the Browser. Please try each tool on your own phone before relying on it.

## License

MIT. See [LICENSE](LICENSE). See also [CONTRIBUTING](CONTRIBUTING.md), [SECURITY](SECURITY.md) and [CHANGELOG](CHANGELOG.md).
