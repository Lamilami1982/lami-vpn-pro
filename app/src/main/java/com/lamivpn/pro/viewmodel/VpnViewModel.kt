package com.lamivpn.pro.viewmodel

import android.app.Application
import android.content.Intent
import android.net.VpnService
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lamivpn.pro.data.ConnectionState
import com.lamivpn.pro.data.DnsPreset
import com.lamivpn.pro.data.SettingsRepository
import com.lamivpn.pro.data.SubscriptionPlan
import com.lamivpn.pro.data.TweakRepository
import com.lamivpn.pro.data.TweakSecurityHelper
import com.lamivpn.pro.data.VpnProtocol
import com.lamivpn.pro.data.VpnServer
import com.lamivpn.pro.data.VpnServerConfig
import com.lamivpn.pro.data.VpnSettings
import com.lamivpn.pro.data.VpnTweak
import com.lamivpn.pro.vpn.LamiVpnService
import com.lamivpn.pro.vpn.VpnStateManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import kotlin.random.Random

class VpnViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)
    private val tweakRepository = TweakRepository(application)

    val servers: List<VpnServer> = VpnServerConfig.servers

    val connectionState = VpnStateManager.connectionState
    val stats = VpnStateManager.stats
    val statusMessage = VpnStateManager.statusMessage

    private val initialTweaks = tweakRepository.getTweaks()
    private val initialSelectedTweakId = tweakRepository.getSelectedTweakId()
        ?.takeIf { id -> initialTweaks.any { it.id == id } }
    private val initialSelectedTweak = initialTweaks.firstOrNull { it.id == initialSelectedTweakId }

    private val _tweaks = MutableStateFlow(initialTweaks)
    val tweaks: StateFlow<List<VpnTweak>> = _tweaks.asStateFlow()

    private val _selectedTweakId = MutableStateFlow<String?>(initialSelectedTweakId)
    val selectedTweakId: StateFlow<String?> = _selectedTweakId.asStateFlow()

    private val _editingTweak = MutableStateFlow<VpnTweak?>(null)
    val editingTweak: StateFlow<VpnTweak?> = _editingTweak.asStateFlow()

    private val _selectedServer = MutableStateFlow(
        initialSelectedTweak?.toVpnServer()
            ?: VpnServerConfig.findById(repository.getSelectedServerId())
    )
    val selectedServer: StateFlow<VpnServer> = _selectedServer.asStateFlow()

    private val _settings = MutableStateFlow(repository.getSettings())
    val settings: StateFlow<VpnSettings> = _settings.asStateFlow()

    private val _subscriptionPlan = MutableStateFlow(repository.getSubscriptionPlan())
    val subscriptionPlan: StateFlow<SubscriptionPlan> = _subscriptionPlan.asStateFlow()

    private val _serverPings = MutableStateFlow(
        servers.associate { it.id to it.defaultPingMs }
    )
    val serverPings: StateFlow<Map<String, Int>> = _serverPings.asStateFlow()

    private val _isRefreshingPings = MutableStateFlow(false)
    val isRefreshingPings: StateFlow<Boolean> = _isRefreshingPings.asStateFlow()

    private val _uiNotice = MutableStateFlow<String?>(null)
    val uiNotice: StateFlow<String?> = _uiNotice.asStateFlow()

    val deviceHwid: String = TweakSecurityHelper.getDeviceHwid(application)

    init {
        VpnStateManager.updateActiveServer(_selectedServer.value)
        if (_selectedServer.value.isCustomTweak) {
            VpnStateManager.resetStats(isDemoMode = false)
        }
    }

    /**
     * Returns a system VPN consent Intent if the user hasn't granted permission yet,
     * or null if permission is already granted and the service was started.
     */
    fun onConnectButtonClicked(): Intent? {
        return when (connectionState.value) {
            ConnectionState.DISCONNECTED -> {
                val activeTweak = getSelectedTweak()
                if (activeTweak != null) {
                    val error = TweakSecurityHelper.validateForConnection(
                        getApplication(),
                        activeTweak
                    )
                    if (error != null) {
                        _uiNotice.value = error
                        VpnStateManager.updateStatusMessage(error)
                        return null
                    }
                }
                prepareOrStartVpn()
            }
            ConnectionState.CONNECTING,
            ConnectionState.CONNECTED -> {
                LamiVpnService.stop(getApplication())
                null
            }
        }
    }

    fun getSelectedTweak(): VpnTweak? {
        val id = _selectedTweakId.value ?: return null
        return _tweaks.value.firstOrNull { it.id == id }
    }

    fun startNewTweak() {
        _editingTweak.value = null
    }

    fun startEditingTweak(tweak: VpnTweak) {
        _editingTweak.value = tweak
    }

    fun saveTweak(tweak: VpnTweak) {
        val updatedList = tweakRepository.saveTweak(tweak)
        _tweaks.value = updatedList
        _selectedTweakId.value = tweak.id
        tweakRepository.saveSelectedTweakId(tweak.id)

        val server = tweak.toVpnServer()
        _selectedServer.value = server
        repository.saveSelectedServerId(server.id)
        VpnStateManager.updateActiveServer(server)
        VpnStateManager.resetStats(isDemoMode = false)

        _editingTweak.value = null
        _uiNotice.value = "Tweak \"${tweak.name}\" saved successfully."
    }

    fun selectTweak(tweak: VpnTweak): Intent? {
        val previousId = _selectedServer.value.id
        _selectedTweakId.value = tweak.id
        tweakRepository.saveSelectedTweakId(tweak.id)

        val server = tweak.toVpnServer()
        _selectedServer.value = server
        repository.saveSelectedServerId(server.id)
        VpnStateManager.updateActiveServer(server)
        VpnStateManager.resetStats(isDemoMode = false)

        if (connectionState.value == ConnectionState.CONNECTED && previousId != server.id) {
            val error = TweakSecurityHelper.validateForConnection(getApplication(), tweak)
            if (error != null) {
                _uiNotice.value = error
                LamiVpnService.stop(getApplication())
                return null
            }
            return prepareOrStartVpn()
        }
        return null
    }

    fun deleteTweak(id: String) {
        val wasSelected = _selectedTweakId.value == id
        val updatedList = tweakRepository.deleteTweak(id)
        _tweaks.value = updatedList

        if (wasSelected) {
            _selectedTweakId.value = null
            tweakRepository.saveSelectedTweakId(null)
            val fallback = VpnServerConfig.servers.first()
            _selectedServer.value = fallback
            repository.saveSelectedServerId(fallback.id)
            VpnStateManager.updateActiveServer(fallback)
            if (connectionState.value != ConnectionState.DISCONNECTED) {
                LamiVpnService.stop(getApplication())
            }
        }
        _uiNotice.value = "Tweak deleted."
    }

    fun prepareOrStartVpn(): Intent? {
        val prepareIntent = VpnService.prepare(getApplication())
        if (prepareIntent != null) {
            return prepareIntent
        }
        startVpnService()
        return null
    }

    fun startVpnService() {
        val server = _selectedServer.value
        repository.saveSelectedServerId(server.id)
        LamiVpnService.start(getApplication(), server.id)
    }

    fun onVpnPermissionDenied() {
        _uiNotice.value = "VPN permission is required to establish a secure tunnel."
    }

    fun selectServer(server: VpnServer, onRequirePro: () -> Unit): Intent? {
        if (server.isProOnly && _subscriptionPlan.value != SubscriptionPlan.PRO) {
            onRequirePro()
            return null
        }

        val previousId = _selectedServer.value.id
        _selectedTweakId.value = null
        tweakRepository.saveSelectedTweakId(null)
        _selectedServer.value = server
        repository.saveSelectedServerId(server.id)
        VpnStateManager.updateActiveServer(server)

        // If already connected to a different server, seamlessly switch
        if (connectionState.value == ConnectionState.CONNECTED && previousId != server.id) {
            return prepareOrStartVpn()
        }
        return null
    }

    fun refreshPings() {
        if (_isRefreshingPings.value) return
        viewModelScope.launch {
            _isRefreshingPings.value = true
            val updated = mutableMapOf<String, Int>()
            withContext(Dispatchers.IO) {
                for (server in servers) {
                    val measured = measureServerPing(server)
                    updated[server.id] = measured
                }
            }
            _serverPings.value = updated
            _isRefreshingPings.value = false
        }
    }

    private fun measureServerPing(server: VpnServer): Int {
        if (VpnServerConfig.isServerConfigured(server)) {
            val start = SystemClock.elapsedRealtime()
            return try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(server.host, server.port), 1200)
                }
                (SystemClock.elapsedRealtime() - start).toInt().coerceIn(5, 999)
            } catch (_: Exception) {
                server.defaultPingMs
            }
        }
        // Baseline jitter for placeholder unconfigured hosts
        val jitter = Random.nextInt(-5, 9)
        return (server.defaultPingMs + jitter).coerceAtLeast(12)
    }

    fun updateProtocol(protocol: VpnProtocol) {
        updateSettings { it.copy(protocol = protocol) }
    }

    fun updateDnsPreset(dnsPreset: DnsPreset) {
        updateSettings { it.copy(dnsPreset = dnsPreset) }
    }

    fun setAutoConnect(enabled: Boolean) {
        updateSettings { it.copy(autoConnect = enabled) }
    }

    fun setKillSwitch(enabled: Boolean) {
        updateSettings { it.copy(killSwitch = enabled) }
    }

    fun setSplitTunneling(enabled: Boolean) {
        updateSettings { it.copy(splitTunneling = enabled) }
    }

    fun setIpv6Protection(enabled: Boolean) {
        updateSettings { it.copy(ipv6Protection = enabled) }
    }

    fun setShowNotifications(enabled: Boolean) {
        updateSettings { it.copy(showNotifications = enabled) }
    }

    fun setHapticFeedback(enabled: Boolean) {
        updateSettings { it.copy(hapticFeedback = enabled) }
    }

    private fun updateSettings(transform: (VpnSettings) -> VpnSettings) {
        _settings.update { current ->
            transform(current).also { repository.saveSettings(it) }
        }
    }

    /**
     * Updates the local plan preview.
     * TODO: Replace with Google Play Billing purchase verification before releasing to Play Store.
     */
    fun activatePlan(plan: SubscriptionPlan) {
        _subscriptionPlan.value = plan
        repository.saveSubscriptionPlan(plan)
        _uiNotice.value = if (plan == SubscriptionPlan.PRO) {
            "LAMI PRO preview unlocked — all 6 countries available!"
        } else {
            "Switched back to Free plan."
        }
    }

    fun clearNotice() {
        _uiNotice.value = null
    }
}
