package org.megamind.rdc_etat_civil_app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.megamind.rdc_etat_civil_app.domain.model.Province


@Entity("provinces")
data class ProvinceEntity(@PrimaryKey val id: Long, val designation: String)


fun Province.toEntity(): ProvinceEntity = ProvinceEntity(
    id = id,
    designation = designation
)


fun ProvinceEntity.toDomain() : Province = Province(
    id=id,
    designation=designation
)