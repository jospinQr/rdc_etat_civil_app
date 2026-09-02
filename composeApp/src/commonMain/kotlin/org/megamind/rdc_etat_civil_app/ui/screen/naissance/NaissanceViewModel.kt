package org.megamind.rdc_etat_civil_app.ui.screen.naissance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.use_case.certificat.*
import org.megamind.rdc_etat_civil_app.utilis.Result
import org.megamind.rdc_etat_civil_app.utilis.openFile

class NaissanceViewModel(
    private val createCertificatUseCase: CreateCertificatUseCase,
    private val getCertificatsPagingUseCase: GetCertificatsPagingUseCase,
    private val searchCertificatsPagingUseCase: SearchCertificatsPagingUseCase,
    private val getCertificatByIdUseCase: GetCertificatByIdUseCase,
    private val updateCertificatUseCase: UpdateCertificatUseCase,
    private val deleteCertificatUseCase: DeleteCertificatUseCase,
    private val downloadCertificatPdfUseCase: DownloadCertificatPdfUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(NaissanceUiState())
    val uiState = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<NaissanceUiEvent>()
    val uiEvent = _uiEvent.asSharedFlow()

    // Criteria for search that triggers the flow refresh
    private val searchTrigger = MutableStateFlow(SearchCriteria())

    @OptIn(ExperimentalCoroutinesApi::class)
    val certificats: Flow<PagingData<CertificatNaissance>> = searchTrigger
        .flatMapLatest { criteria ->
            if (criteria.isEmpty()) {
                getCertificatsPagingUseCase()
            } else {
                searchCertificatsPagingUseCase(
                    etablissementId = criteria.etablissementId,
                    dateDebut = criteria.dateDebut,
                    dateFin = criteria.dateFin,
                    naissanceDomicile = criteria.naissanceDomicile
                )
            }
        }
        .cachedIn(viewModelScope)

    fun onCreateCertificat(certificat: CertificatNaissance, isComplet: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = createCertificatUseCase(certificat, isComplet)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Success("Certificat créé avec succès"))
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors de la création"))
                }
            }
        }
    }

    fun onUpdateCertificat(id: Long, certificat: CertificatNaissance) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = updateCertificatUseCase(id, certificat)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Success("Certificat mis à jour avec succès"))
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors de la mise à jour"))
                }
            }
        }
    }

    fun onDeleteCertificat(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = deleteCertificatUseCase(id)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, isDeleteDialogVisible = false, selectedCertificatId = null) }
                    _uiEvent.emit(NaissanceUiEvent.Success("Certificat supprimé avec succès"))
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors de la suppression"))
                }
            }
        }
    }

    fun loadCertificat(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val result = getCertificatByIdUseCase(id)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false, selectedCertificat = result.data) }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors du chargement du certificat"))
                }
            }
        }
    }

    fun showDeleteDialog(id: Long) {
        _uiState.update { it.copy(isDeleteDialogVisible = true, selectedCertificatId = id) }
    }

    fun hideDeleteDialog() {
        _uiState.update { it.copy(isDeleteDialogVisible = false, selectedCertificatId = null) }
    }

    fun onNavigateToDetail(id: Long) {
        viewModelScope.launch {
            _uiEvent.emit(NaissanceUiEvent.NavigateToDetail(id))
        }
    }

    fun onDownloadPdf(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPdf = true) }
            when (val result = downloadCertificatPdfUseCase(id)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoadingPdf = false) }
                    val openResult = openFile(
                        fileName = "certificat_naissance_$id.pdf",
                        bytes = result.data,
                        mimeType = "application/pdf"
                    )
                    if (openResult is Result.Error) {
                        _uiEvent.emit(NaissanceUiEvent.Error(openResult.e?.message ?: "Erreur lors de l'ouverture du PDF"))
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoadingPdf = false) }
                    _uiEvent.emit(NaissanceUiEvent.Error(result.e?.message ?: "Erreur lors du téléchargement du PDF"))
                }
            }
        }
    }

    fun updateSearchCriteria(
        etablissementId: Long? = null,
        dateDebut: String? = null,
        dateFin: String? = null,
        naissanceDomicile: Boolean? = null
    ) {
        searchTrigger.update {
            it.copy(
                etablissementId = etablissementId,
                dateDebut = dateDebut,
                dateFin = dateFin,
                naissanceDomicile = naissanceDomicile
            )
        }
    }

    fun clearSearch() {
        searchTrigger.value = SearchCriteria()
    }
}

data class NaissanceUiState(
    val isLoading: Boolean = false,
    val isLoadingPdf: Boolean = false,
    val error: String? = null,
    val selectedCertificat: CertificatNaissance? = null,
    val selectedCertificatId: Long? = null,
    val isDeleteDialogVisible: Boolean = false
)

sealed class NaissanceUiEvent {
    data class Success(val message: String) : NaissanceUiEvent()
    data class Error(val message: String) : NaissanceUiEvent()
    data class NavigateToDetail(val id: Long) : NaissanceUiEvent()
}

data class SearchCriteria(
    val etablissementId: Long? = null,
    val dateDebut: String? = null,
    val dateFin: String? = null,
    val naissanceDomicile: Boolean? = null
) {
    fun isEmpty(): Boolean = etablissementId == null && dateDebut == null && 
                             dateFin == null && naissanceDomicile == null
}
