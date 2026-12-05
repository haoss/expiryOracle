package com.expiryoracle.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OracleDarkColorScheme = darkColorScheme(
    primary = OracleTeal,
    onPrimary = OracleOnAccent,
    primaryContainer = OracleTealMuted,
    onPrimaryContainer = OracleTeal,
    secondary = OracleCyan,
    onSecondary = OracleOnAccent,
    tertiary = OracleAmber,
    background = OracleBackground,
    onBackground = OracleTextPrimary,
    surface = OracleSurface,
    onSurface = OracleTextPrimary,
    surfaceVariant = OracleSurfaceElevated,
    onSurfaceVariant = OracleTextSecondary,
    outline = OracleBorder,
    error = OracleError,
    onError = OracleTextPrimary
)

@Composable
fun ExpiryOracleTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OracleDarkColorScheme,
        typography = OracleTypography,
        content = content
    )
}
