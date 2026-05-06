package org.megamind.rdc_etat_civil_app.data.remote.dto.territoire

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.domain.model.Commune

@Serializable
data class CommuneResponse(val id: Long, val designation: String, val entiteId: Long)

fun Commune.ToResponse(): CommuneResponse = CommuneResponse(id, designation, entiteId)
fun CommuneResponse.toDomain(): Commune = Commune(id, designation, entiteId)
