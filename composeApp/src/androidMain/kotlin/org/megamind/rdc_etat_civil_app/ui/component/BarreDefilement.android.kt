package org.megamind.rdc_etat_civil_app.ui.component

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Android : pas de barre de défilement permanente, conformément aux conventions de la plateforme.

@Composable
actual fun BarreDefilementVerticale(etat: ScrollState, modifier: Modifier) = Unit

@Composable
actual fun BarreDefilementVerticale(etat: LazyListState, modifier: Modifier) = Unit

@Composable
actual fun BarreDefilementHorizontale(etat: ScrollState, modifier: Modifier) = Unit
