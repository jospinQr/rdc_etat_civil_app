package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Largeur d'une colonne : fixe, ou proportionnelle à l'espace restant (avec un minimum). */
sealed interface LargeurColonne {
    data class Fixe(val largeur: Dp) : LargeurColonne
    data class Proportionnelle(val poids: Float = 1f, val minimum: Dp = 96.dp) : LargeurColonne
}

/**
 * Colonne de [TableauDonnees].
 * [cellule] dessine le contenu ; pour du texte simple, utiliser [colonneTexte].
 */
data class ColonneTableau<T>(
    val titre: String,
    val largeur: LargeurColonne = LargeurColonne.Proportionnelle(),
    val alignement: Alignment.Horizontal = Alignment.Start,
    val cellule: @Composable (T) -> Unit,
)

/** Colonne de texte sur une ligne, tronqué par des points de suspension. */
fun <T> colonneTexte(
    titre: String,
    largeur: LargeurColonne = LargeurColonne.Proportionnelle(),
    alignement: Alignment.Horizontal = Alignment.Start,
    gras: Boolean = false,
    texte: (T) -> String,
) = ColonneTableau<T>(titre, largeur, alignement) { element ->
    Text(
        texte(element),
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (gras) FontWeight.SemiBold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Identifiants de test des éléments du tableau. */
object TableauTags {
    const val ENTETE = "tableau_entete"
    fun ligne(index: Int) = "tableau_ligne_$index"
}

/**
 * Tableau de données standard :
 * - occupe toute la largeur ; colonnes fixes ou proportionnelles, défilement horizontal si l'écran est trop étroit ;
 * - en-tête fixe, corps défilant, lignes de hauteur régulière séparées par un filet ;
 * - lignes cliquables avec survol (souris) et ligne sélectionnée mise en évidence ;
 * - indicateur de chargement sous l'en-tête, contenu d'état vide, pied de tableau (pagination).
 */
@Composable
fun <T> TableauDonnees(
    elements: List<T>,
    colonnes: List<ColonneTableau<T>>,
    modifier: Modifier = Modifier,
    cle: ((T) -> Any)? = null,
    onLigneClick: ((T) -> Unit)? = null,
    estSelectionnee: (T) -> Boolean = { false },
    chargement: Boolean = false,
    hauteurLigne: Dp = 52.dp,
    etatVide: @Composable () -> Unit = {},
    pied: (@Composable RowScope.() -> Unit)? = null,
) {
    OutlinedCard(modifier = modifier) {
        BoxWithConstraints(modifier = Modifier.weight(1f, fill = true).fillMaxWidth()) {
            // Largeur minimale du tableau : au-delà, défilement horizontal plutôt que des colonnes écrasées
            val largeurMinimale = colonnes.fold(0.dp) { total, colonne ->
                total + when (val l = colonne.largeur) {
                    is LargeurColonne.Fixe -> l.largeur
                    is LargeurColonne.Proportionnelle -> l.minimum
                }
            } + PaddingHorizontal * 2
            val defilement = maxWidth < largeurMinimale
            val etatHorizontal = rememberScrollState()
            val etatLignes = rememberLazyListState()
            val modifierLargeur = if (defilement) {
                Modifier.horizontalScroll(etatHorizontal)
            } else {
                Modifier
            }

            Column(modifier = modifierLargeur.fillMaxSize()) {
                val largeurTable = if (defilement) Modifier.width(largeurMinimale) else Modifier.fillMaxWidth()

                // En-tête
                Row(
                    modifier = largeurTable
                        .height(44.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(horizontal = PaddingHorizontal)
                        .testTag(TableauTags.ENTETE),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    colonnes.forEach { colonne ->
                        Cellule(colonne) {
                            Text(
                                colonne.titre,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Box(modifier = largeurTable.height(2.dp)) {
                    if (chargement) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else {
                        HorizontalDivider()
                    }
                }

                // Corps
                Box(modifier = largeurTable.weight(1f)) {
                    if (elements.isEmpty() && !chargement) {
                        etatVide()
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize(), state = etatLignes) {
                            itemsIndexed(elements, key = cle?.let { c -> { _, element -> c(element) } }) { index, element ->
                                LigneTableau(
                                    index = index,
                                    element = element,
                                    colonnes = colonnes,
                                    hauteur = hauteurLigne,
                                    selectionnee = estSelectionnee(element),
                                    onClick = onLigneClick,
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }

            // Barres hors du défilement horizontal, pour rester sur les bords visibles.
            // La barre verticale commence sous l'en-tête (44 dp + 2 dp de séparateur).
            BarreDefilementVerticale(
                etat = etatLignes,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = 46.dp).fillMaxHeight(),
            )
            if (defilement) {
                BarreDefilementHorizontale(
                    etat = etatHorizontal,
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                )
            }
        }

        if (pied != null) {
            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = PaddingHorizontal, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = pied
            )
        }
    }
}

private val PaddingHorizontal = 16.dp

@Composable
private fun <T> LigneTableau(
    index: Int,
    element: T,
    colonnes: List<ColonneTableau<T>>,
    hauteur: Dp,
    selectionnee: Boolean,
    onClick: ((T) -> Unit)?,
) {
    val interactions = remember { MutableInteractionSource() }
    val survolee by interactions.collectIsHoveredAsState()
    val fond = when {
        selectionnee -> MaterialTheme.colorScheme.secondaryContainer
        survolee && onClick != null -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        else -> MaterialTheme.colorScheme.surface
    }
    val cliquable = if (onClick != null) {
        Modifier
            .hoverable(interactions)
            .clickable(interactionSource = interactions, indication = androidx.compose.material3.ripple(), role = Role.Button) {
                onClick(element)
            }
    } else {
        Modifier
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(hauteur)
            .testTag(TableauTags.ligne(index))
            .then(cliquable)
            .background(fond)
            .padding(horizontal = PaddingHorizontal),
        verticalAlignment = Alignment.CenterVertically
    ) {
        colonnes.forEach { colonne -> Cellule(colonne) { colonne.cellule(element) } }
    }
}

@Composable
private fun RowScope.Cellule(colonne: ColonneTableau<*>, contenu: @Composable () -> Unit) {
    val largeur = when (val l = colonne.largeur) {
        is LargeurColonne.Fixe -> Modifier.width(l.largeur)
        is LargeurColonne.Proportionnelle -> Modifier.weight(l.poids)
    }
    Box(
        modifier = largeur.padding(end = 12.dp),
        contentAlignment = when (colonne.alignement) {
            Alignment.End -> Alignment.CenterEnd
            Alignment.CenterHorizontally -> Alignment.Center
            else -> Alignment.CenterStart
        }
    ) {
        contenu()
    }
}
