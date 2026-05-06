package org.megamind.rdc_etat_civil_app.ui.screen.dashBoard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueGen
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindCommuneStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindEntiteStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindGlobalStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindProvinceStatUseCase
import org.megamind.rdc_etat_civil_app.utilis.Result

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

                loadStatsByRole(
                    role = userInfo.userRole,
                    idProvince = userInfo.idProvince,
                    idEntite = userInfo.idEntite,
                    idCommune = userInfo.idCommune
                )
            }
        }
    }

    private suspend fun loadStatsByRole(
        role: Role?,
        idProvince: Long?,
        idEntite: Long?,
        idCommune: Long?
    ) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        val result = when (role) {
            Role.CD -> idProvince?.let { findProvinceStatUseCase(it) } ?: findGlobalStatUseCase()
            Role.CB -> idEntite?.let { findEntiteStatUseCase(it) } ?: findGlobalStatUseCase()
            Role.OEC -> idCommune?.let { findCommuneStatUseCase(it) } ?: findGlobalStatUseCase()
            else -> findGlobalStatUseCase()
        }

        when (result) {
            is Result.Success -> {
                updateStats(result.data)
                _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                println("${role}  ${idCommune} ${idProvince} ${idEntite} ")
            }

            is Result.Error -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.e?.message
                            ?: "Erreur lors du chargement des statistiques."
                    )
                }
            }
        }


    }

    private fun updateStats(statistiqueGen: StatistiqueGen) {
        val stats = statistiqueGen.statsGlobales
        _uiState.update {
            it.copy(
                totalNaissance = stats.nombreTotalNaissance.toInt(),
                totalMariage = stats.nombreTotalMariage.toInt(),
                totalDeces = stats.nombreTotalDeces.toInt(),
                hommeNaissance = stats.naissancesGarcons.toInt(),
                femmeNaissance = stats.naissancesFilles.toInt(),
                hommeDeces = stats.decesHommes.toInt(),
                femmeDeces = stats.decesFemmes.toInt()
            )
        }
    }

    fun onSelectedPeriodChange(periodeFilter: PeriodFilter) {

        _uiState.update {
            it.copy(selectedPeriod = periodeFilter)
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
    val femmeDeces: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedPeriod: PeriodFilter = PeriodFilter.ANNEE
)
