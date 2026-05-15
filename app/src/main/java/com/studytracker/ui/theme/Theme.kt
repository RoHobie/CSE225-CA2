package com.studytracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Primary = Color(0xFF4F6AF5)
val PrimaryVariant = Color(0xFF3451D1)
val Secondary = Color(0xFF00C6A7)
val Background = Color(0xFFF5F7FF)
val Surface = Color(0xFFFFFFFF)
val Error = Color(0xFFE53935)
val OnPrimary = Color(0xFFFFFFFF)
val OnSecondary = Color(0xFFFFFFFF)
val OnBackground = Color(0xFF1A1A2E)
val OnSurface = Color(0xFF1A1A2E)
val CardColor = Color(0xFFFFFFFF)
val AccentOrange = Color(0xFFFF6B35)
val AccentGreen = Color(0xFF4CAF50)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    error = Error
)

@Composable
fun StudyTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
