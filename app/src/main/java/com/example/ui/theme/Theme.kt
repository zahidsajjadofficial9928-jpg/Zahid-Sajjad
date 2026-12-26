package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class LuckyExtendedColors(
    val goldContainer: Color,
    val onGoldContainer: Color,
    val successContainer: Color,
    val onSuccess: Color,
    val noticeBg: Color,
    val noticeBorder: Color,
    val noticeText: Color,
    val cardBorder: Color,
    val subtlePillBg: Color,
    val subtlePillText: Color
)

private val LightExtendedColors = LuckyExtendedColors(
    goldContainer = GoldBright,
    onGoldContainer = GoldInk,
    successContainer = EmeraldSoft,
    onSuccess = EmeraldGreen,
    noticeBg = NoticeAmberBg,
    noticeBorder = NoticeAmberBorder,
    noticeText = NoticeAmberText,
    cardBorder = BorderIce,
    subtlePillBg = RoyalBlueSoft,
    subtlePillText = SapphireBlue
)

private val DarkExtendedColors = LuckyExtendedColors(
    goldContainer = GoldBright,
    onGoldContainer = GoldInk,
    successContainer = Color(0xFF103729),
    onSuccess = Color(0xFF6FE0B3),
    noticeBg = NoticeAmberBgDark,
    noticeBorder = NoticeAmberBorderDark,
    noticeText = NoticeAmberTextDark,
    cardBorder = DarkOutline,
    subtlePillBg = Color(0xFF20356D),
    subtlePillText = BlueHighlight
)

val LocalLuckyColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = SapphireBlue,
    onPrimary = Color.White,
    primaryContainer = RoyalBlueSoft,
    onPrimaryContainer = NavyDeep,
    secondary = GoldBright,
    onSecondary = GoldInk,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldInk,
    tertiary = EmeraldGreen,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldGreen,
    error = CoralRed,
    onError = Color.White,
    errorContainer = CoralSoft,
    onErrorContainer = CoralRed,
    background = IceBackground,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = RoyalBlueSoft,
    onSurfaceVariant = MutedSlate,
    outline = BorderIce,
    outlineVariant = Color(0xFFD5E3F3)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8BB2FF),
    onPrimary = NavyDeep,
    primaryContainer = NavyCardDark,
    onPrimaryContainer = Color(0xFFE5EEFF),
    secondary = GoldBright,
    onSecondary = GoldInk,
    secondaryContainer = Color(0xFF453308),
    onSecondaryContainer = GoldBright,
    tertiary = EmeraldBright,
    onTertiary = NavyDeep,
    tertiaryContainer = Color(0xFF103729),
    onTertiaryContainer = Color(0xFF6FE0B3),
    error = Color(0xFFFF8993),
    onError = Color(0xFF4D0A12),
    background = DarkBackground,
    onBackground = Color(0xFFF0F4FF),
    surface = NavySurface,
    onSurface = Color(0xFFF0F4FF),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedText,
    outline = DarkOutline,
    outlineVariant = Color(0xFF243668)
)

val LuckyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun LuckyGiftWorldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalLuckyColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = LuckyShapes,
            content = content
        )
    }
}

object LuckyTheme {
    val colors: LuckyExtendedColors
        @Composable get() = LocalLuckyColors.current
}
