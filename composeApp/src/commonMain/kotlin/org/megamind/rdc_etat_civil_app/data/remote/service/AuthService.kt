package org.megamind.rdc_etat_civil_app.data.remote.service

import io.ktor.client.*
import io.ktor.client.request.*
import org.megamind.rdc_etat_civil_app.data.service.dto.AuthResponse
import org.megamind.rdc_etat_civil_app.data.service.dto.LoginRequest
import org.megamind.rdc_etat_civil_app.data.service.dto.RegisterRequest
import org.megamind.rdc_etat_civil_app.data.service.safeApiCall
import org.megamind.rdc_etat_civil_app.utilis.Result

class AuthService(private val httpClient: HttpClient) {


    suspend fun login(loginRequest: LoginRequest): Result<AuthResponse> {
        return safeApiCall<AuthResponse> {
            httpClient.post("auth/login") {
                setBody(loginRequest)
            }
        }

    }


    suspend fun register(signupRequest: RegisterRequest): Result<AuthResponse> {
        return safeApiCall<AuthResponse> {
            httpClient.post("auth/register") {
                setBody(signupRequest)
            }
        }
    }




}
