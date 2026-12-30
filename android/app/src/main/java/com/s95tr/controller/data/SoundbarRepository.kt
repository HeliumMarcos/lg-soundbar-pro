package com.s95tr.controller.data

import android.content.Context
import com.s95tr.controller.model.FactoryPresets
import com.s95tr.controller.model.SoundEffect
import com.s95tr.controller.model.SoundPreset
import com.s95tr.controller.model.SpeakerLevels
import com.s95tr.controller.model.ToneSettings
import com.s95tr.controller.protocol.TemescalClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class SoundbarRepository(
    context: Context,
    scope: CoroutineScope
) {
    private val prefs = context.getSharedPreferences("s95tr_prefs", Context.MODE_PRIVATE)
    val client = TemescalClient(scope)

    private val _presets = MutableStateFlow(loadAllPresets())
    val presets: StateFlow<List<SoundPreset>> = _presets.asStateFlow()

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

    fun saveCustomPreset(preset: SoundPreset) {
        val currentCustom = loadCustomPresets().toMutableList()
        currentCustom.removeAll { it.id == preset.id }
        currentCustom.add(0, preset.copy(isCustom = true))
        persistCustomPresets(currentCustom)
        _presets.value = currentCustom + FactoryPresets.defaults
    }

    fun deleteCustomPreset(id: String) {
        val currentCustom = loadCustomPresets().filterNot { it.id == id }
        persistCustomPresets(currentCustom)
        _presets.value = currentCustom + FactoryPresets.defaults
    }

    private fun loadAllPresets(): List<SoundPreset> = loadCustomPresets() + FactoryPresets.defaults

    private fun loadCustomPresets(): List<SoundPreset> {
        val raw = prefs.getString(KEY_CUSTOM_PRESETS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { idx ->
                val o = arr.getJSONObject(idx)
                val lv = o.getJSONObject("levels")
                val tn = o.getJSONObject("tone")
                SoundPreset(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    subtitle = o.optString("subtitle", "Preset personalizado"),
                    soundEffect = SoundEffect.fromId(o.optInt("soundEffect", 0)),
                    nightMode = o.optBoolean("nightMode", false),
                    drc = o.optBoolean("drc", false),
                    autoVolume = o.optBoolean("autoVolume", false),
                    surroundSound = o.optBoolean("surroundSound", false),
                    speakerLevels = SpeakerLevels(
                        subwoofer = lv.optInt("sub", 0),
                        center = lv.optInt("center", 0),
                        frontTop = lv.optInt("frontTop", 0),
                        frontSide = lv.optInt("frontSide", 0),
                        rear = lv.optInt("rear", 0),
                        rearTop = lv.optInt("rearTop", 0),
                        rearSide = lv.optInt("rearSide", 0)
                    ),
                    tone = ToneSettings(
                        treble = tn.optInt("treble", 0),
                        mid = tn.optInt("mid", 0),
                        bass = tn.optInt("bass", 0)
                    ),
                    isCustom = true
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistCustomPresets(list: List<SoundPreset>) {
        val arr = JSONArray()
        list.forEach { p ->
            val o = JSONObject()
                .put("id", p.id)
                .put("name", p.name)
                .put("subtitle", p.subtitle)
                .put("soundEffect", p.soundEffect.id)
                .put("nightMode", p.nightMode)
                .put("drc", p.drc)
                .put("autoVolume", p.autoVolume)
                .put("surroundSound", p.surroundSound)
                .put(
                    "levels",
                    JSONObject()
                        .put("sub", p.speakerLevels.subwoofer)
                        .put("center", p.speakerLevels.center)
                        .put("frontTop", p.speakerLevels.frontTop)
                        .put("frontSide", p.speakerLevels.frontSide)
                        .put("rear", p.speakerLevels.rear)
                        .put("rearTop", p.speakerLevels.rearTop)
                        .put("rearSide", p.speakerLevels.rearSide)
                )
                .put(
                    "tone",
                    JSONObject()
                        .put("treble", p.tone.treble)
                        .put("mid", p.tone.mid)
                        .put("bass", p.tone.bass)
                )
            arr.put(o)
        }
        prefs.edit().putString(KEY_CUSTOM_PRESETS, arr.toString()).apply()
    }

    companion object {
        const val DEFAULT_IP = "192.168.31.95"
        private const val KEY_CUSTOM_PRESETS = "custom_presets_json"
    }
}
