package org.megamind.rdc_etat_civil_app

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import org.megamind.rdc_etat_civil_app.di.initKoin
import java.awt.Dimension

fun main() {
    // Une seule fois, hors de la composition : une recomposition de la fenêtre ne relance pas Koin
    initKoin()
    application { fenetre() }
}

@androidx.compose.runtime.Composable
private fun androidx.compose.ui.window.ApplicationScope.fenetre() {
    // Taille d'un écran de bureau courant ; le minimum garde le panneau latéral et un tableau lisibles
    val etat = rememberWindowState(size = DpSize(1366.dp, 860.dp), position = WindowPosition(Alignment.Center))

    Window(
        onCloseRequest = ::exitApplication,
        title = "RDC État civil",
        state = etat,
        resizable = true
    ) {
        LaunchedEffect(Unit) { window.minimumSize = Dimension(960, 640) }
        App()
    }
}
