package org.megamind.rdc_etat_civil_app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.window.core.layout.WindowSizeClass
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.megamind.rdc_etat_civil_app.ui.screen.main.MainScreen

@Composable
@Preview
fun App() {
    MaterialTheme(
        colorScheme = lightColorScheme
    ) {
        val windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
        MainScreen(
            windowSizeClass = windowSizeClass
        )
    }
}

private val SoftBlue = Color(0xFF133C84)
private val SoftBlueLight = Color(0xFF9CB2FF)
private val SoftBlueDark = Color(0xFF2D55C1)
private val CloudWhite = Color(0xFFF7F9FF)
private val SlateGrey = Color(0xFF4B5563)
private val CalmOutline = Color(0xFFB9C5EA)

val lightColorScheme = lightColorScheme(
    primary = SoftBlue,
    onPrimary = Color.White,
    primaryContainer = SoftBlueLight,
    onPrimaryContainer = SoftBlueDark,
    secondary = SoftBlueDark,
    onSecondary = Color.White,
    surface = CloudWhite,
    onSurface = SlateGrey,
    background = CloudWhite,
    onBackground = SlateGrey,
    outline = CalmOutline
)
