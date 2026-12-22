package com.example.ui.theme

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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.LanguageMode

@Immutable
data class GridAccents(
    val electric: Color,
    val orange: Color,
    val green: Color,
    val red: Color,
    val amber: Color,
    val phaseR: Color,
    val phaseY: Color,
    val phaseB: Color,
    val cardBorder: Color,
    val fontScale: Float,
    val isDark: Boolean
)

val LocalGridAccents = staticCompositionLocalOf {
    GridAccents(
        electric = ElectricCyan,
        orange = SafetyOrange,
        green = EnergizedGreen,
        red = FaultRed,
        amber = CautionAmber,
        phaseR = PhaseRed,
        phaseY = PhaseYellow,
        phaseB = PhaseBlue,
        cardBorder = DarkOutline,
        fontScale = 1f,
        isDark = true
    )
}

private val DarkGridColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = GridNavy950,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = Color(0xFFBDF2FF),
    secondary = SafetyOrange,
    onSecondary = Color(0xFF2B1200),
    secondaryContainer = SafetyOrangeContainer,
    onSecondaryContainer = SafetyOrangeLight,
    tertiary = EnergizedGreen,
    onTertiary = Color(0xFF002418),
    tertiaryContainer = EnergizedGreenContainer,
    onTertiaryContainer = EnergizedGreenLight,
    background = GridNavy950,
    onBackground = DarkOnSurface,
    surface = GridNavy900,
    onSurface = DarkOnSurface,
    surfaceVariant = GridNavy800,
    onSurfaceVariant = DarkOnSurfaceMuted,
    surfaceContainerLowest = GridNavy950,
    surfaceContainerLow = GridNavy900,
    surfaceContainer = GridNavy800,
    surfaceContainerHigh = GridNavy700,
    surfaceContainerHighest = GridNavy600,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1A3458),
    error = FaultRed,
    onError = Color.White,
    errorContainer = FaultRedContainer,
    onErrorContainer = Color(0xFFFFB4B4)
)

private val LightGridColorScheme = lightColorScheme(
    primary = ElectricBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EAFF),
    onPrimaryContainer = Color(0xFF00224A),
    secondary = Color(0xFFD95B00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE5D0),
    onSecondaryContainer = Color(0xFF421A00),
    tertiary = Color(0xFF047857),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF023426),
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7FAFD),
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFD9E3F0),
    surfaceContainerHighest = Color(0xFFCEDAE9),
    outline = LightOutline,
    outlineVariant = Color(0xFFD4DFEC),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF5C0A0A)
)

val GridShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun PowerGridTheme(
    darkTheme: Boolean = true,
    fontScale: Float = 1f,
    languageMode: LanguageMode = LanguageMode.BILINGUAL,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkGridColorScheme else LightGridColorScheme
    val layoutDirection = if (languageMode == LanguageMode.URDU) LayoutDirection.Rtl else LayoutDirection.Ltr
    val accents = if (darkTheme) {
        GridAccents(
            electric = ElectricCyan,
            orange = SafetyOrange,
            green = EnergizedGreen,
            red = FaultRed,
            amber = CautionAmber,
            phaseR = PhaseRed,
            phaseY = PhaseYellow,
            phaseB = PhaseBlue,
            cardBorder = Color(0xFF214270),
            fontScale = fontScale,
            isDark = true
        )
    } else {
        GridAccents(
            electric = ElectricBlueDark,
            orange = Color(0xFFD95B00),
            green = Color(0xFF059669),
            red = Color(0xFFDC2626),
            amber = Color(0xFFD97706),
            phaseR = Color(0xFFDC2626),
            phaseY = Color(0xFFCA8A04),
            phaseB = Color(0xFF2563EB),
            cardBorder = Color(0xFFC5D4E8),
            fontScale = fontScale,
            isDark = false
        )
    }

    CompositionLocalProvider(
        LocalGridAccents provides accents,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(fontScale),
            shapes = GridShapes,
            content = content
        )
    }
}
