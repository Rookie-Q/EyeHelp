package com.qjh.eyehelp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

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
 * Material 3 语义色之外补齐业务语义色：成功、警示、提示。
 * 用于状态标签、结果页、表单校验等场景，避免各页直接写死色值。
 */
@Immutable
data class EyeHelpColors(
    val success: Color = Green500,
    val onSuccess: Color = White,
    val successContainer: Color = Green100,
    val warning: Color = Amber500,
    val onWarning: Color = White,
    val warningContainer: Color = Amber100,
    val info: Color = Blue500,
    val onInfo: Color = White,
    val infoContainer: Color = Blue100,
)

private val LocalEyeHelpColors = staticCompositionLocalOf { EyeHelpColors() }

/** 在 Composable 中取业务语义色：MaterialTheme.eyeHelpColors.success */
val MaterialTheme.eyeHelpColors: EyeHelpColors
    @Composable
    @ReadOnlyComposable
    get() = LocalEyeHelpColors.current

/**
 * 全站统一的 Material 3 主题：新版 Compose 界面一律通过它取色与取值。
 */
@Composable
fun EyeHelpTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalEyeHelpColors provides EyeHelpColors()) {
        MaterialTheme(
            colorScheme = LightColors,
            typography = EyeHelpTypography,
            shapes = EyeHelpShapes,
            content = content,
        )
    }
}
