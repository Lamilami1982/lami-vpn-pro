package com.lamivpn.pro.vpn

import com.lamivpn.pro.data.ConnectionState
import com.lamivpn.pro.data.VpnServer
import com.lamivpn.pro.data.VpnServerConfig
import com.lamivpn.pro.data.VpnStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared in-process reactive bridge between [LamiVpnService] and the Compose UI.
 */
object VpnStateManager {

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _activeServer = MutableStateFlow(VpnServerConfig.servers.first())
    val activeServer: StateFlow<VpnServer> = _activeServer.asStateFlow()

    private val _stats = MutableStateFlow(VpnStats())
    val stats: StateFlow<VpnStats> = _stats.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun updateState(state: ConnectionState) {
        _connectionState.value = state
    }

    fun updateActiveServer(server: VpnServer) {
        _activeServer.value = server
    }

    fun updateStats(stats: VpnStats) {
        _stats.value = stats
    }

    fun updateStatusMessage(message: String?) {
        _statusMessage.value = message
    }

    fun resetStats(isDemoMode: Boolean) {
        _stats.value = VpnStats(isDemoMode = isDemoMode)
    }
}
