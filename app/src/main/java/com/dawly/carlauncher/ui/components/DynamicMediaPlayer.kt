package com.dawly.carlauncher.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dawly.carlauncher.data.model.*
import com.dawly.carlauncher.ui.theme.*
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun DynamicMediaPlayerBar(
    mediaState: MediaPlayerState,
    settings: LauncherSettings,
    onSwitchTab: (MediaSourceTab) -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "audioWave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .launcherCard(
                appearance = settings.cardAppearance,
                transparency = settings.cardTransparency,
                showBorder = settings.showCardBorders,
                borderWidth = settings.borderThickness.dpValue.dp,
                cornerRadius = 22.dp
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1.2f)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentAmber.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (mediaState.activeTab == MediaSourceTab.RADIO) Icons.Rounded.Radio else Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = mediaState.title,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mediaState.subtitle,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1.4f)
        ) {
            PlayerVisualizerCanvas(
                style = settings.playerVisualStyle,
                isPlaying = mediaState.isPlaying && settings.animatePlayback,
                phase = wavePhase,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(22.dp)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                IconButton(onClick = onNext, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "التالي", tint = TextPrimary)
                }
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AccentMint.copy(alpha = 0.2f))
                ) {
                    Icon(
                        imageVector = if (mediaState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "تشغيل",
                        tint = AccentMint
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "السابق", tint = TextPrimary)
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(0.9f)
        ) {
            MediaTabChip(
                label = "المكتبة",
                selected = mediaState.activeTab == MediaSourceTab.LIBRARY,
                onClick = { onSwitchTab(MediaSourceTab.LIBRARY) },
                modifier = Modifier.weight(1f)
            )
            MediaTabChip(
                label = "الراديو",
                selected = mediaState.activeTab == MediaSourceTab.RADIO,
                onClick = { onSwitchTab(MediaSourceTab.RADIO) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MediaTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) AccentAmber.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) AccentAmber else TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun PlayerVisualizerCanvas(
    style: PlayerVisualStyle,
    isPlaying: Boolean,
    phase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val barCount = when (style) {
            PlayerVisualStyle.RHYTHM_BARS -> 18
            PlayerVisualStyle.CAPSULE -> 10
            else -> 28
        }
        val spacing = size.width / barCount
        for (i in 0 until barCount) {
            val factor = if (isPlaying) {
                abs(sin(phase + i * 0.45f)).coerceIn(0.2f, 1f)
            } else {
                0.22f
            }
            val barH = size.height * factor
            val x = i * spacing + spacing * 0.25f
            val y = (size.height - barH) / 2f
            val color = if (i % 3 == 0) AccentAmber else AccentMint
            drawRoundRect(
                color = color.copy(alpha = 0.85f),
                topLeft = Offset(x, y),
                size = Size(spacing * 0.45f, barH),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }
}
