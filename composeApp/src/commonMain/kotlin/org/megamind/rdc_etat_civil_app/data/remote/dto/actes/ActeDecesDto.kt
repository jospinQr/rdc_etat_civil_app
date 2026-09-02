package org.megamind.rdc_etat_civil_app.data.remote.dto.actes


import java.time.LocalDate
import java.time.LocalTime
import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalTimeSerializer
import org.megamind.rdc_etat_civil_app.domain.model.ActeDeces


@Serializable
data class ActeDecesResponse(
    val id: Long = 0L,
    val numeroActe: String,
    val defuntId: Long,
    val communeId: Long,
    @Serializable(LocalDateSerializer::class) val dateDeces: LocalDate,
    @Serializable(LocalTimeSerializer::class) val heureDeces: LocalTime? = null,
    val lieuDeces: String,
    val causeDeces: String? = null,
    val declarant: String? = null,
    val officier: String,
    @Serializable(LocalDateSerializer::class) val dateEnregistrement: LocalDate,
    val temoin1: String? = null,
    val temoin2: String? = null,
    val medecin: String? = null,
    val observations: String? = null
)

fun ActeDeces.toResponse(): ActeDecesResponse = ActeDecesResponse(
    id = id,
    numeroActe = numeroActe,
    defuntId = defuntId,
    communeId = communeId,
    dateDeces = dateDeces,
    heureDeces = heureDeces,
    lieuDeces = lieuDeces,
    causeDeces = causeDeces,
    declarant = declarant,
    officier = officier,
    dateEnregistrement = dateEnregistrement,
    temoin1 = temoin1,
    temoin2 = temoin2,
    medecin = medecin,
    observations = observations
)

fun ActeDecesResponse.toDomain(): ActeDeces = ActeDeces(
    id = id,
    numeroActe = numeroActe,
    defuntId = defuntId,
    communeId = communeId,
    dateDeces = dateDeces,
    heureDeces = heureDeces,
    lieuDeces = lieuDeces,
    causeDeces = causeDeces,
    declarant = declarant,
    officier = officier,
    dateEnregistrement = dateEnregistrement,
    temoin1 = temoin1,
    temoin2 = temoin2,
    medecin = medecin,
    observations = observations
)