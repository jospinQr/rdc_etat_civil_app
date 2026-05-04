package org.megamind.rdc_etat_civil_app.domain.model

import kotlinx.serialization.Serializable


data class Province(
    val id: Long = 0,
    val designation: String = ""
)