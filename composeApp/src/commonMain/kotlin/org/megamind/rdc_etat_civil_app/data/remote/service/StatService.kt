package org.megamind.rdc_etat_civil_app.data.remote.service


import io.ktor.client.HttpClient
import io.ktor.client.request.*
import org.megamind.rdc_etat_civil_app.data.remote.dto.stat.DashboardDernierActeDto
import org.megamind.rdc_etat_civil_app.data.remote.dto.stat.StatistiqueCertificatsDto
import org.megamind.rdc_etat_civil_app.data.remote.dto.stat.StatistiqueResponseDto
import org.megamind.rdc_etat_civil_app.data.service.safeApiCall
import org.megamind.rdc_etat_civil_app.utilis.Result
import java.time.LocalDate


class StatService(private val httpClient: HttpClient) {


    suspend fun findGlobalStat(): Result<StatistiqueResponseDto> {


        return safeApiCall<StatistiqueResponseDto> {
            httpClient.get("statistiques")
        }
    }

    suspend fun findProvinceStat(idProvince: Long): Result<StatistiqueResponseDto> {
        return safeApiCall<StatistiqueResponseDto> {
            httpClient.get("statistiques?provinceId=$idProvince&grouperPar=ENTITE")
        }

    }


    suspend fun findEntiteStat(idEntite: Long): Result<StatistiqueResponseDto> {
        return safeApiCall<StatistiqueResponseDto> {
            httpClient.get("statistiques?entiteId=$idEntite&grouperPar=COMMUNE")
        }

    }

    suspend fun findCommuneStat(idCommune: Long): Result<StatistiqueResponseDto> {
        return safeApiCall<StatistiqueResponseDto> {
            httpClient.get("statistiques?communeId=$idCommune")
        }

    }


    /** Certificats de naissance du périmètre de l'utilisateur (établissement : les siens). */
    suspend fun findCertificatsStat(debut: LocalDate, fin: LocalDate): Result<StatistiqueCertificatsDto> =
        safeApiCall<StatistiqueCertificatsDto> {
            httpClient.get("statistiques/certificats") {
                parameter("dateDebut", debut.toString())
                parameter("dateFin", fin.toString())
                parameter("limit", 10)
            }
        }

    suspend fun getLastRecords(): Result<List<DashboardDernierActeDto>> =
        safeApiCall<List<DashboardDernierActeDto>> {
            httpClient.get("statistiques/dashboard/derniers-actes?limit=10")
        }
}
