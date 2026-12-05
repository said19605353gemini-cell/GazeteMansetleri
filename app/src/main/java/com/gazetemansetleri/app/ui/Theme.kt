package com.gazetemansetleri.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val EditorialRed = Color(0xFFB71C1C)
private val EditorialRedLight = Color(0xFFEF5350)
private val NewsprintCream = Color(0xFFF7F4EE)
private val NewsprintCard = Color(0xFFFFFFFF)
private val InkPrimary = Color(0xFF161B22)
private val InkSecondary = Color(0xFF5A6472)

private val DarkBackground = Color(0xFF0E131B)
private val DarkSurface = Color(0xFF171E29)
private val DarkCard = Color(0xFF1E2736)

private val LightColors = lightColorScheme(
    primary = EditorialRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    secondary = Color(0xFF1E3A5F),
    onSecondary = Color.White,
    background = NewsprintCream,
    onBackground = InkPrimary,
    surface = NewsprintCream,
    onSurface = InkPrimary,
    surfaceVariant = NewsprintCard,
    onSurfaceVariant = InkSecondary,
    outlineVariant = Color(0xFFE2DDD3)
)

private val DarkColors = darkColorScheme(
    primary = EditorialRedLight,
    onPrimary = Color(0xFF3E0002),
    primaryContainer = Color(0xFF7F1D1D),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFF90CAF9),
    onSecondary = Color(0xFF0D253F),
    background = DarkBackground,
    onBackground = Color(0xFFF0F3F8),
    surface = DarkSurface,
    onSurface = Color(0xFFF0F3F8),
    surfaceVariant = DarkCard,
    onSurfaceVariant = Color(0xFF9AA7B8),
    outlineVariant = Color(0xFF2B3547)
)

private val GazeteTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp
    )
)

@Composable
fun GazeteMansetleriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = GazeteTypography,
        content = content
    )
}
