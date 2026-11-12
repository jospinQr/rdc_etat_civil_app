package org.megamind.rdc_etat_civil_app.data.remote.dto.personne


import java.time.LocalDate
import java.time.LocalTime
import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalTimeSerializer
import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.model.SituationMatrimoniale
import org.megamind.rdc_etat_civil_app.domain.model.StatutPersonne


@Serializable
data class PersonneResponse(
    val id: Long,
    val nom: String,
    val postnom: String,
    val prenom: String? = null,
    val sexe: Sexe,
    val lieuNaiss: String? = null,
    @Serializable(LocalDateSerializer::class)
    val dateNaissance: LocalDate? = null,
    @Serializable(LocalTimeSerializer::class)
    val heureNaissance: LocalTime? = null,
    val profession: String? = null,
    val nationalite: String? = null,
    val communeChefferie: String? = null,
    val quartierGroup: String? = null,
    val avenueVillage: String? = null,
    val celluleLocalite: String? = null,
    val telephone: String? = null,
    val email: String? = null,
    val pereId: Long? = null,
    val mereId: Long? = null,
    // Résumé des parents, renvoyé par l'API (PersonneSimple)
    val pere: PersonneSimpleResponse? = null,
    val mere: PersonneSimpleResponse? = null,
    val statut: StatutPersonne,
    val situationMatrimoniale: SituationMatrimoniale,
    val age: Int? = null
)

@Serializable
data class PersonneSimpleResponse(
    val id: Long,
    val nom: String,
    val postnom: String,
    val prenom: String? = null,
    val sexe: Sexe,
    @Serializable(LocalDateSerializer::class)
    val dateNaissance: LocalDate? = null,
    val statut: StatutPersonne = StatutPersonne.VIVANT
)

fun PersonneSimpleResponse.toDomain(): Personne = Personne(
    id = id,
    nom = nom,
    postnom = postnom,
    prenom = prenom,
    sexe = sexe,
    lieuNaiss = null,
    dateNaissance = dateNaissance,
    heureNaissance = null,
    profession = null,
    nationalite = null,
    communeChefferie = null,
    quartierGroup = null,
    avenueVillage = null,
    celluleLocalite = null,
    telephone = null,
    email = null,
    pereId = null,
    mereId = null,
    statut = statut,
    situationMatrimoniale = SituationMatrimoniale.CELIBATAIRE
)


fun Personne.toResponse(): PersonneResponse = PersonneResponse(
    id = id,
    nom = nom,
    postnom = postnom,
    prenom = prenom,
    sexe = sexe,
    lieuNaiss = lieuNaiss,
    dateNaissance = dateNaissance,
    heureNaissance = heureNaissance,
    profession = profession,
    nationalite = nationalite,
    communeChefferie = communeChefferie,
    quartierGroup = quartierGroup,
    avenueVillage = avenueVillage,
    celluleLocalite = celluleLocalite,
    telephone = telephone,
    email = email,
    pereId = pereId,
    mereId = mereId,
    statut = statut,
    situationMatrimoniale = situationMatrimoniale,
    age = age
)

fun PersonneResponse.toDomain(): Personne = Personne(
    id = id,
    nom = nom,
    postnom = postnom,
    prenom = prenom,
    sexe = sexe,
    lieuNaiss = lieuNaiss,
    dateNaissance = dateNaissance,
    heureNaissance = heureNaissance,
    profession = profession,
    nationalite = nationalite,
    communeChefferie = communeChefferie,
    quartierGroup = quartierGroup,
    avenueVillage = avenueVillage,
    celluleLocalite = celluleLocalite,
    telephone = telephone,
    email = email,
    pereId = pereId ?: pere?.id,
    mereId = mereId ?: mere?.id,
    statut = statut,
    situationMatrimoniale = situationMatrimoniale,
    age = age
)