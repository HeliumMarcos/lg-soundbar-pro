package com.s95tr.controller.model

/**
 * Classificação detalhada do codec e layout de canais de áudio recebidos pela soundbar.
 * Combina o campo bruto `s_audio_source`, `PLAY_INFO.i_stream_type` e flags de DSP
 * (`b_enable_dialog` para DTS:X) para exibir a maior precisão suportada pelo firmware LG.
 */
data class AudioStreamInfo(
    val rawSource: String = "PCM",
    val streamType: Int = 0,
    val codecLabel: String = "PCM",
    val detailLabel: String = "LPCM",
    val channelHint: String = "2.0 / LPCM",
    val isSpatial3D: Boolean = false,
    val isDolby: Boolean = false,
    val isDts: Boolean = false
) {
    companion object {
        fun parse(
            rawSource: String,
            streamType: Int = 0,
            dialogControlAvailable: Boolean = false
        ): AudioStreamInfo {
            val clean = rawSource.trim()
            val upper = clean.uppercase()

            return when {
                upper.contains("ATMOS") && upper.contains("TRUEHD") -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "Dolby Atmos",
                    detailLabel = "TrueHD Lossless",
                    channelHint = "Objeto 3D",
                    isSpatial3D = true,
                    isDolby = true
                )

                upper.contains("ATMOS") -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "Dolby Atmos",
                    detailLabel = if (upper.contains("DD+") || upper.contains("EAC3") || upper.contains("E-AC-3")) {
                        "E-AC-3 JOC"
                    } else {
                        "Atmos"
                    },
                    channelHint = "Objeto 3D",
                    isSpatial3D = true,
                    isDolby = true
                )

                upper.contains("TRUEHD") || upper.contains("TRUE HD") -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "Dolby TrueHD",
                    detailLabel = "Lossless",
                    channelHint = "5.1 / 7.1",
                    isDolby = true
                )

                upper.contains("DD+") || upper.contains("DDP") || upper.contains("DIGITAL PLUS") ||
                    upper.contains("EAC3") || upper.contains("E-AC-3") || upper.contains("E-AC3") -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "Dolby Digital+",
                    detailLabel = "E-AC-3",
                    channelHint = "5.1 / 7.1",
                    isDolby = true
                )

                upper.contains("AC3") || upper.contains("AC-3") || upper == "DOLBY DIGITAL" -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "Dolby Digital",
                    detailLabel = "AC-3",
                    channelHint = "5.1",
                    isDolby = true
                )

                upper.contains("DOLBY") -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "Dolby Audio",
                    detailLabel = "AC-3 / E-AC-3",
                    channelHint = "Surround",
                    isDolby = true
                )

                upper.contains("DTS:X") || upper.contains("DTSX") || upper.contains("DTS X") || dialogControlAvailable -> AudioStreamInfo(
                    rawSource = clean.ifEmpty { "DTS:X" },
                    streamType = streamType,
                    codecLabel = "DTS:X",
                    detailLabel = "Imersivo",
                    channelHint = "Objeto 3D",
                    isSpatial3D = true,
                    isDts = true
                )

                upper.contains("DTS-HD") || upper.contains("DTS HD") || upper.contains("MA") -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "DTS-HD MA",
                    detailLabel = "Lossless",
                    channelHint = "5.1 / 7.1",
                    isDts = true
                )

                upper.contains("DTS") -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "DTS Digital",
                    detailLabel = "DTS Core",
                    channelHint = "5.1",
                    isDts = true
                )

                upper.contains("MULTI") && upper.contains("PCM") -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = "Multi-Ch PCM",
                    detailLabel = "LPCM",
                    channelHint = "5.1 / 7.1"
                )

                upper.contains("PCM") || upper.isEmpty() -> AudioStreamInfo(
                    rawSource = clean.ifEmpty { "PCM" },
                    streamType = streamType,
                    codecLabel = "PCM",
                    detailLabel = "LPCM",
                    channelHint = "2.0"
                )

                else -> AudioStreamInfo(
                    rawSource = clean,
                    streamType = streamType,
                    codecLabel = clean,
                    detailLabel = "Áudio",
                    channelHint = "Auto"
                )
            }
        }
    }
}
