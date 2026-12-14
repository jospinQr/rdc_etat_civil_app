package org.megamind.rdc_etat_civil_app.data.repositoryImp

import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.ReinitialiserMotDePasseRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.UtilisateurResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.creerUtilisateurRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.modifierUtilisateurRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.service.UtilisateurService
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.domain.model.RattachementCompte
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.domain.repository.UtilisateurRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class UtilisateurRepositoryImpl(
    private val service: UtilisateurService,
) : UtilisateurRepository {

    override suspend fun lister(
        role: Role?,
        actif: Boolean?,
        recherche: String?,
        page: Int,
        taillePage: Int,
    ): Result<PageResultat<CompteUtilisateur>> =
        when (val result = service.lister(role, actif, recherche?.trim()?.ifBlank { null }, page, taillePage)) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> {
                val reponse = result.data
                Result.Success(
                    PageResultat(
                        elements = reponse.content.map { it.toDomain() },
                        page = reponse.pageNumber,
                        taillePage = reponse.pageSize,
                        totalElements = reponse.totalElements,
                        totalPages = reponse.totalPages,
                    )
                )
            }
        }

    override suspend fun creer(
        username: String,
        motDePasse: String,
        role: Role,
        rattachement: RattachementCompte,
    ): Result<CompteUtilisateur> =
        service.creer(creerUtilisateurRequest(username, motDePasse, role, rattachement)).versDomaine()

    override suspend fun modifier(
        id: Long,
        username: String,
        role: Role,
        rattachement: RattachementCompte,
    ): Result<CompteUtilisateur> =
        service.modifier(id, modifierUtilisateurRequest(username, role, rattachement)).versDomaine()

    override suspend fun reinitialiserMotDePasse(id: Long, nouveauMotDePasse: String): Result<CompteUtilisateur> =
        service.reinitialiserMotDePasse(id, ReinitialiserMotDePasseRequest(nouveauMotDePasse)).versDomaine()

    override suspend fun activer(id: Long): Result<CompteUtilisateur> = service.activer(id).versDomaine()

    override suspend fun desactiver(id: Long): Result<CompteUtilisateur> = service.desactiver(id).versDomaine()

    private fun Result<UtilisateurResponse>.versDomaine(): Result<CompteUtilisateur> = when (this) {
        is Result.Error -> Result.Error(e)
        is Result.Success -> Result.Success(data.toDomain())
    }
}
