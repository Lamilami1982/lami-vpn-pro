package com.lamivpn.pro.vpn

import android.os.ParcelFileDescriptor
import android.util.Log
import com.lamivpn.pro.data.VpnServer
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.ssl.SNIHostName
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Handles establishing a protected TLS/SSL + SNI socket connection for
 * [com.lamivpn.pro.data.VpnProtocol.SSL_SNI] servers.
 *
 * NOTE: This class performs the protected TCP connect, TLS handshake with
 * custom SNI (`sni` / `serverName`), and optional payload transmission.
 * Wire your server's exact packet framing (e.g., stunnel/trojan/custom TLS
 * framing) on top of the returned [SSLSocket] streams inside [connect].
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
        val sniHost = server.sni.ifBlank { server.serverName.ifBlank { server.host } }

        val tcpSocket = Socket()
        rawSocket = tcpSocket

        // Protect the outbound socket so Android does not loop VPN traffic back into TUN
        val protected = protectSocket(tcpSocket)
        if (!protected) {
            Log.w(TAG, "protect(socket) returned false for ${server.host}:${server.port}")
        }

        tcpSocket.connect(InetSocketAddress(server.host, server.port), CONNECT_TIMEOUT_MS)
        tcpSocket.tcpNoDelay = true

        val sslFactory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val wrapped = sslFactory.createSocket(
            tcpSocket,
            sniHost,
            server.port,
            true
        ) as SSLSocket
        sslSocket = wrapped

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
            "TLS handshake established with ${server.host}:${server.port} " +
                "(SNI=$sniHost, protocol=${wrapped.session.protocol}, tunFd=${tunFd.fd})"
        )

        // Optional custom HTTP/TLS payload header
        if (server.payload.isNotBlank()) {
            val expanded = expandPayload(server.payload, server, sniHost)
            val out = wrapped.outputStream
            out.write(expanded.toByteArray(Charsets.UTF_8))
            out.flush()
            Log.i(TAG, "Sent SSL payload (${expanded.length} bytes)")
        }

        // TODO: Bridge IP packets between FileInputStream/FileOutputStream(tunFd.fileDescriptor)
        //       and wrapped.inputStream/outputStream using your VPN server's framing protocol.
    }

    private fun isIpLiteral(host: String): Boolean {
        return host.contains(':') || IPV4_REGEX.matches(host)
    }

    private fun expandPayload(template: String, server: VpnServer, sniHost: String): String {
        return template
            .replace("[host]", server.host)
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
