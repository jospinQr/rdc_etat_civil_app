package org.megamind.rdc_etat_civil_app.domain.use_case.stat

import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueGen
import org.megamind.rdc_etat_civil_app.domain.repository.StatRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class FindGlobalStatUseCase(private val statRepository: StatRepository) {
    suspend operator fun invoke(): Result<StatistiqueGen> = statRepository.findGlobalStat()
}

class FindProvinceStatUseCase(private val statRepository: StatRepository) {
    suspend operator fun invoke(idProvince: Long): Result<StatistiqueGen> =
        statRepository.findProvinceStat(idProvince)
}

class FindEntiteStatUseCase(private val statRepository: StatRepository) {
    suspend operator fun invoke(idEntite: Long): Result<StatistiqueGen> =
        statRepository.findEntiteStat(idEntite)
}

class FindCommuneStatUseCase(private val statRepository: StatRepository) {
    suspend operator fun invoke(idCommune: Long): Result<StatistiqueGen> =
        statRepository.findCommuneStat(idCommune)
}

data class StatUseCases(
    val findGlobalStat: FindGlobalStatUseCase,
    val findProvinceStat: FindProvinceStatUseCase,
    val findEntiteStat: FindEntiteStatUseCase,
    val findCommuneStat: FindCommuneStatUseCase
)
