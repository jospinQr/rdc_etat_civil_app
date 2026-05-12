package org.megamind.rdc_etat_civil_app.data.remote.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import org.megamind.rdc_etat_civil_app.data.service.safeApiCall
import org.megamind.rdc_etat_civil_app.utilis.Result

class ExcelReportService(private val httpClient: HttpClient) {


    suspend fun generateNaissanceRegister(): Result<ByteArray> = safeApiCall<ByteArray> {
        httpClient.get("reporting/excel/naissances")
    }


    suspend fun generateMariageRegister(): Result<ByteArray> = safeApiCall<ByteArray> {
        httpClient.get("reporting/excel/mariages")
    }


    suspend fun generateDecesRegister(): Result<ByteArray> = safeApiCall<ByteArray> {
        httpClient.get("reporting/excel/deces")
    }

    suspend fun generateGlobalRegister(): Result<ByteArray> = safeApiCall<ByteArray> {
        httpClient.get("reporting/excel/general")
    }


}
