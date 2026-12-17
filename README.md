# ZYRO VPN (Android starter)

Kotlin + Jetpack Compose Android project scaffold with:
- Home / Config / Settings tabs
- Large Start / Stop control and traffic counters UI
- VLESS, VMess, Trojan, Shadowsocks, SOCKS and HTTP config URI intake
- Import from clipboard / text input
- Android `VpnService` permission/service shell
- Hotspot sharing settings UI (proxy ports 8080 / 10000)
- GitHub Actions APK build workflow

## Important implementation status
This repository is a **buildable starter**, not yet a production VPN client.
The app UI, config storage/parser foundation, Android VPN service shell, and CI workflow are included. A real sing-box `libbox` runtime adapter must be connected before Start can establish a VPN tunnel. The full-hotspot mode also needs packet forwarding/NAT support; ordinary Android apps cannot reliably enable system-wide tethering forwarding on every device without root/OEM support. The current settings screen therefore labels both sharing modes and does not claim they are active.

## Build
Open this folder in Android Studio, or push it to GitHub. GitHub Actions runs `assembleDebug` and uploads `app-debug.apk`.

## GitHub
Create an empty repository named `ZYRO-VPN`, upload/push the contents of this folder, then open **Actions** and run the workflow (or push to `main`).

## Core integration
The selected core is sing-box libbox. Current upstream Android library instructions and releases:
- https://github.com/singbox-android/libbox
- https://github.com/singbox-android/libbox/releases

Pin and verify the AAR version/checksum before shipping. Do not use untrusted config links; configs can contain credentials.
