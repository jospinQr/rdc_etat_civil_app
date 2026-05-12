package org.megamind.rdc_etat_civil_app.data.remote.dto.stat


import java.time.LocalDate
import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.domain.model.utils.DernierActe


@Serializable
data class DashboardDernierActeDto(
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
    @Serializable(LocalDateSerializer::class)
    val dateEvenement: LocalDate
)


fun DashboardDernierActeDto.toDomain(): DernierActe = DernierActe(
    typeActe,
    nomPersonne,
    postnom,
    prenom,
    nomEpoux,
    postnomEpoux,
    prenomEpoux,
    nomEpouse,
    postnomEpouse,
    prenomEpouse,
    dateEvenement
)