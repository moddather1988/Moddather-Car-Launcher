package com.dawly.carlauncher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawly.carlauncher.data.model.SpeedUnit
import com.dawly.carlauncher.ui.theme.*
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DualSpeedometer(
    speedKmh: Int,
    speedUnit: SpeedUnit,
    speedLimitKmh: Int,
    carColorAr: String,
    modifier: Modifier = Modifier
) {
    val displayedSpeed = if (speedUnit == SpeedUnit.KMH) speedKmh else (speedKmh * 0.621371f).roundToInt()
    val maxScale = if (speedUnit == SpeedUnit.KMH) 260f else 160f

    val progress by animateFloatAsState(
        targetValue = (displayedSpeed / maxScale).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 350),
        label = "speedProgress"
    )

    val gaugeColor by animateColorAsState(
        targetValue = when {
            speedKmh >= speedLimitKmh + 15 -> AccentSportRed
            speedKmh >= speedLimitKmh -> AccentAmber
            else -> AccentMint
        },
        animationSpec = tween(300),
        label = "gaugeColor"
    )

    val carBodyColor = if (carColorAr == "أبيض") Color(0xFFE5ECEE) else Color(0xFF1F262A)

    Box(
        modifier = modifier.size(290.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val pad = strokeWidth * 2.2f
            val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
            val topLeft = Offset(pad, pad)
            val startAngle = 155f
            val totalSweep = 230f

            drawArc(
                color = Color.White.copy(alpha = 0.14f),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                brush = Brush.sweepGradient(
                    listOf(gaugeColor.copy(alpha = 0.5f), gaugeColor, Color.White)
                ),
                startAngle = startAngle,
                sweepAngle = totalSweep * progress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = arcSize.width / 2f - 8.dp.toPx()
            val ticks = 13
            for (i in 0..ticks) {
                val angleDeg = startAngle + (totalSweep / ticks) * i
                val rad = Math.toRadians(angleDeg.toDouble())
                val innerR = outerR - if (i % 2 == 0) 12.dp.toPx() else 7.dp.toPx()
                val p1 = Offset(center.x + (outerR * cos(rad)).toFloat(), center.y + (outerR * sin(rad)).toFloat())
                val p2 = Offset(center.x + (innerR * cos(rad)).toFloat(), center.y + (innerR * sin(rad)).toFloat())
                drawLine(
                    color = if (i.toFloat() / ticks <= progress) gaugeColor else Color.White.copy(alpha = 0.45f),
                    start = p1,
                    end = p2,
                    strokeWidth = if (i % 2 == 0) 2.5f else 1.5f
                )
            }

            val carW = size.width * 0.30f
            val carH = size.height * 0.17f
            val carLeft = center.x - carW / 2f
            val carTop = size.height * 0.66f

            drawRoundRect(Color(0xFF0A0E10), Offset(carLeft + 4f, carTop + carH * 0.65f), Size(carW * 0.18f, carH * 0.42f), CornerRadius(6f, 6f))
            drawRoundRect(Color(0xFF0A0E10), Offset(carLeft + carW * 0.78f, carTop + carH * 0.65f), Size(carW * 0.18f, carH * 0.42f), CornerRadius(6f, 6f))

            drawRoundRect(
                color = carBodyColor.copy(alpha = 0.9f),
                topLeft = Offset(carLeft + carW * 0.14f, carTop - carH * 0.25f),
                size = Size(carW * 0.72f, carH * 0.55f),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = carBodyColor,
                topLeft = Offset(carLeft, carTop + carH * 0.15f),
                size = Size(carW, carH * 0.68f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(AccentSportRed, Offset(carLeft + 6f, carTop + carH * 0.28f), Size(carW * 0.22f, carH * 0.18f), CornerRadius(4f, 4f))
            drawRoundRect(AccentSportRed, Offset(carLeft + carW * 0.72f, carTop + carH * 0.28f), Size(carW * 0.22f, carH * 0.18f), CornerRadius(4f, 4f))
            drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(center.x - carW * 0.14f, carTop + carH * 0.44f), Size(carW * 0.28f, carH * 0.18f), CornerRadius(3f, 3f))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = (-24).dp)
        ) {
            Text(
                text = displayedSpeed.toString(),
                fontSize = 62.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (speedKmh >= speedLimitKmh) gaugeColor else TextPrimary
            )
            Text(
                text = speedUnit.labelAr,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )
        }
    }
}
