package org.megamind.rdc_etat_civil_app.data.remote.dto.actes

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.domain.model.ActeMariage
import org.megamind.rdc_etat_civil_app.domain.model.RegimeMatrimonial


@Serializable
data class ActeMariageResponse(
    val id: Long = 0L,
    val numeroActe: String,
    val epouxId: Long,
    val epouseId: Long,
    val communeId: Long,
    val lieuMariage: String,
    val regimeMatrimonial: RegimeMatrimonial,
    val officier: String,
    val temoin1: String? = null,
    val temoin2: String? = null
)


fun ActeMariage.toResponse(): ActeMariageResponse = ActeMariageResponse(
    id = id,
    numeroActe = numeroActe,
    epouxId = epouxId,
    epouseId = epouseId,
    communeId = communeId,
    lieuMariage = lieuMariage,
    regimeMatrimonial = regimeMatrimonial,
    officier = officier,
    temoin1 = temoin1,
    temoin2 = temoin2
)

fun ActeMariageResponse.toDomain(): ActeMariage = ActeMariage(
    id = id,
    numeroActe = numeroActe,
    epouxId = epouxId,
    epouseId = epouseId,
    communeId = communeId,
    lieuMariage = lieuMariage,
    regimeMatrimonial = regimeMatrimonial,
    officier = officier,
    temoin1 = temoin1,
    temoin2 = temoin2
)