# WiFi Password Manager

An Android application for managing saved WiFi network passwords using privileged system access through [Shizuku](https://shizuku.rikka.app/) or root access.

[![RB Status](https://shields.rbtlog.dev/simple/io.github.wifi_password_manager)](https://shields.rbtlog.dev/io.github.wifi_password_manager)
[![Downloads](https://img.shields.io/github/downloads/Khh-vu/wifi-password-manager/total.svg)](https://github.com/Khh-vu/wifi-password-manager/releases)
[![Repo Size](https://img.shields.io/github/repo-size/Khh-vu/wifi-password-manager)](https://github.com/Khh-vu/wifi-password-manager)
[![License](https://img.shields.io/github/license/Khh-vu/wifi-password-manager)](LICENSE)

## Key Features

- **View Saved Networks**: Display all configured WiFi networks with their passwords
- **Multiple Passwords per SSID**: Save more than one password for the same network name
- **Add Networks Manually**: Add a network by hand, and view each network's details on its own screen
- **Show Connected WiFi**: Display the currently connected WiFi network, highlighted and pinned to the top of the list
- **Last Connected Time**: Record when each network was last connected, optionally in the background
- **Connect/Disconnect/Forget WiFi**: Connect/disconnect/forget WiFi networks directly from the app
- **Search & Copy**: Find networks with real-time search and securely copy passwords
- **Network Notes**: Add custom notes to WiFi networks
- **Multi-Select**: Long-press to forget, export or delete notes for many networks at once
- **EAP & WAPI-PSK Support**: Manage enterprise and WAPI networks. EAP networks can't be shared via QR code and are skipped on import and export
- **Import/Export**: Export/import WiFi configurations as JSON, with optional GZip compression and encryption
- **Forget All Networks**: Remove all saved WiFi networks at once
- **Auto-Persist Ephemeral Networks**: Automatically save temporary WiFi networks to make them permanent
- **Quick Settings Tile**: Toggle auto-persist feature directly from Quick Settings panel
- **External Receiver**: Let automation apps trigger ephemeral network persistence, with an optional auth token

## Screenshots

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="250" alt="List screen" /><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="250" alt="Search screen" /><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="250" alt="Settings screen" />

## Requirements

- **Android 10 (API 29) or higher**
- [Shizuku](https://shizuku.rikka.app/) or root access

> [!IMPORTANT]
> For Android 10 specifically, Shizuku running as shell (uid 2000) is not supported because it lacks permissions.  
> Only root access or Shizuku running as root (uid 0) or system (uid 1000) is supported.

## Optional Permissions

- **ACCESS_WIFI_STATE**: Access information about WiFi networks
- **ACCESS_FINE_LOCATION**: Required by Android for certain WiFi information
- **ACCESS_COARSE_LOCATION**: Required by Android alongside fine location
- **ACCESS_BACKGROUND_LOCATION**: Lets the app read the connected WiFi while it is closed

> [!NOTE]
> These permissions are only needed when the app does not have Shizuku or root access: location for the **Show Connected WiFi** feature, and background location for **Record last connected in background**.  
> With Shizuku or root access, both features work without any permissions.

## Installation

[<img src="https://f-droid.org/badge/get-it-on.png" alt="Get it on F-Droid" height="80">](https://f-droid.org/packages/io.github.wifi_password_manager)
[<img src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png" alt="Get it on IzzyOnDroid" height="80">](https://apt.izzysoft.de/packages/io.github.wifi_password_manager)
[<img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="80">](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/Khh-vu/wifi-password-manager)
[<img src=".github/assets/github_badge.png" alt="Get it on GitHub" height="80">](https://github.com/Khh-vu/wifi-password-manager/releases)

## Security & Privacy

- **App Lock**: Protect access with biometric authentication or device credentials
- **Secure Screen**: Prevents screenshots and screen recording when enabled
- **Local Storage**: All data remains on your device
- **No Network Access**: App doesn't connect to the internet
- **Sensitive Data Protection**: Clipboard operations marked as sensitive

## Verification

To verify the authenticity of downloaded APK files, you can check the SHA-256 certificate fingerprint using [apksigner](https://developer.android.com/tools/apksigner#usage-verify):

```
34:FF:A2:EE:65:8F:E0:36:B6:C5:D2:92:AE:B2:51:45:DE:69:57:ED:52:ED:D9:9F:4B:EB:8D:6B:36:31:C1:FF
```

## Disclaimer

- This app is designed for AOSP-based ROMs. Custom ROMs or operating systems with heavily modified Android frameworks may not be fully supported or compatible.
- Use at your own risk. I'm not responsible for any misuse or damage caused by this application.
