package org.megamind.rdc_etat_civil_app.data.remote.dto.territoire

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.domain.model.Province

@Serializable
data class ProvinceResponse(val id: Long, val designation: String)

fun Province.toResponse(): ProvinceResponse = ProvinceResponse(
    id = id,
    designation = designation
)

fun ProvinceResponse.toDomain (): Province= Province(
    id=id,
    designation = designation
)