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
import androidx.compose.ui.unit.dp

@Immutable
data class NeuColors(
    val isDark: Boolean,
    val base: Color,
    val surface: Color,
    val highlight: Color,
    val shadow: Color,
    val insetWell: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val divider: Color,
    val physicsAccent: Color,
    val physicsContainer: Color,
    val chemistryAccent: Color,
    val chemistryContainer: Color,
    val mathAccent: Color,
    val mathContainer: Color,
    val rememberAccent: Color,
    val forgetAccent: Color,
    val streakAccent: Color,
    val infoAccent: Color,
) {
    fun subjectAccent(subject: String): Color = when {
        subject.equals("Physics", ignoreCase = true) -> physicsAccent
        subject.equals("Chemistry", ignoreCase = true) -> chemistryAccent
        subject.equals("Mathematics", ignoreCase = true) || subject.equals("Math", ignoreCase = true) -> mathAccent
        else -> infoAccent
    }

    fun subjectContainer(subject: String): Color = when {
        subject.equals("Physics", ignoreCase = true) -> physicsContainer
        subject.equals("Chemistry", ignoreCase = true) -> chemistryContainer
        subject.equals("Mathematics", ignoreCase = true) || subject.equals("Math", ignoreCase = true) -> mathContainer
        else -> insetWell
    }
}

val LightNeuColors = NeuColors(
    isDark = false,
    base = NeuLightBase,
    surface = NeuLightSurface,
    highlight = NeuLightHighlight,
    shadow = NeuLightShadow,
    insetWell = NeuLightInsetWell,
    textPrimary = NeuLightTextPrimary,
    textSecondary = NeuLightTextSecondary,
    textMuted = NeuLightTextMuted,
    divider = NeuLightDivider,
    physicsAccent = PhysicsPrimaryLight,
    physicsContainer = PhysicsContainerLight,
    chemistryAccent = ChemistryPrimaryLight,
    chemistryContainer = ChemistryContainerLight,
    mathAccent = MathPrimaryLight,
    mathContainer = MathContainerLight,
    rememberAccent = RecallRememberLight,
    forgetAccent = RecallForgetLight,
    streakAccent = StreakAmberLight,
    infoAccent = InfoSkyLight,
)

val DarkNeuColors = NeuColors(
    isDark = true,
    base = NeuDarkBase,
    surface = NeuDarkSurface,
    highlight = NeuDarkHighlight,
    shadow = NeuDarkShadow,
    insetWell = NeuDarkInsetWell,
    textPrimary = NeuDarkTextPrimary,
    textSecondary = NeuDarkTextSecondary,
    textMuted = NeuDarkTextMuted,
    divider = NeuDarkDivider,
    physicsAccent = PhysicsPrimaryDark,
    physicsContainer = PhysicsContainerDark,
    chemistryAccent = ChemistryPrimaryDark,
    chemistryContainer = ChemistryContainerDark,
    mathAccent = MathPrimaryDark,
    mathContainer = MathContainerDark,
    rememberAccent = RecallRememberDark,
    forgetAccent = RecallForgetDark,
    streakAccent = StreakAmberDark,
    infoAccent = InfoSkyDark,
)

val LocalNeuColors = staticCompositionLocalOf { LightNeuColors }

private val LightColorScheme = lightColorScheme(
    primary = PhysicsPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = PhysicsContainerLight,
    onPrimaryContainer = NeuLightTextPrimary,
    secondary = ChemistryPrimaryLight,
    onSecondary = Color.White,
    secondaryContainer = ChemistryContainerLight,
    onSecondaryContainer = NeuLightTextPrimary,
    tertiary = MathPrimaryLight,
    onTertiary = Color.White,
    tertiaryContainer = MathContainerLight,
    onTertiaryContainer = NeuLightTextPrimary,
    background = NeuLightBase,
    onBackground = NeuLightTextPrimary,
    surface = NeuLightSurface,
    onSurface = NeuLightTextPrimary,
    surfaceVariant = NeuLightInsetWell,
    onSurfaceVariant = NeuLightTextSecondary,
    outline = NeuLightDivider,
    error = RecallForgetLight,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = PhysicsPrimaryDark,
    onPrimary = Color(0xFF0E172E),
    primaryContainer = PhysicsContainerDark,
    onPrimaryContainer = NeuDarkTextPrimary,
    secondary = ChemistryPrimaryDark,
    onSecondary = Color(0xFF1D1336),
    secondaryContainer = ChemistryContainerDark,
    onSecondaryContainer = NeuDarkTextPrimary,
    tertiary = MathPrimaryDark,
    onTertiary = Color(0xFF06291E),
    tertiaryContainer = MathContainerDark,
    onTertiaryContainer = NeuDarkTextPrimary,
    background = NeuDarkBase,
    onBackground = NeuDarkTextPrimary,
    surface = NeuDarkSurface,
    onSurface = NeuDarkTextPrimary,
    surfaceVariant = NeuDarkInsetWell,
    onSurfaceVariant = NeuDarkTextSecondary,
    outline = NeuDarkDivider,
    error = RecallForgetDark,
    onError = Color(0xFF330A0A),
)

val FormulaFlowShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FormulaFlowTheme(
    darkTheme: Boolean = false,
    isHindi: Boolean = false,
    content: @Composable () -> Unit,
) {
    val neuColors = if (darkTheme) DarkNeuColors else LightNeuColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val appStrings = com.example.ui.AppStrings(isHindi = isHindi)
    val typography = buildFormulaFlowTypography(isHindi = isHindi)

    CompositionLocalProvider(
        LocalNeuColors provides neuColors,
        com.example.ui.LocalAppStrings provides appStrings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = FormulaFlowShapes,
            content = content
        )
    }
}

object NeuTheme {
    val colors: NeuColors
        @Composable
        get() = LocalNeuColors.current
}
