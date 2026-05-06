package org.megamind.rdc_etat_civil_app.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository
import org.megamind.rdc_etat_civil_app.domain.use_case.LoginField
import org.megamind.rdc_etat_civil_app.domain.use_case.LoginUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.LoginValidationException
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.commune.GetAllCommuneAndInsertLocallyUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.entite.GetAllEntiteAndInsertLocallyUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.province.GetAllProvincesAndInsertIntoLocal
import org.megamind.rdc_etat_civil_app.utilis.Result

class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val dataStoreRepository: DataStoreRepository,
    private val getAllProvinceAndInsertIntoLocalUSeCase: GetAllProvincesAndInsertIntoLocal,
    private val getAllEntiteAndInsertLocallyUseCase: GetAllEntiteAndInsertLocallyUseCase,
    private val getAllCommuneAndInsertLocallyUseCase: GetAllCommuneAndInsertLocallyUseCase
) :
    ViewModel() {

    private val _authUiState = MutableStateFlow(AuthUiState())
    val authUiState = _authUiState.asStateFlow()

    private val _autUiEvent = MutableSharedFlow<AuthUiEvent>()
    val authUiEvent = _autUiEvent.asSharedFlow()


    fun onNameChange(name: String) {
        _authUiState.update { it.copy(name = name, isNameError = false) }
    }

    fun onPasswordChange(password: String) {
        _authUiState.update { it.copy(password = password, isPasswordError = false) }
    }

    fun onPassWordVisibilityChange() {
        _authUiState.update { it.copy(isPassWordVisible = !it.isPassWordVisible) }

    }


    fun onLogin() {
        viewModelScope.launch {
            _authUiState.update { it.copy(isLoading = true) }
            when (val result = loginUseCase(_authUiState.value.name, _authUiState.value.password)) {
                is Result.Success -> {


                    dataStoreRepository.saveToken(result.data.key)
                    getAllProvinceAndInsertIntoLocalUSeCase()
                    getAllEntiteAndInsertLocallyUseCase()
                    getAllCommuneAndInsertLocallyUseCase()
                    _authUiState.update { it.copy(isLoading = false, name = "", password = "") }
                    _autUiEvent.emit(AuthUiEvent.NavigateToMain)

                }

                is Result.Error -> {
                    when (result.e) {
                        is LoginValidationException.FieldRequired -> {
                            val isNameError = result.e.field == LoginField.USERNAME
                            val isPasswordError = result.e.field == LoginField.PASSWORD
                            _authUiState.update {
                                it.copy(
                                    isLoading = false,
                                    isNameError = isNameError,
                                    isPasswordError = isPasswordError
                                )
                            }
                        }

                        is LoginValidationException.NameOrPasswordIncorrect -> {
                            _authUiState.update { it.copy(isLoading = false) }
                            _autUiEvent.emit(AuthUiEvent.DisplayErroMessage("Nom d'utilisateur ou mot de passe incorrect"))
                        }

                        else -> {
                            _authUiState.update { it.copy(isLoading = false) }
                            _autUiEvent.emit(
                                AuthUiEvent.DisplayErroMessage(
                                    result.e?.message ?: "Une erreur inconnue est survenue"
                                )
                            )
                        }
                    }
                }
            }
        }
    }


    fun onErrorDialogShown(message: String) {
        val safeMessage = message.ifBlank { "Une erreur est survenue" }
        _authUiState.update { it.copy(showErrorDialog = true, errorDialogMessage = safeMessage) }
    }

    fun onDialogDismiss() {
        _authUiState.update { it.copy(showErrorDialog = false, errorDialogMessage = "") }
    }

    fun clearUiState() {
        _authUiState.value = AuthUiState()
    }
}


data class AuthUiState(
    val name: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val isPassWordVisible: Boolean = false,

    val isNameError: Boolean = false,
    val isPasswordError: Boolean = false,
    val isNameOrPasswordIncorrect: Boolean = false,

    val showErrorDialog: Boolean = false,
    val errorDialogMessage: String = "",

    )

sealed class AuthUiEvent() {
    object NavigateToMain : AuthUiEvent()
    data class DisplayErroMessage(val message: String) : AuthUiEvent()

}
