package org.megamind.rdc_etat_civil_app.ui.screen.dashBoard

import org.megamind.rdc_etat_civil_app.ui.component.ColonneDefilante
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BabyChangingStation
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.megamind.rdc_etat_civil_app.domain.model.CertificatsMois
import org.megamind.rdc_etat_civil_app.domain.model.DernierCertificat
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueCertificats
import org.megamind.rdc_etat_civil_app.ui.component.LargeurColonne
import org.megamind.rdc_etat_civil_app.ui.component.ColonneTableau
import org.megamind.rdc_etat_civil_app.ui.component.TableauDonnees
import org.megamind.rdc_etat_civil_app.ui.component.colonneTexte
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Tableau de bord de l'établissement de santé : activité de ses propres certificats de naissance.

private val ColorAttente = Color(0xFFBA7517)
private val ColorAttenteBg = Color(0xFFFAEEDA)
private val ColorAlerte = Color(0xFFA32D2D)
private val ColorAlerteBg = Color(0xFFFCEBEB)

private val FormatDate = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val NomsMois = listOf("Jan", "Fév", "Mar", "Avr", "Mai", "Juin", "Juil", "Août", "Sep", "Oct", "Nov", "Déc")

/** Largeur sous laquelle les graphiques sont empilés. */
private val LargeurCompacte = 720.dp

object DashBoardEtablissementTags {
    const val CONTENU = "dashboard_etablissement"
    const val NOM = "dashboard_etablissement_nom"
    const val ERREUR = "dashboard_etablissement_erreur"
    const val DERNIERS = "dashboard_etablissement_derniers"
    fun indicateur(cle: String) = "dashboard_etablissement_kpi_$cle"
}

@Composable
internal fun TableauDeBordEtablissement(
    uiState: DashBoardUisState,
    onSelectedPeriodChange: (PeriodFilter) -> Unit,
    onActualiser: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = uiState.statsCertificats

    Column(modifier = modifier.fillMaxSize().testTag(DashBoardEtablissementTags.CONTENU)) {
        // Rechargement d'une période : le contenu précédent reste affiché sous une barre de progression
        if (uiState.isCertificatsLoading && stats != null) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        when {
            stats == null && uiState.isCertificatsLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            stats == null -> ErreurChargement(
                message = uiState.certificatsErreur ?: "Aucune donnée disponible.",
                onReessayer = onActualiser
            )

            else -> ColonneDefilante(
                modifier = Modifier.fillMaxSize(),
                modifierContenu = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                EnteteEtablissement(stats, uiState, onSelectedPeriodChange, onActualiser)
                uiState.certificatsErreur?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                SectionLabel(text = "Indicateurs clés de la période")
                IndicateursEtablissement(stats)
                SectionLabel(text = "Visualisation")
                GraphiquesEtablissement(stats)
                SectionLabel(text = "Derniers certificats délivrés")
                DerniersCertificats(stats.derniersCertificats)
            }
        }
    }
}

@Composable
private fun EnteteEtablissement(
    stats: StatistiqueCertificats,
    uiState: DashBoardUisState,
    onSelectedPeriodChange: (PeriodFilter) -> Unit,
    onActualiser: () -> Unit,
) {
    val titres: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier) {
            Text(
                text = "Tableau de bord",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium)
            )
            Text(
                text = stats.nomEtablissement ?: "Mon établissement",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag(DashBoardEtablissementTags.NOM)
            )
            Text(
                text = "Du ${stats.periodeDebut.format(FormatDate)} au ${stats.periodeFin.format(FormatDate)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    val commandes: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterSegmentedButton(uiState = uiState, onSelectedPeriodChange = onSelectedPeriodChange)
            IconButton(onClick = onActualiser, enabled = !uiState.isCertificatsLoading) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Actualiser")
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 600.dp) {
            // Écran étroit : le filtre passe sous le titre pour ne pas l'écraser
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                titres(Modifier.fillMaxWidth())
                commandes()
            }
        } else {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                titres(Modifier.weight(1f))
                commandes()
            }
        }
    }
}

/**
 * Grille des indicateurs : 5 colonnes sur bureau et tablette en paysage, 3 en portrait, 2 sur téléphone.
 * Toutes les cartes gardent la même largeur et la même hauteur, la dernière ligne n'est pas étirée.
 */
@Composable
private fun IndicateursEtablissement(stats: StatistiqueCertificats) {
    val indicateurs = indicateursEtablissement(stats)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val colonnes = colonnesIndicateurs(maxWidth)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            indicateurs.chunked(colonnes).forEach { ligne ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ligne.forEach { (cle, data) ->
                        StatCard(
                            data = data,
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag(DashBoardEtablissementTags.indicateur(cle))
                        )
                    }
                    repeat(colonnes - ligne.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

internal fun colonnesIndicateurs(largeur: Dp): Int = when {
    largeur >= 960.dp -> 5
    largeur >= 560.dp -> 3
    else -> 2
}

/** Indicateurs de la période, avec leur clé de test. */
internal fun indicateursEtablissement(stats: StatistiqueCertificats): List<Pair<String, StatCardData>> {
    fun pourcentage(part: Long) = if (stats.totalCertificats == 0L) 0 else ((part * 100) / stats.totalCertificats).toInt()

    return listOf(
        "total" to StatCardData(
            label = "Certificats délivrés",
            value = stats.totalCertificats.toString(),
            icon = Icons.Rounded.BabyChangingStation,
            accentColor = ColorNaissance,
            iconBg = ColorNaissanceBg,
            subText = "${stats.garcons} garçons · ${stats.filles} filles"
        ),
        "actes" to StatCardData(
            label = "Actes établis",
            value = stats.actesEtablis.toString(),
            icon = Icons.Rounded.TaskAlt,
            accentColor = ColorMariage,
            iconBg = ColorMariageBg,
            subText = "${pourcentage(stats.actesEtablis)} % des certificats"
        ),
        "attente" to StatCardData(
            label = "En attente d'acte",
            value = stats.enAttenteActe.toString(),
            icon = Icons.Rounded.HourglassTop,
            accentColor = ColorAttente,
            iconBg = ColorAttenteBg,
            subText = "À établir par l'officier d'état civil"
        ),
        "poids" to StatCardData(
            label = "Poids moyen",
            value = stats.poidsMoyen?.let { formatPoids(it) } ?: "—",
            icon = Icons.Rounded.MonitorWeight,
            accentColor = ColorNaissance,
            iconBg = ColorNaissanceBg,
            subText = if (stats.poidsMoyen == null) "Aucun poids renseigné" else "Sur les poids renseignés"
        ),
        "faible_poids" to StatCardData(
            label = "Faible poids (< 2,5 kg)",
            value = stats.faiblePoids.toString(),
            icon = Icons.Rounded.ReportProblem,
            accentColor = ColorAlerte,
            iconBg = ColorAlerteBg,
            subText = "${pourcentage(stats.faiblePoids)} % des naissances"
        ),
    )
}

internal fun formatPoids(kg: Double): String = "${"%.2f".format(kg).replace('.', ',')} kg"

@Composable
private fun GraphiquesEtablissement(stats: StatistiqueCertificats) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val compact = maxWidth < LargeurCompacte
        val repartition: @Composable (Modifier) -> Unit = { modifier ->
            ChartCard(modifier = modifier, title = "Répartition des certificats") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DonutChart(
                        slices = listOf(
                            DonutSlice("Garçons", stats.garcons.toFloat(), ColorNaissance),
                            DonutSlice("Filles", stats.filles.toFloat(), ColorFille)
                        ),
                        total = stats.totalCertificats.toInt(),
                        centerLabel = "Naissances",
                        modifier = Modifier.weight(1f).height(200.dp)
                    )
                    DonutChart(
                        slices = listOf(
                            DonutSlice("Acte établi", stats.actesEtablis.toFloat(), ColorMariage),
                            DonutSlice("En attente", stats.enAttenteActe.toFloat(), ColorAttente)
                        ),
                        total = stats.totalCertificats.toInt(),
                        centerLabel = "Suivi OEC",
                        modifier = Modifier.weight(1f).height(200.dp)
                    )
                }
            }
        }
        val evolution: @Composable (Modifier) -> Unit = { modifier ->
            ChartCard(modifier = modifier, title = "Certificats délivrés — 12 derniers mois") {
                HistogrammeMensuel(stats.evolutionMensuelle, Modifier.fillMaxWidth().height(200.dp))
            }
        }

        if (compact) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                repartition(Modifier.fillMaxWidth())
                evolution(Modifier.fillMaxWidth())
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repartition(Modifier.weight(1f))
                evolution(Modifier.weight(1f))
            }
        }
    }
}

/** Histogramme des 12 mois ; le dernier (mois de fin de période) est mis en évidence. */
@Composable
private fun HistogrammeMensuel(mois: List<CertificatsMois>, modifier: Modifier = Modifier) {
    val max = mois.maxOfOrNull { it.total }?.coerceAtLeast(1L) ?: 1L
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        mois.forEachIndexed { index, m ->
            val couleur = if (index == mois.lastIndex) ColorNaissance else ColorNaissance.copy(alpha = 0.45f)
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (m.total > 0) {
                        Text(
                            m.total.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(0.7f)
                                .fillMaxHeight((m.total.toFloat() / max).coerceIn(0.02f, 1f))
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(couleur)
                        )
                    } else {
                        Box(Modifier.fillMaxWidth(0.7f).height(2.dp).background(ColorGridEtablissement))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = libelleMois(m.periode),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private val ColorGridEtablissement = Color(0x33888888)

/** "2026-03" → "Mar". */
internal fun libelleMois(periode: String): String =
    periode.substringAfter('-').toIntOrNull()?.let { NomsMois.getOrNull(it - 1) } ?: periode

@Composable
private fun DerniersCertificats(certificats: List<DernierCertificat>) {
    val colonnes = listOf(
        colonneTexte<DernierCertificat>("Enfant", LargeurColonne.Proportionnelle(2.2f, 160.dp), gras = true) { it.nomEnfant },
        colonneTexte("Sexe", LargeurColonne.Fixe(64.dp)) { if (it.sexe == Sexe.FEMININ) "F" else "M" },
        colonneTexte("Né(e) le", LargeurColonne.Proportionnelle(1f, 100.dp)) { it.dateNaissance.affichage() },
        colonneTexte("Délivré le", LargeurColonne.Proportionnelle(1f, 100.dp)) { it.dateDelivrance.affichage() },
        ColonneTableau("Statut", LargeurColonne.Fixe(128.dp)) { BadgeStatut(it.acteEtabli) },
    )
    TableauDonnees(
        elements = certificats,
        colonnes = colonnes,
        cle = { it.id },
        // Hauteur fixe : le tableau est dans une colonne défilante
        modifier = Modifier.fillMaxWidth().height(64.dp + 52.dp * certificats.size.coerceIn(3, 10))
            .testTag(DashBoardEtablissementTags.DERNIERS),
        etatVide = {
            Text(
                "Aucun certificat délivré pour le moment.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    )
}

@Composable
private fun BadgeStatut(acteEtabli: Boolean) {
    val (texte, couleur, fond) = if (acteEtabli) {
        Triple("Acte établi", ColorMariage, ColorMariageBg)
    } else {
        Triple("En attente", ColorAttente, ColorAttenteBg)
    }
    Surface(shape = RoundedCornerShape(50), color = fond) {
        Text(
            texte,
            style = MaterialTheme.typography.labelSmall,
            color = couleur,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun ErreurChargement(message: String, onReessayer: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag(DashBoardEtablissementTags.ERREUR)
        )
        Spacer(Modifier.height(12.dp))
        Button(onClick = onReessayer) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Réessayer")
        }
    }
}

private fun LocalDate?.affichage(): String = this?.format(FormatDate) ?: "—"
