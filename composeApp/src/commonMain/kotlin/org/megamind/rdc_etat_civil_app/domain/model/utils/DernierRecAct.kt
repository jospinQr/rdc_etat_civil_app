package org.megamind.rdc_etat_civil_app.domain.model.utils

import java.time.LocalDate

data class DernierActe(
    val typeActe: String,
    val nomPersonne: String,
    val postnom: String,
    val prenom: String?,
    val nomEpoux: String? = null,
    val postnomEpoux: String? = null,
    val prenomEpoux: String? = null,
    val nomEpouse: String? = null,
    val postnomEpouse: String? = null,
    val prenomEpouse: String? = null,
    val dateEvenement: LocalDate
)
