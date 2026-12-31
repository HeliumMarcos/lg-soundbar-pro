package com.s95tr.controller.protocol

import com.s95tr.controller.model.AudioStreamInfo
import com.s95tr.controller.model.ConnectionStatus
import com.s95tr.controller.model.InputSource
import com.s95tr.controller.model.SoundEffect
import com.s95tr.controller.model.SoundPreset
import com.s95tr.controller.model.SoundbarState
import com.s95tr.controller.model.SpeakerChannel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataInputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Cliente nativo do protocolo local LG Temescal (TCP 9741, AES-256-CBC).
 * Validado ao vivo na LG S95TR com conversão exata de offsets base 0 para dB.
 */
class TemescalClient(
    private val scope: CoroutineScope
) {
    companion object {
        const val DEFAULT_PORT = 9741
        private val AES_IV = "'%^Ur7gy$~t+f)%@".toByteArray(Charsets.UTF_8)
        private val AES_KEY = "T^&*J%^7tr~4^%^&I(o%^!jIJ__+a0 k".toByteArray(Charsets.UTF_8)

        private const val WOOFER_MIN = -15
        private const val CHANNEL_MIN = -6
        private const val TONE_MIN = -6
    }

    private val _state = MutableStateFlow(SoundbarState())
    val state: StateFlow<SoundbarState> = _state.asStateFlow()

    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Disconnected)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val writeMutex = Mutex()
    @Volatile private var socket: Socket? = null
    @Volatile private var outputStream: OutputStream? = null
    private var readerJob: Job? = null

    fun connect(ip: String, port: Int = DEFAULT_PORT) {
        disconnect()
        _connectionStatus.value = ConnectionStatus.Connecting(ip)

        readerJob = scope.launch(Dispatchers.IO) {
            try {
                val start = System.currentTimeMillis()
                val sock = Socket()
                sock.connect(InetSocketAddress(ip, port), 4000)
                sock.tcpNoDelay = true
                val latency = (System.currentTimeMillis() - start).coerceAtLeast(1L)

                socket = sock
                outputStream = sock.getOutputStream()
                _connectionStatus.value = ConnectionStatus.Connected(ip, latency)

                // Solicita estado inicial completo
                launch { refreshAll() }

                val input = DataInputStream(sock.getInputStream())
                while (isActive && !sock.isClosed) {
                    val header = input.read()
                    if (header == -1) break
                    if (header == 0x10) {
                        val length = input.readInt()
                        if (length <= 0 || length > 65536) continue
                        val encrypted = ByteArray(length)
                        input.readFully(encrypted)
                        if (encrypted.size % 16 == 0) {
                            val json = decryptPacket(encrypted)
                            if (json != null) {
                                applyIncomingMessage(json)
                            }
                        }
                    }
                }
                if (_connectionStatus.value is ConnectionStatus.Connected) {
                    _connectionStatus.value = ConnectionStatus.Disconnected
                }
            } catch (e: Exception) {
                if (isActive) {
                    _connectionStatus.value = ConnectionStatus.Error(
                        ip = ip,
                        message = e.message ?: "Falha de conexão TCP"
                    )
                }
            }
        }
    }

    fun disconnect() {
        readerJob?.cancel()
        readerJob = null
        try {
            socket?.close()
        } catch (_: Exception) {
        }
        socket = null
        outputStream = null
        _connectionStatus.value = ConnectionStatus.Disconnected
    }

    suspend fun refreshAll() {
        listOf(
            "PRODUCT_INFO",
            "SPK_LIST_VIEW_INFO",
            "PLAY_INFO",
            "EQ_VIEW_INFO",
            "FUNC_VIEW_INFO",
            "SETTING_VIEW_INFO",
            "DIAG_INFO"
        ).forEach { view ->
            sendJson(JSONObject().put("cmd", "get").put("msg", view))
            delay(40)
        }
    }

    suspend fun setVolume(volume: Int) {
        val clamped = volume.coerceIn(_state.value.volumeMin, _state.value.volumeMax)
        _state.update { it.copy(volume = clamped) }
        sendSet("SPK_LIST_VIEW_INFO", JSONObject().put("i_vol", clamped))
    }

    suspend fun setMute(muted: Boolean) {
        _state.update { it.copy(isMuted = muted) }
        sendSet("SPK_LIST_VIEW_INFO", JSONObject().put("b_mute", muted))
    }

    suspend fun setPower(on: Boolean) {
        _state.update { it.copy(isPoweredOn = on) }
        sendSet("SPK_LIST_VIEW_INFO", JSONObject().put("b_powerstatus", on))
    }

    suspend fun setInput(source: InputSource) {
        _state.update { it.copy(inputSource = source) }
        sendSet("FUNC_VIEW_INFO", JSONObject().put("i_curr_func", source.id))
    }

    suspend fun setSoundEffect(effect: SoundEffect) {
        _state.update { it.copy(soundEffect = effect) }
        sendSet("EQ_VIEW_INFO", JSONObject().put("i_curr_eq", effect.id))
    }

    suspend fun setNightMode(enabled: Boolean) {
        _state.update { it.copy(nightMode = enabled) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("b_night_time", enabled))
    }

    suspend fun setSpeakerLevel(key: String, dbValue: Int, minDb: Int = CHANNEL_MIN) {
        val maxDb = 6
        val clamped = dbValue.coerceIn(minDb, maxDb)
        val raw = clamped - minDb // Offset base 0 validado na S95TR
        _state.update { s ->
            val lv = s.speakerLevels
            val updated = when (key) {
                "i_woofer_level" -> lv.copy(subwoofer = clamped)
                "i_center_level" -> lv.copy(center = clamped)
                "i_top_level" -> lv.copy(frontTop = clamped)
                "i_side_level" -> lv.copy(frontSide = clamped)
                "i_rear_level" -> lv.copy(rear = clamped)
                "i_rear_top_level" -> lv.copy(rearTop = clamped)
                "i_rear_side_level" -> lv.copy(rearSide = clamped)
                else -> lv
            }
            s.copy(speakerLevels = updated)
        }
        sendSet("SETTING_VIEW_INFO", JSONObject().put(key, raw))
    }

    suspend fun setTone(key: String, dbValue: Int) {
        val clamped = dbValue.coerceIn(TONE_MIN, 6)
        val raw = clamped - TONE_MIN // 0 dB = 6
        _state.update { s ->
            val t = s.tone
            val updated = when (key) {
                "i_treble" -> t.copy(treble = clamped)
                "i_middle" -> t.copy(mid = clamped)
                "i_bass" -> t.copy(bass = clamped)
                else -> t
            }
            s.copy(tone = updated)
        }
        sendSet("EQ_VIEW_INFO", JSONObject().put(key, raw))
    }

    suspend fun setDrc(enabled: Boolean) {
        _state.update { it.copy(soundOutput = it.soundOutput.copy(drc = enabled)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("b_drc", enabled))
    }

    suspend fun setNeuralX(enabled: Boolean) {
        _state.update { it.copy(soundOutput = it.soundOutput.copy(neuralX = enabled)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("b_neuralx", enabled))
    }

    suspend fun setDialogControl(level: Int) {
        val clamped = level.coerceIn(0, 6)
        _state.update { it.copy(soundOutput = it.soundOutput.copy(dialogControl = clamped)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("i_dialog_level", clamped))
    }

    suspend fun setAutoVolume(enabled: Boolean) {
        _state.update { it.copy(soundOutput = it.soundOutput.copy(autoVolume = enabled)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("b_auto_vol", enabled))
    }

    suspend fun setAvSync(ms: Int) {
        val clamped = ms.coerceIn(0, 300)
        _state.update { it.copy(soundOutput = it.soundOutput.copy(avSyncMs = clamped)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("i_av_sync", clamped))
    }

    suspend fun setSurroundSound(enabled: Boolean) {
        _state.update { it.copy(soundOutput = it.soundOutput.copy(surroundSound = enabled)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("b_rear", enabled))
    }

    suspend fun setAutoPower(enabled: Boolean) {
        _state.update { it.copy(soundOutput = it.soundOutput.copy(autoPower = enabled)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("b_auto_power", enabled))
    }

    suspend fun setBackLight(level: Int) {
        val clamped = level.coerceIn(0, 2)
        _state.update { it.copy(soundOutput = it.soundOutput.copy(backLight = clamped)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("i_back_light", clamped))
    }

    suspend fun setVoiceFeedback(enabled: Boolean) {
        _state.update { it.copy(soundOutput = it.soundOutput.copy(voiceFeedback = enabled)) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("b_voice_feedback", enabled))
    }

    suspend fun setDeviceName(newName: String) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        _state.update { it.copy(deviceName = clean) }
        sendSet("SETTING_VIEW_INFO", JSONObject().put("s_user_name", clean))
    }

    suspend fun resetSpeakerLevelsToZero() {
        val channels = _state.value.supportedChannels
        channels.forEach { ch ->
            setSpeakerLevel(ch.key, 0, ch.minDb)
            delay(35)
        }
    }

    suspend fun resetToneToZero() {
        setTone("i_treble", 0)
        delay(35)
        setTone("i_middle", 0)
        delay(35)
        setTone("i_bass", 0)
    }

    suspend fun resetAllLevelsToZero() {
        resetSpeakerLevelsToZero()
        resetToneToZero()
    }

    suspend fun applyPreset(preset: SoundPreset) {
        setSoundEffect(preset.soundEffect)
        delay(50)
        setNightMode(preset.nightMode)
        delay(40)
        setDrc(preset.drc)
        delay(40)
        setAutoVolume(preset.autoVolume)
        delay(40)
        setSurroundSound(preset.surroundSound)
        delay(40)
        val lv = preset.speakerLevels
        setSpeakerLevel("i_woofer_level", lv.subwoofer, WOOFER_MIN)
        delay(35)
        setSpeakerLevel("i_center_level", lv.center)
        delay(35)
        setSpeakerLevel("i_top_level", lv.frontTop)
        delay(35)
        setSpeakerLevel("i_side_level", lv.frontSide)
        delay(35)
        setSpeakerLevel("i_rear_level", lv.rear)
        delay(35)
        setSpeakerLevel("i_rear_top_level", lv.rearTop)
        delay(35)
        setSpeakerLevel("i_rear_side_level", lv.rearSide)
        delay(35)
        setTone("i_treble", preset.tone.treble)
        delay(35)
        setTone("i_middle", preset.tone.mid)
        delay(35)
        setTone("i_bass", preset.tone.bass)
    }

    private suspend fun sendSet(msg: String, data: JSONObject) {
        val payload = JSONObject()
            .put("cmd", "set")
            .put("msg", msg)
            .put("data", data)
        sendJson(payload)
    }

    private suspend fun sendJson(payload: JSONObject) = withContext(Dispatchers.IO) {
        writeMutex.withLock {
            val out = outputStream ?: return@withLock
            try {
                val packet = encryptPacket(payload.toString())
                out.write(packet)
                out.flush()
            } catch (_: Exception) {
            }
        }
    }

    private fun encryptPacket(json: String): ByteArray {
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(AES_KEY, "AES"),
            IvParameterSpec(AES_IV)
        )
        val encrypted = cipher.doFinal(json.toByteArray(Charsets.UTF_8))
        return ByteBuffer.allocate(5 + encrypted.size)
            .put(0x10.toByte())
            .putInt(encrypted.size)
            .put(encrypted)
            .array()
    }

    private fun decryptPacket(encrypted: ByteArray): JSONObject? {
        return try {
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                SecretKeySpec(AES_KEY, "AES"),
                IvParameterSpec(AES_IV)
            )
            val plain = String(cipher.doFinal(encrypted), Charsets.UTF_8)
            JSONObject(plain)
        } catch (_: Exception) {
            null
        }
    }

    private fun applyIncomingMessage(json: JSONObject) {
        val msg = json.optString("msg")
        val data = json.optJSONObject("data") ?: return

        _state.update { current ->
            when (msg) {
                "PRODUCT_INFO" -> {
                    val detectedModel = data.optString("s_model_name", "").trim()
                    val resolvedName = if (current.deviceName == "LG Soundbar" && detectedModel.isNotEmpty()) {
                        "LG $detectedModel"
                    } else current.deviceName
                    current.copy(
                        modelName = detectedModel.ifEmpty { current.modelName },
                        deviceName = resolvedName,
                        diagnostics = current.diagnostics.copy(
                            macAddress = data.optString("s_dev_mac", current.diagnostics.macAddress),
                            country = data.optString("s_country", current.diagnostics.country),
                            supportSpotify = data.optBoolean("b_support_spotify", current.diagnostics.supportSpotify),
                            supportThinQ = data.optBoolean("b_support_thinq", current.diagnostics.supportThinQ)
                        )
                    )
                }

                "SPK_LIST_VIEW_INFO" -> {
                    val rawFormat = data.optString("s_audio_source", current.activeAudioFormat)
                        .trim()
                        .ifEmpty { current.activeAudioFormat }
                    current.copy(
                        deviceName = data.optString("s_user_name", current.deviceName)
                            .trim()
                            .ifEmpty { current.deviceName },
                        volume = data.optInt("i_vol", current.volume),
                        volumeMin = data.optInt("i_vol_min", current.volumeMin),
                        volumeMax = data.optInt("i_vol_max", current.volumeMax),
                        isMuted = data.optBoolean("b_mute", current.isMuted),
                        isPoweredOn = data.optBoolean("b_powerstatus", current.isPoweredOn),
                        wowConnected = data.optBoolean("b_wow_connect", current.wowConnected),
                        calibrationStatus = data.optInt("i_calibration_status", current.calibrationStatus),
                        activeAudioFormat = rawFormat,
                        audioStream = AudioStreamInfo.parse(
                            rawSource = rawFormat,
                            streamType = current.audioStream.streamType,
                            dialogControlAvailable = current.soundOutput.dialogControlAvailable
                        ),
                        inputSource = if (data.has("i_curr_func")) {
                            InputSource.fromId(data.optInt("i_curr_func"))
                        } else current.inputSource
                    )
                }

                "PLAY_INFO" -> {
                    val streamType = data.optInt("i_stream_type", current.audioStream.streamType)
                    current.copy(
                        audioStream = AudioStreamInfo.parse(
                            rawSource = current.activeAudioFormat,
                            streamType = streamType,
                            dialogControlAvailable = current.soundOutput.dialogControlAvailable
                        )
                    )
                }

                "DIAG_INFO" -> current.copy(
                    wooferConnected = if (data.has("b_woofer_connected")) data.optBoolean("b_woofer_connected") else current.wooferConnected,
                    rearLeftConnected = if (data.has("b_rear_l_connected")) data.optBoolean("b_rear_l_connected") else current.rearLeftConnected,
                    rearRightConnected = if (data.has("b_rear_r_connected")) data.optBoolean("b_rear_r_connected") else current.rearRightConnected,
                    wifiSsid = data.optString("s_ssid", current.wifiSsid),
                    wifiRssi = data.optInt("i_rssi", current.wifiRssi),
                    diagnostics = current.diagnostics.copy(
                        ampOk = if (data.has("b_fine_amp")) data.optBoolean("b_fine_amp") else current.diagnostics.ampOk
                    )
                )

                "FUNC_VIEW_INFO" -> {
                    val funcIds = data.optJSONArray("ai_func_list")?.let { arr ->
                        (0 until arr.length()).map { arr.optInt(it) }
                    }.orEmpty()
                    current.copy(
                        inputSource = if (data.has("i_curr_func")) {
                            InputSource.fromId(data.optInt("i_curr_func"))
                        } else current.inputSource,
                        supportedInputs = if (funcIds.isNotEmpty()) {
                            InputSource.fromSupportedIds(funcIds)
                        } else current.supportedInputs
                    )
                }

                "EQ_VIEW_INFO" -> {
                    val bassMin = data.optInt("i_bass_min", TONE_MIN)
                    val midMin = data.optInt("i_middle_min", TONE_MIN)
                    val trebleMin = data.optInt("i_treble_min", TONE_MIN)
                    val eqIds = data.optJSONArray("ai_eq_list")?.let { arr ->
                        (0 until arr.length()).map { arr.optInt(it) }
                    }.orEmpty()
                    current.copy(
                        soundEffect = if (data.has("i_curr_eq")) {
                            SoundEffect.fromId(data.optInt("i_curr_eq"))
                        } else current.soundEffect,
                        supportedSoundEffects = if (eqIds.isNotEmpty()) {
                            SoundEffect.fromSupportedIds(eqIds)
                        } else current.supportedSoundEffects,
                        tone = current.tone.copy(
                            bass = if (data.has("i_bass")) data.optInt("i_bass") + bassMin else current.tone.bass,
                            mid = if (data.has("i_middle")) data.optInt("i_middle") + midMin else current.tone.mid,
                            treble = if (data.has("i_treble")) data.optInt("i_treble") + trebleMin else current.tone.treble
                        )
                    )
                }

                "SETTING_VIEW_INFO" -> {
                    val wMin = data.optInt("i_woofer_min", WOOFER_MIN)
                    val cMin = data.optInt("i_center_min", CHANNEL_MIN)
                    val tMin = data.optInt("i_top_min", CHANNEL_MIN)
                    val sMin = data.optInt("i_side_min", CHANNEL_MIN)
                    val rMin = data.optInt("i_rear_min", CHANNEL_MIN)
                    val rtMin = data.optInt("i_rear_top_min", CHANNEL_MIN)
                    val rsMin = data.optInt("i_rear_side_min", CHANNEL_MIN)
                    val detectedChannels = SpeakerChannel.entries.filter { data.has(it.key) }
                    val isFullSnapshot = json.optString("cmd") == "notibyget" && detectedChannels.size >= 2
                    val mergedChannels = if (isFullSnapshot) {
                        detectedChannels
                    } else if (detectedChannels.isNotEmpty()) {
                        SpeakerChannel.entries.filter { it in current.supportedChannels || it in detectedChannels }
                    } else {
                        current.supportedChannels
                    }

                    current.copy(
                        nightMode = data.optBoolean("b_night_time", current.nightMode),
                        calibrationStatus = data.optInt("i_calibration_status", current.calibrationStatus),
                        soundEffect = if (data.has("i_curr_eq")) {
                            SoundEffect.fromId(data.optInt("i_curr_eq"))
                        } else current.soundEffect,
                        supportedChannels = mergedChannels,
                        speakerLevels = current.speakerLevels.copy(
                            subwoofer = if (data.has("i_woofer_level")) data.optInt("i_woofer_level") + wMin else current.speakerLevels.subwoofer,
                            center = if (data.has("i_center_level")) data.optInt("i_center_level") + cMin else current.speakerLevels.center,
                            frontTop = if (data.has("i_top_level")) data.optInt("i_top_level") + tMin else current.speakerLevels.frontTop,
                            frontSide = if (data.has("i_side_level")) data.optInt("i_side_level") + sMin else current.speakerLevels.frontSide,
                            rear = if (data.has("i_rear_level")) data.optInt("i_rear_level") + rMin else current.speakerLevels.rear,
                            rearTop = if (data.has("i_rear_top_level")) data.optInt("i_rear_top_level") + rtMin else current.speakerLevels.rearTop,
                            rearSide = if (data.has("i_rear_side_level")) data.optInt("i_rear_side_level") + rsMin else current.speakerLevels.rearSide
                        ),
                        soundOutput = current.soundOutput.copy(
                            drc = data.optBoolean("b_drc", current.soundOutput.drc),
                            neuralX = data.optBoolean("b_neuralx", current.soundOutput.neuralX),
                            dialogControlAvailable = data.optBoolean("b_enable_dialog", current.soundOutput.dialogControlAvailable),
                            dialogControl = data.optInt("i_dialog_level", current.soundOutput.dialogControl),
                            autoVolume = data.optBoolean("b_auto_vol", current.soundOutput.autoVolume),
                            avSyncMs = data.optInt("i_av_sync", current.soundOutput.avSyncMs),
                            surroundSound = data.optBoolean("b_rear", current.soundOutput.surroundSound),
                            autoPower = data.optBoolean("b_auto_power", current.soundOutput.autoPower),
                            backLight = data.optInt("i_back_light", current.soundOutput.backLight),
                            voiceFeedback = data.optBoolean("b_voice_feedback", current.soundOutput.voiceFeedback),
                            wowMode = data.optInt("i_wow_mode", current.soundOutput.wowMode)
                        ),
                        diagnostics = current.diagnostics.copy(
                            ipv4Address = data.optString("s_ipv4_addr", current.diagnostics.ipv4Address),
                            ipv6Address = data.optString("s_ipv6_addr", current.diagnostics.ipv6Address),
                            wifiChannel = data.optInt("i_wifi_ch", current.diagnostics.wifiChannel),
                            wifiBandwidth = data.optInt("i_wifi_bw", current.diagnostics.wifiBandwidth)
                        )
                    )
                }

                else -> current
            }
        }
    }
}
