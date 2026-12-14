package org.megamind.rdc_etat_civil_app.domain.repository

import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.domain.model.RattachementCompte
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.utilis.Result

interface UtilisateurRepository {

    suspend fun lister(
        role: Role?,
        actif: Boolean?,
        recherche: String?,
        page: Int,
        taillePage: Int,
    ): Result<PageResultat<CompteUtilisateur>>

    suspend fun creer(
        username: String,
        motDePasse: String,
        role: Role,
        rattachement: RattachementCompte,
    ): Result<CompteUtilisateur>

    suspend fun modifier(
        id: Long,
        username: String,
        role: Role,
        rattachement: RattachementCompte,
    ): Result<CompteUtilisateur>

    suspend fun reinitialiserMotDePasse(id: Long, nouveauMotDePasse: String): Result<CompteUtilisateur>

    suspend fun activer(id: Long): Result<CompteUtilisateur>

    suspend fun desactiver(id: Long): Result<CompteUtilisateur>
}
