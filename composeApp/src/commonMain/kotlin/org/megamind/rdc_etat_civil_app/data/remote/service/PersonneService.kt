package org.megamind.rdc_etat_civil_app.data.remote.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.PersonneResponse
import org.megamind.rdc_etat_civil_app.data.remote.paging.PaginatedResponse
import org.megamind.rdc_etat_civil_app.data.service.safeApiCall
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.utilis.Result

class PersonneService(private val httpClient: HttpClient) {

    /** GET /personnes/recherche-multicriteres : recherche par nom, postnom et sexe (personnes non cloisonnées). */
    suspend fun rechercher(
        nom: String?,
        postnom: String?,
        sexe: Sexe?,
        page: Int = 0,
        size: Int = 10
    ): Result<PaginatedResponse<PersonneResponse>> {
        return safeApiCall<PaginatedResponse<PersonneResponse>> {
            httpClient.get("personnes/recherche-multicriteres") {
                parameter("nom", nom)
                parameter("postnom", postnom)
                parameter("sexe", sexe?.name)
                parameter("page", page)
                parameter("size", size)
            }
        }
    }
}
