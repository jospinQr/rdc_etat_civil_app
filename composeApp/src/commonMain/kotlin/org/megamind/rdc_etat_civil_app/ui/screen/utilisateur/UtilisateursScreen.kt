package org.megamind.rdc_etat_civil_app.ui.screen.utilisateur

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FirstPage
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LastPage
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.compose.viewmodel.koinViewModel
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.domain.model.ReferenceTerritoriale
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.ui.component.ColonneTableau
import org.megamind.rdc_etat_civil_app.ui.component.LargeurColonne
import org.megamind.rdc_etat_civil_app.ui.component.TableauDonnees
import org.megamind.rdc_etat_civil_app.ui.screen.main.initiales
import org.megamind.rdc_etat_civil_app.ui.screen.main.libelle

/** Identifiants de test de l'écran. */
object UtilisateursTags {
    const val TABLEAU = "utilisateurs_tableau"
    const val CREER = "utilisateurs_creer"
    const val RECHERCHE = "utilisateurs_recherche"
    const val FORMULAIRE = "utilisateurs_formulaire"
    const val ENREGISTRER = "utilisateurs_enregistrer"
    const val IDENTIFIANTS = "utilisateurs_identifiants"
    fun carteRole(role: Role) = "utilisateurs_role_${role.name}"
    fun menuLigne(id: Long) = "utilisateurs_menu_$id"
}

/** Actions de l'écran ; valeurs par défaut inertes pour les previews et les tests. */
data class UtilisateursActions(
    val onCreer: () -> Unit = {},
    val onModifier: (CompteUtilisateur) -> Unit = {},
    val onReinitialiser: (CompteUtilisateur) -> Unit = {},
    val onDesactiver: (CompteUtilisateur) -> Unit = {},
    val onReactiver: (CompteUtilisateur) -> Unit = {},
    val onRecherche: (String) -> Unit = {},
    val onFiltreRole: (Role?) -> Unit = {},
    val onFiltreStatut: (FiltreStatut) -> Unit = {},
    val onPremierePage: () -> Unit = {},
    val onPagePrecedente: () -> Unit = {},
    val onPageSuivante: () -> Unit = {},
    val onDernierePage: () -> Unit = {},
    val onActualiser: () -> Unit = {},
    val formulaire: FormulaireActions = FormulaireActions(),
    val onFermerIdentifiants: () -> Unit = {},
    val onFermerReinitialisation: () -> Unit = {},
    val onMotDePasseReinitialisation: (String) -> Unit = {},
    val onGenererReinitialisation: () -> Unit = {},
    val onConfirmerReinitialisation: () -> Unit = {},
    val onAnnulerDesactivation: () -> Unit = {},
    val onConfirmerDesactivation: () -> Unit = {},
)

@Composable
fun UtilisateursScreen(
    windowSizeClass: WindowSizeClass,
    modifier: Modifier = Modifier,
    viewModel: UtilisateursViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    val actions = remember(viewModel) {
        UtilisateursActions(
            onCreer = viewModel::ouvrirCreation,
            onModifier = viewModel::ouvrirModification,
            onReinitialiser = viewModel::ouvrirReinitialisation,
            onDesactiver = viewModel::demanderDesactivation,
            onReactiver = viewModel::reactiver,
            onRecherche = viewModel::onRecherche,
            onFiltreRole = viewModel::onFiltreRole,
            onFiltreStatut = viewModel::onFiltreStatut,
            onPremierePage = viewModel::premierePage,
            onPagePrecedente = viewModel::pagePrecedente,
            onPageSuivante = viewModel::pageSuivante,
            onDernierePage = viewModel::dernierePage,
            onActualiser = viewModel::actualiser,
            formulaire = FormulaireActions(
                onFermer = viewModel::fermerFormulaire,
                onUsername = viewModel::onUsername,
                onMotDePasse = viewModel::onMotDePasse,
                onGenererMotDePasse = viewModel::genererMotDePasseFormulaire,
                onRole = viewModel::onRole,
                onProvince = viewModel::onProvince,
                onEntite = viewModel::onEntite,
                onCommune = viewModel::onCommune,
                onEtablissement = viewModel::onEtablissement,
                onRechargerReferentiel = viewModel::chargerReferentielSiBesoin,
                onEnregistrer = viewModel::enregistrer,
            ),
            onFermerIdentifiants = viewModel::fermerIdentifiants,
            onFermerReinitialisation = viewModel::fermerReinitialisation,
            onMotDePasseReinitialisation = viewModel::onMotDePasseReinitialisation,
            onGenererReinitialisation = viewModel::genererMotDePasseReinitialisation,
            onConfirmerReinitialisation = viewModel::confirmerReinitialisation,
            onAnnulerDesactivation = viewModel::annulerDesactivation,
            onConfirmerDesactivation = viewModel::confirmerDesactivation,
        )
    }

    UtilisateursScreenContent(
        uiState = uiState,
        actions = actions,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

/** Contenu de l'écran, sans ViewModel : tout passe par [uiState] et [actions]. */
@Composable
fun UtilisateursScreenContent(
    uiState: UtilisateursUiState,
    actions: UtilisateursActions,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(modifier = modifier, snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val compact = maxWidth < 760.dp
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EnTete(onCreer = actions.onCreer)
                BarreFiltres(uiState = uiState, actions = actions, compact = compact)
                TableauComptes(
                    uiState = uiState,
                    actions = actions,
                    compact = compact,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
    }

    uiState.formulaire?.let { formulaire ->
        FormulaireCompteDialog(
            formulaire = formulaire,
            referentiel = uiState.referentiel,
            referentielChargement = uiState.referentielChargement,
            referentielErreur = uiState.referentielErreur,
            etablissements = uiState.etablissements,
            etablissementsChargement = uiState.etablissementsChargement,
            actions = actions.formulaire,
        )
    }
    uiState.identifiants?.let { IdentifiantsDialog(it, onFermer = actions.onFermerIdentifiants) }
    uiState.reinitialisation?.let { saisie ->
        ReinitialisationDialog(
            saisie = saisie,
            onMotDePasse = actions.onMotDePasseReinitialisation,
            onGenerer = actions.onGenererReinitialisation,
            onConfirmer = actions.onConfirmerReinitialisation,
            onFermer = actions.onFermerReinitialisation,
        )
    }
    uiState.aDesactiver?.let { compte ->
        DesactivationDialog(
            compte = compte,
            onConfirmer = actions.onConfirmerDesactivation,
            onAnnuler = actions.onAnnulerDesactivation,
        )
    }
}

// ---------------------------------------------------------------------------------- En-tête et filtres

@Composable
private fun EnTete(onCreer: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Utilisateurs", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text(
                "Créez les comptes du personnel et attribuez à chacun son rôle et son ressort.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Button(onClick = onCreer, modifier = Modifier.testTag(UtilisateursTags.CREER)) {
            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Créer un compte")
        }
    }
}

@Composable
private fun BarreFiltres(uiState: UtilisateursUiState, actions: UtilisateursActions, compact: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(
                value = uiState.recherche,
                onValueChange = actions.onRecherche,
                placeholder = { Text("Rechercher un compte") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.recherche.isNotEmpty()) {
                        IconButton(onClick = { actions.onRecherche("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Effacer la recherche")
                        }
                    }
                },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .then(if (compact) Modifier.weight(1f) else Modifier.width(340.dp))
                    .testTag(UtilisateursTags.RECHERCHE),
            )
            if (!compact) Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FiltreStatut.entries.forEach { statut ->
                    FilterChip(
                        selected = uiState.filtreStatut == statut,
                        onClick = { actions.onFiltreStatut(statut) },
                        label = { Text(statut.libelle) },
                        colors = couleursFiltreNeutre(),
                    )
                }
            }
        }

        // Filtre par rôle : la pastille reprend la teinte du badge affiché dans le tableau
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FilterChip(
                selected = uiState.filtreRole == null,
                onClick = { actions.onFiltreRole(null) },
                label = { Text("Tous les rôles") },
                colors = couleursFiltreNeutre(),
            )
            rolesOrdonnes.forEach { role ->
                val selectionne = uiState.filtreRole == role
                FilterChip(
                    selected = selectionne,
                    onClick = { actions.onFiltreRole(if (selectionne) null else role) },
                    label = { Text(role.libelle) },
                    leadingIcon = { Pastille(role.teinte) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = role.teinte.copy(alpha = 0.12f),
                        selectedLabelColor = role.teinte,
                    ),
                )
            }
        }
    }
}

@Composable
private fun couleursFiltreNeutre() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
    selectedLabelColor = MaterialTheme.colorScheme.primary,
)

// ---------------------------------------------------------------------------------- Tableau

@Composable
private fun TableauComptes(
    uiState: UtilisateursUiState,
    actions: UtilisateursActions,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val tableau = uiState.tableau
    val colonnes = buildList<ColonneTableau<CompteUtilisateur>> {
        add(ColonneTableau("Utilisateur", LargeurColonne.Proportionnelle(2f, 180.dp)) { compte ->
            CelluleUtilisateur(compte, soiMeme = uiState.estSoiMeme(compte))
        })
        add(ColonneTableau("Rôle", LargeurColonne.Proportionnelle(1.6f, 170.dp)) { BadgeRole(it.role) })
        if (!compact) {
            add(ColonneTableau("Ressort", LargeurColonne.Proportionnelle(2.4f, 200.dp)) { CelluleRessort(it) })
        }
        add(ColonneTableau("Statut", LargeurColonne.Fixe(116.dp)) { StatutCompte(it.actif) })
        add(ColonneTableau("", LargeurColonne.Fixe(56.dp), Alignment.End) { compte ->
            MenuCompte(
                compte = compte,
                soiMeme = uiState.estSoiMeme(compte),
                enCours = uiState.statutEnCours == compte.id,
                actions = actions,
            )
        })
    }

    TableauDonnees(
        elements = tableau.elements,
        colonnes = colonnes,
        modifier = modifier.testTag(UtilisateursTags.TABLEAU),
        cle = { it.id },
        onLigneClick = actions.onModifier,
        chargement = uiState.chargement,
        hauteurLigne = 60.dp,
        etatVide = { EtatVideComptes(uiState, actions) },
        pied = {
            BarrePagination(
                tableau = tableau,
                chargement = uiState.chargement,
                compact = compact,
                erreur = uiState.erreurTableau?.takeIf { tableau.elements.isNotEmpty() },
                actions = actions,
            )
        },
    )
}

@Composable
private fun CelluleUtilisateur(compte: CompteUtilisateur, soiMeme: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.alpha(if (compte.actif) 1f else 0.55f),
    ) {
        AvatarCompte(compte.username, compte.role)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                compte.username,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (soiMeme) {
                Text("Votre compte", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun CelluleRessort(compte: CompteUtilisateur) {
    Column {
        Text(
            compte.cheminTerritorial(),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (compte.role == Role.ADMIN) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
        )
        compte.etablissementSante?.let {
            Text(
                it.designation,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MenuCompte(
    compte: CompteUtilisateur,
    soiMeme: Boolean,
    enCours: Boolean,
    actions: UtilisateursActions,
) {
    var ouvert by remember { mutableStateOf(false) }
    if (enCours) {
        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        return
    }
    Box {
        IconButton(onClick = { ouvert = true }, modifier = Modifier.testTag(UtilisateursTags.menuLigne(compte.id))) {
            Icon(Icons.Rounded.MoreVert, contentDescription = "Actions sur le compte ${compte.username}")
        }
        DropdownMenu(expanded = ouvert, onDismissRequest = { ouvert = false }) {
            EntreeMenu("Modifier", Icons.Rounded.Edit) { ouvert = false; actions.onModifier(compte) }
            EntreeMenu("Réinitialiser le mot de passe", Icons.Rounded.LockReset) {
                ouvert = false; actions.onReinitialiser(compte)
            }
            if (!soiMeme) {
                HorizontalDivider(Modifier.padding(vertical = 4.dp))
                if (compte.actif) {
                    EntreeMenu("Désactiver le compte", Icons.Rounded.PersonOff, MaterialTheme.colorScheme.error) {
                        ouvert = false; actions.onDesactiver(compte)
                    }
                } else {
                    EntreeMenu("Réactiver le compte", Icons.Rounded.HowToReg) { ouvert = false; actions.onReactiver(compte) }
                }
            }
        }
    }
}

@Composable
private fun EntreeMenu(libelle: String, icone: ImageVector, teinte: Color? = null, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(libelle, color = teinte ?: Color.Unspecified) },
        leadingIcon = { Icon(icone, contentDescription = null, tint = teinte ?: MaterialTheme.colorScheme.onSurfaceVariant) },
        onClick = onClick,
    )
}

@Composable
private fun EtatVideComptes(uiState: UtilisateursUiState, actions: UtilisateursActions) {
    val filtre = uiState.recherche.isNotBlank() || uiState.filtreRole != null || uiState.filtreStatut != FiltreStatut.TOUS
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        val (icone, titre, detail) = when {
            uiState.erreurTableau != null -> Triple(Icons.Rounded.Groups, "Impossible de charger les comptes", uiState.erreurTableau ?: "")
            filtre -> Triple(Icons.Rounded.SearchOff, "Aucun compte ne correspond", "Modifiez la recherche ou retirez un filtre.")
            else -> Triple(Icons.Rounded.Groups, "Aucun compte pour l'instant", "Créez le premier compte et attribuez-lui un rôle.")
        }
        Icon(icone, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(titre, style = MaterialTheme.typography.titleMedium)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        when {
            uiState.erreurTableau != null -> OutlinedButton(onClick = actions.onActualiser) { Text("Réessayer") }
            filtre -> OutlinedButton(onClick = {
                actions.onRecherche("")
                actions.onFiltreRole(null)
                actions.onFiltreStatut(FiltreStatut.TOUS)
            }) { Text("Retirer les filtres") }
            else -> Button(onClick = actions.onCreer) { Text("Créer un compte") }
        }
    }
}

/** Pied du tableau : nombre de comptes à gauche ; Premier, Précédent, page, Suivant, Dernier à droite. */
@Composable
private fun RowScope.BarrePagination(
    tableau: PageResultat<CompteUtilisateur>,
    chargement: Boolean,
    compact: Boolean,
    erreur: String?,
    actions: UtilisateursActions,
) {
    when {
        erreur != null -> Text(
            erreur,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        !compact -> Text(
            when (tableau.totalElements) {
                0L -> "Aucun compte"
                1L -> "1 compte"
                else -> "Comptes ${tableau.premierRang} – ${tableau.dernierRang} sur ${tableau.totalElements}"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        else -> Spacer(Modifier.weight(1f))
    }
    val reculer = !chargement && !tableau.estPremiere
    val avancer = !chargement && !tableau.estDerniere
    BoutonPage("Premier", Icons.Rounded.FirstPage, reculer, compact, actions.onPremierePage, iconeAvant = true)
    BoutonPage("Précédent", Icons.Rounded.ChevronLeft, reculer, compact, actions.onPagePrecedente, iconeAvant = true)
    Text(
        "Page ${if (tableau.totalPages == 0) 0 else tableau.page + 1} sur ${tableau.totalPages}",
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(horizontal = 12.dp),
    )
    BoutonPage("Suivant", Icons.Rounded.ChevronRight, avancer, compact, actions.onPageSuivante, iconeAvant = false)
    BoutonPage("Dernier", Icons.Rounded.LastPage, avancer, compact, actions.onDernierePage, iconeAvant = false)
}

@Composable
private fun BoutonPage(
    libelle: String,
    icone: ImageVector,
    actif: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    iconeAvant: Boolean,
) {
    if (compact) {
        IconButton(onClick = onClick, enabled = actif) { Icon(icone, contentDescription = libelle) }
        return
    }
    TextButton(onClick = onClick, enabled = actif) {
        if (iconeAvant) Icon(icone, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(libelle, modifier = Modifier.padding(horizontal = 4.dp))
        if (!iconeAvant) Icon(icone, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

// ---------------------------------------------------------------------------------- Éléments partagés

@Composable
internal fun Pastille(couleur: Color, taille: androidx.compose.ui.unit.Dp = 8.dp) {
    Box(Modifier.size(taille).background(couleur, CircleShape))
}

/** Badge du rôle : pastille et libellé dans la teinte du rôle. */
@Composable
internal fun BadgeRole(role: Role) {
    Surface(color = role.teinte.copy(alpha = 0.10f), shape = RoundedCornerShape(6.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Pastille(role.teinte, 7.dp)
            Spacer(Modifier.width(6.dp))
            Text(
                role.libelle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = role.teinte,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun AvatarCompte(username: String, role: Role) {
    Box(
        modifier = Modifier.size(34.dp).background(role.teinte.copy(alpha = 0.12f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initiales(username),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = role.teinte,
        )
    }
}

@Composable
private fun StatutCompte(actif: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Pastille(if (actif) Color(0xFF3B8A1E) else MaterialTheme.colorScheme.outline)
        Spacer(Modifier.width(8.dp))
        Text(
            if (actif) "Actif" else "Désactivé",
            style = MaterialTheme.typography.bodyMedium,
            color = if (actif) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ---------------------------------------------------------------------------------- Preview

@Composable
@Preview(showBackground = true, widthDp = 1100, heightDp = 700)
fun UtilisateursScreenContentPreview() {
    MaterialTheme {
        UtilisateursScreenContent(uiState = utilisateursUiStateExemple(), actions = UtilisateursActions())
    }
}

/** Données d'exemple : une page de comptes de tous les rôles (preview et tests). */
internal fun utilisateursUiStateExemple(): UtilisateursUiState {
    val nordKivu = ReferenceTerritoriale(1, "Nord-Kivu")
    val butembo = ReferenceTerritoriale(4, "Butembo")
    val bulengera = ReferenceTerritoriale(12, "Bulengera")
    val comptes = listOf(
        CompteUtilisateur(1, "admin", Role.ADMIN, actif = true),
        CompteUtilisateur(2, "esther.kavira", Role.ETABLISSEMENT, true, nordKivu, butembo, bulengera, ReferenceTerritoriale(3, "HGR Butembo")),
        CompteUtilisateur(3, "jean.muhindo", Role.OEC, true, nordKivu, butembo, bulengera),
        CompteUtilisateur(4, "paluku.k", Role.AGENT_RECUPERATION, false, nordKivu, butembo, bulengera),
        CompteUtilisateur(5, "masika.cb", Role.CB, true, nordKivu, butembo),
        CompteUtilisateur(6, "kasereka.cd", Role.CD, true, nordKivu),
    )
    return UtilisateursUiState(
        tableau = PageResultat(elements = comptes, page = 0, taillePage = 20, totalElements = 6, totalPages = 1),
        utilisateurCourant = "admin",
    )
}
