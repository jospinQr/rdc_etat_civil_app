package org.megamind.rdc_etat_civil_app.ui.screen.naissance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FirstPage
import androidx.compose.material.icons.rounded.LastPage
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.SituationMatrimoniale
import org.megamind.rdc_etat_civil_app.domain.model.StatutPersonne
import org.megamind.rdc_etat_civil_app.domain.model.TypeEtablissement
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.ui.component.ColonneTableau
import org.megamind.rdc_etat_civil_app.ui.component.LargeurColonne
import org.megamind.rdc_etat_civil_app.ui.component.TableauDonnees
import org.megamind.rdc_etat_civil_app.ui.component.colonneTexte
import org.megamind.rdc_etat_civil_app.ui.component.AppDatePickerField
import org.megamind.rdc_etat_civil_app.ui.component.AppDialog
import org.megamind.rdc_etat_civil_app.ui.component.DeuxColonnes
import org.megamind.rdc_etat_civil_app.ui.component.TailleDialogue
import org.megamind.rdc_etat_civil_app.ui.component.AppFormTextField
import org.megamind.rdc_etat_civil_app.ui.component.AppTimePickerField
import org.megamind.rdc_etat_civil_app.ui.component.FormSectionTitle
import org.megamind.rdc_etat_civil_app.ui.component.SexeRadioSelector
import org.megamind.rdc_etat_civil_app.ui.component.TwoColumnFields
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val formatDate: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

private fun LocalDate?.affichage(): String = this?.format(formatDate) ?: "—"

private fun Personne.nomComplet(): String = listOfNotNull(nom, postnom, prenom).joinToString(" ")

// ====================================================================================
// Écran : NaissanceScreen (état, ViewModel) -> NaissanceScreenContent (sans état) -> Preview
// ====================================================================================

/**
 * Actions de l'écran naissances. Toutes ont une valeur par défaut sans effet,
 * pour construire [NaissanceScreenContent] dans une preview ou un test sans ViewModel.
 */
data class NaissanceActions(
    val onNouvelleNaissance: () -> Unit = {},
    val onTelechargerPdf: (Long) -> Unit = {},
    // Détail d'un certificat (clic sur une ligne)
    val onOuvrirDetail: (CertificatNaissance) -> Unit = {},
    val onFermerDetail: () -> Unit = {},
    // Pagination du tableau
    val onPremierePage: () -> Unit = {},
    val onPagePrecedente: () -> Unit = {},
    val onPageSuivante: () -> Unit = {},
    val onDernierePage: () -> Unit = {},
    val onActualiser: () -> Unit = {},
    // Assistant d'enregistrement
    val onFermerAssistant: () -> Unit = {},
    val onFormChange: (NaissanceFormState) -> Unit = {},
    val onParentChange: (RoleParent, ParentEtat) -> Unit = { _, _ -> },
    val onRechercherParent: (RoleParent) -> Unit = {},
    val onChoisirParent: (RoleParent, Personne) -> Unit = { _, _ -> },
    val onNouveauParent: (RoleParent) -> Unit = {},
    val onParentNonRenseigne: (RoleParent) -> Unit = {},
    val onRevenirRecherche: (RoleParent) -> Unit = {},
    val onEtapePrecedente: () -> Unit = {},
    val onEtapeSuivante: () -> Unit = {},
    val onAllerEtape: (EtapeNaissance) -> Unit = {},
)

/** Identifiants de test (Modifier.testTag) des éléments de l'écran. */
object NaissanceTags {
    const val TABLEAU = "naissances_tableau"
    const val ETAT_VIDE = "naissances_etat_vide"
    const val INFO_PAGE = "naissances_info_page"
    const val PREMIERE = "naissances_page_premiere"
    const val PRECEDENTE = "naissances_page_precedente"
    const val SUIVANTE = "naissances_page_suivante"
    const val DERNIERE = "naissances_page_derniere"
    const val NOUVELLE_NAISSANCE = "naissances_nouvelle"
    const val DETAIL = "naissances_detail"
    const val DETAIL_PDF = "naissances_detail_pdf"
    const val ASSISTANT = "naissances_assistant"
    fun pdfLigne(id: Long) = "naissances_pdf_$id"
}

@Composable
fun NaissanceScreen(
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    viewModel: NaissanceViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is NaissanceUiEvent.Success -> snackbarHostState.showSnackbar(event.message)

                is NaissanceUiEvent.CertificatCree -> scope.launch {
                    // Proposer l'ouverture du PDF sans bloquer la collecte des événements
                    val resultat = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = "Ouvrir le PDF",
                        duration = SnackbarDuration.Long
                    )
                    if (resultat == SnackbarResult.ActionPerformed) viewModel.onDownloadPdf(event.id)
                }

                is NaissanceUiEvent.Error -> snackbarHostState.showSnackbar(event.message)
                is NaissanceUiEvent.NavigateToDetail -> Unit
            }
        }
    }

    val actions = remember(viewModel) {
        NaissanceActions(
            onNouvelleNaissance = viewModel::showCreateDialog,
            onTelechargerPdf = viewModel::onDownloadPdf,
            onOuvrirDetail = viewModel::ouvrirDetail,
            onFermerDetail = viewModel::fermerDetail,
            onPremierePage = viewModel::premierePage,
            onPagePrecedente = viewModel::pagePrecedente,
            onPageSuivante = viewModel::pageSuivante,
            onDernierePage = viewModel::dernierePage,
            onActualiser = viewModel::actualiserTableau,
            onFermerAssistant = viewModel::hideCreateDialog,
            onFormChange = viewModel::onCreateFormChange,
            onParentChange = viewModel::onParentChange,
            onRechercherParent = viewModel::rechercherParent,
            onChoisirParent = viewModel::choisirParentExistant,
            onNouveauParent = viewModel::saisirNouveauParent,
            onParentNonRenseigne = viewModel::parentNonRenseigne,
            onRevenirRecherche = viewModel::revenirRechercheParent,
            onEtapePrecedente = viewModel::etapePrecedente,
            onEtapeSuivante = viewModel::etapeSuivante,
            onAllerEtape = viewModel::allerEtape,
        )
    }

    NaissanceScreenContent(
        uiState = uiState,
        actions = actions,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
    )
}

/** Contenu de l'écran, sans état ni ViewModel : tout passe par [uiState] et [actions]. */
@Composable
fun NaissanceScreenContent(
    uiState: NaissanceUiState,
    actions: NaissanceActions,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val compact = maxWidth < 720.dp
            val disposition = DispositionTableau.pour(maxWidth)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { EnTeteNaissances(uiState) }
                    if (uiState.canCreateCertificat) {
                        Button(
                            onClick = actions.onNouvelleNaissance,
                            modifier = Modifier.testTag(NaissanceTags.NOUVELLE_NAISSANCE)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Nouvelle naissance")
                        }
                    }
                }

                if (uiState.isLoadingPdf) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                TableauCertificats(
                    uiState = uiState,
                    actions = actions,
                    compact = compact,
                    disposition = disposition,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }

    uiState.selectedCertificat?.let { certificat ->
        DetailCertificatDialog(
            certificat = certificat,
            onFermer = actions.onFermerDetail,
            onPdf = { actions.onTelechargerPdf(certificat.id) }
        )
    }

    if (uiState.isCreateDialogVisible) {
        AssistantNaissanceDialog(
            uiState = uiState,
            onFermer = actions.onFermerAssistant,
            onFormChange = actions.onFormChange,
            onParentChange = actions.onParentChange,
            onRechercherParent = actions.onRechercherParent,
            onChoisirParent = actions.onChoisirParent,
            onNouveauParent = actions.onNouveauParent,
            onParentNonRenseigne = actions.onParentNonRenseigne,
            onRevenirRecherche = actions.onRevenirRecherche,
            onPrecedent = actions.onEtapePrecedente,
            onSuivant = actions.onEtapeSuivante,
            onAllerEtape = actions.onAllerEtape,
        )
    }
}

@Composable
@Preview(showBackground = true, widthDp = 1100, heightDp = 700)
fun NaissanceScreenContentPreview() {
    MaterialTheme {
        NaissanceScreenContent(
            uiState = naissanceUiStateExemple(),
            actions = NaissanceActions(),
        )
    }
}

/** Données d'exemple : page 2 sur 3 des certificats d'un établissement (preview et tests). */
internal fun naissanceUiStateExemple(): NaissanceUiState {
    fun personne(id: Long, nom: String, postnom: String, prenom: String?, sexe: Sexe, naissance: LocalDate) = Personne(
        id = id, nom = nom, postnom = postnom, prenom = prenom, sexe = sexe, lieuNaiss = null,
        dateNaissance = naissance, heureNaissance = null, profession = null, nationalite = null,
        communeChefferie = null, quartierGroup = null, avenueVillage = null, celluleLocalite = null,
        telephone = null, email = null, pereId = null, mereId = null,
        statut = StatutPersonne.VIVANT, situationMatrimoniale = SituationMatrimoniale.CELIBATAIRE
    )

    val etablissement = EtablissementSante(
        id = 1L, nom = "HGR Butembo", typeEtablissement = TypeEtablissement.HOPITAL, communeId = 1L
    )
    val mere = personne(1, "KAVIRA", "MASIKA", "Esther", Sexe.FEMININ, LocalDate.of(1995, 3, 2))
    val pere = personne(2, "MUHINDO", "KASEREKA", "Jean", Sexe.MASCULIN, LocalDate.of(1990, 7, 14))
    val enfants = listOf(
        Triple("KAMBALE", "MUHINDO", Sexe.MASCULIN),
        Triple("KAHINDO", "MUHINDO", Sexe.FEMININ),
        Triple("PALUKU", "KASEREKA", Sexe.MASCULIN),
    )
    val certificats = enfants.mapIndexed { i, (nom, postnom, sexe) ->
        CertificatNaissance(
            id = 30L - i,
            enfant = personne(10L + i, nom, postnom, null, sexe, LocalDate.of(2026, 11, 10 - i))
                .copy(heureNaissance = LocalTime.of(8 + i, 15)),
            mere = mere,
            pere = pere.takeIf { i != 2 },
            etablissementSante = etablissement,
            nomMedecin = "Dr Paluku",
            sageFemme = "Mme Kavugho",
            poids = 3.2 - i * 0.3,
            dateDelivrance = LocalDate.of(2026, 11, 12),
        )
    }
    return NaissanceUiState(
        creationInfo = NaissanceCreationInfo(userRole = Role.ETABLISSEMENT, etablissementSanteId = 1L, etablissementSante = etablissement),
        territoryInfo = NaissanceTerritoryInfo(communeName = "Bulengera", entiteName = "Butembo", provinceName = "Nord-Kivu"),
        tableau = PageResultat(elements = certificats, page = 1, taillePage = 20, totalElements = 43, totalPages = 3),
    )
}

@Composable
private fun EnTeteNaissances(uiState: NaissanceUiState) {
    val etablissement = uiState.creationInfo.etablissementSante
    Text("Naissances", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
    Text(
        text = when {
            etablissement != null -> "${etablissement.nom} · ${uiState.territoryInfo.displayLabel()}"
            uiState.isTerritoryLoading -> "Chargement du périmètre…"
            else -> uiState.territoryInfo.displayLabel()
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// ---------------------------------------------------------------------------------- Tableau

private fun CertificatNaissance.lieuNaissance(): String =
    if (naissanceDomicile) "Domicile" + (lieuNaissanceDomicile?.let { " — $it" } ?: "")
    else etablissementSante?.nom?.takeIf { it.isNotBlank() } ?: "Établissement"

private fun Personne.dateEtHeure(): String =
    dateNaissance.affichage() + (heureNaissance?.let { " à ${it.hour}h${it.minute.toString().padStart(2, '0')}" } ?: "")

/**
 * Colonnes du tableau selon la largeur disponible :
 * - LARGE (bureau, tablette en paysage) : toutes les colonnes ;
 * - MOYENNE (tablette en portrait) : l'essentiel, dont la mère ;
 * - ETROITE (téléphone, fenêtre réduite) : l'enfant sur deux lignes, avec son sexe et sa mère.
 */
internal enum class DispositionTableau(val hauteurLigne: Dp) {
    ETROITE(68.dp),
    MOYENNE(56.dp),
    LARGE(56.dp);

    companion object {
        fun pour(largeur: Dp): DispositionTableau = when {
            largeur < 640.dp -> ETROITE
            largeur < 960.dp -> MOYENNE
            else -> LARGE
        }
    }
}

/** « Fille, née de KAVIRA MASIKA Esther » : deuxième ligne de l'enfant en disposition étroite. */
private fun CertificatNaissance.resumeFiliation(): String {
    val fille = enfant.sexe == Sexe.FEMININ
    val sexe = if (fille) "Fille" else "Garçon"
    return mere?.let { "$sexe, ${if (fille) "née" else "né"} de ${it.nomComplet()}" } ?: sexe
}

@Composable
private fun CelluleEnfant(certificat: CertificatNaissance) {
    Column {
        Text(
            certificat.enfant.nomComplet(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            certificat.resumeFiliation(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TableauCertificats(
    uiState: NaissanceUiState,
    actions: NaissanceActions,
    compact: Boolean,
    disposition: DispositionTableau,
    modifier: Modifier = Modifier,
) {
    val tableau = uiState.tableau
    val rangs = tableau.elements.withIndex().associate { (i, c) -> c.id to tableau.premierRang + i }

    val colonnes = buildList<ColonneTableau<CertificatNaissance>> {
        if (disposition == DispositionTableau.ETROITE) {
            // Sans numéro de ligne : toute la largeur va au nom de l'enfant
            add(ColonneTableau("Enfant", LargeurColonne.Proportionnelle(1f, 150.dp)) { CelluleEnfant(it) })
            add(colonneTexte("Né(e) le", LargeurColonne.Fixe(100.dp)) { it.enfant.dateNaissance.affichage() })
        } else {
            add(colonneTexte("N°", LargeurColonne.Fixe(52.dp)) { "${rangs[it.id] ?: ""}" })
            add(colonneTexte("Enfant", LargeurColonne.Proportionnelle(2.2f, 160.dp), gras = true) { it.enfant.nomComplet() })
            add(colonneTexte("Sexe", LargeurColonne.Fixe(64.dp)) { if (it.enfant.sexe == Sexe.FEMININ) "F" else "M" })
            // L'heure n'est affichée qu'en grande largeur ; elle reste dans la fiche du certificat
            if (disposition == DispositionTableau.LARGE) {
                add(colonneTexte("Né(e) le", LargeurColonne.Proportionnelle(1.3f, 130.dp)) { it.enfant.dateEtHeure() })
            } else {
                add(colonneTexte("Né(e) le", LargeurColonne.Fixe(108.dp)) { it.enfant.dateNaissance.affichage() })
            }
            add(colonneTexte("Mère", LargeurColonne.Proportionnelle(2f, 140.dp)) { it.mere?.nomComplet() ?: "—" })
        }
        if (disposition == DispositionTableau.LARGE) {
            add(colonneTexte("Lieu de naissance", LargeurColonne.Proportionnelle(1.6f, 140.dp)) { it.lieuNaissance() })
            add(colonneTexte("Délivré le", LargeurColonne.Proportionnelle(1f, 100.dp)) { it.dateDelivrance.affichage() })
        }
        add(
            ColonneTableau("", LargeurColonne.Fixe(56.dp), Alignment.End) { certificat ->
                IconButton(
                    onClick = { actions.onTelechargerPdf(certificat.id) },
                    modifier = Modifier.testTag(NaissanceTags.pdfLigne(certificat.id))
                ) {
                    Icon(
                        Icons.Rounded.PictureAsPdf,
                        contentDescription = "Ouvrir le PDF",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
    }

    TableauDonnees(
        elements = tableau.elements,
        colonnes = colonnes,
        modifier = modifier.testTag(NaissanceTags.TABLEAU),
        cle = { it.id },
        onLigneClick = actions.onOuvrirDetail,
        estSelectionnee = { it.id == uiState.selectedCertificat?.id },
        chargement = uiState.isTableauLoading,
        hauteurLigne = disposition.hauteurLigne,
        etatVide = {
            if (uiState.tableauErreur != null) {
                EtatVide(
                    titre = "Impossible de charger les certificats",
                    detail = uiState.tableauErreur,
                    action = "Réessayer",
                    onAction = actions.onActualiser
                )
            } else {
                EtatVide(
                    titre = "Aucun certificat de naissance",
                    detail = "Les certificats que vous enregistrez apparaîtront ici."
                )
            }
        },
        pied = {
            BarrePagination(
                tableau = tableau,
                chargement = uiState.isTableauLoading,
                compact = compact,
                erreur = uiState.tableauErreur?.takeIf { tableau.elements.isNotEmpty() },
                actions = actions,
            )
        }
    )
}

/** Pied du tableau : « Lignes 21 – 40 sur 57 » à gauche ; Premier, Précédent, page, Suivant, Dernier à droite. */
@Composable
private fun RowScope.BarrePagination(
    tableau: PageResultat<CertificatNaissance>,
    chargement: Boolean,
    compact: Boolean,
    erreur: String?,
    actions: NaissanceActions,
) {
    if (erreur != null) {
        Text(
            erreur,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    } else if (!compact) {
        Text(
            "Lignes ${tableau.premierRang} – ${tableau.dernierRang} sur ${tableau.totalElements}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    } else {
        Spacer(Modifier.weight(1f))
    }

    val reculer = !chargement && !tableau.estPremiere
    val avancer = !chargement && !tableau.estDerniere
    BoutonPage("Premier", Icons.Rounded.FirstPage, reculer, compact, NaissanceTags.PREMIERE, actions.onPremierePage, iconeAvant = true)
    BoutonPage("Précédent", Icons.Rounded.ChevronLeft, reculer, compact, NaissanceTags.PRECEDENTE, actions.onPagePrecedente, iconeAvant = true)
    Text(
        "Page ${if (tableau.totalPages == 0) 0 else tableau.page + 1} sur ${tableau.totalPages}",
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(horizontal = 12.dp).testTag(NaissanceTags.INFO_PAGE)
    )
    BoutonPage("Suivant", Icons.Rounded.ChevronRight, avancer, compact, NaissanceTags.SUIVANTE, actions.onPageSuivante, iconeAvant = false)
    BoutonPage("Dernier", Icons.Rounded.LastPage, avancer, compact, NaissanceTags.DERNIERE, actions.onDernierePage, iconeAvant = false)
}

@Composable
private fun BoutonPage(
    libelle: String,
    icone: ImageVector,
    actif: Boolean,
    compact: Boolean,
    tag: String,
    onClick: () -> Unit,
    iconeAvant: Boolean,
) {
    if (compact) {
        IconButton(onClick = onClick, enabled = actif, modifier = Modifier.testTag(tag)) {
            Icon(icone, contentDescription = libelle)
        }
        return
    }
    TextButton(onClick = onClick, enabled = actif, modifier = Modifier.testTag(tag)) {
        if (iconeAvant) Icon(icone, contentDescription = null, modifier = Modifier.size(18.dp))
        Text(libelle, modifier = Modifier.padding(horizontal = 4.dp))
        if (!iconeAvant) Icon(icone, contentDescription = null, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun EtatVide(titre: String, detail: String, action: String? = null, onAction: () -> Unit = {}) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).testTag(NaissanceTags.ETAT_VIDE),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Rounded.ChildCare,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Text(titre, style = MaterialTheme.typography.titleMedium)
        Text(
            detail,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (action != null) {
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onAction) { Text(action) }
        }
    }
}

// ---------------------------------------------------------------------------------- Détail

/** Fiche d'un certificat, ouverte par un clic sur une ligne du tableau (dialogue standard, 560 dp). */
@Composable
private fun DetailCertificatDialog(
    certificat: CertificatNaissance,
    onFermer: () -> Unit,
    onPdf: () -> Unit,
) {
    val enfant = certificat.enfant
    AppDialog(
        onDismissRequest = onFermer,
        titre = enfant.nomComplet(),
        surtitre = "Certificat de naissance n° ${certificat.id}",
        sousTitre = "Délivré le ${certificat.dateDelivrance.affichage()}",
        taille = TailleDialogue.STANDARD,
        modifier = Modifier.testTag(NaissanceTags.DETAIL),
        actions = {
            TextButton(onClick = onFermer) { Text("Fermer") }
            Button(onClick = onPdf, modifier = Modifier.testTag(NaissanceTags.DETAIL_PDF)) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Ouvrir le PDF")
            }
        }
    ) {
        DeuxColonnes(
            premiere = {
                SectionDetail("Enfant") {
                    ChampDetail("Nom complet", enfant.nomComplet())
                    ChampDetail("Sexe", if (enfant.sexe == Sexe.FEMININ) "Féminin" else "Masculin")
                    ChampDetail("Date de naissance", enfant.dateEtHeure())
                }
            },
            seconde = {
                SectionDetail("Naissance") {
                    ChampDetail("Lieu", certificat.lieuNaissance())
                    ChampDetail("Médecin", certificat.nomMedecin)
                    ChampDetail("Sage-femme", certificat.sageFemme)
                    ChampDetail("Poids", certificat.poids?.let { "${"%.2f".format(it).replace('.', ',')} kg" })
                }
            }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        DeuxColonnes(
            premiere = { SectionParent("Mère", certificat.mere) },
            seconde = { SectionParent("Père", certificat.pere) }
        )
    }
}

@Composable
private fun SectionParent(titre: String, parent: Personne?) {
    SectionDetail(titre) {
        if (parent == null) {
            ChampDetail("", "Non renseigné")
        } else {
            ChampDetail("Nom complet", parent.nomComplet())
            ChampDetail("Date de naissance", parent.dateNaissance?.affichage())
        }
    }
}

@Composable
private fun SectionDetail(titre: String, contenu: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            titre.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        contenu()
    }
}

@Composable
private fun ChampDetail(libelle: String, valeur: String?) {
    Column {
        if (libelle.isNotBlank()) {
            Text(libelle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(valeur?.takeIf { it.isNotBlank() } ?: "—", style = MaterialTheme.typography.bodyLarge)
    }
}

// ====================================================================================
// Assistant d'enregistrement : Mère → Père → Enfant → Naissance → Récapitulatif
// ====================================================================================

/** Assistant d'enregistrement (dialogue large, 680 dp, hauteur fixe d'une étape à l'autre). */
@Composable
private fun AssistantNaissanceDialog(
    uiState: NaissanceUiState,
    onFermer: () -> Unit,
    onFormChange: (NaissanceFormState) -> Unit,
    onParentChange: (RoleParent, ParentEtat) -> Unit,
    onRechercherParent: (RoleParent) -> Unit,
    onChoisirParent: (RoleParent, Personne) -> Unit,
    onNouveauParent: (RoleParent) -> Unit,
    onParentNonRenseigne: (RoleParent) -> Unit,
    onRevenirRecherche: (RoleParent) -> Unit,
    onPrecedent: () -> Unit,
    onSuivant: () -> Unit,
    onAllerEtape: (EtapeNaissance) -> Unit,
) {
    val form = uiState.formState
    val enregistrement = uiState.isLoading

    AppDialog(
        onDismissRequest = onFermer,
        titre = "Nouvelle naissance",
        taille = TailleDialogue.LARGE,
        hauteur = 640.dp,
        // Un formulaire en cours ne se ferme pas par un clic extérieur accidentel
        fermerEnCliquantDehors = false,
        fermable = !enregistrement,
        modifier = Modifier.testTag(NaissanceTags.ASSISTANT),
        enteteComplement = { IndicateurEtapes(etapeCourante = form.etape, onAllerEtape = onAllerEtape) },
        actions = {
            if (form.etape != EtapeNaissance.MERE) {
                TextButton(onClick = onPrecedent, enabled = !enregistrement) { Text("Précédent") }
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = onSuivant, enabled = !enregistrement) {
                if (enregistrement) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (form.etape == EtapeNaissance.RECAPITULATIF) "Enregistrer le certificat" else "Suivant")
            }
        }
    ) {
        when (form.etape) {
            EtapeNaissance.MERE, EtapeNaissance.PERE -> {
                val role = if (form.etape == EtapeNaissance.MERE) RoleParent.MERE else RoleParent.PERE
                EtapeParent(
                    role = role,
                    parent = if (role == RoleParent.MERE) form.mere else form.pere,
                    errors = form.errors,
                    onParentChange = { onParentChange(role, it) },
                    onRechercher = { onRechercherParent(role) },
                    onChoisir = { onChoisirParent(role, it) },
                    onNouveau = { onNouveauParent(role) },
                    onNonRenseigne = { onParentNonRenseigne(role) },
                    onRevenirRecherche = { onRevenirRecherche(role) },
                )
            }

            EtapeNaissance.ENFANT -> EtapeEnfant(form, onFormChange)
            EtapeNaissance.NAISSANCE -> EtapeInfosNaissance(uiState, onFormChange)
            EtapeNaissance.RECAPITULATIF -> EtapeRecapitulatif(uiState, onAllerEtape)
        }
        form.errors["general"]?.let { MessageErreur(it) }
    }
}

@Composable
private fun IndicateurEtapes(etapeCourante: EtapeNaissance, onAllerEtape: (EtapeNaissance) -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
        if (maxWidth < 560.dp) {
            Column {
                Text(
                    "Étape ${etapeCourante.ordinal + 1} sur ${EtapeNaissance.entries.size} · ${etapeCourante.titre}",
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (etapeCourante.ordinal + 1f) / EtapeNaissance.entries.size },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EtapeNaissance.entries.forEachIndexed { index, etape ->
                    val franchie = etape.ordinal < etapeCourante.ordinal
                    val courante = etape == etapeCourante
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        // Cible de 48 dp de haut : une étape franchie se rouvre d'un appui du doigt
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = franchie) { onAllerEtape(etape) }
                            .padding(horizontal = 4.dp)
                    ) {
                        val couleur = when {
                            courante || franchie -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Box(
                            modifier = Modifier.size(26.dp).background(couleur, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (franchie) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    "${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (courante) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            etape.titre,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (courante) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (courante || franchie) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (index < EtapeNaissance.entries.lastIndex) {
                        HorizontalDivider(modifier = Modifier.weight(1f).padding(horizontal = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageErreur(message: String) {
    Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
}

// ---------------------------------------------------------------------------------- Parents

private val ParentEtat.peutRechercher: Boolean
    get() = !rechercheEnCours && (rechercheNom.isNotBlank() || recherchePostnom.isNotBlank())

/** Libellés accordés selon le parent. */
private val RoleParent.libelle get() = if (this == RoleParent.MERE) "la mère" else "le père"
private val RoleParent.titre get() = if (this == RoleParent.MERE) "Mère" else "Père"
private val RoleParent.nouveau get() = if (this == RoleParent.MERE) "Nouvelle mère" else "Nouveau père"
private val RoleParent.nonRenseigne get() = if (this == RoleParent.MERE) "Mère non renseignée" else "Père non renseigné"
private val RoleParent.prefixe get() = if (this == RoleParent.MERE) "mere" else "pere"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EtapeParent(
    role: RoleParent,
    parent: ParentEtat,
    errors: Map<String, String>,
    onParentChange: (ParentEtat) -> Unit,
    onRechercher: () -> Unit,
    onChoisir: (Personne) -> Unit,
    onNouveau: () -> Unit,
    onNonRenseigne: () -> Unit,
    onRevenirRecherche: () -> Unit,
) {
    FormSectionTitle(role.titre)
    when (parent.mode) {
        ModeParent.RECHERCHE -> {
            Text(
                "Recherchez d'abord ${role.libelle} parmi les personnes déjà enregistrées : " +
                    "si elle existe, sélectionnez-la pour éviter un doublon.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TwoColumnFields(
                first = {
                    AppFormTextField(
                        value = parent.rechercheNom,
                        onValueChange = { onParentChange(parent.copy(rechercheNom = it)) },
                        label = "Nom",
                        capitalisation = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Search,
                        onImeAction = { if (parent.peutRechercher) onRechercher() }
                    )
                },
                second = {
                    AppFormTextField(
                        value = parent.recherchePostnom,
                        onValueChange = { onParentChange(parent.copy(recherchePostnom = it)) },
                        label = "Postnom",
                        capitalisation = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Search,
                        onImeAction = { if (parent.peutRechercher) onRechercher() }
                    )
                }
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onRechercher,
                    enabled = parent.peutRechercher
                ) {
                    if (parent.rechercheEnCours) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Rechercher")
                }
                OutlinedButton(onClick = onNouveau) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(role.nouveau)
                }
                TextButton(onClick = onNonRenseigne) {
                    Icon(Icons.Rounded.PersonOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(role.nonRenseigne)
                }
            }
            if (parent.rechercheEffectuee && !parent.rechercheEnCours) {
                if (parent.resultats.isEmpty()) {
                    Text(
                        "Aucune personne trouvée. Saisissez ${role.libelle} avec « ${role.nouveau} ».",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text(
                        "${parent.resultats.size} personne(s) trouvée(s) :",
                        style = MaterialTheme.typography.labelLarge
                    )
                    parent.resultats.forEach { personne ->
                        CartePersonne(personne, action = "Sélectionner", onAction = { onChoisir(personne) })
                    }
                }
            }
            errors["${role.prefixe}Mode"]?.let { MessageErreur(it) }
        }

        ModeParent.EXISTANT -> {
            val selection = parent.selection
            if (selection != null) {
                Text("Personne déjà enregistrée :", style = MaterialTheme.typography.labelLarge)
                CartePersonne(selection, action = "Changer", onAction = onRevenirRecherche, selectionnee = true)
            }
            errors["${role.prefixe}Mode"]?.let { MessageErreur(it) }
        }

        ModeParent.NOUVEAU -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(role.nouveau, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = onRevenirRecherche) { Text("Rechercher plutôt") }
            }
            FormulaireParent(role, parent, errors, onParentChange)
        }

        ModeParent.NON_RENSEIGNE -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PersonOff, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(role.nonRenseigne, modifier = Modifier.weight(1f))
                TextButton(onClick = onRevenirRecherche) { Text("Modifier") }
            }
        }
    }
}

@Composable
private fun FormulaireParent(
    role: RoleParent,
    parent: ParentEtat,
    errors: Map<String, String>,
    onParentChange: (ParentEtat) -> Unit
) {
    val f = parent.formulaire
    val p = role.prefixe
    fun maj(nouveau: ParentFormState) = onParentChange(parent.copy(formulaire = nouveau))

    TwoColumnFields(
        first = { AppFormTextField(f.nom, { maj(f.copy(nom = it)) }, "Nom *", error = errors["${p}Nom"], capitalisation = KeyboardCapitalization.Characters) },
        second = { AppFormTextField(f.postnom, { maj(f.copy(postnom = it)) }, "Postnom *", error = errors["${p}Postnom"], capitalisation = KeyboardCapitalization.Characters) }
    )
    TwoColumnFields(
        first = { AppFormTextField(f.prenom, { maj(f.copy(prenom = it)) }, "Prénom", capitalisation = KeyboardCapitalization.Words) },
        second = {
            AppDatePickerField(
                value = f.dateNaissance,
                onValueChange = { maj(f.copy(dateNaissance = it)) },
                label = "Date de naissance",
                error = errors["${p}DateNaissance"]
            )
        }
    )
    Text(
        "La date de naissance est recommandée : elle permet de reconnaître ${role.libelle} lors d'une prochaine naissance.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    TwoColumnFields(
        first = { AppFormTextField(f.profession, { maj(f.copy(profession = it)) }, "Profession", capitalisation = KeyboardCapitalization.Sentences) },
        second = { AppFormTextField(f.nationalite, { maj(f.copy(nationalite = it)) }, "Nationalité", capitalisation = KeyboardCapitalization.Words) }
    )
    TwoColumnFields(
        first = {
            AppFormTextField(
                f.telephone,
                { maj(f.copy(telephone = it)) },
                "Téléphone",
                keyboardType = KeyboardType.Phone
            )
        },
        second = {}
    )
}

@Composable
private fun CartePersonne(
    personne: Personne,
    action: String,
    onAction: () -> Unit,
    selectionnee: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = if (selectionnee) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.outlinedCardColors()
        },
        border = if (selectionnee) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(personne.nomComplet(), style = MaterialTheme.typography.titleSmall)
                Text(
                    listOfNotNull(
                        personne.dateNaissance?.let { (if (personne.sexe == Sexe.FEMININ) "Née le " else "Né le ") + it.affichage() },
                        personne.telephone?.let { "Tél. $it" },
                        personne.profession,
                    ).ifEmpty { listOf("Date de naissance non renseignée") }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (selectionnee) {
                OutlinedButton(onClick = onAction) { Text(action) }
            } else {
                Button(onClick = onAction) { Text(action) }
            }
        }
    }
}

// ---------------------------------------------------------------------------------- Enfant

@Composable
private fun EtapeEnfant(form: NaissanceFormState, onFormChange: (NaissanceFormState) -> Unit) {
    val e = form.errors
    FormSectionTitle("Enfant")
    TwoColumnFields(
        first = { AppFormTextField(form.enfantNom, { onFormChange(form.copy(enfantNom = it)) }, "Nom *", error = e["enfantNom"], capitalisation = KeyboardCapitalization.Characters) },
        second = {
            AppFormTextField(form.enfantPostnom, { onFormChange(form.copy(enfantPostnom = it)) }, "Postnom *", error = e["enfantPostnom"], capitalisation = KeyboardCapitalization.Characters)
        }
    )
    TwoColumnFields(
        first = { AppFormTextField(form.enfantPrenom, { onFormChange(form.copy(enfantPrenom = it)) }, "Prénom", capitalisation = KeyboardCapitalization.Words) },
        second = { SexeRadioSelector(sexe = form.enfantSexe, onSexeChange = { onFormChange(form.copy(enfantSexe = it)) }) }
    )
    TwoColumnFields(
        first = {
            AppDatePickerField(
                value = form.enfantDateNaissance,
                onValueChange = { onFormChange(form.copy(enfantDateNaissance = it)) },
                label = "Date de naissance *",
                error = e["enfantDateNaissance"]
            )
        },
        second = {
            AppTimePickerField(
                value = form.enfantHeureNaissance,
                onValueChange = { onFormChange(form.copy(enfantHeureNaissance = it)) },
                label = "Heure de naissance",
                error = e["enfantHeureNaissance"]
            )
        }
    )
}

// ---------------------------------------------------------------------------------- Naissance

@Composable
private fun EtapeInfosNaissance(uiState: NaissanceUiState, onFormChange: (NaissanceFormState) -> Unit) {
    val form = uiState.formState
    val e = form.errors
    val etablissement = uiState.creationInfo.etablissementSante

    FormSectionTitle("Lieu de naissance")
    if (!form.naissanceDomicile) {
        InfoLigne(
            icone = Icons.Rounded.LocalHospital,
            texte = etablissement?.nom?.takeIf { it.isNotBlank() }
                ?.let { "$it — établissement de votre compte" }
                ?: "Établissement de votre compte"
        )
        e["etablissementSanteId"]?.let { MessageErreur(it) }
    } else {
        InfoLigne(icone = Icons.Rounded.Home, texte = "Naissance à domicile")
        AppFormTextField(
            value = form.lieuNaissanceDomicile,
            onValueChange = { onFormChange(form.copy(lieuNaissanceDomicile = it)) },
            label = "Adresse du domicile *",
            capitalisation = KeyboardCapitalization.Sentences,
            error = e["lieuNaissanceDomicile"]
        )
    }

    FormSectionTitle("Informations médicales")
    TwoColumnFields(
        first = { AppFormTextField(form.nomMedecin, { onFormChange(form.copy(nomMedecin = it)) }, "Médecin", capitalisation = KeyboardCapitalization.Words) },
        second = { AppFormTextField(form.sageFemme, { onFormChange(form.copy(sageFemme = it)) }, "Sage-femme", capitalisation = KeyboardCapitalization.Words) }
    )
    TwoColumnFields(
        first = {
            AppFormTextField(
                form.poids,
                { onFormChange(form.copy(poids = it)) },
                "Poids (kg)",
                placeholder = "3,2",
                keyboardType = KeyboardType.Decimal,
                error = e["poids"]
            )
        },
        second = {
            AppDatePickerField(
                value = form.dateDelivrance,
                onValueChange = { onFormChange(form.copy(dateDelivrance = it)) },
                label = "Date de délivrance *",
                error = e["dateDelivrance"]
            )
        }
    )
}

@Composable
private fun InfoLigne(icone: ImageVector, texte: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(texte, style = MaterialTheme.typography.bodyLarge)
    }
}

// ---------------------------------------------------------------------------------- Récapitulatif

@Composable
private fun EtapeRecapitulatif(uiState: NaissanceUiState, onAllerEtape: (EtapeNaissance) -> Unit) {
    val form = uiState.formState
    Text(
        "Vérifiez les informations avant d'enregistrer le certificat.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    SectionRecap("Mère", { onAllerEtape(EtapeNaissance.MERE) }) { LignesParent(form.mere, RoleParent.MERE) }
    SectionRecap("Père", { onAllerEtape(EtapeNaissance.PERE) }) { LignesParent(form.pere, RoleParent.PERE) }
    SectionRecap("Enfant", { onAllerEtape(EtapeNaissance.ENFANT) }) {
        LigneRecap("Nom", listOf(form.enfantNom, form.enfantPostnom, form.enfantPrenom).filter { it.isNotBlank() }.joinToString(" "))
        LigneRecap("Sexe", if (form.enfantSexe == Sexe.FEMININ) "Féminin" else "Masculin")
        LigneRecap(
            "Naissance",
            listOf(form.enfantDateNaissance, form.enfantHeureNaissance).filter { it.isNotBlank() }.joinToString(" à ")
        )
    }
    SectionRecap("Naissance", { onAllerEtape(EtapeNaissance.NAISSANCE) }) {
        LigneRecap(
            "Lieu",
            if (form.naissanceDomicile) "À domicile — ${form.lieuNaissanceDomicile}"
            else uiState.creationInfo.etablissementSante?.nom?.takeIf { it.isNotBlank() } ?: "Établissement de votre compte"
        )
        if (form.nomMedecin.isNotBlank()) LigneRecap("Médecin", form.nomMedecin)
        if (form.sageFemme.isNotBlank()) LigneRecap("Sage-femme", form.sageFemme)
        if (form.poids.isNotBlank()) LigneRecap("Poids", "${form.poids} kg")
        LigneRecap("Délivré le", form.dateDelivrance)
    }
}

@Composable
private fun LignesParent(parent: ParentEtat, role: RoleParent) {
    when (parent.mode) {
        ModeParent.EXISTANT -> parent.selection?.let {
            LigneRecap("Nom", it.nomComplet())
            LigneRecap("Statut", if (role == RoleParent.MERE) "Déjà enregistrée dans le système" else "Déjà enregistré dans le système")
        }

        ModeParent.NOUVEAU -> {
            val f = parent.formulaire
            LigneRecap("Nom", listOf(f.nom, f.postnom, f.prenom).filter { it.isNotBlank() }.joinToString(" "))
            LigneRecap("Date de naissance", f.dateNaissance.ifBlank { "Non renseignée" })
            if (f.telephone.isNotBlank()) LigneRecap("Téléphone", f.telephone)
            LigneRecap("Statut", "Nouvelle personne")
        }

        ModeParent.NON_RENSEIGNE, ModeParent.RECHERCHE -> LigneRecap("", role.nonRenseigne)
    }
}

@Composable
private fun SectionRecap(titre: String, onModifier: () -> Unit, contenu: @Composable ColumnScope.() -> Unit) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(titre, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                TextButton(onClick = onModifier) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Modifier")
                }
            }
            contenu()
        }
    }
}

@Composable
private fun LigneRecap(libelle: String, valeur: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        if (libelle.isNotBlank()) {
            Text(
                libelle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(150.dp)
            )
        }
        Text(valeur.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium)
    }
}
