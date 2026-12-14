package org.megamind.rdc_etat_civil_app.ui.screen.dashBoard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueCertificats
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueGen
import org.megamind.rdc_etat_civil_app.domain.model.utils.DernierActe
import org.megamind.rdc_etat_civil_app.domain.use_case.GetCurrentUserInfoUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.excel.GenerateDecesReportUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.excel.GenerateGlobalReportUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.excel.GenerateMariageReportUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.excel.GenerateNaissanceReportUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindCertificatsStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindCommuneStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindEntiteStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindGlobalStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.FindProvinceStatUseCase
import org.megamind.rdc_etat_civil_app.domain.use_case.stat.GetLastRecordsUseCase
import org.megamind.rdc_etat_civil_app.utilis.Result
import org.megamind.rdc_etat_civil_app.utilis.openFile
import java.time.LocalDate

class DashBoardViewModel(
    private val findGlobalStatUseCase: FindGlobalStatUseCase,
    private val findProvinceStatUseCase: FindProvinceStatUseCase,
    private val findEntiteStatUseCase: FindEntiteStatUseCase,
    private val findCommuneStatUseCase: FindCommuneStatUseCase,
    private val getCurrentUserInfoUseCase: GetCurrentUserInfoUseCase,
    private val getLastRecordsUseCase: GetLastRecordsUseCase,
    private val generateNaissanceReportUseCase: GenerateNaissanceReportUseCase,
    private val generateMariageReportUseCase: GenerateMariageReportUseCase,
    private val generateDecesReportUseCase: GenerateDecesReportUseCase,
    private val generateGlobalReportUseCase: GenerateGlobalReportUseCase,
    private val findCertificatsStatUseCase: FindCertificatsStatUseCase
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

                if (userInfo.userRole == Role.ETABLISSEMENT) {
                    loadStatsCertificats()
                    return@collect
                }
                loadLastRecord()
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
        role: Role?, idProvince: Long?, idEntite: Long?, idCommune: Long?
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

    private fun loadLastRecord() {

        _uiState.update { it.copy(isLastREcordLoading = true) }
        println("Commnecement")
        viewModelScope.launch {
            when (val result = getLastRecordsUseCase()) {
                is Result.Error -> _uiState.update {

                    it.copy(
                        lastRecError = result.e?.message, isLastREcordLoading = false
                    )
                }

                is Result.Success -> _uiState.update {

                    it.copy(
                        lastRecError = null, lastRecords = result.data, isLastREcordLoading = false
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
        if (periodeFilter == _uiState.value.selectedPeriod) return
        _uiState.update {
            it.copy(selectedPeriod = periodeFilter)
        }
        // Seul le tableau de bord de l'établissement applique la période pour l'instant
        if (_uiState.value.userRole == Role.ETABLISSEMENT) {
            viewModelScope.launch { loadStatsCertificats() }
        }
    }

    fun actualiserCertificats() {
        viewModelScope.launch { loadStatsCertificats() }
    }

    /** Établissement de santé : ses propres certificats (cloisonnement appliqué par l'API). */
    private suspend fun loadStatsCertificats() {
        val (debut, fin) = _uiState.value.selectedPeriod.intervalle(LocalDate.now())
        _uiState.update { it.copy(isCertificatsLoading = true, certificatsErreur = null) }
        when (val result = findCertificatsStatUseCase(debut, fin)) {
            is Result.Success -> _uiState.update {
                it.copy(isCertificatsLoading = false, statsCertificats = result.data)
            }

            is Result.Error -> _uiState.update {
                it.copy(
                    isCertificatsLoading = false,
                    certificatsErreur = result.e?.message ?: "Erreur lors du chargement des statistiques."
                )
            }
        }
    }

    fun onReportClick(reportId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    downloadingReportId = reportId,
                    reportError = null
                )
            }

            val result = when (reportId) {
                "1" -> generateNaissanceReportUseCase()
                "2" -> generateMariageReportUseCase()
                "3" -> generateDecesReportUseCase()
                "4" -> generateGlobalReportUseCase()
                else -> {
                    _uiState.update {
                        it.copy(
                            downloadingReportId = null,
                            reportError = "Rapport non pris en charge."
                        )
                    }
                    return@launch
                }
            }

            when (result) {
                is Result.Success -> {
                    val fileName = when (reportId) {
                        "1" -> "registre_naissances.xlsx"
                        "2" -> "registre_mariages.xlsx"
                        "3" -> "registre_deces.xlsx"
                        "4" -> "registre_global.xlsx"
                        else -> "rapport.xlsx"
                    }
                    when (
                        val openResult = openFile(
                            fileName = fileName,
                            bytes = result.data,
                            mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                        )
                    ) {
                        is Result.Success -> _uiState.update {
                            it.copy(
                                downloadingReportId = null,
                                reportError = null
                            )
                        }

                        is Result.Error -> _uiState.update {
                            it.copy(
                                downloadingReportId = null,
                                reportError = openResult.e?.message
                                    ?: "Fichier telecharge, mais impossible de l'ouvrir."
                            )
                        }
                    }
                }

                is Result.Error -> _uiState.update {
                    it.copy(
                        downloadingReportId = null,
                        reportError = result.e?.message ?: "Erreur pendant le téléchargement du rapport."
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
    val femmeDeces: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedPeriod: PeriodFilter = PeriodFilter.ANNEE,
    val isLastREcordLoading: Boolean = false,
    val lastRecords: List<DernierActe> = emptyList(),
    val lastRecError: String? = null,
    val downloadingReportId: String? = null,
    val reportError: String? = null,
    /** Tableau de bord de l'établissement de santé. */
    val statsCertificats: StatistiqueCertificats? = null,
    val isCertificatsLoading: Boolean = false,
    val certificatsErreur: String? = null,
)

/** Intervalle couvert par le filtre : 7 derniers jours, mois en cours ou année en cours. */
fun PeriodFilter.intervalle(aujourdhui: LocalDate): Pair<LocalDate, LocalDate> = when (this) {
    PeriodFilter.SEMAINE -> aujourdhui.minusDays(6) to aujourdhui
    PeriodFilter.MOIS -> aujourdhui.withDayOfMonth(1) to aujourdhui.withDayOfMonth(aujourdhui.lengthOfMonth())
    PeriodFilter.ANNEE -> aujourdhui.withDayOfYear(1) to aujourdhui.withDayOfYear(aujourdhui.lengthOfYear())
}
