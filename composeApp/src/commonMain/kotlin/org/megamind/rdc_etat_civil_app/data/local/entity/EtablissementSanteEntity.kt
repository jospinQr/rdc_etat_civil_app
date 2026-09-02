package org.megamind.rdc_etat_civil_app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.model.TypeEtablissement

@Entity(tableName = "etablissements_sante")
data class EtablissementSanteEntity(
    @PrimaryKey val id: Long,
    val nom: String,
    val typeEtablissement: TypeEtablissement,
    val communeId: Long,
    val adresse: String?,
    val isSynced: Boolean = false
)

fun EtablissementSante.toEntity(isSynced: Boolean = false): EtablissementSanteEntity = EtablissementSanteEntity(
    id = id,
    nom = nom,
    typeEtablissement = typeEtablissement,
    communeId = communeId,
    adresse = adresse,
    isSynced = isSynced
)

fun EtablissementSanteEntity.toDomain(): EtablissementSante = EtablissementSante(
    id = id,
    nom = nom,
    typeEtablissement = typeEtablissement,
    communeId = communeId,
    adresse = adresse
)
