# Implementation Plan - NaissanceViewModel (State & Event)

The goal is to implement the `NaissanceViewModel` in `ui/screen/naissance` using the project's established MVI-like pattern with `StateFlow` for state and `SharedFlow` for one-time events.

## Proposed Changes

### [Component] UI Layer - Naissance Feature

#### [NEW] [NaissanceViewModel.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/ui/screen/naissance/NaissanceViewModel.kt)
Create the ViewModel, `NaissanceUiState`, and `NaissanceUiEvent`.

- **State Management**:
    - `NaissanceUiState`: Data class containing all UI state (loading, error, search filters, paging flow).
    - `_uiState: MutableStateFlow<NaissanceUiState>`
    - `uiState: StateFlow<NaissanceUiState>`
- **Event Management**:
    - `NaissanceUiEvent`: Sealed class for one-time events (navigation, toast messages, PDF handling).
    - `_uiEvent: MutableSharedFlow<NaissanceUiEvent>`
    - `uiEvent: SharedFlow<NaissanceUiEvent>`
- **Logic**:
    - `loadCertificats()`: Initialize the Paging flow.
    - `onSearchQueryChange()` / `executeSearch()`: Update search criteria and refresh Paging flow.
    - `createCertificat()`, `updateCertificat()`, `deleteCertificat()`: CRUD operations using UseCases.
    - `downloadPdf()`: Handle PDF download and use `openFile`.

### [Component] Dependency Injection - Koin

#### [MODIFY] [mainModule.kt](file:///C:/Users/jospin/IdeaProjects/Rdc_etat_civil_app/composeApp/src/commonMain/kotlin/org/megamind/rdc_etat_civil_app/di/mainModule.kt)
Register `NaissanceViewModel` in the `viewModel` section of the Koin module.

## Verification Plan

### Automated Tests
- Run `gradle_build` to verify compilation.

### Manual Verification
- Ensure the ViewModel correctly handles the Paging flow with `cachedIn(viewModelScope)`.
- Verify that events are emitted correctly for one-time UI feedback.
