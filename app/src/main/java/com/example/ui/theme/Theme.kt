package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalGameTheme = staticCompositionLocalOf { GameThemes.classic }

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MyApplicationTheme(
    gameTheme: GameThemeSpec = GameThemes.classic,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalGameTheme provides gameTheme) {
        MaterialTheme(
            colorScheme = gameTheme.colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
