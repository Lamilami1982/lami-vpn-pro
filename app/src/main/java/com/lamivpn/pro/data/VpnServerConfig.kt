package com.lamivpn.pro.data

import org.json.JSONObject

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
        ),
        VpnServer(
            id = "ma-ssl-1",
            countryCode = "MA",
            countryName = "Morocco",
            city = "SSL + SNI Server 1",
            defaultPingMs = 30,
            isProOnly = false,
            // TODO: Put your real SSL/TLS + SNI server details here
            host = "your-server.com",
            port = 443,
            protocol = VpnProtocol.SSL_SNI,
            username = "your_username",
            password = "your_password",
            sni = "your_sni.com",
            serverName = "your_sni.com",
            payload = "",
            dnsPrimary = "1.1.1.1",
            dnsSecondary = "1.0.0.1"
        )
    )

    fun findById(id: String?): VpnServer =
        servers.firstOrNull { it.id == id } ?: servers.first()

    /**
     * Parses a server configuration JSON object such as:
     * {
     *   "name": "SSL + SNI Server 1",
     *   "country": "MA",
     *   "host": "your-server.com",
     *   "port": 443,
     *   "protocol": "ssl",
     *   "username": "your_username",
     *   "password": "your_password",
     *   "sni": "your_sni.com",
     *   "server_name": "your_sni.com",
     *   "payload": ""
     * }
     */
    fun fromJson(jsonString: String): VpnServer {
        val obj = JSONObject(jsonString)
        val protocolRaw = obj.optString("protocol", "ssl").trim().lowercase()
        val protocol = when (protocolRaw) {
            "ssl", "tls", "ssl_sni", "ssl+sni" -> VpnProtocol.SSL_SNI
            "openvpn_tcp", "tcp" -> VpnProtocol.OPENVPN_TCP
            "openvpn_udp", "udp", "openvpn" -> VpnProtocol.OPENVPN_UDP
            else -> VpnProtocol.WIREGUARD
        }
        val country = obj.optString("country", "MA").uppercase()
        val name = obj.optString("name", "Custom Server")
        val sni = obj.optString("sni", "")
        val serverName = obj.optString("server_name", sni)
        val host = obj.optString("host", "")
        val port = obj.optInt("port", protocol.defaultPort)

        return VpnServer(
            id = "custom-${country.lowercase()}-${host.hashCode().toUInt()}",
            countryCode = country,
            countryName = country,
            city = name,
            defaultPingMs = 35,
            isProOnly = false,
            host = host,
            port = port,
            protocol = protocol,
            username = obj.optString("username", ""),
            password = obj.optString("password", ""),
            sni = sni,
            serverName = serverName,
            payload = obj.optString("payload", "")
        )
    }

    /**
     * Returns true only when [USE_REAL_VPN_SERVERS] is enabled AND placeholder
     * values have been replaced with real server details.
     */
    fun isServerConfigured(server: VpnServer): Boolean {
        if (server.isCustomTweak) {
            return server.host.isNotBlank() && server.port in 1..65535
        }
        if (!USE_REAL_VPN_SERVERS) return false
        return server.host.isNotBlank() &&
            !server.host.equals("your-server.com", ignoreCase = true) &&
            !server.host.contains("YOUR_VPN_SERVER", ignoreCase = true) &&
            !server.host.endsWith(".example.com", ignoreCase = true)
    }
}
