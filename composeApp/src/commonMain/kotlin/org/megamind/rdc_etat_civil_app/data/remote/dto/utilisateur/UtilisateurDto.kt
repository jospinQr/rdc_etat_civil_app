package org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.domain.model.RattachementCompte
import org.megamind.rdc_etat_civil_app.domain.model.ReferenceTerritoriale
import org.megamind.rdc_etat_civil_app.domain.model.Role

/** Contrat de `POST /utilisateurs` (CreerUtilisateurRequest côté API). */
@Serializable
data class CreerUtilisateurRequest(
    val username: String,
    val password: String,
    val role: Role,
    val provinceId: Long? = null,
    val entiteId: Long? = null,
    val communeId: Long? = null,
    val etablissementSanteId: Long? = null,
)

/** Contrat de `PUT /utilisateurs/{id}` : le rattachement est entièrement redéfini à chaque modification. */
@Serializable
data class ModifierUtilisateurRequest(
    val username: String? = null,
    val role: Role,
    val provinceId: Long? = null,
    val entiteId: Long? = null,
    val communeId: Long? = null,
    val etablissementSanteId: Long? = null,
)

/** Contrat de `PUT /utilisateurs/{id}/mot-de-passe`. */
@Serializable
data class ReinitialiserMotDePasseRequest(val nouveauMotDePasse: String)

@Serializable
data class ReferenceDto(val id: Long, val designation: String)

/** Réponse des routes `/utilisateurs` (UtilisateurResponse côté API). */
@Serializable
data class UtilisateurResponse(
    val id: Long,
    val username: String,
    val role: Role,
    val actif: Boolean = true,
    val province: ReferenceDto? = null,
    val entite: ReferenceDto? = null,
    val commune: ReferenceDto? = null,
    val etablissementSante: ReferenceDto? = null,
)

private fun ReferenceDto.toDomain() = ReferenceTerritoriale(id, designation)

fun UtilisateurResponse.toDomain(): CompteUtilisateur = CompteUtilisateur(
    id = id,
    username = username,
    role = role,
    actif = actif,
    province = province?.toDomain(),
    entite = entite?.toDomain(),
    commune = commune?.toDomain(),
    etablissementSante = etablissementSante?.toDomain(),
)

fun creerUtilisateurRequest(
    username: String,
    motDePasse: String,
    role: Role,
    rattachement: RattachementCompte,
) = CreerUtilisateurRequest(
    username = username,
    password = motDePasse,
    role = role,
    provinceId = rattachement.provinceId,
    entiteId = rattachement.entiteId,
    communeId = rattachement.communeId,
    etablissementSanteId = rattachement.etablissementSanteId,
)

fun modifierUtilisateurRequest(
    username: String,
    role: Role,
    rattachement: RattachementCompte,
) = ModifierUtilisateurRequest(
    username = username,
    role = role,
    provinceId = rattachement.provinceId,
    entiteId = rattachement.entiteId,
    communeId = rattachement.communeId,
    etablissementSanteId = rattachement.etablissementSanteId,
)
