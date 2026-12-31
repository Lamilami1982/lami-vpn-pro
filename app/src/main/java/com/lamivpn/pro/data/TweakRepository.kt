package com.lamivpn.pro.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class TweakRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getTweaks(): List<VpnTweak> {
        val raw = prefs.getString(KEY_TWEAKS_JSON, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(fromJson(obj))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveTweak(tweak: VpnTweak): List<VpnTweak> {
        val current = getTweaks().toMutableList()
        val existingIndex = current.indexOfFirst { it.id == tweak.id }
        if (existingIndex >= 0) {
            current[existingIndex] = tweak
        } else {
            current.add(0, tweak)
        }
        persistTweaks(current)
        return current
    }

    fun deleteTweak(id: String): List<VpnTweak> {
        val updated = getTweaks().filterNot { it.id == id }
        persistTweaks(updated)
        if (getSelectedTweakId() == id) {
            saveSelectedTweakId(null)
        }
        return updated
    }

    fun findById(id: String?): VpnTweak? {
        if (id.isNullOrBlank()) return null
        return getTweaks().firstOrNull { it.id == id }
    }

    fun getSelectedTweakId(): String? = prefs.getString(KEY_SELECTED_TWEAK_ID, null)

    fun saveSelectedTweakId(id: String?) {
        prefs.edit().apply {
            if (id.isNullOrBlank()) remove(KEY_SELECTED_TWEAK_ID)
            else putString(KEY_SELECTED_TWEAK_ID, id)
        }.apply()
    }

    private fun persistTweaks(tweaks: List<VpnTweak>) {
        val array = JSONArray()
        tweaks.forEach { array.put(toJson(it)) }
        prefs.edit().putString(KEY_TWEAKS_JSON, array.toString()).commit()
    }

    private fun toJson(tweak: VpnTweak): JSONObject = JSONObject().apply {
        put("id", tweak.id)
        put("name", tweak.name)
        put("messageHtml", tweak.messageHtml)
        put("mode", tweak.mode.name)
        put("sniHost", tweak.sniHost)
        put("sshServer", tweak.sshServer)
        put("sshPort", tweak.sshPort)
        put("username", tweak.username)
        put("password", tweak.password)
        put("expirationEnabled", tweak.expirationEnabled)
        put("expirationDate", tweak.expirationDate)
        put("hwidLockEnabled", tweak.hwidLockEnabled)
        put("lockedHwid", tweak.lockedHwid)
        put("passwordLockEnabled", tweak.passwordLockEnabled)
        put("lockPassword", tweak.lockPassword)
        put("mobileDataOnly", tweak.mobileDataOnly)
        put("blockRootedDevices", tweak.blockRootedDevices)
        put("createdAt", tweak.createdAt)
    }

    private fun fromJson(obj: JSONObject): VpnTweak = VpnTweak(
        id = obj.optString("id"),
        name = obj.optString("name"),
        messageHtml = obj.optString("messageHtml", ""),
        mode = TweakMode.fromName(obj.optString("mode", TweakMode.SSL.name)),
        sniHost = obj.optString("sniHost", ""),
        sshServer = obj.optString("sshServer", ""),
        sshPort = obj.optInt("sshPort", 443).coerceIn(1, 65535),
        username = obj.optString("username", ""),
        password = obj.optString("password", ""),
        expirationEnabled = obj.optBoolean("expirationEnabled", false),
        expirationDate = obj.optString("expirationDate", ""),
        hwidLockEnabled = obj.optBoolean("hwidLockEnabled", false),
        lockedHwid = obj.optString("lockedHwid", ""),
        passwordLockEnabled = obj.optBoolean("passwordLockEnabled", false),
        lockPassword = obj.optString("lockPassword", ""),
        mobileDataOnly = obj.optBoolean("mobileDataOnly", false),
        blockRootedDevices = obj.optBoolean("blockRootedDevices", false),
        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
    )

    private companion object {
        const val PREFS_NAME = "lami_vpn_tweaks"
        const val KEY_TWEAKS_JSON = "saved_tweaks_json"
        const val KEY_SELECTED_TWEAK_ID = "selected_tweak_id"
    }
}
