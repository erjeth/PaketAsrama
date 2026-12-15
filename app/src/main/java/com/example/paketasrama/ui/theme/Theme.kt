package com.example.paketasrama.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Color(0xFF3949AB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF00105C),
    secondary = Color(0xFF00796B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8E6E1),
    onSecondaryContainer = Color(0xFF00201C),
    background = Color(0xFFFAFAFF),
    onBackground = Color(0xFF1B1B1F),
    surface = Color(0xFFFAFAFF),
    onSurface = Color(0xFF1B1B1F),
    surfaceVariant = Color(0xFFE3E4F0),
    onSurfaceVariant = Color(0xFF45464F),
    surfaceContainer = Color(0xFFEEEFFA),
    surfaceContainerHighest = Color(0xFFE6E7F3),
    outline = Color(0xFF767680)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB8C3FF),
    onPrimary = Color(0xFF0B1A7A),
    primaryContainer = Color(0xFF2A3590),
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = Color(0xFF7FD6C8),
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF1F4F49),
    onSecondaryContainer = Color(0xFFC8E6E1),
    background = Color(0xFF121318),
    onBackground = Color(0xFFE4E1E9),
    surface = Color(0xFF121318),
    onSurface = Color(0xFFE4E1E9),
    surfaceVariant = Color(0xFF45464F),
    onSurfaceVariant = Color(0xFFC6C5D0),
    surfaceContainer = Color(0xFF1F1F25),
    surfaceContainerHighest = Color(0xFF34343A),
    outline = Color(0xFF90909A)
)

@Composable
fun PaketAsramaTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
