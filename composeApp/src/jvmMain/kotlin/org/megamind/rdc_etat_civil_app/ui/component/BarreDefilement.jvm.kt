package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.HorizontalScrollbar
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.ScrollbarStyle
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.v2.ScrollbarAdapter
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/*
 * Barre façon Windows 11 : pouce gris arrondi de 3 dp au repos, qui s'élargit à 8 dp et fonce au
 * survol, sur une piste à peine teintée. Zone de survol de 12 dp pour être facile à attraper.
 */
private val EpaisseurRepos = 3.dp
private val EpaisseurSurvol = 8.dp
private val ZoneSurvol = 12.dp
private val MargeBord = 2.dp
private const val DureeTransition = 150

@Composable
actual fun BarreDefilementVerticale(etat: ScrollState, modifier: Modifier) {
    BarreWindows(rememberScrollbarAdapter(etat), vertical = true, modifier = modifier)
}

@Composable
actual fun BarreDefilementVerticale(etat: LazyListState, modifier: Modifier) {
    BarreWindows(rememberScrollbarAdapter(etat), vertical = true, modifier = modifier)
}

@Composable
actual fun BarreDefilementHorizontale(etat: ScrollState, modifier: Modifier) {
    BarreWindows(rememberScrollbarAdapter(etat), vertical = false, modifier = modifier)
}

@Composable
private fun BarreWindows(adaptateur: ScrollbarAdapter, vertical: Boolean, modifier: Modifier) {
    // Rien à afficher si le contenu tient dans la zone visible
    if (adaptateur.contentSize <= adaptateur.viewportSize) return

    val interactions = remember { MutableInteractionSource() }
    val survolee by interactions.collectIsHoveredAsState()

    val epaisseur by animateDpAsState(if (survolee) EpaisseurSurvol else EpaisseurRepos, tween(DureeTransition))
    val encre = MaterialTheme.colorScheme.onSurface
    val piste by animateColorAsState(
        if (survolee) encre.copy(alpha = 0.06f) else Color.Transparent,
        tween(DureeTransition),
    )
    val forme = RoundedCornerShape(50)

    val style = ScrollbarStyle(
        minimalHeight = 24.dp,
        thickness = epaisseur,
        shape = forme,
        hoverDurationMillis = DureeTransition,
        unhoverColor = encre.copy(alpha = 0.45f),
        hoverColor = encre.copy(alpha = 0.70f),
    )

    Box(
        modifier = modifier
            .hoverable(interactions)
            .padding(MargeBord),
        contentAlignment = if (vertical) Alignment.CenterEnd else Alignment.BottomCenter,
    ) {
        val taille = if (vertical) Modifier.padding(start = ZoneSurvol - epaisseur) else Modifier.padding(top = ZoneSurvol - epaisseur)
        if (vertical) {
            VerticalScrollbar(
                adapter = adaptateur,
                style = style,
                interactionSource = interactions,
                modifier = taille.background(piste, forme),
            )
        } else {
            HorizontalScrollbar(
                adapter = adaptateur,
                style = style,
                interactionSource = interactions,
                modifier = taille.background(piste, forme),
            )
        }
    }
}
