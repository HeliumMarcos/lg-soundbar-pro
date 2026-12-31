package com.s95tr.controller.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.s95tr.controller.data.SoundbarRepository
import com.s95tr.controller.model.ConnectionStatus
import com.s95tr.controller.model.DiscoveredSoundbar
import com.s95tr.controller.model.InputSource
import com.s95tr.controller.model.SoundEffect
import com.s95tr.controller.model.SoundPreset
import com.s95tr.controller.model.SoundbarState
import com.s95tr.controller.protocol.SoundbarScanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class SoundbarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SoundbarRepository(application, viewModelScope)
    private val client = repository.client

    val state: StateFlow<SoundbarState> = client.state
    val connectionStatus: StateFlow<ConnectionStatus> = client.connectionStatus
    val presets: StateFlow<List<SoundPreset>> = repository.presets

    private val _currentIp = MutableStateFlow(repository.savedIp)
    val currentIp: StateFlow<String> = _currentIp.asStateFlow()

    private val _activePresetId = MutableStateFlow<String?>(null)
    val activePresetId: StateFlow<String?> = _activePresetId.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _discoveredSoundbars = MutableStateFlow<List<DiscoveredSoundbar>>(emptyList())
    val discoveredSoundbars: StateFlow<List<DiscoveredSoundbar>> = _discoveredSoundbars.asStateFlow()

    init {
        repository.connectSaved()
    }

    fun connectTo(ip: String) {
        val clean = ip.trim()
        if (clean.isNotEmpty()) {
            _currentIp.value = clean
            repository.connectTo(clean)
        }
    }

    fun reconnect() {
        repository.connectTo(_currentIp.value)
    }

    fun scanNetwork() = viewModelScope.launch {
        if (_isScanning.value) return@launch
        _isScanning.value = true
        _discoveredSoundbars.value = emptyList()
        try {
            _discoveredSoundbars.value = SoundbarScanner.scanLocalNetwork()
        } finally {
            _isScanning.value = false
        }
    }

    fun refresh() = viewModelScope.launch { client.refreshAll() }

    fun setVolume(vol: Int) = viewModelScope.launch { client.setVolume(vol) }
    fun stepVolume(delta: Int) = setVolume(state.value.volume + delta)
    fun toggleMute() = viewModelScope.launch { client.setMute(!state.value.isMuted) }
    fun togglePower() = viewModelScope.launch { client.setPower(!state.value.isPoweredOn) }
    fun setInput(source: InputSource) = viewModelScope.launch { client.setInput(source) }

    fun setSoundEffect(effect: SoundEffect) = viewModelScope.launch {
        _activePresetId.value = null
        client.setSoundEffect(effect)
    }

    fun setNightMode(enabled: Boolean) = viewModelScope.launch {
        _activePresetId.value = null
        client.setNightMode(enabled)
    }

    fun setSpeakerLevel(key: String, db: Int, minDb: Int = -6) = viewModelScope.launch {
        _activePresetId.value = null
        client.setSpeakerLevel(key, db, minDb)
    }

    fun setTone(key: String, db: Int) = viewModelScope.launch {
        _activePresetId.value = null
        client.setTone(key, db)
    }

    fun setDrc(enabled: Boolean) = viewModelScope.launch { client.setDrc(enabled) }
    fun setNeuralX(enabled: Boolean) = viewModelScope.launch { client.setNeuralX(enabled) }
    fun setDialogControl(level: Int) = viewModelScope.launch { client.setDialogControl(level) }
    fun setAutoVolume(enabled: Boolean) = viewModelScope.launch { client.setAutoVolume(enabled) }
    fun setAvSync(ms: Int) = viewModelScope.launch { client.setAvSync(ms) }
    fun setSurroundSound(enabled: Boolean) = viewModelScope.launch { client.setSurroundSound(enabled) }
    fun setAutoPower(enabled: Boolean) = viewModelScope.launch { client.setAutoPower(enabled) }
    fun setBackLight(level: Int) = viewModelScope.launch { client.setBackLight(level) }
    fun setVoiceFeedback(enabled: Boolean) = viewModelScope.launch { client.setVoiceFeedback(enabled) }
    fun setDeviceName(name: String) = viewModelScope.launch { client.setDeviceName(name) }

    fun ensureConnected() {
        val status = connectionStatus.value
        if (status is ConnectionStatus.Disconnected || status is ConnectionStatus.Error) {
            reconnect()
        } else if (status is ConnectionStatus.Connected) {
            refresh()
        }
    }

    fun resetSpeakerLevels() = viewModelScope.launch {
        _activePresetId.value = null
        client.resetSpeakerLevelsToZero()
    }

    fun resetTone() = viewModelScope.launch {
        _activePresetId.value = null
        client.resetToneToZero()
    }

    fun applyPreset(preset: SoundPreset) = viewModelScope.launch {
        _activePresetId.value = preset.id
        client.applyPreset(preset)
    }

    fun saveCurrentAsPreset(name: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val s = state.value
        val subText = "${s.soundEffect.label} • Sub ${s.speakerLevels.subwoofer}dB • Cent ${s.speakerLevels.center}dB"
        val preset = SoundPreset(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            subtitle = subText,
            soundEffect = s.soundEffect,
            nightMode = s.nightMode,
            drc = s.soundOutput.drc,
            autoVolume = s.soundOutput.autoVolume,
            surroundSound = s.soundOutput.surroundSound,
            speakerLevels = s.speakerLevels,
            tone = s.tone,
            isCustom = true
        )
        repository.saveCustomPreset(preset)
        _activePresetId.value = preset.id
    }

    fun deleteCustomPreset(id: String) {
        if (_activePresetId.value == id) _activePresetId.value = null
        repository.deleteCustomPreset(id)
    }

    override fun onCleared() {
        super.onCleared()
        client.disconnect()
    }
}
