package org.megamind.rdc_etat_civil_app.data.remote.dto.territoire

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.domain.model.Entite

@Serializable
data class EntiteResponse(
    val id: Long,
    val designation: String,
    val estVille: Boolean,
    val provinceId: Long
)


fun Entite.toResponse(): EntiteResponse =
    EntiteResponse(id = id, designation = designation, estVille = estVille, provinceId = provinceId)

fun EntiteResponse.toDomain(): Entite = Entite(id, designation, estVille, provinceId)