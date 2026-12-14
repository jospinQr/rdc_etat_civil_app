package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Barres de défilement de l'application.
 *
 * Desktop : barre fine à la manière de Windows 11 (fine au repos, élargie au survol).
 * Android : aucune barre, le défilement tactile se suffit (convention de la plateforme).
 *
 * Les barres se superposent au contenu : les placer dans un `Box`, alignées sur le bord.
 */
@Composable
expect fun BarreDefilementVerticale(etat: ScrollState, modifier: Modifier = Modifier)

@Composable
expect fun BarreDefilementVerticale(etat: LazyListState, modifier: Modifier = Modifier)

@Composable
expect fun BarreDefilementHorizontale(etat: ScrollState, modifier: Modifier = Modifier)

/**
 * Colonne défilante verticalement, munie de sa barre de défilement sur le bord droit.
 * Remplace `Column(Modifier.verticalScroll(rememberScrollState()))`.
 *
 * @param modifier taille de la zone visible (fillMaxSize, weight…) ;
 * @param modifierContenu appliqué au contenu défilant (padding…), à l'intérieur du défilement.
 */
@Composable
fun ColonneDefilante(
    modifier: Modifier = Modifier,
    etat: ScrollState = rememberScrollState(),
    modifierContenu: Modifier = Modifier,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier) {
        Column(
            modifier = Modifier.verticalScroll(etat).then(modifierContenu),
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
        // matchParentSize : la barre épouse la zone visible sans en imposer la hauteur
        Box(Modifier.matchParentSize()) {
            BarreDefilementVerticale(
                etat = etat,
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
            )
        }
    }
}
