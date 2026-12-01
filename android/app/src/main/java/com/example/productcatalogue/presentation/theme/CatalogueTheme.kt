package com.example.productcatalogue.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val ForestGreen = Color(0xFF285943)
private val SoftIvory = Color(0xFFF7F8F4)
private val PaleSage = Color(0xFFE8EFE8)
private val DarkText = Color(0xFF202923)
private val MutedText = Color(0xFF737D75)
private val SoftBorder = Color(0xFFDCE5DC)

private val CatalogueColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,

    primaryContainer = PaleSage,
    onPrimaryContainer = DarkText,

    secondary = Color(0xFF668574),
    onSecondary = Color.White,

    secondaryContainer = PaleSage,
    onSecondaryContainer = DarkText,

    background = SoftIvory,
    onBackground = DarkText,

    surface = Color.White,
    onSurface = DarkText,

    surfaceVariant = PaleSage,
    onSurfaceVariant = MutedText,

    outline = SoftBorder,
    outlineVariant = SoftBorder,

    error = Color(0xFFBA1A1A),
    onError = Color.White
)

@Composable
fun CatalogueTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CatalogueColorScheme,
        content = content
    )
}

