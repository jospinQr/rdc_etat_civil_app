package org.megamind.rdc_etat_civil_app.ui.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.province.GetProvinceByIdUseCase

class MainViewModel(
    private val getCurrentUserInfoUseCase: GetCurrentUserInfoUseCase,
    private val getProvinceByIdUseCase: GetProvinceByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminMainUiState())
    val uiState = _uiState.asStateFlow()

    init {
        getUserInfo()
    }

    private fun getUserInfo() {

        viewModelScope.launch {
            getCurrentUserInfoUseCase().collect { userInfo ->

                _uiState.update {
                    it.copy(
                        userName = userInfo.userName,
                        userRole = userInfo.userRole,
                        idProvince = userInfo.idProvince,
                        idEntite = userInfo.idEntite,
                        idCommune = userInfo.idCommune
                    )
                }
                print(userInfo)


                launch {
                    if (userInfo.idProvince != null) {
                        getProvinceByIdUseCase(id = userInfo.idProvince).collect { province ->
                            _uiState.update {
                                it.copy(provinceName = province.designation)
                            }
                        }
                    }
                }
            }
        }


    }
}




data class AdminMainUiState(
    val userName: String? = null,
    val userRole: Role? = null,
    val idProvince: Long? = null,
    val idEntite: Long? = null,
    val idCommune: Long? = null,
    val provinceName: String? = null
)
