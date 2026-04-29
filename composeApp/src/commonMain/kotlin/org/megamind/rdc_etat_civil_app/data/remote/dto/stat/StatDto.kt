package org.megamind.rdc_etat_civil_app.data.remote.dto.stat

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.domain.model.Statistique
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueGen
import org.megamind.rdc_etat_civil_app.domain.model.NiveauGroupement as DomainNiveauGroupement
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueEvolutionDto as DomainStatistiqueEvolutionDto
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueRegionDto as DomainStatistiqueRegionDto
import java.time.LocalDate


@Serializable
data class StatistiqueDto(
    val nombreTotalNaissance: Long = 0,
    val naissancesGarcons: Long = 0,
    val naissancesFilles: Long = 0,

    val nombreTotalMariage: Long = 0,
    val nombreTotalDeces: Long = 0,
    val decesHommes: Long = 0,
    val decesFemmes: Long = 0
)

@Serializable
data class StatistiqueRegionDto(
    val nomRegion: String,
    val stats: StatistiqueDto
)

@Serializable
data class StatistiqueEvolutionDto(
    val periode: String, // Format: YYYY-MM
    val stats: StatistiqueDto
)

@Serializable
enum class NiveauGroupement {
    PROVINCE, ENTITE, COMMUNE
}

@Serializable
data class StatistiqueResponseDto(

    @Serializable(with = LocalDateSerializer::class)
    val periodeDebut: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val periodeFin: LocalDate,
    val niveauGroupement: NiveauGroupement?,
    val statsGlobales: StatistiqueDto,
    val statsParRegion: List<StatistiqueRegionDto>? = null,
    val statsEvolution: List<StatistiqueEvolutionDto>? = null
)

@Serializable
data class DashboardMoisDto(
    val mois: String,
    val naissances: Long,
    val deces: Long,
    val mariages: Long
)

fun StatistiqueDto.toDomain(): Statistique = Statistique(
    nombreTotalNaissance = this.nombreTotalNaissance,
    naissancesGarcons = this.naissancesGarcons,
    naissancesFilles = this.naissancesFilles,
    nombreTotalMariage = this.nombreTotalMariage,
    nombreTotalDeces = this.nombreTotalDeces,
    decesHommes = this.decesHommes,
    decesFemmes = this.decesFemmes
)

fun NiveauGroupement.toDomain(): DomainNiveauGroupement = when (this) {
    NiveauGroupement.PROVINCE -> DomainNiveauGroupement.PROVINCE
    NiveauGroupement.ENTITE -> DomainNiveauGroupement.ENTITE
    NiveauGroupement.COMMUNE -> DomainNiveauGroupement.COMMUNE
}

fun StatistiqueRegionDto.toDomain(): DomainStatistiqueRegionDto = DomainStatistiqueRegionDto(
    nomRegion = this.nomRegion,
    stats = this.stats.toDomain()
)

fun StatistiqueEvolutionDto.toDomain(): DomainStatistiqueEvolutionDto = DomainStatistiqueEvolutionDto(
    periode = this.periode,
    stats = this.stats.toDomain()
)


fun StatistiqueResponseDto.toDomain(): StatistiqueGen = StatistiqueGen(
    periodeDebut = this.periodeDebut,
    periodeFin = this.periodeFin,
    niveauGroupement = this.niveauGroupement?.toDomain(),
    statsGlobales = this.statsGlobales.toDomain(),
    statsParRegion = this.statsParRegion?.map { it.toDomain() },
    statsEvolution = this.statsEvolution?.map { it.toDomain() }


)
