package com.dawly.carlauncher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.dawly.carlauncher.data.model.CardAppearance
import com.dawly.carlauncher.data.model.CardTransparency

val BgDeepTeal = Color(0xFF061316)
val BgCardDark = Color(0xFF0D1F23)
val BgCardElevated = Color(0xFF12292E)
val BorderSubtle = Color(0xFF1E3B42)

val AccentMint = Color(0xFF3EE8B5)
val AccentCyan = Color(0xFF00E5FF)
val AccentSportRed = Color(0xFFFF3B30)
val AccentAmber = Color(0xFFFFB020)
val AccentBlue = Color(0xFF2F80ED)

val TextPrimary = Color(0xFFF2F7F8)
val TextSecondary = Color(0xFF9BB2B8)
val TextMuted = Color(0xFF637D84)

private val AutomotiveDarkScheme = darkColorScheme(
    primary = AccentMint,
    onPrimary = Color(0xFF04221A),
    secondary = AccentCyan,
    background = BgDeepTeal,
    surface = BgCardDark,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    outline = BorderSubtle,
    error = AccentSportRed
)

@Composable
fun CarLauncherTheme(
    accentColor: Color = AccentMint,
    content: @Composable () -> Unit
) {
    val scheme = AutomotiveDarkScheme.copy(primary = accentColor)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = scheme,
            content = content
        )
    }
}

fun Modifier.launcherCard(
    appearance: CardAppearance = CardAppearance.GLASS,
    transparency: CardTransparency = CardTransparency.BALANCED,
    showBorder: Boolean = true,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 18.dp,
    accentBorder: Color = BorderSubtle
): Modifier {
    val alpha = when (transparency) {
        CardTransparency.LIGHT -> 0.42f
        CardTransparency.BALANCED -> 0.68f
        CardTransparency.DARK -> 0.88f
    }

    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = when (appearance) {
        CardAppearance.NORMAL -> Brush.verticalGradient(
            listOf(BgCardDark.copy(alpha = alpha), BgCardDark.copy(alpha = alpha))
        )
        CardAppearance.GLASS -> Brush.verticalGradient(
            listOf(
                Color(0xFF17353C).copy(alpha = alpha),
                Color(0xFF0A1B1F).copy(alpha = (alpha + 0.1f).coerceAtMost(0.95f))
            )
        )
        CardAppearance.IPHONE_GLASS -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = alpha * 0.22f),
                Color(0xFF0D1F23).copy(alpha = alpha * 0.85f)
            )
        )
    }

    return this
        .clip(shape)
        .background(bgBrush)
        .then(
            if (showBorder) {
                Modifier.border(borderWidth, accentBorder.copy(alpha = 0.7f), shape)
            } else {
                Modifier
            }
        )
}
