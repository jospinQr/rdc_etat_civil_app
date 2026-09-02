package org.megamind.rdc_etat_civil_app.domain.model


import java.time.LocalDate
import java.time.LocalTime

data class ActeDeces(

    val id: Long = 0L,
    val numeroActe: String,
    val defuntId: Long,
    val communeId: Long,
    val dateDeces: LocalDate,
    val heureDeces: LocalTime? = null,
    val lieuDeces: String,
    val causeDeces: String? = null,
    val declarant: String? = null,
    val officier: String,
    val dateEnregistrement: LocalDate = LocalDate.now(),
    val temoin1: String? = null,
    val temoin2: String? = null,
    val medecin: String? = null,
    val observations: String? = null

)
