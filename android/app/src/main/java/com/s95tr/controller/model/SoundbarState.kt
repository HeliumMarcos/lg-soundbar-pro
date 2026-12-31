package com.s95tr.controller.model

enum class SoundEffect(
    val id: Int,
    val label: String,
    val description: String
) {
    AI_SOUND_PRO(19, "AI Sound Pro", "Otimiza automaticamente o som em tempo real"),
    STANDARD(0, "Standard", "Som padrão equilibrado para todo o conteúdo"),
    CINEMA(7, "Cinema", "Som surround envolvente para filmes e séries"),
    CLEAR_VOICE_PRO(26, "Clear Voice Pro", "As vozes ficam mais claras e distintas"),
    SPORTS(21, "Sports", "Otimizado para eventos esportivos (estádio)"),
    MUSIC(6, "Music", "Som otimizado para músicas"),
    GAME(22, "Game", "Efeitos sonoros vívidos sincronizados com o jogo"),
    BASS_BLAST(14, "Bass Blast", "Graves aprimorados com ressonância mais profunda"),
    MOVIE(13, "Movie", "Modo filme clássico (modelos LG anteriores)"),
    ASC(12, "Adaptive Sound", "Controle adaptativo de som (modelos LG anteriores)"),
    DOLBY_ATMOS(15, "Dolby Atmos", "Perfil dedicado Dolby Atmos"),
    DTS_VIRTUAL_X(16, "DTS Virtual:X", "Perfil espacial DTS Virtual:X");

    companion object {
        val primaryDefaults: List<SoundEffect> = listOf(
            AI_SOUND_PRO, STANDARD, CINEMA, CLEAR_VOICE_PRO,
            SPORTS, MUSIC, GAME, BASS_BLAST
        )

        fun fromId(id: Int): SoundEffect = entries.firstOrNull { it.id == id } ?: STANDARD

        fun fromSupportedIds(ids: List<Int>): List<SoundEffect> {
            if (ids.isEmpty()) return primaryDefaults
            val mapped = ids.mapNotNull { id -> entries.firstOrNull { it.id == id } }.distinct()
            return if (mapped.isNotEmpty()) mapped else primaryDefaults
        }
    }
}

enum class InputSource(
    val id: Int,
    val label: String,
    val shortLabel: String,
    val aliases: Set<Int> = emptySet()
) {
    WIFI(0, "Wi-Fi", "Wi-Fi"),
    BLUETOOTH(1, "Bluetooth", "Bluetooth"),
    USB(19, "USB", "USB", aliases = setOf(18, 19)),
    OPTICAL_HDMI_ARC(15, "Optical / HDMI ARC", "Optical/\nHDMI ARC", aliases = setOf(4, 7, 15, 16, 20)),
    HDMI(6, "HDMI In", "HDMI", aliases = setOf(6, 10, 11)),
    AUX(3, "AUX / Portable", "AUX", aliases = setOf(2, 3));

    companion object {
        val primaryDefaults: List<InputSource> = listOf(
            WIFI, BLUETOOTH, USB, OPTICAL_HDMI_ARC, HDMI
        )

        fun fromId(id: Int): InputSource =
            entries.firstOrNull { it.id == id || id in it.aliases } ?: OPTICAL_HDMI_ARC

        fun fromSupportedIds(ids: List<Int>): List<InputSource> {
            if (ids.isEmpty()) return primaryDefaults
            val mapped = ids.mapNotNull { id ->
                entries.firstOrNull { it.id == id || id in it.aliases }
            }.distinct()
            return if (mapped.isNotEmpty()) mapped else primaryDefaults
        }
    }
}

enum class SpeakerChannel(
    val key: String,
    val label: String,
    val minDb: Int,
    val maxDb: Int = 6
) {
    SUBWOOFER("i_woofer_level", "Subwoofer", -15, 6),
    CENTER("i_center_level", "Alto-falante central", -6, 6),
    FRONT_TOP("i_top_level", "Alto-falante superior (Atmos)", -6, 6),
    FRONT_SIDE("i_side_level", "Alto-falante lateral", -6, 6),
    REAR("i_rear_level", "Alto-falante traseiro", -6, 6),
    REAR_TOP("i_rear_top_level", "Superior traseiro (Atmos)", -6, 6),
    REAR_SIDE("i_rear_side_level", "Lateral traseiro", -6, 6)
}

data class SpeakerLevels(
    val subwoofer: Int = 0,  // -15..+6 dB
    val center: Int = 0,     //  -6..+6 dB
    val frontTop: Int = 0,   //  -6..+6 dB
    val frontSide: Int = 0,  //  -6..+6 dB
    val rear: Int = 0,       //  -6..+6 dB
    val rearTop: Int = 0,    //  -6..+6 dB
    val rearSide: Int = 0    //  -6..+6 dB
) {
    fun valueFor(channel: SpeakerChannel): Int = when (channel) {
        SpeakerChannel.SUBWOOFER -> subwoofer
        SpeakerChannel.CENTER -> center
        SpeakerChannel.FRONT_TOP -> frontTop
        SpeakerChannel.FRONT_SIDE -> frontSide
        SpeakerChannel.REAR -> rear
        SpeakerChannel.REAR_TOP -> rearTop
        SpeakerChannel.REAR_SIDE -> rearSide
    }
}

data class ToneSettings(
    val treble: Int = 0, // -6..+6 dB
    val mid: Int = 0,    // -6..+6 dB
    val bass: Int = 0    // -6..+6 dB
)

data class SoundOutputSettings(
    val drc: Boolean = false,
    val neuralX: Boolean = false,
    val dialogControl: Int = 0,
    val dialogControlAvailable: Boolean = false,
    val autoVolume: Boolean = false,
    val avSyncMs: Int = 0,
    val surroundSound: Boolean = false,
    val autoPower: Boolean = true,
    val backLight: Int = 0,
    val voiceFeedback: Boolean = true,
    val wowMode: Int = 0
)

data class DeviceDiagnostics(
    val macAddress: String = "",
    val ipv4Address: String = "",
    val ipv6Address: String = "",
    val country: String = "",
    val wifiChannel: Int = 0,
    val wifiBandwidth: Int = 0,
    val ampOk: Boolean? = null,
    val supportSpotify: Boolean = false,
    val supportThinQ: Boolean = false
)

data class SoundbarState(
    val deviceName: String = "LG Soundbar",
    val modelName: String = "",
    val isPoweredOn: Boolean = true,
    val activeAudioFormat: String = "PCM",
    val audioStream: AudioStreamInfo = AudioStreamInfo(),
    val wooferConnected: Boolean? = null,
    val rearLeftConnected: Boolean? = null,
    val rearRightConnected: Boolean? = null,
    val wifiSsid: String = "",
    val wifiRssi: Int = 0,
    val diagnostics: DeviceDiagnostics = DeviceDiagnostics(),
    val volume: Int = 18,
    val volumeMin: Int = 0,
    val volumeMax: Int = 100,
    val isMuted: Boolean = false,
    val inputSource: InputSource = InputSource.OPTICAL_HDMI_ARC,
    val supportedInputs: List<InputSource> = InputSource.primaryDefaults,
    val soundEffect: SoundEffect = SoundEffect.CINEMA,
    val supportedSoundEffects: List<SoundEffect> = SoundEffect.primaryDefaults,
    val supportedChannels: List<SpeakerChannel> = SpeakerChannel.entries,
    val nightMode: Boolean = false,
    val wowConnected: Boolean = false,
    val calibrationStatus: Int = 0,
    val speakerLevels: SpeakerLevels = SpeakerLevels(),
    val tone: ToneSettings = ToneSettings(),
    val soundOutput: SoundOutputSettings = SoundOutputSettings()
)

sealed interface ConnectionStatus {
    data object Disconnected : ConnectionStatus
    data class Connecting(val ip: String) : ConnectionStatus
    data class Connected(val ip: String, val latencyMs: Long) : ConnectionStatus
    data class Error(val ip: String, val message: String) : ConnectionStatus
}

data class SoundPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val soundEffect: SoundEffect,
    val nightMode: Boolean,
    val drc: Boolean,
    val autoVolume: Boolean,
    val surroundSound: Boolean,
    val speakerLevels: SpeakerLevels,
    val tone: ToneSettings,
    val isCustom: Boolean = false
)

data class DiscoveredSoundbar(
    val ip: String,
    val latencyMs: Long
)

object FactoryPresets {
    val defaults: List<SoundPreset> = listOf(
        SoundPreset(
            id = "cinema_atmos",
            name = "Cinema Atmos",
            subtitle = "Surround + Sub +2 / Traseiros +2",
            soundEffect = SoundEffect.CINEMA,
            nightMode = false,
            drc = false,
            autoVolume = false,
            surroundSound = true,
            speakerLevels = SpeakerLevels(
                subwoofer = 2,
                center = 1,
                frontTop = 2,
                frontSide = 1,
                rear = 2,
                rearTop = 2,
                rearSide = 1
            ),
            tone = ToneSettings(treble = 1, mid = 0, bass = 1)
        ),
        SoundPreset(
            id = "madrugada",
            name = "Madrugada",
            subtitle = "Noturno + DRC + Sub -6 / Central +3",
            soundEffect = SoundEffect.CLEAR_VOICE_PRO,
            nightMode = true,
            drc = true,
            autoVolume = true,
            surroundSound = false,
            speakerLevels = SpeakerLevels(
                subwoofer = -6,
                center = 3,
                frontTop = 0,
                frontSide = 0,
                rear = -2,
                rearTop = -2,
                rearSide = -2
            ),
            tone = ToneSettings(treble = 0, mid = 2, bass = -2)
        ),
        SoundPreset(
            id = "musica_punch",
            name = "Música Punch",
            subtitle = "Music + Grave +2 / Sub +3",
            soundEffect = SoundEffect.MUSIC,
            nightMode = false,
            drc = false,
            autoVolume = false,
            surroundSound = true,
            speakerLevels = SpeakerLevels(
                subwoofer = 3,
                center = 0,
                frontTop = 0,
                frontSide = 1,
                rear = 1,
                rearTop = 0,
                rearSide = 1
            ),
            tone = ToneSettings(treble = 2, mid = 0, bass = 2)
        ),
        SoundPreset(
            id = "flat_zero",
            name = "Flat (0 dB)",
            subtitle = "Standard + Todos os canais zerados",
            soundEffect = SoundEffect.STANDARD,
            nightMode = false,
            drc = false,
            autoVolume = false,
            surroundSound = false,
            speakerLevels = SpeakerLevels(),
            tone = ToneSettings()
        )
    )
}
