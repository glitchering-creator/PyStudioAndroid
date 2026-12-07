# PyStudio Android

A small Android Python editor and runner. CPython is embedded in the APK through
Chaquopy, so scripts run locally and do not require an internet connection after
installation.

## Features
- Python 3 script execution on-device
- stdout/stderr and traceback display
- Open and save Python files using Android's document picker
- Runs scripts on a background thread
- No network permission requested

## Build the APK
1. Install Android Studio and Android SDK API 35.
2. Open this folder in Android Studio.
3. Allow Gradle to sync and download the Android Gradle Plugin and Chaquopy.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. Find the debug APK at `app/build/outputs/apk/debug/app-debug.apk`.

A command-line build can also be run with `gradle assembleDebug`.

## Runtime notes
This is a simple script runner, not a hardened sandbox. Executed Python has
the permissions of the app process. Do not run untrusted scripts. This initial
version captures printed output and tracebacks; interactive input() and
long-running task cancellation are not implemented.
