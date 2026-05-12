package org.megamind.rdc_etat_civil_app.domain.use_case

import org.megamind.rdc_etat_civil_app.domain.model.utils.Token
import org.megamind.rdc_etat_civil_app.domain.repository.AuthRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class LoginUseCase(private val authRepository: AuthRepository) {


    suspend operator fun invoke(username: String, password: String): Result<Token> {

        if (username.isBlank()) {
            return Result.Error(LoginValidationException.FieldRequired(LoginField.USERNAME))

        }

        if (password.isBlank()) {
            return Result.Error(LoginValidationException.FieldRequired(LoginField.PASSWORD))
        }

        return authRepository.login(username, password)
    }

}

enum class LoginField { USERNAME, PASSWORD }

sealed class LoginValidationException(message: String) : IllegalArgumentException(message) {
    class FieldRequired(val field: LoginField) :
        LoginValidationException("FIELD_REQUIRED:${'$'}field")

    data object NameOrPasswordIncorrect : LoginValidationException("NAME_OR_PASSWORD_INCORRECT")

}

