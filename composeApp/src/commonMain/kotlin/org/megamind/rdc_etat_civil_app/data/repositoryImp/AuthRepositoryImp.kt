package org.megamind.rdc_etat_civil_app.data.repositoryImp

import org.megamind.rdc_etat_civil_app.data.remote.service.AuthService
import org.megamind.rdc_etat_civil_app.data.service.dto.LoginRequest
import org.megamind.rdc_etat_civil_app.data.service.dto.RegisterRequest
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.Token
import org.megamind.rdc_etat_civil_app.domain.repository.AuthRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class AuthRepositoryImp(private val authService: AuthService) : AuthRepository {
    override suspend fun login(
        userName: String,
        passWord: String
    ): Result<Token> {
        return when (val result = authService.login(LoginRequest(userName, passWord))) {

            is Result.Success -> {
                Result.Success(Token(result.data.token))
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
        communeId: Long?
    ): Result<Token> {


        return when (val result =
            authService.register(RegisterRequest(username, password, role, provinceId, entiteId))) {
            is Result.Success -> {
                Result.Success(Token(result.data.token))
            }

            is Result.Error -> {
                Result.Error(result.e ?: Exception("Erreur inconnue"))
            }

        }


    }


}


