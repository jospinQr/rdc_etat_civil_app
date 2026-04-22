package org.megamind.rdc_etat_civil_app.domain.model

import kotlinx.serialization.Serializable



@Serializable
data class Entite(
    val id: Long=0,
    val designation: String="",
    val estVille: Boolean=false,
    val province: Province= Province(),
)
