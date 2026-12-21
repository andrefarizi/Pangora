package com.pangora.app.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PangoraLightColorScheme = lightColorScheme(
    primary = Primary600,
    onPrimary = Neutral0,
    primaryContainer = Primary100,
    onPrimaryContainer = Primary700,
    secondary = Secondary500,
    onSecondary = Neutral0,
    secondaryContainer = Secondary100,
    onSecondaryContainer = Secondary700,
    tertiary = Accent500,
    onTertiary = Neutral900,
    tertiaryContainer = Accent100,
    onTertiaryContainer = Accent700,
    background = Neutral50,
    onBackground = Neutral900,
    surface = Neutral0,
    onSurface = Neutral900,
    surfaceVariant = Neutral100,
    onSurfaceVariant = Neutral500,
    outline = Neutral200,
    outlineVariant = Neutral100,
    error = SemanticError,
    onError = Neutral0,
    errorContainer = SemanticErrorSoft,
    onErrorContainer = SemanticError
)

private val PangoraShapes = Shapes(
    small = RoundedCornerShape(PangoraRadius.Sm),
    medium = RoundedCornerShape(PangoraRadius.Md),
    large = RoundedCornerShape(PangoraRadius.Lg),
    extraLarge = RoundedCornerShape(PangoraRadius.Xl)
)

@Composable
fun PangoraTheme(
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PangoraLightColorScheme,
        typography = PangoraTypography,
        shapes = PangoraShapes,
        content = content
    )
}
