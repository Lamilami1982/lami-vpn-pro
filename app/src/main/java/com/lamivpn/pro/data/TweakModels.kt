package com.lamivpn.pro.data

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.provider.Settings
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class TweakMode(
    val displayName: String,
    val defaultPort: Int,
    val description: String
) {
    SSL(
        displayName = "SSL",
        defaultPort = 443,
        description = "SSL/TLS encrypted tunnel with SNI"
    ),
    SSL_DIRECT(
        displayName = "SSL Direct",
        defaultPort = 443,
        description = "Direct TLS handshake with custom SNI"
    ),
    HTTP(
        displayName = "HTTP",
        defaultPort = 80,
        description = "HTTP header / CONNECT tunnel"
    ),
    WEBSOCKET(
        displayName = "WebSocket",
        defaultPort = 80,
        description = "WebSocket Upgrade tunnel"
    );

    companion object {
        fun fromName(name: String?): TweakMode {
            return entries.firstOrNull {
                it.name.equals(name, ignoreCase = true) ||
                    it.displayName.equals(name, ignoreCase = true)
            } ?: SSL
        }
    }
}

data class VpnTweak(
    val id: String = "tweak-${UUID.randomUUID()}",
    val name: String,
    val messageHtml: String = "",
    val mode: TweakMode = TweakMode.SSL,
    val sniHost: String = "",
    val sshServer: String = "",
    val sshPort: Int = 443,
    val username: String = "",
    val password: String = "",
    val expirationEnabled: Boolean = false,
    val expirationDate: String = "",
    val hwidLockEnabled: Boolean = false,
    val lockedHwid: String = "",
    val passwordLockEnabled: Boolean = false,
    val lockPassword: String = "",
    val mobileDataOnly: Boolean = false,
    val blockRootedDevices: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Extracts a clean hostname from user input like `http://www.instagram.com/path`
     * or `www.instagram.com:443`.
     */
    fun normalizedSniHost(): String {
        return normalizeHost(sniHost).ifBlank { normalizeHost(sshServer) }
    }

    fun toVpnServer(): VpnServer {
        val cleanHost = normalizeHost(sshServer)
        val cleanSni = normalizedSniHost()
        return VpnServer(
            id = id,
            countryCode = "MA",
            countryName = mode.displayName,
            city = name,
            defaultPingMs = 35,
            isProOnly = false,
            host = cleanHost,
            port = sshPort.coerceIn(1, 65535),
            protocol = VpnProtocol.SSL_SNI,
            username = username,
            password = password,
            sni = cleanSni,
            serverName = cleanSni,
            payload = messageHtml,
            isCustomTweak = true,
            tweakMode = mode,
            tweakMessageHtml = messageHtml
        )
    }

    companion object {
        fun normalizeHost(raw: String): String {
            var host = raw.trim()
            if (host.startsWith("https://", ignoreCase = true)) {
                host = host.substring(8)
            } else if (host.startsWith("http://", ignoreCase = true)) {
                host = host.substring(7)
            }
            host = host.substringBefore("/").substringBefore("?").substringBefore("#").trim()
            // Remove port suffix if user accidentally appended :443 to a domain/IPv4
            if (host.count { it == ':' } == 1) {
                host = host.substringBefore(":").trim()
            }
            return host
        }
    }
}

object TweakSecurityHelper {

    @SuppressLint("HardwareIds")
    fun getDeviceHwid(context: Context): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ) ?: "unknown-device"
        val raw = "${Build.MANUFACTURER}-${Build.MODEL}-$androidId"
        return try {
            val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
            digest.take(8).joinToString("") { "%02X".format(it) }
        } catch (_: Exception) {
            raw.hashCode().toUInt().toString(16).uppercase(Locale.US)
        }
    }

    fun isDeviceRooted(): Boolean {
        val buildTags = Build.TAGS
        if (buildTags != null && buildTags.contains("test-keys")) {
            return true
        }
        val suPaths = listOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su"
        )
        return suPaths.any { path ->
            runCatching { File(path).exists() }.getOrDefault(false)
        }
    }

    fun isOnMobileData(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) &&
            !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun isExpired(expirationDate: String): Boolean {
        if (expirationDate.isBlank()) return false
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val exp = sdf.parse(expirationDate.trim()) ?: return false
            val todayStr = sdf.format(Date())
            val today = sdf.parse(todayStr) ?: return false
            today.after(exp)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Validates all Extras constraints before connecting a tweak.
     * Returns an error message if blocked, or null if allowed to connect.
     */
    fun validateForConnection(context: Context, tweak: VpnTweak): String? {
        if (tweak.sshServer.isBlank()) {
            return "SSH Server is required for \"${tweak.name}\"."
        }
        if (tweak.sshPort !in 1..65535) {
            return "SSH Port must be between 1 and 65535."
        }
        if (tweak.expirationEnabled && isExpired(tweak.expirationDate)) {
            return "Tweak \"${tweak.name}\" expired on ${tweak.expirationDate}."
        }
        if (tweak.hwidLockEnabled && tweak.lockedHwid.isNotBlank()) {
            val currentHwid = getDeviceHwid(context)
            if (!currentHwid.equals(tweak.lockedHwid, ignoreCase = true)) {
                return "HWID Lock mismatch. This tweak is locked to another device."
            }
        }
        if (tweak.blockRootedDevices && isDeviceRooted()) {
            return "Connection blocked: rooted device detected."
        }
        if (tweak.mobileDataOnly && !isOnMobileData(context)) {
            return "This tweak requires Mobile Data Only. Turn off Wi-Fi and try again."
        }
        return null
    }
}
