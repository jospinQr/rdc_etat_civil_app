package org.megamind.rdc_etat_civil_app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime
import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.model.SituationMatrimoniale
import org.megamind.rdc_etat_civil_app.domain.model.StatutPersonne

@Entity(tableName = "personnes")
data class PersonneEntity(
    @PrimaryKey val id: Long,
    val nom: String,
    val postnom: String,
    val prenom: String?,
    val sexe: Sexe,
    val lieuNaiss: String?,
    val dateNaissance: LocalDate?,
    val heureNaissance: LocalTime?,
    val profession: String?,
    val nationalite: String?,
    val communeChefferie: String?,
    val quartierGroup: String?,
    val avenueVillage: String?,
    val celluleLocalite: String?,
    val telephone: String?,
    val email: String?,
    val pereId: Long?,
    val mereId: Long?,
    val statut: StatutPersonne,
    val situationMatrimoniale: SituationMatrimoniale,
    val age: Int?,
    val isSynced: Boolean = false
)

fun Personne.toEntity(isSynced: Boolean = false): PersonneEntity = PersonneEntity(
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
    age = age,
    isSynced = isSynced
)

fun PersonneEntity.toDomain(): Personne = Personne(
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
