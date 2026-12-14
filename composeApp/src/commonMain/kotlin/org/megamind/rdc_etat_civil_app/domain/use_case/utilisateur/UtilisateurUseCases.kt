package org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur

import org.megamind.rdc_etat_civil_app.domain.model.Commune
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.domain.model.Entite
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.domain.model.RattachementCompte
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.domain.repository.EtablissementSanteRepository
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository
import org.megamind.rdc_etat_civil_app.domain.repository.UtilisateurRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class ListerComptesUseCase(private val repository: UtilisateurRepository) {
    suspend operator fun invoke(
        role: Role?,
        actif: Boolean?,
        recherche: String?,
        page: Int,
        taillePage: Int,
    ): Result<PageResultat<CompteUtilisateur>> = repository.lister(role, actif, recherche, page, taillePage)
}

class CreerCompteUseCase(private val repository: UtilisateurRepository) {
    suspend operator fun invoke(
        username: String,
        motDePasse: String,
        role: Role,
        rattachement: RattachementCompte,
    ): Result<CompteUtilisateur> = repository.creer(username.trim(), motDePasse, role, rattachement)
}

class ModifierCompteUseCase(private val repository: UtilisateurRepository) {
    suspend operator fun invoke(
        id: Long,
        username: String,
        role: Role,
        rattachement: RattachementCompte,
    ): Result<CompteUtilisateur> = repository.modifier(id, username.trim(), role, rattachement)
}

class ReinitialiserMotDePasseUseCase(private val repository: UtilisateurRepository) {
    suspend operator fun invoke(id: Long, nouveauMotDePasse: String): Result<CompteUtilisateur> =
        repository.reinitialiserMotDePasse(id, nouveauMotDePasse)
}

/** Active ou désactive un compte (pas de suppression : les actes gardent la trace de leur auteur). */
class ChangerStatutCompteUseCase(private val repository: UtilisateurRepository) {
    suspend operator fun invoke(id: Long, actif: Boolean): Result<CompteUtilisateur> =
        if (actif) repository.activer(id) else repository.desactiver(id)
}

/** Découpage territorial complet, pour choisir le rattachement d'un compte. */
data class ReferentielTerritorial(
    val provinces: List<Province> = emptyList(),
    val entites: List<Entite> = emptyList(),
    val communes: List<Commune> = emptyList(),
)

/**
 * Charge provinces, entités et communes depuis le serveur (routes publiques de `/territoire`).
 * Les trois listes sont nécessaires ensemble : la première erreur interrompt le chargement.
 */
class ChargerReferentielTerritorialUseCase(private val repository: TerritoireRepository) {
    suspend operator fun invoke(): Result<ReferentielTerritorial> {
        val provinces = when (val r = repository.getAllProvinceFromServer()) {
            is Result.Error -> return r
            is Result.Success -> r.data
        }
        val entites = when (val r = repository.getAllEntiteFromServer()) {
            is Result.Error -> return r
            is Result.Success -> r.data
        }
        val communes = when (val r = repository.getAllCommuneFromServer()) {
            is Result.Error -> return r
            is Result.Success -> r.data
        }
        return Result.Success(
            ReferentielTerritorial(
                provinces = provinces.sortedBy { it.designation },
                entites = entites.sortedBy { it.designation },
                communes = communes.sortedBy { it.designation },
            )
        )
    }
}

class ListerEtablissementsParCommuneUseCase(private val repository: EtablissementSanteRepository) {
    suspend operator fun invoke(communeId: Long): Result<List<EtablissementSante>> =
        when (val r = repository.listerParCommune(communeId)) {
            is Result.Error -> r
            is Result.Success -> Result.Success(r.data.sortedBy { it.nom })
        }
}
