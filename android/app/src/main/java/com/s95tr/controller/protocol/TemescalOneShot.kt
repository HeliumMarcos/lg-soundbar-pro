package com.s95tr.controller.protocol

import android.content.Context
import com.s95tr.controller.data.SoundbarRepository
import org.json.JSONObject
import java.io.DataInputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Helper leve e síncrono (chamado em background thread) para comandos rápidos
 * do Quick Settings Tile e do Widget de tela inicial sem manter socket aberto.
 */
object TemescalOneShot {
    private val AES_IV = "'%^Ur7gy$~t+f)%@".toByteArray(Charsets.UTF_8)
    private val AES_KEY = "T^&*J%^7tr~4^%^&I(o%^!jIJ__+a0 k".toByteArray(Charsets.UTF_8)

    fun getSavedIp(context: Context): String {
        val prefs = context.getSharedPreferences("s95tr_prefs", Context.MODE_PRIVATE)
        return prefs.getString("soundbar_ip", SoundbarRepository.DEFAULT_IP)
            ?: SoundbarRepository.DEFAULT_IP
    }

    fun query(ip: String, msg: String): JSONObject? = try {
        Socket().use { sock ->
            sock.connect(InetSocketAddress(ip, TemescalClient.DEFAULT_PORT), 2000)
            sock.soTimeout = 1500
            val out = sock.getOutputStream()
            out.write(encrypt(JSONObject().put("cmd", "get").put("msg", msg).toString()))
            out.flush()
            readFirstFrame(DataInputStream(sock.getInputStream()))
        }
    } catch (_: Exception) {
        null
    }

    fun sendSet(ip: String, msg: String, data: JSONObject): Boolean = try {
        Socket().use { sock ->
            sock.connect(InetSocketAddress(ip, TemescalClient.DEFAULT_PORT), 2000)
            sock.soTimeout = 1200
            val out = sock.getOutputStream()
            val payload = JSONObject().put("cmd", "set").put("msg", msg).put("data", data)
            out.write(encrypt(payload.toString()))
            out.flush()
            true
        }
    } catch (_: Exception) {
        false
    }

    fun toggleNightMode(context: Context): Boolean? {
        val ip = getSavedIp(context)
        val current = query(ip, "SETTING_VIEW_INFO")
            ?.optJSONObject("data")
            ?.optBoolean("b_night_time", false) ?: return null
        val next = !current
        return if (sendSet(ip, "SETTING_VIEW_INFO", JSONObject().put("b_night_time", next))) next else null
    }

    fun stepVolume(context: Context, delta: Int): Int? {
        val ip = getSavedIp(context)
        val data = query(ip, "SPK_LIST_VIEW_INFO")?.optJSONObject("data") ?: return null
        val cur = data.optInt("i_vol", 15)
        val min = data.optInt("i_vol_min", 0)
        val max = data.optInt("i_vol_max", 100)
        val next = (cur + delta).coerceIn(min, max)
        return if (sendSet(ip, "SPK_LIST_VIEW_INFO", JSONObject().put("i_vol", next))) next else null
    }

    fun toggleMute(context: Context): Boolean? {
        val ip = getSavedIp(context)
        val cur = query(ip, "SPK_LIST_VIEW_INFO")
            ?.optJSONObject("data")
            ?.optBoolean("b_mute", false) ?: return null
        val next = !cur
        return if (sendSet(ip, "SPK_LIST_VIEW_INFO", JSONObject().put("b_mute", next))) next else null
    }

    fun togglePower(context: Context): Boolean? {
        val ip = getSavedIp(context)
        val cur = query(ip, "SPK_LIST_VIEW_INFO")
            ?.optJSONObject("data")
            ?.optBoolean("b_powerstatus", true) ?: return null
        val next = !cur
        return if (sendSet(ip, "SPK_LIST_VIEW_INFO", JSONObject().put("b_powerstatus", next))) next else null
    }

    private fun readFirstFrame(input: DataInputStream): JSONObject? {
        repeat(6) {
            val header = input.read()
            if (header == -1) return null
            if (header == 0x10) {
                val len = input.readInt()
                if (len in 16..65536 && len % 16 == 0) {
                    val buf = ByteArray(len)
                    input.readFully(buf)
                    return decrypt(buf)
                }
            }
        }
        return null
    }

    private fun encrypt(json: String): ByteArray {
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(AES_KEY, "AES"), IvParameterSpec(AES_IV))
        val enc = cipher.doFinal(json.toByteArray(Charsets.UTF_8))
        return ByteBuffer.allocate(5 + enc.size).put(0x10.toByte()).putInt(enc.size).put(enc).array()
    }

    private fun decrypt(encrypted: ByteArray): JSONObject? = try {
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(AES_KEY, "AES"), IvParameterSpec(AES_IV))
        JSONObject(String(cipher.doFinal(encrypted), Charsets.UTF_8))
    } catch (_: Exception) {
        null
    }
}
