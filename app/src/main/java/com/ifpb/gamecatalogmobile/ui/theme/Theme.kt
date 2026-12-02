package com.ifpb.gamecatalogmobile.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = LaranjaVibrante,
    onPrimary = PretoCarvao,
    primaryContainer = AmareloSuave,
    onPrimaryContainer = PretoCarvao,

    // Cor do FilterChip selecionado ("Relevantes atualmente" / "Top jogos")
    secondary = AmareloSuave,
    onSecondary = PretoCarvao,
    secondaryContainer = LaranjaVibrante,
    onSecondaryContainer = PretoCarvao,

    background = PretoCarvao,
    onBackground = CremeClaro,

    // Superfícies e fundo dos Cards (sem tom roxo)
    surface = CardEscuro,
    onSurface = CremeClaro,
    surfaceVariant = CardEscuro,
    onSurfaceVariant = Color(0xFFD6CEC2),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = PretoCarvao,
    surfaceContainerLow = CardEscuro,
    surfaceContainer = CardEscuro,
    surfaceContainerHigh = Color(0xFF383838),
    surfaceContainerHighest = Color(0xFF424242)
)

private val LightColorScheme = lightColorScheme(
    primary = LaranjaVibrante,
    onPrimary = PretoCarvao,
    primaryContainer = AmareloSuave,
    onPrimaryContainer = PretoCarvao,

    // Cor do FilterChip selecionado no modo claro
    secondary = AmareloSuave,
    onSecondary = PretoCarvao,
    secondaryContainer = LaranjaVibrante,
    onSecondaryContainer = PretoCarvao,

    background = CremeClaro,
    onBackground = PretoCarvao,

    // Superfícies e fundo dos Cards (branco puro sem lilás)
    surface = BrancoPuro,
    onSurface = PretoCarvao,
    surfaceVariant = Color(0xFFF5E6D3),
    onSurfaceVariant = Color(0xFF524A42),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = BrancoPuro,
    surfaceContainerLow = BrancoPuro,
    surfaceContainer = Color(0xFFFFF8EE),
    surfaceContainerHigh = Color(0xFFF7E8D4),
    surfaceContainerHighest = Color(0xFFEFDEC6)
)

@Composable
fun GameCatalogMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}