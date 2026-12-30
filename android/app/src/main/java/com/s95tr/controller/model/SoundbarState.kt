package com.s95tr.controller.model

enum class SoundEffect(
    val id: Int,
    val label: String,
    val description: String
) {
    AI_SOUND_PRO(19, "AI Sound Pro", "Otimiza automaticamente o som em tempo real"),
    STANDARD(0, "Standard", "Som padrão equilibrado para todo o conteúdo"),
    CINEMA(7, "Cinema", "Som surround envolvente para filmes e séries"),
    CLEAR_VOICE_PRO(26, "Clear Voice Pro", "Vozes mais claras e distintas"),
    SPORTS(21, "Sports", "Otimizado para eventos esportivos e estádio"),
    MUSIC(6, "Music", "Otimizado para músicas com foco estéreo"),
    GAME(22, "Game", "Efeitos sonoros vívidos e baixa latência"),
    BASS_BLAST(14, "Bass Blast", "Graves aprimorados com ressonância profunda");

    companion object {
        fun fromId(id: Int): SoundEffect = entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

enum class InputSource(
    val id: Int,
    val label: String,
    val aliases: Set<Int> = emptySet()
) {
    WIFI(0, "Wi-Fi"),
    BLUETOOTH(1, "Bluetooth"),
    HDMI(6, "HDMI In"),
    OPTICAL_HDMI_ARC(15, "Optical/ARC", aliases = setOf(7, 15, 20)),
    USB(19, "USB", aliases = setOf(18, 19));

    companion object {
        fun fromId(id: Int): InputSource =
            entries.firstOrNull { it.id == id || id in it.aliases } ?: OPTICAL_HDMI_ARC
    }
}

data class SpeakerLevels(
    val subwoofer: Int = 0,  // -15..+6 dB
    val center: Int = 0,     //  -6..+6 dB
    val frontTop: Int = 0,   //  -6..+6 dB
    val frontSide: Int = 0,  //  -6..+6 dB
    val rear: Int = 0,       //  -6..+6 dB
    val rearTop: Int = 0,    //  -6..+6 dB
    val rearSide: Int = 0    //  -6..+6 dB
)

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
    val backLight: Int = 0
)

data class SoundbarState(
    val deviceName: String = "LG S95TR Soundbar",
    val isPoweredOn: Boolean = true,
    val activeAudioFormat: String = "PCM",
    val volume: Int = 18,
    val volumeMin: Int = 0,
    val volumeMax: Int = 100,
    val isMuted: Boolean = false,
    val inputSource: InputSource = InputSource.OPTICAL_HDMI_ARC,
    val soundEffect: SoundEffect = SoundEffect.CINEMA,
    val nightMode: Boolean = false,
    val wowConnected: Boolean = false,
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
    val tone: ToneSettings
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
