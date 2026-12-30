package com.s95tr.controller.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.s95tr.controller.model.SpeakerChannel
import com.s95tr.controller.ui.theme.AccentIndigo
import com.s95tr.controller.ui.theme.AccentPeriwinkle
import com.s95tr.controller.ui.theme.BgDark
import com.s95tr.controller.ui.theme.StatusAmber
import com.s95tr.controller.ui.theme.StatusGreen
import com.s95tr.controller.ui.theme.SurfaceCard
import com.s95tr.controller.ui.theme.SurfaceCardElevated
import com.s95tr.controller.ui.theme.TextPrimary
import com.s95tr.controller.ui.theme.TextSecondary
import kotlin.math.hypot

/**
 * Mapa Acústico interativo (estilo audiophile top-down).
 * - Visual polido com ondas acústicas direcionais, chassis detalhado da barra e sofá.
 * - Permite tocar em qualquer alto-falante (incluindo Frontais E/D de referência).
 * - Distingue claramente (3) Atmos L/R, (4) Central superior de voz e (5) Surround laterais.
 */
@Composable
fun SpeakerMapCard(
    activeChannel: SpeakerChannel?,
    activeDb: Int?,
    supportedChannels: List<SpeakerChannel>,
    onChannelSelected: (SpeakerChannel) -> Unit
) {
    val hasRear = supportedChannels.any {
        it == SpeakerChannel.REAR || it == SpeakerChannel.REAR_TOP || it == SpeakerChannel.REAR_SIDE
    }
    val hasFrontSide = SpeakerChannel.FRONT_SIDE in supportedChannels
    val hasFrontTop = SpeakerChannel.FRONT_TOP in supportedChannels
    val hasRearTop = SpeakerChannel.REAR_TOP in supportedChannels
    val hasRearSide = SpeakerChannel.REAR_SIDE in supportedChannels

    val density = LocalDensity.current
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var frontLrSelected by remember(activeChannel) { mutableStateOf(false) }

    val cyanRef = Color(0xFF38BDF8)

    val activeDescription = when {
        frontLrSelected -> "① Frontais E/D • Referência fixa 0 dB (Volume geral)"
        activeChannel == SpeakerChannel.SUBWOOFER -> "⑥ Subwoofer • Subgrave dedicado (-15 a +6 dB)"
        activeChannel == SpeakerChannel.CENTER -> "② Central + ④ Central superior • Projeção de vozes"
        activeChannel == SpeakerChannel.FRONT_TOP -> "③ Superiores E/D • Camada Atmos frontal"
        activeChannel == SpeakerChannel.FRONT_SIDE -> "⑤ Laterais E/D • Surround lateral da barra"
        activeChannel == SpeakerChannel.REAR -> "⑧ Traseiros frontais • Surround direcionado ao ouvinte"
        activeChannel == SpeakerChannel.REAR_TOP -> "⑦ Superiores traseiros • Camada Atmos traseira"
        activeChannel == SpeakerChannel.REAR_SIDE -> "⑨ Laterais traseiros • Abertura surround traseira"
        else -> "Toque em qualquer alto-falante no mapa para ajustar"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f)),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mapa Acústico",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                val badgeBg = when {
                    frontLrSelected -> cyanRef.copy(alpha = 0.18f)
                    activeChannel == SpeakerChannel.SUBWOOFER -> StatusGreen.copy(alpha = 0.18f)
                    activeChannel != null -> AccentIndigo.copy(alpha = 0.32f)
                    else -> SurfaceCardElevated
                }
                val badgeFg = when {
                    frontLrSelected -> cyanRef
                    activeChannel == SpeakerChannel.SUBWOOFER -> StatusGreen
                    activeChannel != null -> AccentPeriwinkle
                    else -> TextSecondary
                }
                val badgeText = when {
                    frontLrSelected -> "Frontais E/D • Ref. 0 dB"
                    activeChannel != null && activeDb != null -> {
                        val dbStr = if (activeDb > 0) "+$activeDb dB" else "$activeDb dB"
                        "${activeChannel.label.replace("Alto-falante ", "")} • $dbStr"
                    }
                    else -> "Interativo"
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Surface(
                color = BgDark.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.04f))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(184.dp)
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(supportedChannels, canvasSize) {
                            detectTapGestures { tap ->
                                if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                                val w = canvasSize.width.toFloat()
                                val h = canvasSize.height.toFloat()
                                val cx = w / 2f
                                val barW = w * 0.48f
                                val barH = with(density) { 20.dp.toPx() }
                                val barLeft = cx - barW / 2f
                                val barTop = h * 0.25f
                                val upOffset = with(density) { 16.dp.toPx() }
                                val sideOffset = with(density) { 17.dp.toPx() }
                                val rearUpOffset = with(density) { 18.dp.toPx() }
                                val rearSideOffset = with(density) { 18.dp.toPx() }
                                val hitRadius = with(density) { 30.dp.toPx() }

                                val targets = mutableListOf<Pair<SpeakerChannel?, Offset>>()
                                targets += null to Offset(barLeft + barW * 0.16f, barTop + barH * 0.5f)
                                targets += null to Offset(barLeft + barW * 0.84f, barTop + barH * 0.5f)

                                if (SpeakerChannel.SUBWOOFER in supportedChannels) {
                                    targets += SpeakerChannel.SUBWOOFER to Offset(w * 0.12f, h * 0.46f)
                                }
                                if (SpeakerChannel.CENTER in supportedChannels) {
                                    targets += SpeakerChannel.CENTER to Offset(cx, barTop + barH * 0.5f)
                                    targets += SpeakerChannel.CENTER to Offset(cx, barTop - upOffset)
                                }
                                if (hasFrontTop) {
                                    targets += SpeakerChannel.FRONT_TOP to Offset(barLeft + barW * 0.22f, barTop - upOffset)
                                    targets += SpeakerChannel.FRONT_TOP to Offset(barLeft + barW * 0.78f, barTop - upOffset)
                                }
                                if (hasFrontSide) {
                                    targets += SpeakerChannel.FRONT_SIDE to Offset(barLeft - sideOffset, barTop + barH * 0.5f)
                                    targets += SpeakerChannel.FRONT_SIDE to Offset(barLeft + barW + sideOffset, barTop + barH * 0.5f)
                                }
                                if (hasRear) {
                                    val rearY = h * 0.78f
                                    val rearLeftX = w * 0.21f
                                    val rearRightX = w * 0.79f
                                    if (hasRearTop) {
                                        targets += SpeakerChannel.REAR_TOP to Offset(rearLeftX, rearY - rearUpOffset)
                                        targets += SpeakerChannel.REAR_TOP to Offset(rearRightX, rearY - rearUpOffset)
                                    }
                                    if (SpeakerChannel.REAR in supportedChannels) {
                                        targets += SpeakerChannel.REAR to Offset(rearLeftX + rearSideOffset, rearY)
                                        targets += SpeakerChannel.REAR to Offset(rearRightX - rearSideOffset, rearY)
                                    }
                                    if (hasRearSide) {
                                        targets += SpeakerChannel.REAR_SIDE to Offset(rearLeftX - rearSideOffset, rearY)
                                        targets += SpeakerChannel.REAR_SIDE to Offset(rearRightX + rearSideOffset, rearY)
                                    }
                                }

                                val nearest = targets
                                    .map { (ch, pt) -> ch to hypot(tap.x - pt.x, tap.y - pt.y) }
                                    .minByOrNull { it.second }
                                if (nearest != null && nearest.second <= hitRadius) {
                                    val ch = nearest.first
                                    if (ch == null) {
                                        frontLrSelected = true
                                    } else {
                                        frontLrSelected = false
                                        onChannelSelected(ch)
                                    }
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f

                    val dimDot = Color(0xFF535B6E)
                    val chassisFill = Color(0xFF232834)
                    val chassisStroke = Color.White.copy(alpha = 0.12f)
                    val activeColor = AccentPeriwinkle
                    val voiceUpColor = StatusAmber
                    val subColor = StatusGreen

                    // Campo sonoro sutil (anéis concêntricos)
                    drawOval(
                        color = Color.White.copy(alpha = 0.045f),
                        topLeft = Offset(w * 0.09f, h * 0.22f),
                        size = Size(w * 0.82f, h * 0.64f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.03f),
                        topLeft = Offset(w * 0.22f, h * 0.34f),
                        size = Size(w * 0.56f, h * 0.40f),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // Sofá / Posição de audição estilizado
                    val couchW = 54.dp.toPx()
                    val couchH = 28.dp.toPx()
                    val couchLeft = cx - couchW / 2f
                    val couchTop = h * 0.52f
                    // Assento
                    drawRoundRect(
                        color = Color(0xFF262C3A),
                        topLeft = Offset(couchLeft, couchTop),
                        size = Size(couchW, couchH),
                        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx())
                    )
                    // Encosto traseiro do sofá
                    drawRoundRect(
                        color = Color(0xFF32394A),
                        topLeft = Offset(couchLeft + 4.dp.toPx(), couchTop + couchH - 8.dp.toPx()),
                        size = Size(couchW - 8.dp.toPx(), 8.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    // Braços laterais
                    drawRoundRect(
                        color = Color(0xFF32394A),
                        topLeft = Offset(couchLeft - 4.dp.toPx(), couchTop + 4.dp.toPx()),
                        size = Size(7.dp.toPx(), couchH - 6.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color(0xFF32394A),
                        topLeft = Offset(couchLeft + couchW - 3.dp.toPx(), couchTop + 4.dp.toPx()),
                        size = Size(7.dp.toPx(), couchH - 6.dp.toPx()),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )

                    // Chassis da Soundbar
                    val barW = w * 0.48f
                    val barH = 20.dp.toPx()
                    val barLeft = cx - barW / 2f
                    val barTop = h * 0.25f
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF2E3444), chassisFill)),
                        topLeft = Offset(barLeft, barTop),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                    )
                    drawRoundRect(
                        color = chassisStroke,
                        topLeft = Offset(barLeft, barTop),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )

                    // (1) Frontais E/D (Left & Right front-firing)
                    val frontL = Offset(barLeft + barW * 0.16f, barTop + barH * 0.5f)
                    val frontR = Offset(barLeft + barW * 0.84f, barTop + barH * 0.5f)
                    drawDriverNode(frontL, if (frontLrSelected) cyanRef else cyanRef.copy(alpha = 0.45f), frontLrSelected)
                    drawDriverNode(frontR, if (frontLrSelected) cyanRef else cyanRef.copy(alpha = 0.45f), frontLrSelected)
                    if (frontLrSelected) {
                        drawAcousticWave(frontL, cyanRef, startAngle = 55f, sweepAngle = 70f)
                        drawAcousticWave(frontR, cyanRef, startAngle = 55f, sweepAngle = 70f)
                    }

                    // (2) Central frontal
                    val centerPos = Offset(cx, barTop + barH * 0.5f)
                    val centerActive = !frontLrSelected && activeChannel == SpeakerChannel.CENTER
                    drawDriverNode(centerPos, if (centerActive) activeColor else dimDot, centerActive)
                    if (centerActive) {
                        drawAcousticWave(centerPos, activeColor, startAngle = 55f, sweepAngle = 70f)
                    }

                    // (4) Central superior (up-firing voz) + (3) Atmos E/D
                    if (hasFrontTop) {
                        val upY = barTop - 16.dp.toPx()
                        val centerUpPos = Offset(cx, upY)
                        drawDriverNode(
                            centerUpPos,
                            if (centerActive) voiceUpColor else dimDot.copy(alpha = 0.8f),
                            centerActive,
                            radiusDp = 5.5f
                        )
                        if (centerActive) {
                            drawAcousticWave(centerUpPos, voiceUpColor, startAngle = 235f, sweepAngle = 70f)
                        }

                        val topActive = !frontLrSelected && activeChannel == SpeakerChannel.FRONT_TOP
                        val topL = Offset(barLeft + barW * 0.22f, upY)
                        val topR = Offset(barLeft + barW * 0.78f, upY)
                        drawDriverNode(topL, if (topActive) activeColor else dimDot, topActive)
                        drawDriverNode(topR, if (topActive) activeColor else dimDot, topActive)
                        if (topActive) {
                            drawAcousticWave(topL, activeColor, startAngle = 235f, sweepAngle = 70f)
                            drawAcousticWave(topR, activeColor, startAngle = 235f, sweepAngle = 70f)
                        }
                    }

                    // (5) Surround laterais E/D na barra
                    if (hasFrontSide) {
                        val sideActive = !frontLrSelected && activeChannel == SpeakerChannel.FRONT_SIDE
                        val sideL = Offset(barLeft - 17.dp.toPx(), barTop + barH * 0.5f)
                        val sideR = Offset(barLeft + barW + 17.dp.toPx(), barTop + barH * 0.5f)
                        drawDriverNode(sideL, if (sideActive) activeColor else dimDot, sideActive)
                        drawDriverNode(sideR, if (sideActive) activeColor else dimDot, sideActive)
                        if (sideActive) {
                            drawAcousticWave(sideL, activeColor, startAngle = 145f, sweepAngle = 70f)
                            drawAcousticWave(sideR, activeColor, startAngle = -35f, sweepAngle = 70f)
                        }
                    }

                    // (6) Subwoofer (esquerda)
                    val subActive = !frontLrSelected && activeChannel == SpeakerChannel.SUBWOOFER
                    val subW = 26.dp.toPx()
                    val subH = 38.dp.toPx()
                    val subCenter = Offset(w * 0.12f, h * 0.46f)
                    drawRoundRect(
                        color = if (subActive) subColor.copy(alpha = 0.24f) else chassisFill,
                        topLeft = Offset(subCenter.x - subW / 2f, subCenter.y - subH / 2f),
                        size = Size(subW, subH),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
                    )
                    drawRoundRect(
                        color = if (subActive) subColor else chassisStroke,
                        topLeft = Offset(subCenter.x - subW / 2f, subCenter.y - subH / 2f),
                        size = Size(subW, subH),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                    drawDriverNode(subCenter, if (subActive) subColor else dimDot, subActive)

                    // Caixas traseiras (se suportado pelo modelo)
                    if (hasRear) {
                        val rearY = h * 0.78f
                        val rearLeftX = w * 0.21f
                        val rearRightX = w * 0.79f
                        val boxW = 24.dp.toPx()
                        val boxH = 24.dp.toPx()

                        listOf(rearLeftX, rearRightX).forEachIndexed { idx, rx ->
                            val isLeft = idx == 0
                            drawRoundRect(
                                color = chassisFill,
                                topLeft = Offset(rx - boxW / 2f, rearY - boxH / 2f),
                                size = Size(boxW, boxH),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                            drawRoundRect(
                                color = chassisStroke,
                                topLeft = Offset(rx - boxW / 2f, rearY - boxH / 2f),
                                size = Size(boxW, boxH),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )

                            // (7) Atmos superior traseiro
                            if (hasRearTop) {
                                val rtActive = !frontLrSelected && activeChannel == SpeakerChannel.REAR_TOP
                                val rtPos = Offset(rx, rearY - 18.dp.toPx())
                                drawDriverNode(rtPos, if (rtActive) activeColor else dimDot, rtActive)
                                if (rtActive) {
                                    drawAcousticWave(rtPos, activeColor, startAngle = 235f, sweepAngle = 70f)
                                }
                            }

                            // (8) Traseiro frontal (voltado ao ouvinte)
                            val rearActive = !frontLrSelected && activeChannel == SpeakerChannel.REAR
                            val innerOffset = if (isLeft) 18.dp.toPx() else -18.dp.toPx()
                            val rPos = Offset(rx + innerOffset, rearY)
                            drawDriverNode(rPos, if (rearActive) activeColor else dimDot, rearActive)
                            if (rearActive) {
                                drawAcousticWave(
                                    rPos,
                                    activeColor,
                                    startAngle = if (isLeft) -35f else 145f,
                                    sweepAngle = 70f
                                )
                            }

                            // (9) Lateral traseiro (voltado para fora)
                            if (hasRearSide) {
                                val rsActive = !frontLrSelected && activeChannel == SpeakerChannel.REAR_SIDE
                                val outerOffset = if (isLeft) -18.dp.toPx() else 18.dp.toPx()
                                val rsPos = Offset(rx + outerOffset, rearY)
                                drawDriverNode(rsPos, if (rsActive) activeColor else dimDot, rsActive)
                                if (rsActive) {
                                    drawAcousticWave(
                                        rsPos,
                                        activeColor,
                                        startAngle = if (isLeft) 145f else -35f,
                                        sweepAngle = 70f
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = activeDescription,
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    frontLrSelected -> cyanRef
                    activeChannel == SpeakerChannel.SUBWOOFER -> StatusGreen
                    activeChannel != null -> AccentPeriwinkle
                    else -> TextSecondary
                }
            )
        }
    }
}

private fun DrawScope.drawDriverNode(
    center: Offset,
    color: Color,
    active: Boolean,
    radiusDp: Float = 6f
) {
    val r = radiusDp.dp.toPx()
    if (active) {
        drawCircle(color = color.copy(alpha = 0.20f), radius = r * 2.4f, center = center)
        drawCircle(color = color.copy(alpha = 0.38f), radius = r * 1.55f, center = center)
    }
    drawCircle(color = color, radius = r, center = center)
    if (active) {
        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = r * 0.35f, center = center)
    }
}

private fun DrawScope.drawAcousticWave(
    center: Offset,
    color: Color,
    startAngle: Float,
    sweepAngle: Float
) {
    listOf(14.dp.toPx() to 0.65f, 21.dp.toPx() to 0.32f).forEach { (radius, alpha) ->
        drawArc(
            color = color.copy(alpha = alpha),
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
