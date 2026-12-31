package com.lamivpn.pro.vpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.TrafficStats
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.app.NotificationCompat
import com.lamivpn.pro.MainActivity
import com.lamivpn.pro.R
import com.lamivpn.pro.data.ConnectionState
import com.lamivpn.pro.data.SettingsRepository
import com.lamivpn.pro.data.TweakRepository
import com.lamivpn.pro.data.TweakSecurityHelper
import com.lamivpn.pro.data.VpnProtocol
import com.lamivpn.pro.data.VpnServer
import com.lamivpn.pro.data.VpnServerConfig
import com.lamivpn.pro.data.VpnStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * Real Android [VpnService] powering LAMI VPN PRO.
 *
 * Manages:
 * - Foreground service lifecycle + persistent notification with Disconnect action
 * - System TUN interface via [VpnService.Builder]
 * - Connected time counter & live download/upload speed monitoring
 * - Clean handoff point [startRealEncryptedTunnel] for your own VPN server engine
 */
class LamiVpnService : VpnService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var vpnInterface: ParcelFileDescriptor? = null
    private var tunnelJob: Job? = null
    private var monitorJob: Job? = null
    private var currentServer: VpnServer = VpnServerConfig.servers.first()
    private val sslSniTunnel = SslSniTunnel()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_DISCONNECT -> {
                disconnectVpn()
                return START_NOT_STICKY
            }

            ACTION_CONNECT -> {
                val serverId = intent.getStringExtra(EXTRA_SERVER_ID)
                val savedTweak = TweakRepository(applicationContext).findById(serverId)
                if (savedTweak != null) {
                    val validationError = TweakSecurityHelper.validateForConnection(
                        applicationContext,
                        savedTweak
                    )
                    if (validationError != null) {
                        VpnStateManager.updateActiveServer(savedTweak.toVpnServer())
                        VpnStateManager.updateStatusMessage(validationError)
                        VpnStateManager.updateState(ConnectionState.DISCONNECTED)
                        stopSelf()
                        return START_NOT_STICKY
                    }
                    currentServer = savedTweak.toVpnServer()
                } else {
                    currentServer = VpnServerConfig.findById(serverId)
                }
                connectVpn(currentServer)
                return START_STICKY
            }

            else -> return START_NOT_STICKY
        }
    }

    private fun connectVpn(server: VpnServer) {
        // Guard against duplicate start calls while already connecting/connected
        tunnelJob?.cancel()
        monitorJob?.cancel()

        val isRealConfig = server.isCustomTweak || VpnServerConfig.isServerConfigured(server)
        val displayTitle = if (server.isCustomTweak) {
            "${server.city} (${server.tweakMode?.displayName ?: "SSL"})"
        } else {
            server.countryName
        }

        VpnStateManager.updateActiveServer(server)
        VpnStateManager.updateState(ConnectionState.CONNECTING)
        VpnStateManager.resetStats(isDemoMode = !isRealConfig)
        VpnStateManager.updateStatusMessage(
            when {
                server.isCustomTweak ->
                    "Connecting to ${server.host}:${server.port} • SNI: ${server.sni.ifBlank { server.host }}"
                isRealConfig -> "Establishing encrypted tunnel to ${server.city}..."
                else -> "Preparing local demo tunnel (${server.city})..."
            }
        )

        startForegroundCompat(
            buildNotification(
                title = "Connecting to $displayTitle…",
                text = when {
                    server.isCustomTweak ->
                        "${server.tweakMode?.displayName ?: "SSL"} • ${server.host}:${server.port}"
                    isRealConfig -> "Securing connection via ${server.protocol.displayName}"
                    else -> "Demo VPN mode — add server config in VpnServerConfig.kt"
                },
                isConnected = false
            )
        )

        tunnelJob = serviceScope.launch {
            try {
                val settings = SettingsRepository(applicationContext).getSettings()

                // Close any previous descriptor before rebuilding
                closeVpnInterface()

                // Brief handshake delay so the Connecting animation is smooth and clear
                delay(1200)

                val builder = Builder()
                    .setSession("LAMI VPN PRO - $displayTitle")
                    .setMtu(server.mtu)
                    .addAddress(server.clientAddress.substringBefore("/"), 24)
                    .addDnsServer(settings.dnsPreset.primary)
                    .addDnsServer(settings.dnsPreset.secondary)

                if (isRealConfig) {
                    // =================================================================
                    // PRODUCTION MODE: Route all device traffic through your VPN server
                    // =================================================================
                    builder.addRoute("0.0.0.0", 0)
                    if (settings.ipv6Protection) {
                        runCatching { builder.addRoute("::", 0) }
                    }
                    // Prevent VPN routing loops by excluding this app from the tunnel
                    runCatching { builder.addDisallowedApplication(packageName) }

                    if (settings.splitTunneling) {
                        // TODO: Add user-selected excluded app package names here:
                        // builder.addDisallowedApplication("com.example.localapp")
                    }
                } else {
                    // =================================================================
                    // DEMO TUNNEL MODE (default before you add your real server config):
                    // Establishes a real Android VpnService TUN interface and shows the
                    // system VPN key icon, while routing only the private RFC-2544
                    // benchmark range so your phone keeps full internet connectivity.
                    // =================================================================
                    builder.addRoute("198.18.0.0", 15)
                }

                // Launch MainActivity when user taps the system VPN dialog
                val configureIntent = PendingIntent.getActivity(
                    this@LamiVpnService,
                    100,
                    Intent(this@LamiVpnService, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.setConfigureIntent(configureIntent)

                val tunFd = builder.establish()
                if (tunFd == null) {
                    throw IOException("VPN permission denied or interface unavailable.")
                }
                vpnInterface = tunFd

                if (isRealConfig) {
                    startRealEncryptedTunnel(tunFd, server)
                }

                VpnStateManager.updateState(ConnectionState.CONNECTED)
                VpnStateManager.updateStatusMessage(
                    when {
                        server.isCustomTweak ->
                            "Connected • ${server.city} (${server.tweakMode?.displayName ?: "SSL"}) • SNI: ${server.sni.ifBlank { server.host }}"
                        isRealConfig -> "Protected • ${server.city}, ${server.countryName}"
                        else -> "Demo Tunnel Active • Set your server in VpnServerConfig.kt"
                    }
                )

                updateNotification(
                    buildNotification(
                        title = "Connected • $displayTitle",
                        text = when {
                            server.isCustomTweak ->
                                "${server.host}:${server.port} • SNI: ${server.sni.ifBlank { server.host }}"
                            isRealConfig -> "${server.city} • Encrypted via ${server.protocol.displayName}"
                            else -> "${server.city} • Demo Tunnel Active"
                        },
                        isConnected = true
                    )
                )

                startTrafficAndTimerMonitor(isDemoMode = !isRealConfig)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to establish VPN tunnel", e)
                VpnStateManager.updateStatusMessage(e.message ?: "Connection failed")
                disconnectVpn(clearStatus = false)
            }
        }
    }

    /**
     * =========================================================================
     *  *** TODO: PLUG IN YOUR REAL VPN TUNNEL ENGINE HERE ***
     * =========================================================================
     *
     * When `VpnServerConfig.USE_REAL_VPN_SERVERS = true`, this method receives
     * the established TUN [ParcelFileDescriptor] and the selected [VpnServer].
     *
     * Important: Always call `protect(socket)` on every outbound UDP/TCP socket
     * connecting to `server.host:server.port` so Android does NOT route the
     * VPN's own encrypted packets back inside the TUN interface.
     *
     * Example options:
     *  - WireGuard: use `com.wireguard.android.backend.GoBackend` with
     *    `server.serverPublicKey`, `server.clientPrivateKey`, `server.host`,
     *    `server.port`, and `server.allowedIps`.
     *  - OpenVPN: run OpenVPN native binary/library with your `.ovpn` config
     *    and protect its management socket.
     *  - Custom UDP/TLS Tunnel: read IP packets from `FileInputStream(tunFd.fileDescriptor)`,
     *    encrypt them, send over a `protect()`ed `DatagramChannel`/`Socket`, and
     *    write decrypted replies to `FileOutputStream(tunFd.fileDescriptor)`.
     */
    private suspend fun startRealEncryptedTunnel(
        tunFd: ParcelFileDescriptor,
        server: VpnServer
    ) {
        Log.i(
            TAG,
            "startRealEncryptedTunnel called for ${server.host}:${server.port} " +
                "(${server.protocol.displayName}), fd=${tunFd.fd}"
        )
        when (server.protocol) {
            VpnProtocol.SSL_SNI -> {
                sslSniTunnel.connect(server, tunFd) { socket -> protect(socket) }
            }
            else -> {
                // TODO: Implement WireGuard / OpenVPN packet forwarding here.
            }
        }
    }

    private fun startTrafficAndTimerMonitor(isDemoMode: Boolean) {
        monitorJob?.cancel()
        monitorJob = serviceScope.launch {
            val startTimeMs = System.currentTimeMillis()
            var prevRx = TrafficStats.getTotalRxBytes().takeIf { it >= 0L } ?: 0L
            var prevTx = TrafficStats.getTotalTxBytes().takeIf { it >= 0L } ?: 0L
            var totalRx = 0L
            var totalTx = 0L

            while (isActive && VpnStateManager.connectionState.value == ConnectionState.CONNECTED) {
                delay(1000)
                val nowRx = TrafficStats.getTotalRxBytes().takeIf { it >= 0L } ?: prevRx
                val nowTx = TrafficStats.getTotalTxBytes().takeIf { it >= 0L } ?: prevTx

                val rxDelta = (nowRx - prevRx).coerceAtLeast(0L)
                val txDelta = (nowTx - prevTx).coerceAtLeast(0L)
                prevRx = nowRx
                prevTx = nowTx

                totalRx += rxDelta
                totalTx += txDelta
                val elapsedSeconds = ((System.currentTimeMillis() - startTimeMs) / 1000L)
                    .coerceAtLeast(0L)

                VpnStateManager.updateStats(
                    VpnStats(
                        downloadBytesPerSec = rxDelta,
                        uploadBytesPerSec = txDelta,
                        totalDownloadBytes = totalRx,
                        totalUploadBytes = totalTx,
                        connectedSeconds = elapsedSeconds,
                        isDemoMode = isDemoMode
                    )
                )

                val formattedTime = formatDuration(elapsedSeconds)
                val downText = formatSpeedCompact(rxDelta)
                val upText = formatSpeedCompact(txDelta)
                val notifTitle = if (currentServer.isCustomTweak) {
                    "Connected • ${currentServer.city} ($formattedTime)"
                } else {
                    "Connected • ${currentServer.countryName} ($formattedTime)"
                }
                updateNotification(
                    buildNotification(
                        title = notifTitle,
                        text = "↓ $downText   ↑ $upText",
                        isConnected = true
                    )
                )
            }
        }
    }

    private fun disconnectVpn(clearStatus: Boolean = true) {
        tunnelJob?.cancel()
        monitorJob?.cancel()
        closeVpnInterface()
        VpnStateManager.updateState(ConnectionState.DISCONNECTED)
        VpnStateManager.resetStats(
            isDemoMode = !currentServer.isCustomTweak && !VpnServerConfig.USE_REAL_VPN_SERVERS
        )
        if (clearStatus) {
            VpnStateManager.updateStatusMessage(null)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun closeVpnInterface() {
        sslSniTunnel.close()
        try {
            vpnInterface?.close()
        } catch (e: IOException) {
            Log.w(TAG, "Error closing VPN interface", e)
        } finally {
            vpnInterface = null
        }
    }

    override fun onRevoke() {
        Log.i(TAG, "VPN permission revoked by system")
        disconnectVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        tunnelJob?.cancel()
        monitorJob?.cancel()
        closeVpnInterface()
        serviceScope.cancel()
        if (VpnStateManager.connectionState.value != ConnectionState.DISCONNECTED) {
            VpnStateManager.updateState(ConnectionState.DISCONNECTED)
        }
        super.onDestroy()
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(notification: Notification) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun buildNotification(
        title: String,
        text: String,
        isConnected: Boolean
    ): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val disconnectIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, LamiVpnService::class.java).apply {
                action = ACTION_DISCONNECT
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_vpn_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                0,
                if (isConnected) "Disconnect" else "Cancel",
                disconnectIntent
            )
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.vpn_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.vpn_channel_desc)
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun formatDuration(totalSeconds: Long): String {
        val hrs = totalSeconds / 3600
        val mins = (totalSeconds % 3600) / 60
        val secs = totalSeconds % 60
        return String.format("%02d:%02d:%02d", hrs, mins, secs)
    }

    private fun formatSpeedCompact(bytesPerSec: Long): String {
        return when {
            bytesPerSec >= 1_000_000L -> String.format("%.1f MB/s", bytesPerSec / 1_000_000.0)
            bytesPerSec >= 1_000L -> String.format("%.0f KB/s", bytesPerSec / 1_000.0)
            else -> "$bytesPerSec B/s"
        }
    }

    companion object {
        private const val TAG = "LamiVpnService"
        private const val CHANNEL_ID = "lami_vpn_channel"
        private const val NOTIFICATION_ID = 7001

        const val ACTION_CONNECT = "com.lamivpn.pro.action.CONNECT"
        const val ACTION_DISCONNECT = "com.lamivpn.pro.action.DISCONNECT"
        const val EXTRA_SERVER_ID = "extra_server_id"

        fun start(context: Context, serverId: String) {
            val intent = Intent(context, LamiVpnService::class.java).apply {
                action = ACTION_CONNECT
                putExtra(EXTRA_SERVER_ID, serverId)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, LamiVpnService::class.java).apply {
                action = ACTION_DISCONNECT
            }
            context.startService(intent)
        }
    }
}
