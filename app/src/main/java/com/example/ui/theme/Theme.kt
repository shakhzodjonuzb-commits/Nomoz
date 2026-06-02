package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NomozColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    secondary = GoldAccent,
    tertiary = FocusHighlight,
    background = EbonyBackground,
    surface = CardSurface,
    onPrimary = TextIvory,
    onSecondary = EbonyBackground,
    onBackground = TextIvory,
    onSurface = TextIvory
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NomozColorScheme,
        typography = Typography,
        content = content
    )
}
