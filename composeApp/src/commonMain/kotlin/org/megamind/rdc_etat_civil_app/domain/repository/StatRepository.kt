package org.megamind.rdc_etat_civil_app.domain.repository

import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueCertificats
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueGen
import org.megamind.rdc_etat_civil_app.domain.model.utils.DernierActe
import org.megamind.rdc_etat_civil_app.utilis.Result
import java.time.LocalDate

interface StatRepository {


    suspend fun findGlobalStat(): Result<StatistiqueGen>
    suspend fun findProvinceStat(idProvince: Long): Result<StatistiqueGen>
    suspend fun findEntiteStat(idEntite: Long): Result<StatistiqueGen>
    suspend fun findCommuneStat(idCommune: Long): Result<StatistiqueGen>

    suspend fun findCertificatsStat(debut: LocalDate, fin: LocalDate): Result<StatistiqueCertificats>

    suspend fun findLastRecord(): Result<List<DernierActe>>


}