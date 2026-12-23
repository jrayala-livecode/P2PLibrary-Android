package io.github.jrayala_livecode.p2plibrary.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = Color(0xFFFF8A80),
    onPrimary = Color(0xFF35100C),
    primaryContainer = Color(0xFF5C221C),
    onPrimaryContainer = Color(0xFFFFDAD5),
    secondaryContainer = Color(0xFF3A3A3A),
    onSecondaryContainer = Color(0xFFF1F1F1),
    background = Color(0xFF0F0F0F),
    surface = Color(0xFF0F0F0F),
    surfaceContainer = Color(0xFF1C1C1C),
    surfaceContainerHigh = Color(0xFF262626),
    surfaceContainerHighest = Color(0xFF303030),
    onSurface = Color(0xFFF1F1F1),
    onSurfaceVariant = Color(0xFFAAAAAA),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors) {
        Surface(content = content)
    }
}
