package com.dawly.carlauncher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.dawly.carlauncher.data.model.PerformanceMode
import com.dawly.carlauncher.data.model.ScenicEnvironment
import java.util.Calendar
import kotlin.math.pow

@Composable
fun EgyptianSceneCanvas(
    environment: ScenicEnvironment,
    speedKmh: Int,
    performanceMode: PerformanceMode,
    modifier: Modifier = Modifier
) {
    val activeEnv = remember(environment) {
        if (environment == ScenicEnvironment.AUTO) {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            when (hour) {
                in 6..15 -> ScenicEnvironment.EGYPTIAN_DELTA
                in 16..19 -> ScenicEnvironment.DOWNTOWN_CAIRO
                else -> ScenicEnvironment.CAIRO_RING_ROAD
            }
        } else {
            environment
        }
    }

    var motionPhase by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(speedKmh, performanceMode) {
        var lastTime = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dtSec = ((now - lastTime) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastTime = now

            val speedFactor = 0.14f + (speedKmh.coerceIn(0, 180) / 65f)
            val perfScale = if (performanceMode == PerformanceMode.LITE) 0.5f else 1.0f
            motionPhase = (motionPhase + dtSec * speedFactor * perfScale) % 1f
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.44f
        val vanishX = w * 0.5f

        when (activeEnv) {
            ScenicEnvironment.DOWNTOWN_CAIRO -> drawDowntownCairo(w, h, horizonY, vanishX, motionPhase)
            ScenicEnvironment.EGYPTIAN_DELTA -> drawEgyptianDelta(w, h, horizonY, vanishX, motionPhase)
            ScenicEnvironment.CAIRO_RING_ROAD -> drawCairoRingRoad(w, h, horizonY, vanishX, motionPhase)
            ScenicEnvironment.COASTAL_NIGHT,
            ScenicEnvironment.AUTO -> drawCoastalNight(w, h, horizonY, vanishX, motionPhase)
        }

        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xCC040D10),
                    0.28f to Color(0x33040D10),
                    0.75f to Color(0x44040D10),
                    1.0f to Color(0xEE040D10)
                )
            )
        )
    }
}

private fun DrawScope.drawRoadBase(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    phase: Float,
    roadColor: Color,
    shoulderColor: Color,
    laneColor: Color
) {
    drawRect(
        color = shoulderColor,
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    val roadPath = Path().apply {
        moveTo(vanishX - w * 0.05f, horizonY)
        lineTo(vanishX + w * 0.05f, horizonY)
        lineTo(w * 0.84f, h)
        lineTo(w * 0.16f, h)
        close()
    }
    drawPath(roadPath, color = roadColor)

    val dashCount = 7
    for (i in 0 until dashCount) {
        val rawT = ((i.toFloat() / dashCount) + phase) % 1f
        val z1 = rawT.pow(2.2f)
        val z2 = (rawT + 0.07f).coerceAtMost(1f).pow(2.2f)

        val y1 = horizonY + (h - horizonY) * z1
        val y2 = horizonY + (h - horizonY) * z2
        val strokeW = (1.5f + 7f * z1)

        val leftX1 = vanishX - (w * 0.02f + w * 0.16f * z1)
        val leftX2 = vanishX - (w * 0.02f + w * 0.16f * z2)
        val rightX1 = vanishX + (w * 0.02f + w * 0.16f * z1)
        val rightX2 = vanishX + (w * 0.02f + w * 0.16f * z2)

        drawLine(laneColor.copy(alpha = (z1 * 1.2f).coerceIn(0.15f, 0.9f)), Offset(leftX1, y1), Offset(leftX2, y2), strokeW)
        drawLine(laneColor.copy(alpha = (z1 * 1.2f).coerceIn(0.15f, 0.9f)), Offset(rightX1, y1), Offset(rightX2, y2), strokeW)
    }
}

private fun DrawScope.drawDowntownCairo(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    phase: Float
) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF0A1622), Color(0xFF1A2A38), Color(0xFF3E342A)),
            endY = horizonY
        ),
        size = Size(w, horizonY)
    )

    val minaretX = vanishX + w * 0.09f
    drawRect(Color(0xFF152028), Offset(minaretX, horizonY - h * 0.16f), Size(w * 0.012f, h * 0.16f))
    drawCircle(Color(0xFF152028), radius = w * 0.016f, center = Offset(minaretX - w * 0.022f, horizonY - h * 0.04f))

    drawRoadBase(
        w, h, horizonY, vanishX, phase,
        roadColor = Color(0xFF141C21),
        shoulderColor = Color(0xFF1C2327),
        laneColor = Color(0xFFE6D5B8)
    )

    val count = 6
    for (i in 0 until count) {
        val rawT = ((i.toFloat() / count) + phase) % 1f
        val z = rawT.pow(2.1f)
        val baseY = horizonY + (h - horizonY) * z
        val bHeight = h * (0.14f + 0.44f * z)
        val bWidth = w * (0.04f + 0.14f * z)
        val roadEdgeOffset = w * (0.06f + 0.34f * z)

        val buildingColor = if (i % 2 == 0) Color(0xFF282420) else Color(0xFF1F2429)
        val windowGlow = Color(0xFFFFC978).copy(alpha = (0.35f + 0.45f * z).coerceAtMost(0.85f))

        val leftX = vanishX - roadEdgeOffset - bWidth
        drawRect(buildingColor, Offset(leftX, baseY - bHeight), Size(bWidth, bHeight))
        for (row in 1..3) {
            val wy = baseY - bHeight + (bHeight * 0.22f * row)
            drawRect(windowGlow, Offset(leftX + bWidth * 0.2f, wy), Size(bWidth * 0.22f, bHeight * 0.09f))
            drawRect(windowGlow, Offset(leftX + bWidth * 0.58f, wy), Size(bWidth * 0.22f, bHeight * 0.09f))
        }

        val rightX = vanishX + roadEdgeOffset
        drawRect(buildingColor, Offset(rightX, baseY - bHeight), Size(bWidth, bHeight))
        for (row in 1..3) {
            val wy = baseY - bHeight + (bHeight * 0.22f * row)
            drawRect(windowGlow, Offset(rightX + bWidth * 0.18f, wy), Size(bWidth * 0.22f, bHeight * 0.09f))
            drawRect(windowGlow, Offset(rightX + bWidth * 0.56f, wy), Size(bWidth * 0.22f, bHeight * 0.09f))
        }
    }
}

private fun DrawScope.drawEgyptianDelta(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    phase: Float
) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF071B24), Color(0xFF0E323D), Color(0xFF17494F)),
            endY = horizonY
        ),
        size = Size(w, horizonY)
    )

    drawRoadBase(
        w, h, horizonY, vanishX, phase,
        roadColor = Color(0xFF162024),
        shoulderColor = Color(0xFF0F2B1D),
        laneColor = Color(0xFF9DEBD4)
    )

    val canalPath = Path().apply {
        moveTo(vanishX - w * 0.14f, horizonY)
        lineTo(vanishX - w * 0.09f, horizonY)
        lineTo(w * 0.06f, h)
        lineTo(0f, h)
        close()
    }
    drawPath(canalPath, color = Color(0xFF0C3B47))

    val count = 7
    for (i in 0 until count) {
        val rawT = ((i.toFloat() / count) + phase) % 1f
        val z = rawT.pow(2.0f)
        val baseY = horizonY + (h - horizonY) * z
        val trunkH = h * (0.09f + 0.34f * z)
        val trunkW = (3f + 12f * z)
        val roadEdgeOffset = w * (0.07f + 0.35f * z)

        listOf(vanishX - roadEdgeOffset, vanishX + roadEdgeOffset).forEach { px ->
            drawLine(
                color = Color(0xFF2B2118),
                start = Offset(px, baseY),
                end = Offset(px, baseY - trunkH),
                strokeWidth = trunkW
            )
            val crownY = baseY - trunkH
            val frondR = w * (0.025f + 0.075f * z)
            drawCircle(
                color = Color(0xFF0D3D2A),
                radius = frondR,
                center = Offset(px, crownY)
            )
            drawCircle(
                color = Color(0xFF16573D).copy(alpha = 0.7f),
                radius = frondR * 0.65f,
                center = Offset(px - frondR * 0.3f, crownY - frondR * 0.2f)
            )
        }
    }
}

private fun DrawScope.drawCairoRingRoad(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    phase: Float
) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF050C14), Color(0xFF102030), Color(0xFF1E2D3B)),
            endY = horizonY
        ),
        size = Size(w, horizonY)
    )

    drawRoadBase(
        w, h, horizonY, vanishX, phase,
        roadColor = Color(0xFF12181E),
        shoulderColor = Color(0xFF1B232B),
        laneColor = Color(0xFF00E5FF)
    )

    val count = 6
    for (i in 0 until count) {
        val rawT = ((i.toFloat() / count) + phase) % 1f
        val z = rawT.pow(2.2f)
        val baseY = horizonY + (h - horizonY) * z
        val poleH = h * (0.12f + 0.36f * z)
        val roadEdgeOffset = w * (0.06f + 0.34f * z)

        val towerW = w * (0.05f + 0.14f * z)
        val towerH = h * (0.16f + 0.42f * z)
        drawRect(Color(0xFF3A2320), Offset(vanishX - roadEdgeOffset - towerW * 1.15f, baseY - towerH), Size(towerW, towerH))
        drawRect(Color(0xFF33201E), Offset(vanishX + roadEdgeOffset + towerW * 0.15f, baseY - towerH), Size(towerW, towerH))

        listOf(vanishX - roadEdgeOffset, vanishX + roadEdgeOffset).forEach { lx ->
            drawLine(Color(0xFF5A6B78), Offset(lx, baseY), Offset(lx, baseY - poleH), strokeWidth = 2f + 4f * z)
            drawCircle(
                color = Color(0xFFFFD580).copy(alpha = (0.4f + 0.6f * z).coerceAtMost(1f)),
                radius = 3f + 9f * z,
                center = Offset(lx, baseY - poleH)
            )
        }
    }
}

private fun DrawScope.drawCoastalNight(
    w: Float,
    h: Float,
    horizonY: Float,
    vanishX: Float,
    phase: Float
) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF050E17), Color(0xFF0B2235), Color(0xFF13384C)),
            endY = horizonY
        ),
        size = Size(w, horizonY)
    )

    drawRoadBase(
        w, h, horizonY, vanishX, phase,
        roadColor = Color(0xFF111B24),
        shoulderColor = Color(0xFF0A2433),
        laneColor = Color(0xFF5CE1E6)
    )

    val count = 8
    for (i in 0 until count) {
        val rawT = ((i.toFloat() / count) + phase) % 1f
        val z = rawT.pow(2.1f)
        val baseY = horizonY + (h - horizonY) * z
        val postH = h * (0.04f + 0.12f * z)
        val offset = w * (0.06f + 0.34f * z)

        drawRoundRect(
            color = Color(0xFF3EE8B5).copy(alpha = (0.3f + 0.5f * z).coerceAtMost(0.9f)),
            topLeft = Offset(vanishX - offset, baseY - postH),
            size = Size(3f + 5f * z, postH),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFF3EE8B5).copy(alpha = (0.3f + 0.5f * z).coerceAtMost(0.9f)),
            topLeft = Offset(vanishX + offset, baseY - postH),
            size = Size(3f + 5f * z, postH),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}
