# LAMI VPN PRO (Android • Kotlin & Jetpack Compose)

A complete, buildable Android VPN application built with **Kotlin**, **Jetpack Compose**, **Material 3**, and Android's official **`VpnService`**.

## Key Features
- **Modern Dark Blue & Purple Gradient UI** with metallic gold accents and glassmorphic cards.
- **Custom Logo & Adaptive App Icon**: A golden key opening a door lock, revealing **YouTube**, **TikTok**, and **Google** icons inside the opened door.
- **Animated Splash Screen**: Displays the opened-door logo and `LAMI VPN PRO` title with loading progress.
- **Main Screen**:
  - 3D swinging door animation: closed & locked when disconnected, key inserts & turns while connecting, swings open to reveal YouTube, TikTok, and Google icons when connected.
  - Big round central **Connect** button with a golden key icon and animated state rings.
  - Connection status indicator (`Disconnected` / `Connecting…` / `Connected`).
  - Live **Download speed**, **Upload speed**, and **Connected time counter**.
  - Country server list with vector flags & ping measurements: **Morocco**, **France**, **Germany**, **Netherlands**, **United States**, and **United Kingdom**.
- **Settings Screen**: VPN protocol selector (WireGuard / OpenVPN UDP / OpenVPN TCP), DNS resolver (Cloudflare / Google DNS / Quad9), Auto-Connect, Kill Switch, Split Tunneling, IPv6 protection, Notifications, and Haptic feedback.
- **Premium Screen**: Free vs. Pro plan comparison with Monthly/Yearly toggle and unlockable preview.
- **Real Android `VpnService`**: Permission consent dialog (`VpnService.prepare`), foreground service with live speed notification & Disconnect action, TUN interface builder (`VpnService.Builder`), and live `TrafficStats` monitoring.

---

## Where to Put Your Own VPN Server Configuration

All placeholder endpoints and credentials are clearly marked with `TODO` comments:

1. **Server Hosts, Ports, Keys & DNS**  
   Open [`app/src/main/java/com/lamivpn/pro/data/VpnServerConfig.kt`](app/src/main/java/com/lamivpn/pro/data/VpnServerConfig.kt):
   - Replace every `host`, `port`, `serverPublicKey`, `clientPrivateKey`, and `preSharedKey` with your real VPN server details.
   - Change `USE_REAL_VPN_SERVERS` from `false` to `true`.

2. **Tunnel Protocol Engine**  
   Open [`app/src/main/java/com/lamivpn/pro/vpn/LamiVpnService.kt`](app/src/main/java/com/lamivpn/pro/vpn/LamiVpnService.kt):
   - Implement your chosen tunnel engine (WireGuard `GoBackend`, OpenVPN, Xray/VLESS, or custom encrypted UDP/TLS forwarder) inside `startRealEncryptedTunnel(tunFd, server)`.
   - Remember to call `protect(socket)` on outbound tunnel sockets to avoid routing loops.

3. **Protocol SDK Dependency**  
   Open [`app/build.gradle.kts`](app/build.gradle.kts) and add your protocol SDK (example comment included for WireGuard).

4. **Google Play Billing (Optional)**  
   Open [`app/src/main/java/com/lamivpn/pro/viewmodel/VpnViewModel.kt`](app/src/main/java/com/lamivpn/pro/viewmodel/VpnViewModel.kt) (`activatePlan`) and [`PremiumScreen.kt`](app/src/main/java/com/lamivpn/pro/ui/screens/PremiumScreen.kt) to wire your Play Console subscription IDs.

> **Demo Tunnel Mode:** By default (`USE_REAL_VPN_SERVERS = false`), the app establishes a real local Android `VpnService` interface routing only the safe RFC-2544 range (`198.18.0.0/15`). This lets you test the Android VPN permission dialog, system VPN key icon, foreground notification, animations, timer, and speed display immediately **without disconnecting your device from the internet**.

---

## Building the APK

### Option 1: Android Studio
1. Open the `LamiVpnPro` folder in Android Studio (Koala or newer).
2. Let Gradle sync.
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

### Option 2: Command Line
```bash
gradle assembleDebug
```
Or, once the wrapper is generated:
```bash
./gradlew assembleDebug
```
The built APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`
