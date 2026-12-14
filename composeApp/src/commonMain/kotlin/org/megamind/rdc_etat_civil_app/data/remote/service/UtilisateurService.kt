package org.megamind.rdc_etat_civil_app.data.remote.service

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.CreerUtilisateurRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.ModifierUtilisateurRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.ReinitialiserMotDePasseRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.UtilisateurResponse
import org.megamind.rdc_etat_civil_app.data.remote.paging.PaginatedResponse
import org.megamind.rdc_etat_civil_app.data.service.safeApiCall
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.utilis.Result

/** Gestion des comptes (routes `/utilisateurs`), réservée à l'ADMIN côté API. */
class UtilisateurService(private val httpClient: HttpClient) {

    suspend fun lister(
        role: Role?,
        actif: Boolean?,
        recherche: String?,
        page: Int,
        size: Int,
    ): Result<PaginatedResponse<UtilisateurResponse>> = safeApiCall {
        httpClient.get("utilisateurs") {
            parameter("role", role?.name)
            parameter("actif", actif)
            parameter("recherche", recherche)
            parameter("page", page)
            parameter("size", size)
        }
    }

    suspend fun creer(request: CreerUtilisateurRequest): Result<UtilisateurResponse> = safeApiCall {
        httpClient.post("utilisateurs") { setBody(request) }
    }

    suspend fun modifier(id: Long, request: ModifierUtilisateurRequest): Result<UtilisateurResponse> = safeApiCall {
        httpClient.put("utilisateurs/$id") { setBody(request) }
    }

    suspend fun reinitialiserMotDePasse(id: Long, request: ReinitialiserMotDePasseRequest): Result<UtilisateurResponse> =
        safeApiCall { httpClient.put("utilisateurs/$id/mot-de-passe") { setBody(request) } }

    suspend fun activer(id: Long): Result<UtilisateurResponse> = safeApiCall {
        httpClient.put("utilisateurs/$id/activer")
    }

    suspend fun desactiver(id: Long): Result<UtilisateurResponse> = safeApiCall {
        httpClient.put("utilisateurs/$id/desactiver")
    }
}
