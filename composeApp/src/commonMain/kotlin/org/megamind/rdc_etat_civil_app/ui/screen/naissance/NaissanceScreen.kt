package org.megamind.rdc_etat_civil_app.ui.screen.naissance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import androidx.window.core.layout.WindowSizeClass
import org.koin.compose.viewmodel.koinViewModel
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance

@Composable
fun NaissanceScreen(
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    viewModel: NaissanceViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val certificats = viewModel.certificats.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is NaissanceUiEvent.Success -> {
                    // TODO: Show Snackbar
                }
                is NaissanceUiEvent.Error -> {
                    // TODO: Show Error Snackbar
                }
                is NaissanceUiEvent.NavigateToDetail -> {
                    // TODO: Navigation
                }
            }
        }
    }

    NaissanceScreenContent(
        uiState = uiState,
        certificats = certificats,
        onDownloadPdf = viewModel::onDownloadPdf,
        onDeleteCertificat = viewModel::showDeleteDialog,
        onUpdateCertificat = { /* TODO: Navigate to edit */ },
        onCreateCertificat = { /* TODO: Navigate to create */ }
    )

    if (uiState.isDeleteDialogVisible) {
        AlertDialog(
            onDismissRequest = viewModel::hideDeleteDialog,
            title = { Text("Supprimer le certificat") },
            text = { Text("Êtes-vous sûr de vouloir supprimer ce certificat de naissance ? Cette action est irréversible.") },
            confirmButton = {
                TextButton(
                    onClick = { uiState.selectedCertificatId?.let { viewModel.onDeleteCertificat(it) } }
                ) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::hideDeleteDialog) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun NaissanceScreenContent(
    uiState: NaissanceUiState,
    certificats: LazyPagingItems<CertificatNaissance>,
    onDownloadPdf: (Long) -> Unit,
    onDeleteCertificat: (Long) -> Unit,
    onUpdateCertificat: (Long) -> Unit,
    onCreateCertificat: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateCertificat) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter un certificat")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Certificats de Naissance",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Simplistic Search placeholder
            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                placeholder = { Text("Rechercher un certificat...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
            )

            if (uiState.isLoading && certificats.itemCount == 0) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        count = certificats.itemCount,
                        key = certificats.itemKey { it.id },
                        contentType = certificats.itemContentType { "certificat" }
                    ) { index ->
                        val item = certificats[index]
                        if (item != null) {
                            CertificatItem(
                                item = item,
                                onDownloadPdf = { onDownloadPdf(item.id) },
                                onDelete = { onDeleteCertificat(item.id) },
                                onEdit = { onUpdateCertificat(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CertificatItem(
    item: CertificatNaissance,
    onDownloadPdf: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.enfant.nom} ${item.enfant.postnom} ${item.enfant.prenom ?: ""}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Né le : ${item.enfant.dateNaissance}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Etablissement : ${item.etablissementSante?.nom ?: "Domicile"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row {
                IconButton(onClick = onDownloadPdf) {
                    Icon(Icons.Default.Download, contentDescription = "Télécharger PDF", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = MaterialTheme.colorScheme.secondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
