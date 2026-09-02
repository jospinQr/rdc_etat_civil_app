package org.megamind.rdc_etat_civil_app.domain.model


import java.time.LocalDate

data class ActeNaissance(

    val id: Long = 0L,
    val numeroActe: String,
    val enfantId: Long,
    val communeId: Long,
    val declarant: String? = null,
    val officier: String,
    val dateEnregistrement: LocalDate = LocalDate.now(),
    val temoin1: String? = null,
    val temoin2: String? = null

)
