package com.s95tr.controller.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s95tr.controller.model.SpeakerChannel
import com.s95tr.controller.ui.theme.AccentIndigo
import com.s95tr.controller.ui.theme.AccentPeriwinkle
import com.s95tr.controller.ui.theme.StatusAmber
import com.s95tr.controller.ui.theme.StatusGreen
import com.s95tr.controller.ui.theme.SurfaceCard
import com.s95tr.controller.ui.theme.SurfaceCardElevated
import com.s95tr.controller.ui.theme.TextPrimary
import com.s95tr.controller.ui.theme.TextSecondary

/**
 * Mapa visual top-down dos alto-falantes da soundbar.
 * Distingue claramente:
 *  - (1) Frontais E/D (referência)
 *  - (2) Central frontal
 *  - (3) Atmos superiores E/D (up-firing L/R)
 *  - (4) Central superior (up-firing de voz — distinto dos Atmos E/D)
 *  - (5) Surround laterais E/D (side-firing na barra)
 *  - (6) Subwoofer
 *  - (7) Atmos superiores traseiros
 *  - (8) Traseiros frontais
 *  - (9) Laterais traseiros
 */
@Composable
fun SpeakerMapCard(
    activeChannel: SpeakerChannel?,
    activeDb: Int?,
    supportedChannels: List<SpeakerChannel>
) {
    val hasRear = supportedChannels.any {
        it == SpeakerChannel.REAR || it == SpeakerChannel.REAR_TOP || it == SpeakerChannel.REAR_SIDE
    }
    val hasFrontSide = SpeakerChannel.FRONT_SIDE in supportedChannels
    val hasFrontTop = SpeakerChannel.FRONT_TOP in supportedChannels
    val hasRearTop = SpeakerChannel.REAR_TOP in supportedChannels
    val hasRearSide = SpeakerChannel.REAR_SIDE in supportedChannels

    val activeDescription = when (activeChannel) {
        SpeakerChannel.SUBWOOFER -> "⑥ Subwoofer (subgrave dedicado)"
        SpeakerChannel.CENTER -> "② Central + ④ Central superior (vozes projetadas)"
        SpeakerChannel.FRONT_TOP -> "③ Superiores E/D (Atmos teto frontal)"
        SpeakerChannel.FRONT_SIDE -> "⑤ Laterais E/D (surround lateral da barra)"
        SpeakerChannel.REAR -> "⑧ Traseiros frontais (direcionados ao ouvinte)"
        SpeakerChannel.REAR_TOP -> "⑦ Superiores traseiros (Atmos teto traseiro)"
        SpeakerChannel.REAR_SIDE -> "⑨ Laterais traseiros (abertura surround traseira)"
        null -> "Toque ou arraste um slider para destacar os alto-falantes"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mapa Acústico",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                if (activeChannel != null && activeDb != null) {
                    Surface(
                        color = AccentIndigo.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        val dbText = if (activeDb > 0) "+$activeDb dB" else "$activeDb dB"
                        Text(
                            text = "${activeChannel.label}: $dbText",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = AccentPeriwinkle
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
            ) {
                val w = size.width
                val h = size.height
                val cx = w / 2f

                val dimColor = Color(0xFF3A4050)
                val bodyColor = SurfaceCardElevated
                val activeColor = AccentPeriwinkle
                val voiceUpColor = StatusAmber
                val subColor = StatusGreen

                // Anel sutil do campo surround
                drawOval(
                    color = Color.White.copy(alpha = 0.05f),
                    topLeft = Offset(w * 0.10f, h * 0.24f),
                    size = Size(w * 0.80f, h * 0.62f),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Corpo da Soundbar (topo centro)
                val barW = w * 0.44f
                val barH = 18.dp.toPx()
                val barLeft = cx - barW / 2f
                val barTop = h * 0.24f
                drawRoundRect(
                    color = bodyColor,
                    topLeft = Offset(barLeft, barTop),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )

                // (1) Frontais E/D (referência)
                drawSpeakerDot(Offset(barLeft + barW * 0.18f, barTop + barH * 0.5f), dimColor, active = false)
                drawSpeakerDot(Offset(barLeft + barW * 0.82f, barTop + barH * 0.5f), dimColor, active = false)

                // (2) Central frontal
                val centerActive = activeChannel == SpeakerChannel.CENTER
                drawSpeakerDot(
                    Offset(cx, barTop + barH * 0.5f),
                    if (centerActive) activeColor else dimColor,
                    active = centerActive
                )

                // (4) Central superior (up-firing de voz — distinto de (3))
                if (hasFrontTop) {
                    drawSpeakerDot(
                        Offset(cx, barTop - 13.dp.toPx()),
                        if (centerActive) voiceUpColor else dimColor.copy(alpha = 0.7f),
                        active = centerActive,
                        radiusDp = 5.5f
                    )
                    // (3) Atmos superiores E/D (up-firing L/R)
                    val topActive = activeChannel == SpeakerChannel.FRONT_TOP
                    drawSpeakerDot(
                        Offset(barLeft + barW * 0.22f, barTop - 13.dp.toPx()),
                        if (topActive) activeColor else dimColor,
                        active = topActive
                    )
                    drawSpeakerDot(
                        Offset(barLeft + barW * 0.78f, barTop - 13.dp.toPx()),
                        if (topActive) activeColor else dimColor,
                        active = topActive
                    )
                }

                // (5) Surround laterais E/D na barra
                if (hasFrontSide) {
                    val sideActive = activeChannel == SpeakerChannel.FRONT_SIDE
                    drawSpeakerDot(
                        Offset(barLeft - 14.dp.toPx(), barTop + barH * 0.5f),
                        if (sideActive) activeColor else dimColor,
                        active = sideActive
                    )
                    drawSpeakerDot(
                        Offset(barLeft + barW + 14.dp.toPx(), barTop + barH * 0.5f),
                        if (sideActive) activeColor else dimColor,
                        active = sideActive
                    )
                }

                // (6) Subwoofer (esquerda)
                val subActive = activeChannel == SpeakerChannel.SUBWOOFER
                val subW = 24.dp.toPx()
                val subH = 34.dp.toPx()
                val subCenter = Offset(w * 0.13f, h * 0.44f)
                drawRoundRect(
                    color = if (subActive) subColor.copy(alpha = 0.28f) else bodyColor,
                    topLeft = Offset(subCenter.x - subW / 2f, subCenter.y - subH / 2f),
                    size = Size(subW, subH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawSpeakerDot(subCenter, if (subActive) subColor else dimColor, active = subActive)

                // Sofá / Ouvinte no centro
                val couchW = 46.dp.toPx()
                val couchH = 28.dp.toPx()
                drawRoundRect(
                    color = Color(0xFF2A303D),
                    topLeft = Offset(cx - couchW / 2f, h * 0.54f),
                    size = Size(couchW, couchH),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )

                // Caixas traseiras (se suportado pelo modelo)
                if (hasRear) {
                    val rearY = h * 0.78f
                    val rearLeftX = w * 0.22f
                    val rearRightX = w * 0.78f
                    val boxW = 22.dp.toPx()
                    val boxH = 22.dp.toPx()

                    listOf(rearLeftX, rearRightX).forEachIndexed { idx, rx ->
                        val isLeft = idx == 0
                        drawRoundRect(
                            color = bodyColor,
                            topLeft = Offset(rx - boxW / 2f, rearY - boxH / 2f),
                            size = Size(boxW, boxH),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        )

                        // (7) Atmos superior traseiro
                        if (hasRearTop) {
                            val rtActive = activeChannel == SpeakerChannel.REAR_TOP
                            drawSpeakerDot(
                                Offset(rx, rearY - 16.dp.toPx()),
                                if (rtActive) activeColor else dimColor,
                                active = rtActive
                            )
                        }

                        // (8) Traseiro frontal (voltado para o ouvinte)
                        val rearActive = activeChannel == SpeakerChannel.REAR
                        val innerOffset = if (isLeft) 16.dp.toPx() else -16.dp.toPx()
                        drawSpeakerDot(
                            Offset(rx + innerOffset, rearY),
                            if (rearActive) activeColor else dimColor,
                            active = rearActive
                        )

                        // (9) Lateral traseiro (voltado para fora)
                        if (hasRearSide) {
                            val rsActive = activeChannel == SpeakerChannel.REAR_SIDE
                            val outerOffset = if (isLeft) -16.dp.toPx() else 16.dp.toPx()
                            drawSpeakerDot(
                                Offset(rx + outerOffset, rearY),
                                if (rsActive) activeColor else dimColor,
                                active = rsActive
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = activeDescription,
                style = MaterialTheme.typography.bodySmall,
                color = if (activeChannel != null) AccentPeriwinkle else TextSecondary
            )
        }
    }
}

private fun DrawScope.drawSpeakerDot(
    center: Offset,
    color: Color,
    active: Boolean,
    radiusDp: Float = 6f
) {
    val r = radiusDp.dp.toPx()
    if (active) {
        drawCircle(color = color.copy(alpha = 0.22f), radius = r * 2.2f, center = center)
        drawCircle(color = color.copy(alpha = 0.40f), radius = r * 1.45f, center = center)
    }
    drawCircle(color = color, radius = r, center = center)
}
