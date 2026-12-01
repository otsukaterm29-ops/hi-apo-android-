# Hi Apo Android Client — Alpha shell

Original Android WebView client shell for Discord Web with Hi Apo branding.

## Current implementation
- Kotlin Android app, min SDK 26.
- Discord Web login page inside WebView.
- JavaScript + DOM storage + third-party cookies.
- Microphone permission request and WebChrome permission handling.
- Black/white native header and reload/back navigation.
- GitHub Actions workflow builds a debug APK.

## Important status
This is a client shell, **not a finished DSP APK**. The archived browser-extension code uses extension APIs and is not automatically compatible with Android WebView. In particular, this alpha does not claim that Discord's outgoing microphone track is processed or that remote stereo is proven. Do not rely on it for live DSP yet.

## Build
Open this folder in Android Studio (Giraffe or newer), allow Gradle sync, then Build > Build APK(s).

Or push the project to GitHub. The included workflow builds `app-debug.apk` and publishes it as an Actions artifact.
