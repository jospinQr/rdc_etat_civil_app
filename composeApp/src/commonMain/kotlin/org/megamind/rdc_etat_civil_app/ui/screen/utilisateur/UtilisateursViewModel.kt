package org.megamind.rdc_etat_civil_app.ui.screen.utilisateur

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ChangerStatutCompteUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ChargerReferentielTerritorialUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.CreerCompteUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ListerComptesUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ListerEtablissementsParCommuneUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ModifierCompteUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ReferentielTerritorial
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ReinitialiserMotDePasseUseCase
import org.megamind.rdc_etat_civil_app.utilis.Result

/** Filtre de statut du tableau. */
enum class FiltreStatut(val libelle: String, val actif: Boolean?) {
    TOUS("Tous", null),
    ACTIFS("Actifs", true),
    DESACTIVES("Désactivés", false),
}

/** Identifiants à transmettre à la personne, affichés une seule fois (création ou réinitialisation). */
data class IdentifiantsATransmettre(
    val compte: CompteUtilisateur,
    val motDePasse: String,
    val nouveauCompte: Boolean,
)

/** Saisie du nouveau mot de passe d'un compte existant. */
data class Reinitialisation(
    val compte: CompteUtilisateur,
    val motDePasse: String = "",
    val afficherErreur: Boolean = false,
    val enCours: Boolean = false,
    val erreurServeur: String? = null,
) {
    val erreur: String?
        get() = when {
            motDePasse.isEmpty() -> "Saisissez un mot de passe"
            motDePasse.length < LONGUEUR_MIN_MOT_DE_PASSE -> "Au moins $LONGUEUR_MIN_MOT_DE_PASSE caractères"
            else -> null
        }
}

data class UtilisateursUiState(
    val tableau: PageResultat<CompteUtilisateur> = PageResultat(),
    val chargement: Boolean = false,
    val erreurTableau: String? = null,
    val recherche: String = "",
    val filtreRole: Role? = null,
    val filtreStatut: FiltreStatut = FiltreStatut.TOUS,
    /** Nom de l'administrateur connecté, pour repérer son propre compte. */
    val utilisateurCourant: String? = null,

    val referentiel: ReferentielTerritorial = ReferentielTerritorial(),
    val referentielChargement: Boolean = false,
    val referentielErreur: String? = null,
    val etablissements: List<EtablissementSante> = emptyList(),
    val etablissementsChargement: Boolean = false,

    /** Formulaire de création ou de modification ouvert. */
    val formulaire: FormulaireCompte? = null,
    val identifiants: IdentifiantsATransmettre? = null,
    val reinitialisation: Reinitialisation? = null,
    /** Compte dont la désactivation attend confirmation. */
    val aDesactiver: CompteUtilisateur? = null,
    val statutEnCours: Long? = null,
) {
    fun estSoiMeme(compte: CompteUtilisateur) = compte.username == utilisateurCourant
}

class UtilisateursViewModel(
    private val listerComptes: ListerComptesUseCase,
    private val creerCompte: CreerCompteUseCase,
    private val modifierCompte: ModifierCompteUseCase,
    private val reinitialiserMotDePasse: ReinitialiserMotDePasseUseCase,
    private val changerStatut: ChangerStatutCompteUseCase,
    private val chargerReferentiel: ChargerReferentielTerritorialUseCase,
    private val listerEtablissements: ListerEtablissementsParCommuneUseCase,
    private val getCurrentUserInfo: GetCurrentUserInfoUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UtilisateursUiState())
    val uiState = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages = _messages.asSharedFlow()

    private var rechercheJob: Job? = null
    private var pageJob: Job? = null
    private var etablissementsJob: Job? = null

    init {
        viewModelScope.launch {
            getCurrentUserInfo().collect { info -> _uiState.update { it.copy(utilisateurCourant = info.userName) } }
        }
        chargerPage(0)
    }

    // ------------------------------------------------------------------ Tableau

    fun chargerPage(page: Int) {
        val etat = _uiState.value
        pageJob?.cancel()
        _uiState.update { it.copy(chargement = true, erreurTableau = null) }
        pageJob = viewModelScope.launch {
            when (val r = listerComptes(etat.filtreRole, etat.filtreStatut.actif, etat.recherche, page, etat.tableau.taillePage)) {
                is Result.Success -> _uiState.update { it.copy(chargement = false, tableau = r.data) }
                is Result.Error -> _uiState.update {
                    it.copy(chargement = false, erreurTableau = r.e?.message ?: "Impossible de charger les comptes")
                }
            }
        }
    }

    fun premierePage() = chargerPage(0)
    fun pagePrecedente() = _uiState.value.tableau.let { if (!it.estPremiere) chargerPage(it.page - 1) }
    fun pageSuivante() = _uiState.value.tableau.let { if (!it.estDerniere) chargerPage(it.page + 1) }
    fun dernierePage() = chargerPage(_uiState.value.tableau.dernierePage)
    fun actualiser() = chargerPage(_uiState.value.tableau.page)

    /** Recherche à la frappe, lancée après une courte pause pour ne pas interroger l'API à chaque lettre. */
    fun onRecherche(texte: String) {
        _uiState.update { it.copy(recherche = texte) }
        rechercheJob?.cancel()
        rechercheJob = viewModelScope.launch {
            delay(350)
            chargerPage(0)
        }
    }

    fun onFiltreRole(role: Role?) {
        _uiState.update { it.copy(filtreRole = role) }
        chargerPage(0)
    }

    fun onFiltreStatut(statut: FiltreStatut) {
        _uiState.update { it.copy(filtreStatut = statut) }
        chargerPage(0)
    }

    // ------------------------------------------------------------------ Formulaire

    fun ouvrirCreation() {
        _uiState.update { it.copy(formulaire = FormulaireCompte(), etablissements = emptyList()) }
        chargerReferentielSiBesoin()
    }

    fun ouvrirModification(compte: CompteUtilisateur) {
        val etat = _uiState.value
        _uiState.update {
            it.copy(formulaire = FormulaireCompte.depuis(compte, estSoiMeme = etat.estSoiMeme(compte)), etablissements = emptyList())
        }
        chargerReferentielSiBesoin()
        compte.commune?.let { chargerEtablissements(it.id) }
    }

    fun fermerFormulaire() {
        if (_uiState.value.formulaire?.enCours == true) return
        etablissementsJob?.cancel()
        _uiState.update { it.copy(formulaire = null) }
    }

    fun chargerReferentielSiBesoin() {
        val etat = _uiState.value
        if (etat.referentielChargement || etat.referentiel.provinces.isNotEmpty()) return
        _uiState.update { it.copy(referentielChargement = true, referentielErreur = null) }
        viewModelScope.launch {
            when (val r = chargerReferentiel()) {
                is Result.Success -> _uiState.update { it.copy(referentielChargement = false, referentiel = r.data) }
                is Result.Error -> _uiState.update {
                    it.copy(
                        referentielChargement = false,
                        referentielErreur = r.e?.message ?: "Impossible de charger le découpage territorial",
                    )
                }
            }
        }
    }

    private fun majFormulaire(transformation: (FormulaireCompte) -> FormulaireCompte) {
        _uiState.update { etat -> etat.copy(formulaire = etat.formulaire?.let { transformation(it).copy(erreurServeur = null) }) }
    }

    fun onUsername(valeur: String) = majFormulaire { it.copy(username = valeur) }
    fun onMotDePasse(valeur: String) = majFormulaire { it.copy(motDePasse = valeur) }
    fun genererMotDePasseFormulaire() = majFormulaire { it.copy(motDePasse = genererMotDePasse()) }

    fun onRole(role: Role) = majFormulaire { if (it.estSoiMeme) it else it.copy(role = role) }

    fun onProvince(id: Long?) {
        majFormulaire { it.avecProvince(id) }
        _uiState.update { it.copy(etablissements = emptyList()) }
    }

    fun onEntite(id: Long?) {
        majFormulaire { it.avecEntite(id, _uiState.value.referentiel) }
        _uiState.update { it.copy(etablissements = emptyList()) }
    }

    fun onCommune(id: Long?) {
        val avant = _uiState.value.formulaire?.communeId
        majFormulaire { it.avecCommune(id, _uiState.value.referentiel) }
        if (id != avant) {
            _uiState.update { it.copy(etablissements = emptyList()) }
            id?.let(::chargerEtablissements)
        }
    }

    fun onEtablissement(id: Long?) = majFormulaire { it.copy(etablissementId = id) }

    private fun chargerEtablissements(communeId: Long) {
        etablissementsJob?.cancel()
        _uiState.update { it.copy(etablissementsChargement = true) }
        etablissementsJob = viewModelScope.launch {
            val liste = when (val r = listerEtablissements(communeId)) {
                is Result.Success -> r.data
                is Result.Error -> {
                    _messages.emit(r.e?.message ?: "Impossible de charger les établissements de la commune")
                    emptyList()
                }
            }
            _uiState.update { it.copy(etablissementsChargement = false, etablissements = liste) }
        }
    }

    fun enregistrer() {
        val formulaire = _uiState.value.formulaire ?: return
        if (formulaire.enCours) return
        if (!formulaire.erreurs().valide) {
            majFormulaire { it.copy(afficherErreurs = true) }
            return
        }
        val role = formulaire.role ?: return
        majFormulaire { it.copy(enCours = true, afficherErreurs = true) }

        viewModelScope.launch {
            val idCompte = formulaire.idCompte
            val resultat = if (idCompte == null) {
                creerCompte(formulaire.username, formulaire.motDePasse, role, formulaire.rattachement())
            } else {
                modifierCompte(idCompte, formulaire.username, role, formulaire.rattachement())
            }
            when (resultat) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            formulaire = null,
                            identifiants = if (idCompte == null) {
                                IdentifiantsATransmettre(resultat.data, formulaire.motDePasse, nouveauCompte = true)
                            } else null,
                        )
                    }
                    if (idCompte != null) _messages.emit("Compte de ${resultat.data.username} enregistré")
                    if (idCompte == null) chargerPage(0) else actualiser()
                }

                is Result.Error -> majFormulaire {
                    it.copy(enCours = false, erreurServeur = resultat.e?.message ?: "L'enregistrement a échoué")
                }
            }
        }
    }

    fun fermerIdentifiants() = _uiState.update { it.copy(identifiants = null) }

    // ------------------------------------------------------------------ Mot de passe

    fun ouvrirReinitialisation(compte: CompteUtilisateur) =
        _uiState.update { it.copy(reinitialisation = Reinitialisation(compte, motDePasse = genererMotDePasse())) }

    fun fermerReinitialisation() {
        if (_uiState.value.reinitialisation?.enCours == true) return
        _uiState.update { it.copy(reinitialisation = null) }
    }

    fun onMotDePasseReinitialisation(valeur: String) = _uiState.update {
        it.copy(reinitialisation = it.reinitialisation?.copy(motDePasse = valeur, erreurServeur = null))
    }

    fun genererMotDePasseReinitialisation() = onMotDePasseReinitialisation(genererMotDePasse())

    fun confirmerReinitialisation() {
        val saisie = _uiState.value.reinitialisation ?: return
        if (saisie.enCours) return
        if (saisie.erreur != null) {
            _uiState.update { it.copy(reinitialisation = saisie.copy(afficherErreur = true)) }
            return
        }
        _uiState.update { it.copy(reinitialisation = saisie.copy(enCours = true)) }
        viewModelScope.launch {
            when (val r = reinitialiserMotDePasse(saisie.compte.id, saisie.motDePasse)) {
                is Result.Success -> _uiState.update {
                    it.copy(
                        reinitialisation = null,
                        identifiants = IdentifiantsATransmettre(r.data, saisie.motDePasse, nouveauCompte = false),
                    )
                }

                is Result.Error -> _uiState.update {
                    it.copy(
                        reinitialisation = saisie.copy(
                            enCours = false,
                            erreurServeur = r.e?.message ?: "La réinitialisation a échoué",
                        )
                    )
                }
            }
        }
    }

    // ------------------------------------------------------------------ Statut

    fun demanderDesactivation(compte: CompteUtilisateur) = _uiState.update { it.copy(aDesactiver = compte) }
    fun annulerDesactivation() = _uiState.update { it.copy(aDesactiver = null) }

    fun confirmerDesactivation() {
        val compte = _uiState.value.aDesactiver ?: return
        _uiState.update { it.copy(aDesactiver = null) }
        changerStatutCompte(compte, actif = false)
    }

    fun reactiver(compte: CompteUtilisateur) = changerStatutCompte(compte, actif = true)

    private fun changerStatutCompte(compte: CompteUtilisateur, actif: Boolean) {
        if (_uiState.value.statutEnCours != null) return
        _uiState.update { it.copy(statutEnCours = compte.id) }
        viewModelScope.launch {
            val r = changerStatut(compte.id, actif)
            _uiState.update { it.copy(statutEnCours = null) }
            when (r) {
                is Result.Success -> {
                    _messages.emit(
                        if (actif) "Compte de ${compte.username} réactivé"
                        else "Compte de ${compte.username} désactivé"
                    )
                    actualiser()
                }

                is Result.Error -> _messages.emit(r.e?.message ?: "Le changement de statut a échoué")
            }
        }
    }
}
