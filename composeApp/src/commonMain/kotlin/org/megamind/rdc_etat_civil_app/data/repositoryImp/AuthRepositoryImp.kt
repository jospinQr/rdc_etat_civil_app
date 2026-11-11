package org.megamind.rdc_etat_civil_app.data.repositoryImp

import org.megamind.rdc_etat_civil_app.data.remote.service.AuthService
import org.megamind.rdc_etat_civil_app.data.service.dto.LoginRequest
import org.megamind.rdc_etat_civil_app.data.service.dto.RegisterRequest
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.Token
import org.megamind.rdc_etat_civil_app.domain.repository.AuthRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class AuthRepositoryImp(private val authService: AuthService) : AuthRepository {
    override suspend fun login(
        userName: String,
        passWord: String
    ): Result<Token> {
        return when (val result = authService.login(LoginRequest(userName, passWord))) {

            is Result.Success -> {
                val token = result.data.token.trim()
                if (token.isBlank()) {
                    Result.Error(IllegalStateException("Token vide renvoye par l'API a la connexion"))
                } else {
                    Result.Success(Token(token))
                }

            }

            is Result.Error -> {
                Result.Error(result.e ?: Exception("Erreur inconnue"))
            }
        }
    }

    override suspend fun register(
        username: String,
        password: String,
        role: Role,
        provinceId: Long?,
        entiteId: Long?,
        communeId: Long?,
        etablissementSanteId: Long?
    ): Result<Token> {


        return when (val result =
            authService.register(
                RegisterRequest(
                    username = username,
                    password = password,
                    role = role,
                    provinceId = provinceId,
                    entiteId = entiteId,
                    communeId = communeId,
                    etablissementSanteId = etablissementSanteId
                )
            )) {
            is Result.Success -> {
                val token = result.data.token.trim()
                if (token.isBlank()) {
                    Result.Error(IllegalStateException("Token vide renvoye par l'API a l'inscription"))
                } else {
                    Result.Success(Token(token))
                }
            }

            is Result.Error -> {
                Result.Error(result.e ?: Exception("Erreur inconnue"))
            }

        }


    }


}


