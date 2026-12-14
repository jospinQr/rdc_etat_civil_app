package org.megamind.rdc_etat_civil_app.ui.screen.main

import org.megamind.rdc_etat_civil_app.ui.component.ColonneDefilante
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import org.jetbrains.compose.resources.painterResource
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.ui.component.AppDialog
import org.megamind.rdc_etat_civil_app.ui.component.TailleDialogue
import rdc_etat_civil_app.composeapp.generated.resources.Res
import rdc_etat_civil_app.composeapp.generated.resources.min
import androidx.compose.ui.semantics.Role as RoleSemantique

/** Largeurs du panneau : déplié (libellés visibles) et replié (rail d'icônes). */
private val LargeurDepliee = 264.dp
private val LargeurRepliee = 72.dp

/** Retrait horizontal des entrées dans le panneau. */
private val RetraitItem = 12.dp

/**
 * Marge de l'icône dans une entrée : identique dans les deux états, l'icône reste
 * centrée dans le rail replié ((72 − 2×12 − 20) / 2 = 14) et ne bouge pas à l'animation.
 */
private val MargeIcone = 14.dp

private const val DureeAnimation = 200

/** Opacités du bleu (`primary`) : fond du panneau (très léger) et entrée active. */
private const val OpaciteFondPanneau = 0.05f
private const val OpaciteEntreeActive = 0.12f

/**
 * Panneau latéral de navigation (desktop) : en-tête de l'application, entrées groupées par section
 * et filtrées selon le rôle, carte de l'utilisateur connecté avec déconnexion.
 * Repliable en rail d'icônes ; en mode replié, chaque entrée affiche son libellé en infobulle.
 */
@Composable
fun PanneauLateral(
    items: List<NavBarItem>,
    currentDestination: NavDestination?,
    replie: Boolean,
    onBasculerReplie: () -> Unit,
    onNaviguer: (NavBarItem) -> Unit,
    userName: String?,
    userRole: Role?,
    territoryBadge: String?,
    onDeconnexion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val largeur by animateDpAsState(
        targetValue = if (replie) LargeurRepliee else LargeurDepliee,
        animationSpec = tween(DureeAnimation),
    )
    var confirmerDeconnexion by rememberSaveable { mutableStateOf(false) }

    // Pas de bordure : le fond bleu translucide suffit à séparer le panneau du contenu.
    Surface(
        modifier = modifier.width(largeur).fillMaxHeight().clipToBounds(),
        color = MaterialTheme.colorScheme.primary.copy(alpha = OpaciteFondPanneau),
    ) {
        Column(Modifier.fillMaxHeight()) {
            EntetePanneau(replie = replie, onBasculerReplie = onBasculerReplie)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            val estSelectionne: (NavBarItem) -> Boolean = { item ->
                currentDestination?.hierarchy?.any { it.route == item.route } == true
            }

            // Sections principales, défilantes si la fenêtre est basse
            ColonneDefilante(
                modifier = Modifier.weight(1f),
                modifierContenu = Modifier.padding(vertical = 8.dp),
            ) {
                SectionMenu.entries.filter { it != SectionMenu.SYSTEME }.forEach { section ->
                    SectionEntrees(
                        section = section,
                        items = items.filter { it.section == section },
                        replie = replie,
                        estSelectionne = estSelectionne,
                        onNaviguer = onNaviguer,
                    )
                }
            }

            // Section système, ancrée en bas
            SectionEntrees(
                section = SectionMenu.SYSTEME,
                items = items.filter { it.section == SectionMenu.SYSTEME },
                replie = replie,
                estSelectionne = estSelectionne,
                onNaviguer = onNaviguer,
            )

            // Action de déconnexion, séparée de la navigation
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = RetraitItem + 8.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Box(Modifier.padding(horizontal = RetraitItem)) {
                EntreeMenu(
                    label = "Se déconnecter",
                    icone = rememberVectorPainter(Icons.AutoMirrored.Rounded.Logout),
                    selectionne = false,
                    replie = replie,
                    onClick = { confirmerDeconnexion = true },
                    teinte = MaterialTheme.colorScheme.error,
                    role = RoleSemantique.Button,
                )
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            CarteUtilisateur(
                replie = replie,
                userName = userName,
                userRole = userRole,
                territoryBadge = territoryBadge,
            )
        }
    }

    if (confirmerDeconnexion) {
        AppDialog(
            onDismissRequest = { confirmerDeconnexion = false },
            titre = "Se déconnecter ?",
            taille = TailleDialogue.COMPACTE,
            actions = {
                TextButton(onClick = { confirmerDeconnexion = false }) { Text("Annuler") }
                Button(
                    onClick = {
                        confirmerDeconnexion = false
                        onDeconnexion()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) { Text("Se déconnecter") }
            },
        ) {
            Text(
                "Votre session sera fermée. Les données non enregistrées seront perdues.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun EntetePanneau(replie: Boolean, onBasculerReplie: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = RetraitItem),
        contentAlignment = if (replie) Alignment.Center else Alignment.CenterStart,
    ) {
        if (replie) {
            InfoBulle(texte = "Déplier le menu", active = true) {
                IconButton(
                    onClick = onBasculerReplie,
                    modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                ) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Déplier le menu")
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(Res.drawable.min),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(36.dp),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "État civil",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                    )
                    Text(
                        "République Démocratique du Congo",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                InfoBulle(texte = "Replier le menu", active = true) {
                    IconButton(
                        onClick = onBasculerReplie,
                        modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.MenuOpen,
                            contentDescription = "Replier le menu",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionEntrees(
    section: SectionMenu,
    items: List<NavBarItem>,
    replie: Boolean,
    estSelectionne: (NavBarItem) -> Boolean,
    onNaviguer: (NavBarItem) -> Unit,
) {
    if (items.isEmpty()) return

    section.titre?.let { titre ->
        if (replie) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
        } else {
            Text(
                text = titre.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(start = RetraitItem + MargeIcone, top = 16.dp, bottom = 6.dp),
            )
        }
    }

    Column(
        modifier = Modifier.padding(horizontal = RetraitItem),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items.forEach { item ->
            EntreePanneau(
                item = item,
                selectionne = estSelectionne(item),
                replie = replie,
                onClick = { onNaviguer(item) },
            )
        }
    }
}

@Composable
private fun EntreePanneau(
    item: NavBarItem,
    selectionne: Boolean,
    replie: Boolean,
    onClick: () -> Unit,
) {
    EntreeMenu(
        label = item.label,
        icone = (if (selectionne) item.iconeActive else item.iconeInactive).painter(),
        selectionne = selectionne,
        replie = replie,
        onClick = onClick,
    )
}

/**
 * Entrée cliquable du panneau (navigation ou action).
 *
 * @param teinte couleur du contenu forcée (action destructive…) ; null : couleurs de navigation.
 * @param role rôle d'accessibilité : onglet pour la navigation, bouton pour une action.
 */
@Composable
private fun EntreeMenu(
    label: String,
    icone: Painter,
    selectionne: Boolean,
    replie: Boolean,
    onClick: () -> Unit,
    teinte: Color? = null,
    role: RoleSemantique = RoleSemantique.Tab,
) {
    val interactions = remember { MutableInteractionSource() }
    val survole by interactions.collectIsHoveredAsState()
    val couleurs = MaterialTheme.colorScheme

    val fond by animateColorAsState(
        when {
            selectionne -> couleurs.primary.copy(alpha = OpaciteEntreeActive)
            survole -> (teinte ?: couleurs.primary).copy(alpha = 0.06f)
            else -> Color.Transparent
        }
    )
    val contenu = teinte ?: if (selectionne) couleurs.primary else couleurs.onSurfaceVariant
    val forme = RoundedCornerShape(8.dp)

    InfoBulle(texte = label, active = replie) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(forme)
                .background(fond)
                .hoverable(interactions)
                .selectable(
                    selected = selectionne,
                    onClick = onClick,
                    role = role,
                )
                .pointerHoverIcon(PointerIcon.Hand),
            contentAlignment = Alignment.CenterStart,
        ) {
            // Indicateur de l'entrée active
            if (selectionne) {
                Box(
                    Modifier
                        .width(3.dp)
                        .height(20.dp)
                        .background(couleurs.primary, RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                )
            }
            Row(
                modifier = Modifier.padding(start = MargeIcone),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = icone,
                    contentDescription = if (replie) label else null,
                    tint = if (selectionne && teinte == null) couleurs.primary else contenu,
                    modifier = Modifier.size(20.dp),
                )
                AnimatedVisibility(
                    visible = !replie,
                    enter = fadeIn(tween(DureeAnimation)),
                    exit = fadeOut(tween(DureeAnimation / 2)),
                ) {
                    Text(
                        text = label,
                        modifier = Modifier.padding(start = 12.dp, end = 12.dp),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (selectionne) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = contenu,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CarteUtilisateur(
    replie: Boolean,
    userName: String?,
    userRole: Role?,
    territoryBadge: String?,
) {
    val nom = userName?.takeIf { it.isNotBlank() } ?: "Utilisateur"
    val libelleRole = userRole?.libelle ?: "—"

    if (replie) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            InfoBulle(texte = "$nom · $libelleRole", active = true) {
                Avatar(nom)
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = RetraitItem + 4.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Avatar(nom)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    nom,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    libelleRole,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                territoryBadge?.let {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun Avatar(nom: String) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initiales(nom),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

/** Initiales (2 lettres maximum) d'un nom d'utilisateur : « jean.mukendi » → « JM ». */
internal fun initiales(nom: String): String =
    nom.split(' ', '.', '_', '-')
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

/** Infobulle à droite de l'élément, affichée seulement si [active]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InfoBulle(texte: String, active: Boolean, content: @Composable () -> Unit) {
    if (!active) {
        content()
        return
    }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Right),
        tooltip = { PlainTooltip { Text(texte) } },
        state = rememberTooltipState(),
    ) {
        content()
    }
}
