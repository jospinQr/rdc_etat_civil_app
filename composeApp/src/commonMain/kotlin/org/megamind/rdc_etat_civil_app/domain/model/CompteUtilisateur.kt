package org.megamind.rdc_etat_civil_app.domain.model

/** Référence lisible vers une province, une entité, une commune ou un établissement (identifiant + nom). */
data class ReferenceTerritoriale(
    val id: Long,
    val designation: String,
)

/**
 * Compte utilisateur tel que l'ADMIN le gère (`/utilisateurs`), sans mot de passe.
 * Le rattachement est renvoyé complet par l'API : les niveaux supérieurs sont déduits du niveau du rôle.
 */
data class CompteUtilisateur(
    val id: Long,
    val username: String,
    val role: Role,
    val actif: Boolean,
    val province: ReferenceTerritoriale? = null,
    val entite: ReferenceTerritoriale? = null,
    val commune: ReferenceTerritoriale? = null,
    val etablissementSante: ReferenceTerritoriale? = null,
)

/**
 * Identifiants de rattachement envoyés à l'API. Seul le niveau exigé par le rôle est nécessaire
 * (voir `RattachementResolver` côté backend) : les autres sont déduits par le serveur.
 */
data class RattachementCompte(
    val provinceId: Long? = null,
    val entiteId: Long? = null,
    val communeId: Long? = null,
    val etablissementSanteId: Long? = null,
)
