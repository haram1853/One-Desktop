# One Desktop

Android desktop-style workspace prototype for landscape phones and tablets.

## Features
- Forced landscape orientation.
- Desktop shortcuts and Start menu.
- App-level floating windows with drag, minimize, maximize and close controls.
- Taskbar buttons restore minimized windows.
- Android installed-app launcher.
- System document picker.

## Build APK
Push to GitHub and open **Actions → Build One Desktop APK**. The workflow builds a debug APK and uploads it as an artifact named `OneDesktop-debug-apk`.

## Important Android limitations
This is an app-level desktop workspace, not a system-level Samsung DeX replacement. Third-party Android apps launch through Android and may appear outside this workspace. External monitor output depends on hardware and Android firmware support. The current prototype does not embed arbitrary third-party apps inside its own windows.
