package com.lamivpn.pro.vpn

import android.os.ParcelFileDescriptor
import android.util.Log
import com.lamivpn.pro.data.TweakMode
import com.lamivpn.pro.data.VpnServer
import com.lamivpn.pro.data.VpnTweak
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Handles establishing a protected TCP/TLS socket connection for
 * [com.lamivpn.pro.data.VpnProtocol.SSL_SNI] servers and custom tweaks
 * (`SSL`, `SSL Direct`, `HTTP`, `WebSocket`).
 *
 * NOTE: This class performs the protected TCP connect, TLS/SNI or HTTP/WebSocket
 * handshake using the exact saved tweak server, port, SNI host, and credentials.
 * Wire your server's exact packet framing on top of the returned streams inside [connect].
 */
class SslSniTunnel {

    @Volatile
    private var sslSocket: SSLSocket? = null

    @Volatile
    private var rawSocket: Socket? = null

    fun connect(
        server: VpnServer,
        tunFd: ParcelFileDescriptor,
        protectSocket: (Socket) -> Boolean
    ) {
        val targetHost = VpnTweak.normalizeHost(server.host)
        val rawSni = server.sni.ifBlank { server.serverName.ifBlank { targetHost } }
        val sniHost = VpnTweak.normalizeHost(rawSni).ifBlank { targetHost }
        val mode = server.tweakMode ?: TweakMode.SSL

        if (targetHost.isBlank()) {
            throw IOException("SSH Server / Host is empty.")
        }

        val tcpSocket = Socket()
        rawSocket = tcpSocket

        // Protect the outbound socket so Android does not loop VPN traffic back into TUN
        val protected = protectSocket(tcpSocket)
        if (!protected) {
            Log.w(TAG, "protect(socket) returned false for $targetHost:${server.port}")
        }

        tcpSocket.connect(InetSocketAddress(targetHost, server.port), CONNECT_TIMEOUT_MS)
        tcpSocket.tcpNoDelay = true
        tcpSocket.soTimeout = READ_TIMEOUT_MS

        when (mode) {
            TweakMode.SSL, TweakMode.SSL_DIRECT -> {
                val sslFactory = SSLSocketFactory.getDefault() as SSLSocketFactory
                val wrapped = sslFactory.createSocket(
                    tcpSocket,
                    sniHost,
                    server.port,
                    true
                ) as SSLSocket
                sslSocket = wrapped
                wrapped.useClientMode = true

                // Set explicit TLS SNI extension (RFC 6066 disallows literal IP addresses)
                if (sniHost.isNotBlank() && !isIpLiteral(sniHost)) {
                    val params = wrapped.sslParameters
                    params.serverNames = listOf(SNIHostName(sniHost))
                    wrapped.sslParameters = params
                }

                wrapped.soTimeout = READ_TIMEOUT_MS
                wrapped.startHandshake()

                Log.i(
                    TAG,
                    "${mode.displayName} handshake established with $targetHost:${server.port} " +
                        "(SNI=$sniHost, user=${server.username.ifBlank { "none" }}, " +
                        "protocol=${wrapped.session.protocol}, tunFd=${tunFd.fd})"
                )

                // Send optional custom HTTP/TLS payload only for non-direct SSL mode if it looks like a payload
                if (mode == TweakMode.SSL && server.payload.isNotBlank() && !server.isCustomTweak) {
                    val expanded = expandPayload(server.payload, server, targetHost, sniHost)
                    val out = wrapped.outputStream
                    out.write(expanded.toByteArray(Charsets.UTF_8))
                    out.flush()
                    Log.i(TAG, "Sent SSL payload (${expanded.length} bytes)")
                }
            }

            TweakMode.HTTP -> {
                val httpRequest = buildString {
                    append("CONNECT $targetHost:${server.port} HTTP/1.1\r\n")
                    append("Host: $sniHost\r\n")
                    append("X-Online-Host: $sniHost\r\n")
                    append("Connection: Keep-Alive\r\n")
                    append("\r\n")
                }
                val out = tcpSocket.outputStream
                out.write(httpRequest.toByteArray(Charsets.UTF_8))
                out.flush()
                Log.i(
                    TAG,
                    "HTTP handshake sent to $targetHost:${server.port} " +
                        "(Host=$sniHost, user=${server.username.ifBlank { "none" }}, tunFd=${tunFd.fd})"
                )
            }

            TweakMode.WEBSOCKET -> {
                val wsRequest = buildString {
                    append("GET / HTTP/1.1\r\n")
                    append("Host: $sniHost\r\n")
                    append("Upgrade: websocket\r\n")
                    append("Connection: Upgrade\r\n")
                    append("User-Agent: LAMI-VPN-PRO/1.0\r\n")
                    append("\r\n")
                }
                val out = tcpSocket.outputStream
                out.write(wsRequest.toByteArray(Charsets.UTF_8))
                out.flush()
                Log.i(
                    TAG,
                    "WebSocket handshake sent to $targetHost:${server.port} " +
                        "(Host=$sniHost, user=${server.username.ifBlank { "none" }}, tunFd=${tunFd.fd})"
                )
            }
        }

        // TODO: Bridge IP packets between FileInputStream/FileOutputStream(tunFd.fileDescriptor)
        //       and socket streams using your SSH/VPN server's framing protocol.
    }

    private fun isIpLiteral(host: String): Boolean {
        return host.contains(':') || IPV4_REGEX.matches(host)
    }

    private fun expandPayload(
        template: String,
        server: VpnServer,
        targetHost: String,
        sniHost: String
    ): String {
        return template
            .replace("[host]", targetHost)
            .replace("[port]", server.port.toString())
            .replace("[sni]", sniHost)
            .replace("[server_name]", server.serverName.ifBlank { sniHost })
            .replace("[username]", server.username)
            .replace("[password]", server.password)
            .replace("[crlf]", "\r\n")
            .replace("\\r\\n", "\r\n")
    }

    fun close() {
        try {
            sslSocket?.close()
        } catch (e: IOException) {
            Log.w(TAG, "Error closing SSL socket", e)
        } finally {
            sslSocket = null
        }

        try {
            rawSocket?.close()
        } catch (e: IOException) {
            Log.w(TAG, "Error closing raw TCP socket", e)
        } finally {
            rawSocket = null
        }
    }

    companion object {
        private const val TAG = "SslSniTunnel"
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 30_000
        private val IPV4_REGEX = Regex("^(\\d{1,3}\\.){3}\\d{1,3}$")
    }
}
