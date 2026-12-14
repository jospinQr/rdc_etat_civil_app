package org.megamind.rdc_etat_civil_app.data.repositoryImp

import org.megamind.rdc_etat_civil_app.data.remote.dto.stat.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.service.StatService
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueCertificats
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueGen
import org.megamind.rdc_etat_civil_app.domain.model.utils.DernierActe
import org.megamind.rdc_etat_civil_app.domain.repository.StatRepository
import org.megamind.rdc_etat_civil_app.utilis.Result
import java.time.LocalDate

class StatRespositoryImp(private val service: StatService) : StatRepository {


    override suspend fun findGlobalStat(): Result<StatistiqueGen> {
        return when (val result = service.findGlobalStat()) {
            is Result.Success -> Result.Success(result.data.toDomain())
            is Result.Error -> Result.Error(result.e)
        }
    }


    override suspend fun findProvinceStat(idProvince: Long): Result<StatistiqueGen> {

        return when (val result = service.findProvinceStat(idProvince)) {
            is Result.Success -> Result.Success(result.data.toDomain())
            is Result.Error -> {
                Result.Error(result.e)
            }
        }
    }

    override suspend fun findEntiteStat(idEntite: Long): Result<StatistiqueGen> {
        return when (val result = service.findEntiteStat(idEntite)) {
            is Result.Success -> Result.Success(result.data.toDomain())
            is Result.Error -> {
                Result.Error(result.e)
            }
        }
    }

    override suspend fun findCommuneStat(idCommune: Long): Result<StatistiqueGen> {
        return when (val result = service.findCommuneStat(idCommune)) {
            is Result.Success -> Result.Success(result.data.toDomain())
            is Result.Error -> {
                Result.Error(result.e)
            }
        }
    }

    override suspend fun findCertificatsStat(debut: LocalDate, fin: LocalDate): Result<StatistiqueCertificats> =
        when (val result = service.findCertificatsStat(debut, fin)) {
            is Result.Success -> Result.Success(result.data.toDomain())
            is Result.Error -> Result.Error(result.e)
        }

    override suspend fun findLastRecord(): Result<List<DernierActe>> {
        return when (val result = service.getLastRecords()) {
            is Result.Success -> Result.Success(result.data.map { it.toDomain() })
            is Result.Error -> Result.Error(result.e)
        }


    }


}
