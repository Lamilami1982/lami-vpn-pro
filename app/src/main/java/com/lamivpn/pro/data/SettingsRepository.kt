package com.lamivpn.pro.data

import android.content.Context
import android.content.SharedPreferences

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("lami_vpn_prefs", Context.MODE_PRIVATE)

    fun getSelectedServerId(): String =
        prefs.getString(KEY_SERVER_ID, VpnServerConfig.servers.first().id)
            ?: VpnServerConfig.servers.first().id

    fun saveSelectedServerId(id: String) {
        prefs.edit().putString(KEY_SERVER_ID, id).apply()
    }

    fun getSettings(): VpnSettings {
        val protocolName = prefs.getString(KEY_PROTOCOL, VpnProtocol.WIREGUARD.name)
        val dnsName = prefs.getString(KEY_DNS, DnsPreset.CLOUDFLARE.name)
        return VpnSettings(
            protocol = runCatching { VpnProtocol.valueOf(protocolName ?: "") }
                .getOrDefault(VpnProtocol.WIREGUARD),
            dnsPreset = runCatching { DnsPreset.valueOf(dnsName ?: "") }
                .getOrDefault(DnsPreset.CLOUDFLARE),
            autoConnect = prefs.getBoolean(KEY_AUTO_CONNECT, false),
            killSwitch = prefs.getBoolean(KEY_KILL_SWITCH, true),
            splitTunneling = prefs.getBoolean(KEY_SPLIT_TUNNEL, false),
            ipv6Protection = prefs.getBoolean(KEY_IPV6, true),
            showNotifications = prefs.getBoolean(KEY_NOTIFICATIONS, true),
            hapticFeedback = prefs.getBoolean(KEY_HAPTICS, true)
        )
    }

    fun saveSettings(settings: VpnSettings) {
        prefs.edit()
            .putString(KEY_PROTOCOL, settings.protocol.name)
            .putString(KEY_DNS, settings.dnsPreset.name)
            .putBoolean(KEY_AUTO_CONNECT, settings.autoConnect)
            .putBoolean(KEY_KILL_SWITCH, settings.killSwitch)
            .putBoolean(KEY_SPLIT_TUNNEL, settings.splitTunneling)
            .putBoolean(KEY_IPV6, settings.ipv6Protection)
            .putBoolean(KEY_NOTIFICATIONS, settings.showNotifications)
            .putBoolean(KEY_HAPTICS, settings.hapticFeedback)
            .apply()
    }

    fun getSubscriptionPlan(): SubscriptionPlan {
        val planName = prefs.getString(KEY_PLAN, SubscriptionPlan.FREE.name)
        return runCatching { SubscriptionPlan.valueOf(planName ?: "") }
            .getOrDefault(SubscriptionPlan.FREE)
    }

    fun saveSubscriptionPlan(plan: SubscriptionPlan) {
        prefs.edit().putString(KEY_PLAN, plan.name).apply()
    }

    private companion object {
        const val KEY_SERVER_ID = "selected_server_id"
        const val KEY_PROTOCOL = "protocol"
        const val KEY_DNS = "dns_preset"
        const val KEY_AUTO_CONNECT = "auto_connect"
        const val KEY_KILL_SWITCH = "kill_switch"
        const val KEY_SPLIT_TUNNEL = "split_tunneling"
        const val KEY_IPV6 = "ipv6_protection"
        const val KEY_NOTIFICATIONS = "show_notifications"
        const val KEY_HAPTICS = "haptic_feedback"
        const val KEY_PLAN = "subscription_plan"
    }
}
