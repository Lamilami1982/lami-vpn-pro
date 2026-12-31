package com.lamivpn.pro.data

enum class ConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED
}

enum class VpnProtocol(val displayName: String, val defaultPort: Int, val description: String) {
    WIREGUARD(
        displayName = "WireGuard",
        defaultPort = 51820,
        description = "Fastest modern encrypted tunnel"
    ),
    OPENVPN_UDP(
        displayName = "OpenVPN (UDP)",
        defaultPort = 1194,
        description = "Low latency streaming & gaming"
    ),
    OPENVPN_TCP(
        displayName = "OpenVPN (TCP)",
        defaultPort = 443,
        description = "Best for restrictive networks"
    ),
    SSL_SNI(
        displayName = "SSL / TLS + SNI",
        defaultPort = 443,
        description = "Encrypted TLS tunnel with custom SNI & payload"
    )
}

enum class DnsPreset(val displayName: String, val primary: String, val secondary: String) {
    CLOUDFLARE("Cloudflare", "1.1.1.1", "1.0.0.1"),
    GOOGLE("Google DNS", "8.8.8.8", "8.8.4.4"),
    QUAD9("Quad9", "9.9.9.9", "149.112.112.112")
}

enum class SubscriptionPlan {
    FREE,
    PRO
}

/**
 * Represents a VPN server endpoint shown in the app and passed to [com.lamivpn.pro.vpn.LamiVpnService].
 * Fill in your real credentials in [VpnServerConfig].
 */
data class VpnServer(
    val id: String,
    val countryCode: String,
    val countryName: String,
    val city: String,
    val defaultPingMs: Int,
    val isProOnly: Boolean,
    val host: String,
    val port: Int,
    val protocol: VpnProtocol,
    val serverPublicKey: String = "",
    val clientPrivateKey: String = "",
    val preSharedKey: String = "",
    val username: String = "",
    val password: String = "",
    val sni: String = "",
    val serverName: String = "",
    val payload: String = "",
    val clientAddress: String = "10.8.0.2/32",
    val allowedIps: String = "0.0.0.0/0",
    val dnsPrimary: String = "1.1.1.1",
    val dnsSecondary: String = "1.0.0.1",
    val mtu: Int = 1420,
    val isCustomTweak: Boolean = false,
    val tweakMode: TweakMode? = null,
    val tweakMessageHtml: String = ""
)

data class VpnStats(
    val downloadBytesPerSec: Long = 0L,
    val uploadBytesPerSec: Long = 0L,
    val totalDownloadBytes: Long = 0L,
    val totalUploadBytes: Long = 0L,
    val connectedSeconds: Long = 0L,
    val isDemoMode: Boolean = true
)

data class VpnSettings(
    val protocol: VpnProtocol = VpnProtocol.WIREGUARD,
    val dnsPreset: DnsPreset = DnsPreset.CLOUDFLARE,
    val autoConnect: Boolean = false,
    val killSwitch: Boolean = true,
    val splitTunneling: Boolean = false,
    val ipv6Protection: Boolean = true,
    val showNotifications: Boolean = true,
    val hapticFeedback: Boolean = true
)

data class ServerPingState(
    val pingMs: Int,
    val isMeasuring: Boolean = false
)
