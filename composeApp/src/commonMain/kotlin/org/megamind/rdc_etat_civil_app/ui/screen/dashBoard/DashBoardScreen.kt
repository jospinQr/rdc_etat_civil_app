package org.megamind.rdc_etat_civil_app.ui.screen.dashBoard


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BabyChangingStation
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun DashBoardScreen(
    modifier: Modifier = Modifier, windowSizeClass: WindowSizeClass, viewModel: DashBoardViewModel = koinViewModel()
) {


    val uistate by viewModel.uiState.collectAsStateWithLifecycle()
    DashBoardScreenContent(uisState = uistate)


}

@Composable
private fun DashBoardScreenContent(uisState: DashBoardUisState) {
    Scaffold { innerPadding ->


        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center
        ) {

            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

                Box(contentAlignment = Alignment.Center) {

                    Text("Tableau de bord")

                }

                if (uisState.isLoading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Chargement des statistiques...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                uisState.errorMessage?.let { message ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                StatCardSection(uisState)

            }

        }
    }
}

@Composable
private fun StatCardSection(uisState: DashBoardUisState) {


    val kpiData = listOf(
        StatCardData(
            label = "Total naissances",
            value = uisState.totalNaissance.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
        ),

        StatCardData(
            label = "Total naissances garçons",
            value = uisState.hommeNaissance.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
        ),

        StatCardData(
            label = "Total naissances filles",
            value = uisState.femmeNaissance.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
        ),
        StatCardData(
            label = "Total Mariages",
            value = uisState.totalMariage.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
        ),

        StatCardData(
            label = "Total Decès",
            value = uisState.totalDeces.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
        ),

        StatCardData(
            label = "Total Decès garcons",
            value = uisState.hommeDeces.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
        ),
        StatCardData(
            label = "Total Decès filles",
            value = uisState.femmeDeces.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = MaterialTheme.colorScheme.primary,
            iconBg = MaterialTheme.colorScheme.primaryContainer,
        ),


        )
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        kpiData.forEach { kpiData ->
            StatCard(
                modifier = Modifier.fillMaxWidth().weight(1f),
                data = kpiData,
                uisState = uisState
            )
        }

    }

}


@Composable
private fun StatCard(data: StatCardData, uisState: DashBoardUisState, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        if (uisState.isLoading) {
            Box(modifier = Modifier) {
                CircularProgressIndicator()
            }
            return@Card
        }
        Box(modifier = Modifier) {
            // Accent bar top
            Box(
                modifier = Modifier

                    .height(3.dp)
                    .background(data.accentColor, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                    .align(Alignment.TopCenter)
            )

            Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 14.dp)) {
                // Icon
                Row {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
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

                    Spacer(Modifier.width(12.dp))

                    // Label
                    Text(
                        text = data.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.06.em,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }

                Spacer(Modifier.height(4.dp))

                // Value
                Text(
                    text = data.value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Medium
                    )
                )

                Spacer(Modifier.height(6.dp))

                // Trend
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {

//                    if (data.subValue != null)
//                        Text(
//                            text = data.subValue,
//                            style = MaterialTheme.typography.labelSmall.copy(
//                                color = data.accentColor,
//                                fontSize = 11.sp
//                            )
//                        )
                }
            }
        }
    }
}

data class StatCardData(
    val label: String,
    val value: String,
    val accentColor: Color,
    val iconBg: Color,
    val icon: ImageVector
)
