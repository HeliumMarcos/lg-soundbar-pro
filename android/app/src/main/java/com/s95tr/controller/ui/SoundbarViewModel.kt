package com.s95tr.controller.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.s95tr.controller.data.SoundbarRepository
import com.s95tr.controller.model.ConnectionStatus
import com.s95tr.controller.model.FactoryPresets
import com.s95tr.controller.model.InputSource
import com.s95tr.controller.model.SoundEffect
import com.s95tr.controller.model.SoundPreset
import com.s95tr.controller.model.SoundbarState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SoundbarViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SoundbarRepository(application, viewModelScope)
    private val client = repository.client

    val state: StateFlow<SoundbarState> = client.state
    val connectionStatus: StateFlow<ConnectionStatus> = client.connectionStatus

    private val _currentIp = MutableStateFlow(repository.savedIp)
    val currentIp: StateFlow<String> = _currentIp.asStateFlow()

    private val _activePresetId = MutableStateFlow<String?>(null)
    val activePresetId: StateFlow<String?> = _activePresetId.asStateFlow()

    val presets: List<SoundPreset> = FactoryPresets.defaults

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

    fun resetSpeakerLevels() = viewModelScope.launch {
        _activePresetId.value = null
        client.resetSpeakerLevelsToZero()
    }

    fun resetTone() = viewModelScope.launch {
        _activePresetId.value = null
        client.resetToneToZero()
    }

    fun resetAllLevels() = viewModelScope.launch {
        _activePresetId.value = null
        client.resetAllLevelsToZero()
    }

    fun applyPreset(preset: SoundPreset) = viewModelScope.launch {
        _activePresetId.value = preset.id
        client.applyPreset(preset)
    }

    override fun onCleared() {
        super.onCleared()
        client.disconnect()
    }
}
