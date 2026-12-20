package com.qjh.eyehelp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Teal600,
    onPrimary = White,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal900,
    secondary = Blue500,
    onSecondary = White,
    secondaryContainer = Blue100,
    onSecondaryContainer = Neutral900,
    tertiary = Indigo500,
    onTertiary = White,
    background = Neutral50,
    onBackground = Neutral900,
    surface = White,
    onSurface = Neutral900,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral700,
    surfaceContainerLowest = White,
    surfaceContainerLow = Neutral25,
    surfaceContainer = Neutral50,
    surfaceContainerHigh = Neutral100,
    surfaceContainerHighest = Neutral100,
    outline = Neutral200,
    outlineVariant = Neutral100,
    error = Red500,
    onError = White,
    errorContainer = Red50,
    onErrorContainer = Red500,
    inverseSurface = Neutral900,
    inverseOnSurface = White,
)

/**
 * 全站统一的 Material 3 主题：新版 Compose 界面一律通过它取色与取值。
 */
@Composable
fun EyeHelpTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = EyeHelpTypography,
        shapes = EyeHelpShapes,
        content = content,
    )
}
