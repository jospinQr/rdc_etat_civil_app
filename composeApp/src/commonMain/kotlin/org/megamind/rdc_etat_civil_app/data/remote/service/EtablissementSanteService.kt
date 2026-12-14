package org.megamind.rdc_etat_civil_app.data.remote.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import org.megamind.rdc_etat_civil_app.data.remote.dto.EtablissementSanteResponse
import org.megamind.rdc_etat_civil_app.data.service.safeApiCall
import org.megamind.rdc_etat_civil_app.utilis.Result

class EtablissementSanteService(private val httpClient: HttpClient) {
    suspend fun getById(id: Long): Result<EtablissementSanteResponse> {
        return safeApiCall<EtablissementSanteResponse> {
            httpClient.get("etablissements-sante/$id")
        }
    }

    suspend fun listerParCommune(communeId: Long): Result<List<EtablissementSanteResponse>> =
        safeApiCall<List<EtablissementSanteResponse>> {
            httpClient.get("etablissements-sante/commune/$communeId")
        }
}
