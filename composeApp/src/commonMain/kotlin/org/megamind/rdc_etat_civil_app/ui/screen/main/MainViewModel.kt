package org.megamind.rdc_etat_civil_app.ui.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.repository.DataStoreRepository
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.commune.GetCommuneByIdFormLocal
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.entite.GetEntiteByIdFromLocal
import org.megamind.rdc_etat_civil_app.domain.use_case.territoire.province.GetProvinceByIdUseCase

class MainViewModel(
    private val getCurrentUserInfoUseCase: GetCurrentUserInfoUseCase,
    private val getProvinceByIdUseCase: GetProvinceByIdUseCase,
    private val getEntiteByIdFromLocal: GetEntiteByIdFromLocal,
    private val getCommuneByIdFormLocal: GetCommuneByIdFormLocal,
    private val dataStoreRepository: DataStoreRepository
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
                        idCommune = userInfo.idCommune,
                        territoryBadge = computeTerritoryBadge(
                            role = userInfo.userRole,
                            provinceId = userInfo.idProvince,
                            entiteId = userInfo.idEntite,
                            communeId = userInfo.idCommune
                        )
                    )
                }




                launch {
                    when (userInfo.userRole) {
                        Role.CD -> userInfo.idProvince?.let { provinceId ->

                            getProvinceByIdUseCase(id = provinceId).collect { province ->


                                _uiState.update {
                                    it.copy(
                                        territoryBadge = province?.designation?.let { name ->
                                            "Province: $provinceId $name"
                                        } ?: "Province: $provinceId"
                                    )
                                }
                            }
                        }

                        Role.CB -> userInfo.idEntite?.let { entiteId ->


                            getEntiteByIdFromLocal(id = entiteId).collect { entite ->
                                println("Entite id = $entiteId   prov = $")
                                _uiState.update {
                                    it.copy(
                                        territoryBadge = entite?.designation?.let { name ->
                                            "Entite: $entiteId $name"
                                        } ?: "Entite: $entiteId"
                                    )
                                }
                            }
                        }

                        Role.OEC -> userInfo.idCommune?.let { communeId ->
                            getCommuneByIdFormLocal(id = communeId).collect { commune ->
                                _uiState.update {
                                    it.copy(
                                        territoryBadge = commune?.designation?.let { name ->
                                            "Commune: $communeId $name"
                                        } ?: "Commune: $communeId"
                                    )
                                }
                            }
                        }

                        else -> _uiState.update { it.copy(territoryBadge = null) }
                    }
                }
            }
        }


    }

    fun clearToken() = viewModelScope.launch {
        dataStoreRepository.clearToken()
    }

}

private fun computeTerritoryBadge(
    role: Role?,
    provinceId: Long?,
    entiteId: Long?,
    communeId: Long?
): String? {
    return when (role) {
        Role.CD -> provinceId?.let { "Province: $it" }
        Role.CB -> entiteId?.let { "Entite: $it" }
        Role.OEC -> communeId?.let { "Commune: $it" }
        else -> null
    }
}


data class AdminMainUiState(
    val userName: String? = null,
    val userRole: Role? = null,
    val idProvince: Long? = null,
    val idEntite: Long? = null,
    val idCommune: Long? = null,

    val territoryBadge: String? = null
)
