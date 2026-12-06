package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = MpesaGreen,
    onPrimary = Color.White,
    primaryContainer = MpesaGreenDeep,
    onPrimaryContainer = MpesaGreenContainer,
    secondary = BoltOrange,
    onSecondary = Color.White,
    secondaryContainer = BoltOrangeDark,
    onSecondaryContainer = BoltOrangeContainer,
    tertiary = TaitaGold,
    onTertiary = Color.Black,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkOutline,
    error = TakenRed,
    onError = Color.White,
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = MpesaGreen,
    onPrimary = Color.White,
    primaryContainer = MpesaGreenContainer,
    onPrimaryContainer = OnMpesaGreenContainer,
    secondary = BoltOrange,
    onSecondary = Color.White,
    secondaryContainer = BoltOrangeContainer,
    onSecondaryContainer = OnBoltOrangeContainer,
    tertiary = TaitaGold,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightOutline,
    error = TakenRed,
    onError = Color.White,
    errorContainer = TakenRedContainer,
    onErrorContainer = Color(0xFF410002)
)

val KaziShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KaziTaitaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KaziShapes,
        content = content
    )
}
