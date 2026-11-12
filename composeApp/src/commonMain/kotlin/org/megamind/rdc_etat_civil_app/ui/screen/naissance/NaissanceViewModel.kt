package org.megamind.rdc_etat_civil_app.ui.screen.naissance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.model.SituationMatrimoniale
import org.megamind.rdc_etat_civil_app.domain.model.StatutPersonne
import org.megamind.rdc_etat_civil_app.domain.model.TypeEtablissement
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.CreateCertificatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.DeleteCertificatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.DownloadCertificatPdfUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.GetCertificatByIdUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.GetCertificatsPageUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.UpdateCertificatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.etablissement.GetEtablissementSanteByIdUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.personne.RechercherParentUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.commune.GetCommuneByIdFormLocal
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.entite.GetEntiteByIdFromLocal
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.province.GetProvinceByIdUseCase
import org.megamind.rdc_etat_civil_app.utilis.Result
import org.megamind.rdc_etat_civil_app.utilis.openFile

class NaissanceViewModel(
    private val createCertificatUseCase: CreateCertificatUseCase,
    private val getCertificatsPageUseCase: GetCertificatsPageUseCase,
    private val getCertificatByIdUseCase: GetCertificatByIdUseCase,
    private val updateCertificatUseCase: UpdateCertificatUseCase,
    private val deleteCertificatUseCase: DeleteCertificatUseCase,
    private val downloadCertificatPdfUseCase: DownloadCertificatPdfUseCase,
    private val getCurrentUserInfoUseCase: GetCurrentUserInfoUseCase,
    private val getProvinceByIdUseCase: GetProvinceByIdUseCase,
    private val getEntiteByIdFromLocal: GetEntiteByIdFromLocal,
    private val getCommuneByIdFormLocal: GetCommuneByIdFormLocal,
    private val getEtablissementSanteByIdUseCase: GetEtablissementSanteByIdUseCase,
    private val rechercherParentUseCase: RechercherParentUseCase
) : ViewModel() {

    private val TAG = "NaissanceViewModel"
    private val _uiState = MutableStateFlow(NaissanceUiState())
    val uiState = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<NaissanceUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    private val searchTrigger = MutableStateFlow(SearchCriteria())

    init {
        observeCurrentUserTerritory()
        chargerPage(0)
    }

    // ====== TABLEAU PAGINÉ (Premier / Précédent / Suivant / Dernier) ======

    fun chargerPage(page: Int) {
        val criteres = searchTrigger.value
        val taillePage = _uiState.value.tableau.taillePage
        _uiState.update { it.copy(isTableauLoading = true, tableauErreur = null) }
        viewModelScope.launch {
            when (
                val result = getCertificatsPageUseCase(
                    page = page,
                    taillePage = taillePage,
                    etablissementId = criteres.etablissementId,
                    dateDebut = criteres.dateDebut,
                    dateFin = criteres.dateFin,
                    naissanceDomicile = criteres.naissanceDomicile
                )
            ) {
                is Result.Success -> _uiState.update { it.copy(isTableauLoading = false, tableau = result.data) }
                is Result.Error -> _uiState.update {
                    it.copy(
                        isTableauLoading = false,
                        tableauErreur = result.e?.message ?: "Impossible de charger les certificats"
                    )
                }
            }
        }
    }

    fun premierePage() = chargerPage(0)

    fun pagePrecedente() {
        val tableau = _uiState.value.tableau
        if (!tableau.estPremiere) chargerPage(tableau.page - 1)
    }

    fun pageSuivante() {
        val tableau = _uiState.value.tableau
        if (!tableau.estDerniere) chargerPage(tableau.page + 1)
    }

    fun dernierePage() = chargerPage(_uiState.value.tableau.dernierePage)

    fun actualiserTableau() = chargerPage(_uiState.value.tableau.page)

    private fun observeCurrentUserTerritory() {
        viewModelScope.launch {
            getCurrentUserInfoUseCase().collect { userInfo ->
                _uiState.update { it.copy(isTerritoryLoading = true) }

                val etablissementSante = userInfo.etablissementSanteId
                    ?.let { getEtablissementSanteByIdUseCase(it) }
                    ?.let { result ->
                        when (result) {
                            is Result.Success -> result.data
                            is Result.Error -> null
                        }
                    }

                val communeId = etablissementSante?.communeId?.takeIf { it > 0L } ?: userInfo.idCommune
                val commune = communeId?.let { getCommuneByIdFormLocal(it).firstOrNull() }
                val entiteId = userInfo.idEntite ?: commune?.entiteId
                val entite = entiteId?.let { getEntiteByIdFromLocal(it).firstOrNull() }
                val provinceId = userInfo.idProvince ?: entite?.provinceId
                val province = provinceId?.let { getProvinceByIdUseCase(it).firstOrNull() }

                val territoryInfo = NaissanceTerritoryInfo(
                    provinceId = provinceId,
                    provinceName = province?.designation,
                    entiteId = entiteId,
                    entiteName = entite?.designation,
                    communeId = communeId,
                    communeName = commune?.designation
                )
                val creationInfo = NaissanceCreationInfo(
                    userRole = userInfo.userRole,
                    etablissementSanteId = userInfo.etablissementSanteId,
                    etablissementSante = etablissementSante
                )

                _uiState.update {
                    it.copy(
                        isTerritoryLoading = false,
                        territoryInfo = territoryInfo,
                        creationInfo = creationInfo,
                        formState = it.formState.withDefaults(territoryInfo, creationInfo)
                    )
                }
            }
        }
    }

    fun showCreateDialog() {
        if (!_uiState.value.canCreateCertificat) {
            viewModelScope.launch {
                _uiEvent.emit(NaissanceUiEvent.Error("Votre role ne permet pas d'enregistrer un certificat de naissance"))
            }
            return
        }

        _uiState.update {
            it.copy(
                isCreateDialogVisible = true,
                formState = NaissanceFormState().withDefaults(it.territoryInfo, it.creationInfo)
            )
        }
    }

    fun hideCreateDialog() {
        _uiState.update {
            it.copy(
                isCreateDialogVisible = false,
                formState = NaissanceFormState().withDefaults(it.territoryInfo, it.creationInfo)
            )
        }
    }

    fun onCreateFormChange(formState: NaissanceFormState) {
        _uiState.update { it.copy(formState = formState.copy(errors = emptyMap())) }
    }

    fun onSubmitCreateCertificat() {
        val currentState = _uiState.value
        val validationErrors = currentState.formState.validationErrors(
            currentState.creationInfo,
            currentState.territoryInfo
        )

        if (validationErrors.isNotEmpty()) {
            val premiereEtapeEnErreur = validationErrors.keys.map { etapeDeLaCle(it) }.minBy { it.ordinal }
            _uiState.update {
                it.copy(formState = it.formState.copy(errors = validationErrors, etape = premiereEtapeEnErreur))
            }
            return
        }

        onCreateCertificat(
            currentState.formState.toCertificat(currentState.territoryInfo, currentState.creationInfo),
            isComplet = true
        )
    }

    fun onCreateCertificat(certificat: CertificatNaissance, isComplet: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = createCertificatUseCase(certificat, isComplet)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isCreateDialogVisible = false,
                            formState = NaissanceFormState().withDefaults(it.territoryInfo, it.creationInfo)
                        )
                    }
                    chargerPage(0)
                    _uiEvent.emit(
                        NaissanceUiEvent.CertificatCree(
                            id = result.data.id,
                            message = "Certificat de ${result.data.enfant.nom} ${result.data.enfant.postnom} enregistré"
                        )
                    )

                    Logger.i { "Certificat cree avec succes" }
                }

                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors de la creation"))
                    Logger.e(tag = TAG) { "Erreur lors de la creation ${result.e?.message}" }
                }
            }
        }
    }

    // ====== ASSISTANT D'ENREGISTREMENT (Mère → Père → Enfant → Naissance → Récapitulatif) ======

    /** Valide l'étape courante puis avance ; à la dernière étape, enregistre le certificat. */
    fun etapeSuivante() {
        val state = _uiState.value
        val form = state.formState
        if (form.etape == EtapeNaissance.RECAPITULATIF) {
            onSubmitCreateCertificat()
            return
        }
        val erreursEtape = form.validationErrors(state.creationInfo, state.territoryInfo)
            .filterKeys { etapeDeLaCle(it) == form.etape }
        if (erreursEtape.isNotEmpty()) {
            _uiState.update { it.copy(formState = it.formState.copy(errors = erreursEtape)) }
            return
        }
        _uiState.update {
            it.copy(
                formState = it.formState.copy(
                    etape = EtapeNaissance.entries[form.etape.ordinal + 1],
                    errors = emptyMap()
                )
            )
        }
    }

    fun etapePrecedente() {
        val etape = _uiState.value.formState.etape
        if (etape.ordinal == 0) return
        _uiState.update {
            it.copy(formState = it.formState.copy(etape = EtapeNaissance.entries[etape.ordinal - 1], errors = emptyMap()))
        }
    }

    /** Retour à une étape déjà franchie (bouton « Modifier » du récapitulatif). */
    fun allerEtape(etape: EtapeNaissance) {
        if (etape.ordinal > _uiState.value.formState.etape.ordinal) return
        _uiState.update { it.copy(formState = it.formState.copy(etape = etape, errors = emptyMap())) }
    }

    private fun majParent(role: RoleParent, transformation: (ParentEtat) -> ParentEtat) {
        _uiState.update { state ->
            val form = state.formState
            val nouveauForm = when (role) {
                RoleParent.MERE -> form.copy(mere = transformation(form.mere))
                RoleParent.PERE -> form.copy(pere = transformation(form.pere))
            }
            state.copy(formState = nouveauForm.copy(errors = emptyMap()))
        }
    }

    fun onParentChange(role: RoleParent, parent: ParentEtat) = majParent(role) { parent }

    /** Cherche un parent déjà enregistré (les personnes ne sont pas cloisonnées : tout le pays). */
    fun rechercherParent(role: RoleParent) {
        val parent = parentDe(role)
        majParent(role) { it.copy(rechercheEnCours = true) }
        viewModelScope.launch {
            val sexe = if (role == RoleParent.MERE) Sexe.FEMININ else Sexe.MASCULIN
            when (val result = rechercherParentUseCase(parent.rechercheNom, parent.recherchePostnom, sexe)) {
                is Result.Success -> majParent(role) {
                    it.copy(rechercheEnCours = false, rechercheEffectuee = true, resultats = result.data)
                }

                is Result.Error -> {
                    majParent(role) { it.copy(rechercheEnCours = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors de la recherche"))
                }
            }
        }
    }

    fun choisirParentExistant(role: RoleParent, personne: Personne) =
        majParent(role) { it.copy(mode = ModeParent.EXISTANT, selection = personne) }

    /** Saisie d'une nouvelle personne, pré-remplie avec les termes recherchés. */
    fun saisirNouveauParent(role: RoleParent) = majParent(role) { parent ->
        val formulaire = parent.formulaire
        parent.copy(
            mode = ModeParent.NOUVEAU,
            selection = null,
            formulaire = formulaire.copy(
                nom = formulaire.nom.ifBlank { parent.rechercheNom.trim().uppercase() },
                postnom = formulaire.postnom.ifBlank { parent.recherchePostnom.trim().uppercase() }
            )
        )
    }

    fun parentNonRenseigne(role: RoleParent) =
        majParent(role) { it.copy(mode = ModeParent.NON_RENSEIGNE, selection = null) }

    fun revenirRechercheParent(role: RoleParent) =
        majParent(role) { it.copy(mode = ModeParent.RECHERCHE, selection = null) }

    private fun parentDe(role: RoleParent): ParentEtat = when (role) {
        RoleParent.MERE -> _uiState.value.formState.mere
        RoleParent.PERE -> _uiState.value.formState.pere
    }

    fun onUpdateCertificat(id: Long, certificat: CertificatNaissance) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = updateCertificatUseCase(id, certificat)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Success("Certificat mis a jour avec succes"))
                }

                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors de la mise a jour"))
                }
            }
        }
    }

    fun onDeleteCertificat(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = deleteCertificatUseCase(id)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isDeleteDialogVisible = false,
                            selectedCertificatId = null
                        )
                    }
                    actualiserTableau()
                    _uiEvent.emit(NaissanceUiEvent.Success("Certificat supprime avec succes"))
                }

                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors de la suppression"))
                }
            }
        }
    }

    fun loadCertificat(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = getCertificatByIdUseCase(id)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, selectedCertificat = result.data) }
                }

                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(
                        NaissanceUiEvent.Error(
                            result.e?.message ?: "Erreur lors du chargement du certificat"
                        )
                    )
                }
            }
        }
    }

    /** Détail d'un certificat (clic sur une ligne du tableau) : les données de la ligne suffisent. */
    fun ouvrirDetail(certificat: CertificatNaissance) {
        _uiState.update { it.copy(selectedCertificat = certificat) }
    }

    fun fermerDetail() {
        _uiState.update { it.copy(selectedCertificat = null) }
    }

    fun showDeleteDialog(id: Long) {
        _uiState.update { it.copy(isDeleteDialogVisible = true, selectedCertificatId = id) }
    }

    fun hideDeleteDialog() {
        _uiState.update { it.copy(isDeleteDialogVisible = false, selectedCertificatId = null) }
    }

    fun onNavigateToDetail(id: Long) {
        viewModelScope.launch {
            _uiEvent.emit(NaissanceUiEvent.NavigateToDetail(id))
        }
    }

    fun onDownloadPdf(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPdf = true) }
            when (val result = downloadCertificatPdfUseCase(id)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoadingPdf = false) }
                    val openResult = openFile(
                        fileName = "certificat_naissance_$id.pdf",
                        bytes = result.data,
                        mimeType = "application/pdf"
                    )
                    if (openResult is Result.Error) {
                        _uiEvent.emit(
                            NaissanceUiEvent.Error(
                                openResult.e?.message ?: "Erreur lors de l'ouverture du PDF"
                            )
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update { it.copy(isLoadingPdf = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors du telechargement du PDF"))
                }
            }
        }
    }

    fun updateSearchCriteria(
        etablissementId: Long? = null,
        dateDebut: String? = null,
        dateFin: String? = null,
        naissanceDomicile: Boolean? = null
    ) {
        searchTrigger.update {
            it.copy(
                etablissementId = etablissementId,
                dateDebut = dateDebut,
                dateFin = dateFin,
                naissanceDomicile = naissanceDomicile
            )
        }
        chargerPage(0)
    }

    fun clearSearch() {
        searchTrigger.value = SearchCriteria()
        chargerPage(0)
    }
}

data class NaissanceUiState(
    val isLoading: Boolean = false,
    val isLoadingPdf: Boolean = false,
    val isTerritoryLoading: Boolean = false,
    val error: String? = null,
    val selectedCertificat: CertificatNaissance? = null,
    val selectedCertificatId: Long? = null,
    val isDeleteDialogVisible: Boolean = false,
    val isCreateDialogVisible: Boolean = false,
    val territoryInfo: NaissanceTerritoryInfo = NaissanceTerritoryInfo(),
    val creationInfo: NaissanceCreationInfo = NaissanceCreationInfo(),
    val formState: NaissanceFormState = NaissanceFormState(),
    // Tableau paginé des certificats
    val tableau: PageResultat<CertificatNaissance> = PageResultat(),
    val isTableauLoading: Boolean = false,
    val tableauErreur: String? = null
) {
    val canCreateCertificat: Boolean
        get() = creationInfo.canCreateCertificat()
}

data class NaissanceCreationInfo(
    val userRole: Role? = null,
    val etablissementSanteId: Long? = null,
    val etablissementSante: EtablissementSante? = null
) {
    fun canCreateCertificat(): Boolean {
        return userRole == Role.ETABLISSEMENT || userRole == Role.AGENT_RECUPERATION
    }
}

data class NaissanceTerritoryInfo(
    val provinceId: Long? = null,
    val provinceName: String? = null,
    val entiteId: Long? = null,
    val entiteName: String? = null,
    val communeId: Long? = null,
    val communeName: String? = null
) {
    fun displayLabel(): String {
        return listOfNotNull(
            communeName ?: communeId?.let { "Commune #$it" },
            entiteName ?: entiteId?.let { "Entite #$it" },
            provinceName ?: provinceId?.let { "Province #$it" }
        ).joinToString(" / ").ifBlank { "Territoire non renseigne" }
    }

    fun defaultBirthPlace(): String {
        return listOfNotNull(
            communeName,
            entiteName,
            provinceName
        ).joinToString(", ").ifBlank {
            communeId?.let { "Commune #$it" }
                ?: entiteId?.let { "Entite #$it" }
                ?: provinceId?.let { "Province #$it" }
                ?: ""
        }
    }
}

data class NaissanceFormState(
    val enfantNom: String = "",
    val enfantPostnom: String = "",
    val enfantPrenom: String = "",
    val enfantSexe: Sexe = Sexe.MASCULIN,
    val enfantDateNaissance: String = LocalDate.now().toString(),
    val enfantHeureNaissance: String = "",
    val enfantLieuNaissance: String = "",
    val naissanceDomicile: Boolean = false,
    val etablissementSanteId: String = "",
    val lieuNaissanceDomicile: String = "",
    val sageFemme: String = "",
    val nomMedecin: String = "",
    val poids: String = "",
    val dateDelivrance: String = LocalDate.now().toString(),
    val pere: ParentEtat = ParentEtat(formulaire = ParentFormState(sexe = Sexe.MASCULIN, nationalite = "Congolaise")),
    val mere: ParentEtat = ParentEtat(formulaire = ParentFormState(sexe = Sexe.FEMININ, nationalite = "Congolaise")),
    val etape: EtapeNaissance = EtapeNaissance.MERE,
    val errors: Map<String, String> = emptyMap()
) {
    fun withDefaults(
        territoryInfo: NaissanceTerritoryInfo,
        creationInfo: NaissanceCreationInfo
    ): NaissanceFormState {
        return copy(
            enfantLieuNaissance = enfantLieuNaissance.ifBlank { territoryInfo.defaultBirthPlace() },
            naissanceDomicile = if (
                creationInfo.userRole == Role.AGENT_RECUPERATION &&
                creationInfo.etablissementSanteId == null &&
                etablissementSanteId.isBlank()
            ) {
                true
            } else {
                naissanceDomicile
            },
            etablissementSanteId = creationInfo.etablissementSanteId?.toString().orEmpty()
        )
    }
}

data class ParentFormState(
    val nom: String = "",
    val postnom: String = "",
    val prenom: String = "",
    val sexe: Sexe,
    val dateNaissance: String = "",
    val profession: String = "",
    val nationalite: String = "",
    val telephone: String = ""
) {
    fun hasAnyValue(): Boolean {
        return listOf(nom, postnom, prenom, dateNaissance, profession, telephone)
            .any { it.isNotBlank() }
                || nationalite.isNotBlank() && nationalite != "Congolaise"
    }
}

/** Étapes de l'assistant d'enregistrement d'une naissance. */
enum class EtapeNaissance(val titre: String) {
    MERE("Mère"),
    PERE("Père"),
    ENFANT("Enfant"),
    NAISSANCE("Naissance"),
    RECAPITULATIF("Récapitulatif")
}

enum class RoleParent { MERE, PERE }

/**
 * RECHERCHE : chercher d'abord la personne parmi celles déjà enregistrées ;
 * EXISTANT : personne trouvée et sélectionnée (envoyée par son identifiant) ;
 * NOUVEAU : saisie d'une personne absente de la base ;
 * NON_RENSEIGNE : parent inconnu ou non déclaré.
 */
enum class ModeParent { RECHERCHE, EXISTANT, NOUVEAU, NON_RENSEIGNE }

data class ParentEtat(
    val mode: ModeParent = ModeParent.RECHERCHE,
    val rechercheNom: String = "",
    val recherchePostnom: String = "",
    val rechercheEnCours: Boolean = false,
    val rechercheEffectuee: Boolean = false,
    val resultats: List<Personne> = emptyList(),
    val selection: Personne? = null,
    val formulaire: ParentFormState
)

/** Étape de l'assistant qui porte un champ en erreur (clé de validation). */
internal fun etapeDeLaCle(cle: String): EtapeNaissance = when {
    cle.startsWith("mere") -> EtapeNaissance.MERE
    cle.startsWith("pere") -> EtapeNaissance.PERE
    cle.startsWith("enfant") -> EtapeNaissance.ENFANT
    cle == "general" -> EtapeNaissance.RECAPITULATIF
    else -> EtapeNaissance.NAISSANCE
}

sealed class NaissanceUiEvent {
    data class Success(val message: String) : NaissanceUiEvent()
    data class CertificatCree(val id: Long, val message: String) : NaissanceUiEvent()
    data class Error(val message: String) : NaissanceUiEvent()
    data class NavigateToDetail(val id: Long) : NaissanceUiEvent()
}

data class SearchCriteria(
    val etablissementId: Long? = null,
    val dateDebut: String? = null,
    val dateFin: String? = null,
    val naissanceDomicile: Boolean? = null
) {
    fun isEmpty(): Boolean = etablissementId == null && dateDebut == null &&
            dateFin == null && naissanceDomicile == null
}

private fun NaissanceFormState.validationErrors(
    creationInfo: NaissanceCreationInfo,
    territoryInfo: NaissanceTerritoryInfo
): Map<String, String> {
    val errors = mutableMapOf<String, String>()

    if (!creationInfo.canCreateCertificat()) {
        errors["general"] = "Votre role ne permet pas d'enregistrer un certificat de naissance"
    }
    if (enfantNom.isBlank()) errors["enfantNom"] = "Le nom de l'enfant est obligatoire"
    if (enfantPostnom.isBlank()) errors["enfantPostnom"] = "Le postnom de l'enfant est obligatoire"
    if (parseDate(enfantDateNaissance) == null) errors["enfantDateNaissance"] =
        "Date invalide. Format attendu : AAAA-MM-JJ"
    if (enfantHeureNaissance.isNotBlank() && parseTime(enfantHeureNaissance) == null) {
        errors["enfantHeureNaissance"] = "Heure invalide. Format attendu : HH:MM"
    }
    val selectedEtablissementId = etablissementSanteId.toLongOrNull()
    if (!naissanceDomicile && selectedEtablissementId == null) {
        errors["etablissementSanteId"] = "Aucun etablissement de sante n'est associe a l'utilisateur connecte"
    }
    if (
        !naissanceDomicile &&
        creationInfo.etablissementSanteId != null &&
        selectedEtablissementId != creationInfo.etablissementSanteId
    ) {
        errors["etablissementSanteId"] = "L'etablissement doit etre celui de l'utilisateur connecte"
    }
    if (
        !naissanceDomicile &&
        selectedEtablissementId != null &&
        (creationInfo.etablissementSante?.communeId ?: territoryInfo.communeId) == null
    ) {
        errors["etablissementSanteId"] = "Impossible de determiner la commune de l'etablissement de sante"
    }
    if (naissanceDomicile && lieuNaissanceDomicile.isBlank()) {
        errors["lieuNaissanceDomicile"] = "Indiquez le lieu de naissance a domicile"
    }
    if (poids.isNotBlank() && poids.toDoubleInputOrNull() == null) {
        errors["poids"] = "Poids invalide"
    }
    if (parseDate(dateDelivrance) == null) errors["dateDelivrance"] = "Date invalide. Format attendu : AAAA-MM-JJ"

    validateParent(mere, "mere", errors)
    validateParent(pere, "pere", errors)

    return errors
}

private fun validateParent(
    parent: ParentEtat,
    prefix: String,
    errors: MutableMap<String, String>
) {
    when (parent.mode) {
        ModeParent.RECHERCHE -> errors["${prefix}Mode"] =
            "Sélectionnez une personne trouvée, saisissez une nouvelle personne ou choisissez « Non renseigné »"

        ModeParent.EXISTANT -> if (parent.selection == null) {
            errors["${prefix}Mode"] = "Aucune personne sélectionnée"
        }

        ModeParent.NOUVEAU -> {
            val form = parent.formulaire
            if (form.nom.isBlank()) errors["${prefix}Nom"] = "Le nom est obligatoire"
            if (form.postnom.isBlank()) errors["${prefix}Postnom"] = "Le postnom est obligatoire"
            if (form.dateNaissance.isNotBlank() && parseDate(form.dateNaissance) == null) {
                errors["${prefix}DateNaissance"] = "Date invalide. Format attendu : AAAA-MM-JJ"
            }
        }

        ModeParent.NON_RENSEIGNE -> Unit
    }
}

/** Parent envoyé à l'API : personne existante (par son id), nouvelle personne, ou aucun. */
private fun ParentEtat.toPersonne(commune: String?): Personne? = when (mode) {
    ModeParent.EXISTANT -> selection
    ModeParent.NOUVEAU -> formulaire.toPersonne(commune)
    ModeParent.RECHERCHE, ModeParent.NON_RENSEIGNE -> null
}

private fun NaissanceFormState.toCertificat(
    territoryInfo: NaissanceTerritoryInfo,
    creationInfo: NaissanceCreationInfo
): CertificatNaissance {
    val commune = territoryInfo.communeName ?: territoryInfo.communeId?.toString()

    val enfant = Personne(
        id = 0L,
        nom = enfantNom.trim(),
        postnom = enfantPostnom.trim(),
        prenom = enfantPrenom.cleaned(),
        sexe = enfantSexe,
        lieuNaiss = enfantLieuNaissance.cleaned(),
        dateNaissance = requireNotNull(parseDate(enfantDateNaissance)),
        heureNaissance = parseTime(enfantHeureNaissance),
        profession = null,
        nationalite = null,
        communeChefferie = commune,
        quartierGroup = null,
        avenueVillage = null,
        celluleLocalite = null,
        telephone = null,
        email = null,
        pereId = null,
        mereId = null,
        statut = StatutPersonne.VIVANT,
        situationMatrimoniale = SituationMatrimoniale.CELIBATAIRE
    )

    val etablissementId = if (naissanceDomicile) null else etablissementSanteId.toLongOrNull()
    val selectedEtablissement = creationInfo.etablissementSante
        ?.takeIf { it.id == etablissementId }

    return CertificatNaissance(
        enfant = enfant,
        pere = pere.toPersonne(commune),
        mere = mere.toPersonne(commune),
        naissanceDomicile = naissanceDomicile,
        etablissementSante = selectedEtablissement ?: etablissementId?.let {
            EtablissementSante(
                id = it,
                nom = "",
                typeEtablissement = TypeEtablissement.HOPITAL,
                communeId = territoryInfo.communeId ?: 0L
            )
        },
        lieuNaissanceDomicile = if (naissanceDomicile) lieuNaissanceDomicile.cleaned() else null,
        sageFemme = sageFemme.cleaned(),
        nomMedecin = nomMedecin.cleaned(),
        poids = poids.toDoubleInputOrNull(),
        dateDelivrance = requireNotNull(parseDate(dateDelivrance))
    )
}

private fun ParentFormState.toPersonne(commune: String?): Personne? {
    if (!hasAnyValue()) return null

    return Personne(
        id = 0L,
        nom = nom.trim(),
        postnom = postnom.trim(),
        prenom = prenom.cleaned(),
        sexe = sexe,
        lieuNaiss = null,
        dateNaissance = parseDate(dateNaissance),
        heureNaissance = null,
        profession = profession.cleaned(),
        nationalite = nationalite.cleaned(),
        communeChefferie = commune,
        quartierGroup = null,
        avenueVillage = null,
        celluleLocalite = null,
        telephone = telephone.cleaned(),
        email = null,
        pereId = null,
        mereId = null,
        statut = StatutPersonne.VIVANT,
        situationMatrimoniale = SituationMatrimoniale.CELIBATAIRE
    )
}

private fun parseDate(value: String): LocalDate? {
    if (value.isBlank()) return null
    return try {
        LocalDate.parse(value.trim())
    } catch (_: DateTimeParseException) {
        null
    }
}

private fun parseTime(value: String): LocalTime? {
    if (value.isBlank()) return null
    return try {
        LocalTime.parse(value.trim())
    } catch (_: DateTimeParseException) {
        null
    }
}

private fun String.cleaned(): String? = trim().takeIf { it.isNotEmpty() }

private fun String.toDoubleInputOrNull(): Double? {
    return trim().replace(',', '.').toDoubleOrNull()
}
