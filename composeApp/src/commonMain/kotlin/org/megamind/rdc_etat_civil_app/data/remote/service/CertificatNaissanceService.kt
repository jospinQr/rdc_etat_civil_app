package org.megamind.rdc_etat_civil_app.data.remote.service

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import org.megamind.rdc_etat_civil_app.data.remote.paging.PaginatedResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.certificat.CertificatNaissanceCompletRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.certificat.CertificatNaissanceRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.certificat.CertificatNaissanceResponse
import org.megamind.rdc_etat_civil_app.data.service.safeApiCall
import org.megamind.rdc_etat_civil_app.utilis.Result

class CertificatNaissanceService(private val httpClient: HttpClient) {

    suspend fun createCertificatNaissance(certificatNaissanceRequest: CertificatNaissanceCompletRequest): Result<CertificatNaissanceResponse> {
        return safeApiCall<CertificatNaissanceResponse> {
            httpClient.post("certificats-naissance/complet") {
                setBody(certificatNaissanceRequest)
            }
        }
    }

    suspend fun createSimple(request: CertificatNaissanceRequest): Result<CertificatNaissanceResponse> {
        return safeApiCall<CertificatNaissanceResponse> {
            httpClient.post("certificats-naissance") {
                setBody(request)
            }
        }
    }

    suspend fun update(id: Long, request: CertificatNaissanceRequest): Result<CertificatNaissanceResponse> {
        return safeApiCall<CertificatNaissanceResponse> {
            httpClient.put("certificats-naissance/$id") {
                setBody(request)
            }
        }
    }

    suspend fun delete(id: Long): Result<Unit> {
        return safeApiCall<Unit> {
            httpClient.delete("certificats-naissance/$id")
        }
    }

    suspend fun getById(id: Long): Result<CertificatNaissanceResponse> {
        return safeApiCall<CertificatNaissanceResponse> {
            httpClient.get("certificats-naissance/$id")
        }
    }

    suspend fun getbyChildId(id: Long): Result<CertificatNaissanceResponse> {
        return safeApiCall<CertificatNaissanceResponse> {
            httpClient.get("certificats-naissance/enfant/$id")
        }
    }

    suspend fun getAll(page: Int = 0, size: Int = 20): Result<PaginatedResponse<CertificatNaissanceResponse>> {
        return safeApiCall<PaginatedResponse<CertificatNaissanceResponse>> {
            httpClient.get("certificats-naissance") {
                parameter("page", page)
                parameter("size", size)
                parameter("sort", "id,desc")
            }
        }
    }

    suspend fun search(
        etablissementId: Long? = null,
        dateDebut: String? = null,
        dateFin: String? = null,
        naissanceDomicile: Boolean? = null,
        page: Int = 0,
        size: Int = 10
    ): Result<PaginatedResponse<CertificatNaissanceResponse>> {
        return safeApiCall<PaginatedResponse<CertificatNaissanceResponse>> {
            httpClient.get("certificats-naissance/recherche") {
                parameter("etablissementId", etablissementId)
                parameter("dateDebut", dateDebut)
                parameter("dateFin", dateFin)
                parameter("naissanceDomicile", naissanceDomicile)
                parameter("page", page)
                parameter("size", size)
                parameter("sort", "id,desc")
            }
        }
    }

    suspend fun downloadPdf(id: Long): Result<ByteArray> {
        return safeApiCall<ByteArray> {
            httpClient.get("certificats-naissance/$id/pdf")
        }
    }
}

