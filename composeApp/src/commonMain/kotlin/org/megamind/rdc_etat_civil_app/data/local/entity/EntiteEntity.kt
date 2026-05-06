package org.megamind.rdc_etat_civil_app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.megamind.rdc_etat_civil_app.domain.model.Entite

@Entity(tableName = "entites")
data class EntiteEntity(
    @PrimaryKey val id: Long,
    val designation: String,
    val estVille: Boolean,
    val provinceId: Long
)


fun Entite.toEntity(): EntiteEntity = EntiteEntity(
    id, designation, estVille, provinceId
)



fun EntiteEntity.toDomain() : Entite = Entite(id,designation,estVille,provinceId)