package org.megamind.rdc_etat_civil_app.domain.use_case.stat

import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueCertificats
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueGen
import org.megamind.rdc_etat_civil_app.domain.repository.StatRepository
import org.megamind.rdc_etat_civil_app.utilis.Result
import java.time.LocalDate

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

/** Tableau de bord de l'établissement de santé : ses certificats sur la période. */
class FindCertificatsStatUseCase(private val statRepository: StatRepository) {
    suspend operator fun invoke(debut: LocalDate, fin: LocalDate): Result<StatistiqueCertificats> {
        require(!debut.isAfter(fin)) { "La date de début doit précéder la date de fin" }
        return statRepository.findCertificatsStat(debut, fin)
    }
}
