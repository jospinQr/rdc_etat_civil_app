package org.megamind.rdc_etat_civil_app.ui.screen.dashBoard

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.rounded.BabyChangingStation
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import org.koin.compose.viewmodel.koinViewModel
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.DernierActe
import org.megamind.rdc_etat_civil_app.ui.component.ColonneDefilante
import org.megamind.rdc_etat_civil_app.ui.component.DataTable

// ─── Palette sémantique ───────────────────────────────────────────────────────

internal val ColorNaissance = Color(0xFF185FA5)
internal val ColorNaissanceBg = Color(0xFFE6F1FB)
internal val ColorFille = Color(0xFFD4537E)
internal val ColorFilleBg = Color(0xFFFBEAF0)
internal val ColorMariage = Color(0xFF1D9E75)
internal val ColorMariageBg = Color(0xFFE1F5EE)
internal val ColorDeces = Color(0xFF5F5E5A)
internal val ColorDecesBg = Color(0xFFF1EFE8)
private val ColorGrid = Color(0x1A888888)

// ─── Entry point ──────────────────────────────────────────────────────────────

@Composable
fun DashBoardScreen(
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    viewModel: DashBoardViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DashBoardScreenContent(
        uiState = uiState,
        onSelectedPeriodChange = viewModel::onSelectedPeriodChange,
        onReportClick = viewModel::onReportClick,
        onActualiserCertificats = viewModel::actualiserCertificats
    )
}

/** Hauteur de la ligne « Derniers enregistrements » / « Rapports ». */
private val HauteurDerniersEnregistrements = 420.dp

// ─── Content ──────────────────────────────────────────────────────────────────

@Composable
private fun DashBoardScreenContent(
    uiState: DashBoardUisState,
    onSelectedPeriodChange: (PeriodFilter) -> Unit = {},
    onReportClick: (String) -> Unit = {},
    onActualiserCertificats: () -> Unit = {}
) {
    Scaffold { innerPadding ->


        when {
            // L'établissement de santé produit des certificats, pas des actes : tableau de bord dédié
            uiState.userRole == Role.ETABLISSEMENT -> {
                TableauDeBordEtablissement(
                    uiState = uiState,
                    onSelectedPeriodChange = onSelectedPeriodChange,
                    onActualiser = onActualiserCertificats,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

            }

            uiState.errorMessage != null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            else -> {

                ColonneDefilante(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    modifierContenu = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tableau de bord",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium)
                        )
                        FilterSegmentedButton(
                            uiState = uiState,
                            onSelectedPeriodChange = onSelectedPeriodChange
                        )
                    }
                    SectionLabel(text = "Indicateurs clés", action = { })
                    SectionKPIcard(uiState)
                    SectionLabel(text = "Visualisation")
                    ChartsRow(uiState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SectionLabel(
                            text = "Derniers enregistrement",
                            modifier = Modifier.weight(1f)
                        )
                        SectionLabel(text = "Rapports", modifier = Modifier.weight(1f))
                    }
                    // Hauteur fixe : le tableau (liste paresseuse) ne peut pas mesurer une hauteur infinie
                    // dans la colonne défilante ; il défile lui-même à l'intérieur.
                    Row(Modifier.height(HauteurDerniersEnregistrements)) {
                        SectionLastRecord(
                            uiState,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                        Spacer(Modifier.width(12.dp))
                        SectionRapport(
                            uiState,
                            onReportClick = onReportClick,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                    }


                }
            }
        }


    }
}


// ─── Section label ────────────────────────────────────────────────────────────

@Composable
internal fun SectionLabel(
    modifier: Modifier = Modifier,
    text: String,
    action: @Composable () -> Unit? = {},

    ) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = text, style = MaterialTheme.typography.bodySmall.copy(
                color = Color.Gray,
            )
        )

        action()
    }
}

// ─── Filter Segmented Buttons ─────────────────────────────────────────────

@Composable
internal fun FilterSegmentedButton(
    uiState: DashBoardUisState,
    onSelectedPeriodChange: (PeriodFilter) -> Unit
) {


    val shape = MaterialTheme.shapes.small
    // Animation couleur de fond


    Row(
        modifier = Modifier
            .padding(horizontal = 22.dp)
            .clip(shape)
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = shape
            )
            .height(32.dp),                   // hauteur fixe compacte
        horizontalArrangement = Arrangement.Center
    ) {
        PeriodFilter.entries.forEachIndexed { index, periode ->

            val isSelected = uiState.selectedPeriod == periode
            val bgColor by animateColorAsState(
                targetValue = if (isSelected)
                    MaterialTheme.colorScheme.primary
                else
                    Color.Transparent,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                label = "segmented_bg_${periode.name}"
            )

            // Animation couleur du texte
            val textColor by animateColorAsState(
                targetValue = if (isSelected)
                    MaterialTheme.colorScheme.onPrimary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                label = "segmented_text_${periode.name}"
            )

            // Séparateur vertical entre boutons
            if (index != 0) {
                Box(
                    modifier = Modifier
                        .width(0.5.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
            }

            Box(
                modifier = Modifier

                    .fillMaxHeight()
                    .background(color = bgColor)
                    .clickable { onSelectedPeriodChange(periode) }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {

                Text(

                    text = periode.name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                        color = textColor
                    )
                )

            }
        }
    }


}


// ─── KPI Cards ────────────────────────────────────────────────────────────────

@Composable
private fun SectionKPIcard(uiState: DashBoardUisState) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        maxItemsInEachRow = 5
    ) {
        buildKpiList(uiState).forEach { data ->
            StatCard(modifier = Modifier.weight(1f), data = data)
        }
    }
}

@Composable
internal fun StatCard(data: StatCardData, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box {
            // Barre d'accent colorée en haut de la card
            Box(
                modifier = Modifier.fillMaxWidth().height(3.dp).background(
                    color = data.accentColor,
                    shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                ).align(Alignment.TopCenter)
            )

            Column(
                modifier = Modifier.padding(
                    start = 14.dp, end = 14.dp, top = 18.dp, bottom = 14.dp
                ), verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Icône + label
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(32.dp)
                            .background(data.iconBg, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = data.icon,
                            contentDescription = null,
                            tint = data.accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = data.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 0.06.em,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 2
                    )
                }

                // Valeur principale
                Text(
                    text = data.value, style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )

                // Sous-texte contextuel optionnel
                data.subText?.let { sub ->
                    Text(
                        text = sub, style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

// ─── Charts row ───────────────────────────────────────────────────────────────

@Composable
private fun ChartsRow(uiState: DashBoardUisState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ChartCard(modifier = Modifier.weight(1f), title = "Répartition naissances et décès") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DonutChart(
                    slices = listOf(
                        DonutSlice("Garçons", uiState.hommeNaissance.toFloat(), ColorNaissance),
                        DonutSlice("Filles", uiState.femmeNaissance.toFloat(), ColorFille)
                    ),
                    total = uiState.totalNaissance,
                    centerLabel = "Naissances",
                    modifier = Modifier.weight(1f).height(200.dp)
                )
                DonutChart(
                    slices = listOf(
                        DonutSlice("Hommes", uiState.hommeDeces.toFloat(), ColorDeces),
                        DonutSlice("Femmes", uiState.femmeDeces.toFloat(), ColorFille)
                    ),
                    total = uiState.totalDeces,
                    centerLabel = "Décès",
                    modifier = Modifier.weight(1f).height(200.dp)
                )
            }
        }

        ChartCard(modifier = Modifier.weight(1f), title = "Synthèse événements") {
            BarChart(
                bars = listOf(
                    BarData("Naissances", uiState.totalNaissance.toFloat(), ColorNaissance),
                    BarData("Mariages", uiState.totalMariage.toFloat(), ColorMariage),
                    BarData("Décès", uiState.totalDeces.toFloat(), ColorDeces)
                ),
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
        }
    }
}

@Composable
internal fun ChartCard(
    modifier: Modifier = Modifier, title: String, content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title, style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
            content()
        }
    }
}

// ─── Donut Chart — 100% Canvas Compose, sans API native ──────────────────────

internal data class DonutSlice(val label: String, val value: Float, val color: Color)

@Composable
internal fun DonutChart(
    slices: List<DonutSlice>,
    total: Int,
    centerLabel: String,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 18.dp      // trait plus fin = look moderne
) {
    val totalValue = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(1f)

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(total) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    val progress by animProgress.asState()

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Donut compact : taille fixe, pas d'aspectRatio(1f) depuis l'appelant
        Box(
            modifier = Modifier.size(120.dp),   // taille fixe petite
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                val sw = strokeWidth.toPx()
                val diameter = minOf(size.width, size.height)
                val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                val arcSize = Size(diameter, diameter)

                // Track gris subtil
                drawArc(
                    color = Color(0xFFE8E8E8),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )

                // Segments animés
                var startAngle = -90f
                slices.forEach { slice ->
                    val sweep = (slice.value / totalValue) * 360f * progress
                    drawArc(
                        color = slice.color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = sw, cap = StrokeCap.Round)
                    )
                    startAngle += sweep
                }
            }

            // Texte central — gras et compact
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = total.toString(), style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = centerLabel, style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }

        // Légende compacte inline
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            slices.forEach { slice ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp))
                            .background(slice.color)
                    )
                    Text(
                        text = "${slice.label} · ${slice.value.toInt()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}
//// ─── Last records section─────────


@Composable
private fun SectionLastRecord(uiState: DashBoardUisState, modifier: Modifier = Modifier) {
    val marriageRecords = uiState.lastRecords


    val tableHeader = listOf(
        "Nom ",
        "Postnom  ",
        "Prénom  ",
        "Date événement",
        "Type"
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        when {
            uiState.isLastREcordLoading -> CircularProgressIndicator()
            uiState.lastRecError != null -> Text(uiState.lastRecError)
            else -> {
                DataTable(
                    modifier = Modifier.fillMaxSize(),
                    headers = tableHeader,
                    items = marriageRecords,
                    columnCount = tableHeader.size
                ) { columnIndex, _, item ->
                    val tableText = when (columnIndex) {
                        0 -> item.nomPersonne
                        1 -> item.postnom.orEmpty()
                        2 -> item.prenom.orEmpty()
                        3 -> item.dateEvenement.toString()
                        4 -> item.typeActe
                        else -> ""
                    }
                    Text(
                        text = tableText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (!item.typeActe.contains(
                                "DECES",
                                ignoreCase = true
                            )
                        ) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
                    )
                }
            }
        }

    }
}

@Composable
private fun SectionRapport(
    uisState: DashBoardUisState,
    onReportClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    Box(modifier = modifier, contentAlignment = Alignment.Center) {


        FlowRow(modifier, maxItemsInEachRow = 3, horizontalArrangement = Arrangement.Center) {
            rapports.forEach { item ->
                ReportListItem(
                    report = item,
                    onPrint = { onReportClick(item.id) },
                    modifier = Modifier.weight(1f),
                    isLoading = uisState.downloadingReportId == item.id
                )

            }
        }

    }


}
// ─── Bar Chart — labels de valeur en Text Compose, sans nativeCanvas ─────────

private data class BarData(val label: String, val value: Float, val color: Color)

/**
 * Graphique en barres 100% multiplateforme.
 *
 * Stratégie pour les labels de valeur au-dessus des barres :
 *   - On mesure la taille réelle du Canvas avec [onSizeChanged].
 *   - On calcule la position Y de chaque label via [LocalDensity]
 *     et on les positionne avec des [Box] en overlay dans le même [Box] parent.
 *   - Aucun appel à nativeCanvas / android.graphics.
 */
@Composable
private fun BarChart(
    bars: List<BarData>, modifier: Modifier = Modifier
) {
    val maxValue = bars.maxOfOrNull { it.value }?.coerceAtLeast(1f) ?: 1f

    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(bars) {
        animProgress.snapTo(0f)
        animProgress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }
    val progress by animProgress.asState()

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current

    // Marges internes identiques dans le Canvas et dans les overlays
    val padTop = 20.dp   // espace pour le label de valeur
    val padBottom = 4.dp
    val padH = 8.dp

    Column(modifier = modifier) {

        // Zone barres + labels de valeur
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            // ── Canvas : grille + barres ──────────────────────────────────────
            Canvas(
                modifier = Modifier.fillMaxSize()
                    .padding(top = padTop, bottom = padBottom, start = padH, end = padH)
                    .onSizeChanged { canvasSize = it }   // taille SANS les paddings
            ) {
                val barCount = bars.size
                val totalW = size.width
                val totalH = size.height
                val slotW = totalW / barCount
                val barW = slotW * 0.52f

                // Grille horizontale
                listOf(0.25f, 0.5f, 0.75f, 1f).forEach { fraction ->
                    drawLine(
                        color = ColorGrid,
                        start = Offset(0f, totalH - totalH * fraction),
                        end = Offset(totalW, totalH - totalH * fraction),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                bars.forEachIndexed { i, bar ->
                    val left = i * slotW + (slotW - barW) / 2f
                    val barHeight = (bar.value / maxValue) * totalH * progress

                    // Track semi-transparent
                    drawRoundRect(
                        color = bar.color.copy(alpha = 0.10f),
                        topLeft = Offset(left, 0f),
                        size = Size(barW, totalH),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                    // Barre principale
                    drawRoundRect(
                        color = bar.color,
                        topLeft = Offset(left, totalH - barHeight),
                        size = Size(barW, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                }
            }

            // ── Overlay : labels de valeur (Text Compose pur) ─────────────────
            if (canvasSize != IntSize.Zero && progress > 0f) {
                with(density) {
                    val canvasW = canvasSize.width.toDp()   // largeur canvas sans padding
                    val canvasH = canvasSize.height.toDp()  // hauteur canvas sans padding

                    bars.forEachIndexed { i, bar ->
                        if (bar.value <= 0f) return@forEachIndexed

                        val slotW = canvasW / bars.size
                        val barFrac = (bar.value / maxValue) * progress
                        val barH = canvasH * barFrac

                        // Décalage horizontal : padding gauche + centre du slot
                        val xOffset = padH + slotW * i

                        // Décalage vertical depuis le haut du Box :
                        //   padTop (espace label) + hauteur canvas - hauteur barre - petite marge
                        val yOffset = (padTop + canvasH - barH - 18.dp).coerceAtLeast(0.dp)

                        Box(
                            modifier = Modifier.width(slotW)
                                .padding(start = xOffset, top = yOffset),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text(
                                text = bar.value.toInt().toString(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }
        }

        // ── Légende sous les barres ────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = padH, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bars.forEach { bar ->
                LegendItem(color = bar.color, label = bar.label, value = null)
            }
        }
    }
}

// ─── Légende partagée ─────────────────────────────────────────────────────────

@Composable
private fun LegendItem(color: Color, label: String, value: Int?) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color)
        )
        Text(
            text = if (value != null) "$label ($value)" else label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp
            )
        )
    }
}


// ─── KPI list builder ─────────────────────────────────────────────────────────

private fun buildKpiList(uiState: DashBoardUisState): List<StatCardData> {
    val safeTotal = uiState.totalNaissance.coerceAtLeast(1)
    val garconsPct = (uiState.hommeNaissance * 100) / safeTotal
    val fillesPct = (uiState.femmeNaissance * 100) / safeTotal

    return listOf(
        StatCardData(
            label = "Total naissances",
            value = uiState.totalNaissance.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = ColorNaissance,
            iconBg = ColorNaissanceBg,
            subText = "${uiState.hommeNaissance} garçons · ${uiState.femmeNaissance} filles"
        ),
        StatCardData(
            label = "Naissances garçons",
            value = uiState.hommeNaissance.toString(),
            icon = Icons.Rounded.Person,
            accentColor = ColorNaissance,
            iconBg = ColorNaissanceBg,
            subText = "$garconsPct% du total"
        ),
        StatCardData(
            label = "Naissances filles",
            value = uiState.femmeNaissance.toString(),
            icon = Icons.Rounded.Person,
            accentColor = ColorFille,
            iconBg = ColorFilleBg,
            subText = "$fillesPct% du total"
        ),
        StatCardData(
            label = "Total mariages",
            value = uiState.totalMariage.toString(),
            icon = Icons.Rounded.Favorite,
            accentColor = ColorMariage,
            iconBg = ColorMariageBg,
            subText = if (uiState.totalMariage == 0) "Aucun enregistré" else null
        ),
        StatCardData(
            label = "Total décès",
            value = uiState.totalDeces.toString(),
            icon = Icons.Rounded.PersonOff,
            accentColor = ColorDeces,
            iconBg = ColorDecesBg,
            subText = "${uiState.hommeDeces} hommes · ${uiState.femmeDeces} femmes"
        ),

        )
}


// ─── Data classes ─────────────────────────────────────────────────────────────

data class StatCardData(
    val label: String,
    val value: String,
    val accentColor: Color,
    val iconBg: Color,
    val icon: ImageVector,
    val subText: String? = null
)


// ─── FILTER ENUMERATION ─────────────────────────────────────────────────────────────

enum class PeriodFilter(label: String) {

    SEMAINE("Semaine"),
    MOIS("Mois"),
    ANNEE("Année")

}

//RAPPORT
val rapports = listOf(

    ReportItem("1", name = "Registre des naissances", "Naissance .excel", color = ColorNaissance),
    ReportItem("2", name = "Registre des mariages", "Mariages .excel", color = ColorMariage),
    ReportItem("3", name = "Registre des décès", "Décès .excel", color = ColorDeces),
    ReportItem("4", name = "Registre   Global", "Naissance .excel", color = ColorNaissance),
)
