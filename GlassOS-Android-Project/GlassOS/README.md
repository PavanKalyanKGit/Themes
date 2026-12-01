# GLASS OS – Advanced Android Personalization App (Realme concept)
Kotlin + Jetpack Compose launcher / customization app. Package `com.movora.glassos`.

## Build the APK with GitHub Actions
1. Push this folder as the repo root (if it lives in a subfolder, add `working-directory: <folder>` to the build step).
2. Open **Actions → Android Build → Run workflow**.
3. Download the `GlassOS-debug-apk` artifact, unzip, install the APK.

## Features
- Real launcher (can be set as default Home app), app drawer, glass dock
- Notification panel with live notifications (Notification Access) and working brightness/volume
- 5 control-center styles, 12 glass themes, 4 status-bar styles, 3 lock layouts
- Studio: transparency, blur, tint, border, corner radius, saved with DataStore
- Quick Settings tile, widgets (battery, system info, media keys, calendar, shortcuts)

## Permissions to grant
Notification access (live notifications) and Modify system settings (brightness/rotation).

## Roadmap
Weather API widget, real backdrop blur (RenderEffect), icon packs, font picker, lock-screen service.
