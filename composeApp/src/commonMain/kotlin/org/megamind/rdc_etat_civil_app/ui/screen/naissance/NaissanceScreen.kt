package org.megamind.rdc_etat_civil_app.ui.screen.naissance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import androidx.window.core.layout.WindowSizeClass
import org.koin.compose.viewmodel.koinViewModel
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.ui.component.AppDatePickerField
import org.megamind.rdc_etat_civil_app.ui.component.AppFormTextField
import org.megamind.rdc_etat_civil_app.ui.component.AppTimePickerField
import org.megamind.rdc_etat_civil_app.ui.component.FormSectionTitle
import org.megamind.rdc_etat_civil_app.ui.component.SexeRadioSelector
import org.megamind.rdc_etat_civil_app.ui.component.SingleField
import org.megamind.rdc_etat_civil_app.ui.component.TwoColumnFields


@Composable
fun NaissanceScreen(
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    viewModel: NaissanceViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val certificats = viewModel.certificats.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is NaissanceUiEvent.Success -> {
                    snackbarHostState.showSnackbar(event.message)
                    certificats.refresh()
                }

                is NaissanceUiEvent.Error -> snackbarHostState.showSnackbar(event.message)
                is NaissanceUiEvent.NavigateToDetail -> Unit
            }
        }
    }

    NaissanceScreenContent(
        uiState = uiState,
        certificats = certificats,
        snackbarHostState = snackbarHostState,
        showCreateFab = uiState.canCreateCertificat,
        onDownloadPdf = viewModel::onDownloadPdf,
        onDeleteCertificat = viewModel::showDeleteDialog,
        onUpdateCertificat = { /* TODO: Navigate to edit */ },
        onCreateCertificat = viewModel::showCreateDialog
    )


}

@Composable
fun NaissanceScreenContent(
    uiState: NaissanceUiState,
    certificats: LazyPagingItems<CertificatNaissance>,
    snackbarHostState: SnackbarHostState,
    showCreateFab: Boolean,
    onDownloadPdf: (Long) -> Unit,
    onDeleteCertificat: (Long) -> Unit,
    onUpdateCertificat: (Long) -> Unit,
    onCreateCertificat: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (showCreateFab) {
                FloatingActionButton(onClick = onCreateCertificat) {
                    Icon(Icons.Default.Add, contentDescription = "Ajouter une naissance")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            if (uiState.isLoading && certificats.itemCount == 0) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                   Text("Naissance")
                }
            }
        }
    }
}
