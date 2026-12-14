package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Largeurs normalisées des dialogues de l'application (alignées sur Material 3) :
 * - COMPACTE : confirmation, message court ;
 * - STANDARD : fiche de consultation (560 dp, maximum Material 3 d'un dialogue simple) ;
 * - LARGE : formulaire en deux colonnes (les champs passent en deux colonnes à 600 dp de contenu).
 */
enum class TailleDialogue(val largeurMax: Dp) {
    COMPACTE(400.dp),
    STANDARD(560.dp),
    LARGE(680.dp),
}

/** Marge minimale autour d'un dialogue sur petit écran. */
private val MargeEcran = 16.dp

/**
 * En dessous de ces dimensions de fenêtre, un dialogue LARGE (formulaire) occupe tout l'écran :
 * tablette en paysage clavier ouvert, téléphone, petite fenêtre de bureau.
 */
private val LargeurMinFenetreFormulaire = 600.dp
private val HauteurMinFenetreFormulaire = 560.dp

/** Part maximale de la hauteur de la fenêtre occupée par un dialogue. */
private const val HauteurMaxRelative = 0.9f

/**
 * Dialogue standard de l'application : largeur normalisée ([taille]), marge sur petit écran,
 * hauteur bornée, en-tête et actions fixes, contenu défilant entre les deux.
 *
 * @param hauteur hauteur fixe (bornée par la fenêtre), pour un assistant dont la taille ne doit pas
 *                varier d'une étape à l'autre ; null : hauteur ajustée au contenu.
 * @param fermable faux pendant un traitement : ni la croix, ni Échap, ni un clic extérieur ne ferment.
 * @param enteteComplement contenu sous le titre, avant le séparateur (indicateur d'étapes…).
 */
@Composable
fun AppDialog(
    onDismissRequest: () -> Unit,
    titre: String,
    modifier: Modifier = Modifier,
    taille: TailleDialogue = TailleDialogue.STANDARD,
    surtitre: String? = null,
    sousTitre: String? = null,
    hauteur: Dp? = null,
    fermable: Boolean = true,
    fermerEnCliquantDehors: Boolean = true,
    enteteComplement: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    contenu: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = { if (fermable) onDismissRequest() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = fermable,
            dismissOnClickOutside = fermable && fermerEnCliquantDehors,
        )
    ) {
        BoxWithConstraints {
            val pleinEcran = taille == TailleDialogue.LARGE &&
                (maxWidth < LargeurMinFenetreFormulaire || maxHeight < HauteurMinFenetreFormulaire)
            val largeur = min(taille.largeurMax, maxWidth - MargeEcran * 2)
            val hauteurMax = min(maxHeight * HauteurMaxRelative, maxHeight - MargeEcran * 2)
            val modifierTaille = when {
                pleinEcran -> Modifier.fillMaxSize()
                hauteur != null -> Modifier.width(largeur).height(min(hauteur, hauteurMax))
                else -> Modifier.width(largeur).heightIn(max = hauteurMax)
            }

            Surface(
                modifier = modifier.then(modifierTaille),
                shape = if (pleinEcran) RectangleShape else MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 12.dp, top = 16.dp, bottom = if (enteteComplement == null) 16.dp else 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                            surtitre?.let {
                                Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(titre, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                            sousTitre?.let {
                                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = onDismissRequest, enabled = fermable) {
                            Icon(Icons.Rounded.Close, contentDescription = "Fermer")
                        }
                    }
                    enteteComplement?.invoke()
                    HorizontalDivider()

                    ColonneDefilante(
                        modifier = Modifier.weight(1f, fill = hauteur != null || pleinEcran),
                        modifierContenu = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        content = contenu
                    )

                    if (actions != null) {
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            content = actions
                        )
                    }
                }
            }
        }
    }
}

/**
 * Deux colonnes de même largeur, empilées si la place manque (fiches de détail).
 */
@Composable
fun DeuxColonnes(
    modifier: Modifier = Modifier,
    largeurMin: Dp = 400.dp,
    espacement: Dp = 24.dp,
    premiere: @Composable ColumnScope.() -> Unit,
    seconde: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        if (maxWidth >= largeurMin) {
            Row(horizontalArrangement = Arrangement.spacedBy(espacement)) {
                Column(Modifier.weight(1f), content = premiere)
                Column(Modifier.weight(1f), content = seconde)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(espacement)) {
                Column(content = premiere)
                Column(content = seconde)
            }
        }
    }
}
