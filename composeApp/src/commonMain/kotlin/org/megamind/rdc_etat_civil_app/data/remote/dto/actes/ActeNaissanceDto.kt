package org.megamind.rdc_etat_civil_app.data.remote.dto.actes

import java.time.LocalDate
import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.domain.model.ActeNaissance

@Serializable
data class ActeNaissanceResponse(
    val id: Long = 0L,
    val numeroActe: String,
    val enfantId: Long,
    val communeId: Long,
    val declarant: String? = null,
    val officier: String,
    @Serializable(LocalDateSerializer::class)
    val dateEnregistrement: LocalDate,
    val temoin1: String? = null,
    val temoin2: String? = null
)

fun ActeNaissance.toResponse(): ActeNaissanceResponse = ActeNaissanceResponse(
    id = id,
    numeroActe = numeroActe,
    enfantId = enfantId,
    communeId = communeId,
    declarant = declarant,
    officier = officier,
    dateEnregistrement = dateEnregistrement,
    temoin1 = temoin1,
    temoin2 = temoin2
)

fun ActeNaissanceResponse.toDomain(): ActeNaissance = ActeNaissance(
    id = id,
    numeroActe = numeroActe,
    enfantId = enfantId,
    communeId = communeId,
    declarant = declarant,
    officier = officier,
    dateEnregistrement = dateEnregistrement,
    temoin1 = temoin1,
    temoin2 = temoin2
)