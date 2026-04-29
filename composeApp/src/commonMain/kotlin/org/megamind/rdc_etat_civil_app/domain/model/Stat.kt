package org.megamind.rdc_etat_civil_app.domain.model


import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import java.time.LocalDate


data class Statistique(
    val nombreTotalNaissance: Long = 0,
    val naissancesGarcons: Long = 0,
    val naissancesFilles: Long = 0,

    val nombreTotalMariage: Long = 0,
    val nombreTotalDeces: Long = 0,
    val decesHommes: Long = 0,
    val decesFemmes: Long = 0
)


data class StatistiqueRegionDto(
    val nomRegion: String,
    val stats: Statistique
)


data class StatistiqueEvolutionDto(
    val periode: String, // Format: YYYY-MM
    val stats: Statistique
)


enum class NiveauGroupement {
    PROVINCE, ENTITE, COMMUNE
}


data class StatistiqueGen(
    val periodeDebut: LocalDate,
    val periodeFin: LocalDate,
    val niveauGroupement: NiveauGroupement?,
    val statsGlobales: Statistique,
    val statsParRegion: List<StatistiqueRegionDto>? = null,
    val statsEvolution: List<StatistiqueEvolutionDto>? = null
)


data class DashboardMois(
    val mois: String,
    val naissances: Long,
    val deces: Long,
    val mariages: Long
)
