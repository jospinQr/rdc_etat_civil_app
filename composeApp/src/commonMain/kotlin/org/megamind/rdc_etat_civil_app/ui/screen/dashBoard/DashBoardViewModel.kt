package org.megamind.rdc_etat_civil_app.ui.screen.dashBoard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindCommuneStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindEntiteStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindGlobalStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindProvinceStatUseCase

class DashBoardViewModel(
    private val findGlobalStatUseCase: FindGlobalStatUseCase,
    private val findProvinceStatUseCase: FindProvinceStatUseCase,
    private val findEntiteStatUseCase: FindEntiteStatUseCase,
    private val findCommuneStatUseCase: FindCommuneStatUseCase,
    private val getCurrentUserInfoUseCase: GetCurrentUserInfoUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashBoardUisState())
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
            }
        }
    }
}

data class DashBoardUisState(
    val userName: String? = null,
    val userRole: Role? = null,
    val idProvince: Long? = null,
    val idEntite: Long? = null,
    val idCommune: Long? = null,
    val totalNaissance: Int = 0,
    val totalMariage: Int = 0,
    val totalDeces: Int = 0,
    val hommeNaissance: Int = 0,
    val femmeNaissance: Int = 0,
    val hommeDeces: Int = 0,
    val femmeDeces: Int = 0
)

sealed class DashBoardUiEvent {
    data class ShowError(val message: String) : DashBoardUiEvent()
}
