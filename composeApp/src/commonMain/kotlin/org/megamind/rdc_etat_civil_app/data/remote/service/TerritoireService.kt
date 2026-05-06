package org.megamind.rdc_etat_civil_app.data.remote.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import org.megamind.rdc_etat_civil_app.data.remote.dto.territoire.CommuneResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.territoire.EntiteResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.territoire.ProvinceResponse
import org.megamind.rdc_etat_civil_app.data.service.safeApiCall
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.utilis.Result

class TerritoireService(private val httpClient: HttpClient) {


    suspend fun getAllProvince(): Result<List<ProvinceResponse>> {

        return safeApiCall<List<ProvinceResponse>> {
            httpClient.get("territoire/province/all")
        }
    }


    suspend fun getAllEntite(): Result<List<EntiteResponse>> {

        return safeApiCall<List<EntiteResponse>> {
            httpClient.get("territoire/entite/all")
        }
    }


    suspend fun getAllCommune(): Result<List<CommuneResponse>> =
        safeApiCall<List<CommuneResponse>> {
            httpClient.get("territoire/commune/all")
        }


}