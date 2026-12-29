package com.lamivpn.pro.data

/**
 * ============================================================================
 *  *** IMPORTANT: PUT YOUR OWN VPN SERVER CONFIGURATION HERE ***
 * ============================================================================
 *
 * How to connect LAMI VPN PRO to your own VPN servers:
 *
 * 1. Set [USE_REAL_VPN_SERVERS] = true
 * 2. Replace every `host`, `port`, and key/credential placeholder below with
 *    your real WireGuard / OpenVPN / custom tunnel server details.
 * 3. Implement your chosen protocol engine inside:
 *      app/src/main/java/com/lamivpn/pro/vpn/LamiVpnService.kt
 *      -> `startRealEncryptedTunnel(...)`
 *
 * While [USE_REAL_VPN_SERVERS] is `false`, the app runs in safe local Demo
 * Tunnel Mode using Android's real VpnService (permission prompt, foreground
 * notification, system VPN icon, and local interface) WITHOUT routing your
 * device's real internet traffic through an unconfigured server.
 *
 * Security tip: Never hardcode production private keys in a public Git repo.
 * Fetch per-user WireGuard/OpenVPN configs from your authenticated backend API.
 * ============================================================================
 */
object VpnServerConfig {

    // TODO: Change this to `true` once you add your real server IPs, keys, and
    //       implement `startRealEncryptedTunnel(...)` in LamiVpnService.kt.
    const val USE_REAL_VPN_SERVERS: Boolean = false

    // TODO: Optional — if you fetch server configs from your own API backend,
    //       put your HTTPS base URL here and load them dynamically.
    const val CONFIG_API_BASE_URL: String = "https://api.YOUR_DOMAIN_HERE.com/v1/vpn/"

    // TODO: Replace each server's `host`, `port`, and credentials with your own!
    val servers: List<VpnServer> = listOf(
        VpnServer(
            id = "ma-cas",
            countryCode = "MA",
            countryName = "Morocco",
            city = "Casablanca",
            defaultPingMs = 24,
            isProOnly = false,
            // TODO: Put your Morocco VPN server IP or domain
            host = "ma.YOUR_VPN_SERVER.example.com",
            port = 51820,
            protocol = VpnProtocol.WIREGUARD,
            serverPublicKey = "REPLACE_WITH_MOROCCO_SERVER_PUBLIC_KEY",
            clientPrivateKey = "REPLACE_WITH_CLIENT_PRIVATE_KEY",
            preSharedKey = "OPTIONAL_PRESHARED_KEY",
            clientAddress = "10.8.0.2/32",
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "1.0.0.1"
        ),
        VpnServer(
            id = "fr-par",
            countryCode = "FR",
            countryName = "France",
            city = "Paris",
            defaultPingMs = 42,
            isProOnly = false,
            // TODO: Put your France VPN server IP or domain
            host = "fr.YOUR_VPN_SERVER.example.com",
            port = 51820,
            protocol = VpnProtocol.WIREGUARD,
            serverPublicKey = "REPLACE_WITH_FRANCE_SERVER_PUBLIC_KEY",
            clientPrivateKey = "REPLACE_WITH_CLIENT_PRIVATE_KEY",
            preSharedKey = "OPTIONAL_PRESHARED_KEY",
            clientAddress = "10.8.1.2/32",
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "1.0.0.1"
        ),
        VpnServer(
            id = "de-fra",
            countryCode = "DE",
            countryName = "Germany",
            city = "Frankfurt",
            defaultPingMs = 48,
            isProOnly = false,
            // TODO: Put your Germany VPN server IP or domain
            host = "de.YOUR_VPN_SERVER.example.com",
            port = 51820,
            protocol = VpnProtocol.WIREGUARD,
            serverPublicKey = "REPLACE_WITH_GERMANY_SERVER_PUBLIC_KEY",
            clientPrivateKey = "REPLACE_WITH_CLIENT_PRIVATE_KEY",
            preSharedKey = "OPTIONAL_PRESHARED_KEY",
            clientAddress = "10.8.2.2/32",
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "1.0.0.1"
        ),
        VpnServer(
            id = "nl-ams",
            countryCode = "NL",
            countryName = "Netherlands",
            city = "Amsterdam",
            defaultPingMs = 53,
            isProOnly = true,
            // TODO: Put your Netherlands VPN server IP or domain
            host = "nl.YOUR_VPN_SERVER.example.com",
            port = 51820,
            protocol = VpnProtocol.WIREGUARD,
            serverPublicKey = "REPLACE_WITH_NETHERLANDS_SERVER_PUBLIC_KEY",
            clientPrivateKey = "REPLACE_WITH_CLIENT_PRIVATE_KEY",
            preSharedKey = "OPTIONAL_PRESHARED_KEY",
            clientAddress = "10.8.3.2/32",
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "1.0.0.1"
        ),
        VpnServer(
            id = "us-nyc",
            countryCode = "US",
            countryName = "United States",
            city = "New York",
            defaultPingMs = 112,
            isProOnly = true,
            // TODO: Put your United States VPN server IP or domain
            host = "us.YOUR_VPN_SERVER.example.com",
            port = 51820,
            protocol = VpnProtocol.WIREGUARD,
            serverPublicKey = "REPLACE_WITH_USA_SERVER_PUBLIC_KEY",
            clientPrivateKey = "REPLACE_WITH_CLIENT_PRIVATE_KEY",
            preSharedKey = "OPTIONAL_PRESHARED_KEY",
            clientAddress = "10.8.4.2/32",
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "1.0.0.1"
        ),
        VpnServer(
            id = "uk-lon",
            countryCode = "GB",
            countryName = "United Kingdom",
            city = "London",
            defaultPingMs = 59,
            isProOnly = true,
            // TODO: Put your United Kingdom VPN server IP or domain
            host = "uk.YOUR_VPN_SERVER.example.com",
            port = 51820,
            protocol = VpnProtocol.WIREGUARD,
            serverPublicKey = "REPLACE_WITH_UK_SERVER_PUBLIC_KEY",
            clientPrivateKey = "REPLACE_WITH_CLIENT_PRIVATE_KEY",
            preSharedKey = "OPTIONAL_PRESHARED_KEY",
            clientAddress = "10.8.5.2/32",
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "1.0.0.1"
        )
    )

    fun findById(id: String?): VpnServer =
        servers.firstOrNull { it.id == id } ?: servers.first()

    /**
     * Returns true only when [USE_REAL_VPN_SERVERS] is enabled AND placeholder
     * values have been replaced with real server details.
     */
    fun isServerConfigured(server: VpnServer): Boolean {
        if (!USE_REAL_VPN_SERVERS) return false
        return server.host.isNotBlank() &&
            !server.host.contains("YOUR_VPN_SERVER", ignoreCase = true) &&
            !server.host.endsWith(".example.com", ignoreCase = true)
    }
}
