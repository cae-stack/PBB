package com.example.ayucake.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WarnaAyuCake = lightColorScheme(
    primary = KaramelAyu,
    onPrimary = Color.White,
    primaryContainer = KremMudaAyu,
    onPrimaryContainer = CokelatAyu,
    secondary = KakaoAyu,
    onSecondary = KremAyu,
    secondaryContainer = KremMudaAyu,
    onSecondaryContainer = CokelatAyu,
    tertiary = EmasAyu,
    onTertiary = CokelatAyu,
    background = KremAyu,
    onBackground = KakaoAyu,
    surface = KremAyu,
    onSurface = KakaoAyu,
    surfaceVariant = KremMudaAyu,
    onSurfaceVariant = TeksRedupAyu,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = KremAyu,
    surfaceContainer = KremMudaAyu,
    surfaceContainerHigh = KremMudaAyu,
    surfaceContainerHighest = KremMudaAyu,
    outline = GarisTegasAyu,
    outlineVariant = GarisKremAyu
)

@Composable
fun AyuCakeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WarnaAyuCake, typography = Typography, content = content)
}

