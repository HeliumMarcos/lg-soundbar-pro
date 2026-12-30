package com.s95tr.controller.data

import android.content.Context
import com.s95tr.controller.protocol.TemescalClient
import kotlinx.coroutines.CoroutineScope

class SoundbarRepository(
    context: Context,
    scope: CoroutineScope
) {
    private val prefs = context.getSharedPreferences("s95tr_prefs", Context.MODE_PRIVATE)
    val client = TemescalClient(scope)

    var savedIp: String
        get() = prefs.getString("soundbar_ip", DEFAULT_IP) ?: DEFAULT_IP
        set(value) {
            prefs.edit().putString("soundbar_ip", value.trim()).apply()
        }

    fun connectSaved() {
        client.connect(savedIp)
    }

    fun connectTo(ip: String) {
        val clean = ip.trim()
        if (clean.isNotEmpty()) {
            savedIp = clean
            client.connect(clean)
        }
    }

    companion object {
        const val DEFAULT_IP = "192.168.31.95"
    }
}
