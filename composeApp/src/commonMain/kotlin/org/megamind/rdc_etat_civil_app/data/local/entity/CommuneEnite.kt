package org.megamind.rdc_etat_civil_app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.megamind.rdc_etat_civil_app.domain.model.Commune

@Entity(tableName = "communes")
data class CommuneEntity(

    @PrimaryKey
    val id: Long,
    val designation: String,
    val entiteId: Long
)


fun Commune.toEntity(): CommuneEntity = CommuneEntity(

    id = id,
    designation = designation,
    entiteId = entiteId
)

fun CommuneEntity.toDomain(): Commune = Commune(id = id, designation = designation, entiteId = entiteId)
