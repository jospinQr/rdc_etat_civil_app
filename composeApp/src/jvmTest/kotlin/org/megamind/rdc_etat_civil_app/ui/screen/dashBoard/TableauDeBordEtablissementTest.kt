package org.megamind.rdc_etat_civil_app.ui.screen.dashBoard

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import org.megamind.rdc_etat_civil_app.domain.model.CertificatsMois
import org.megamind.rdc_etat_civil_app.domain.model.DernierCertificat
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueCertificats
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

/** Tableau de bord de l'établissement, construit avec un état de test, sans ViewModel ni réseau. */
@OptIn(ExperimentalTestApi::class)
class TableauDeBordEtablissementTest {

    private val stats = StatistiqueCertificats(
        nomEtablissement = "Hôpital Général de Goma",
        periodeDebut = LocalDate.of(2026, 1, 1),
        periodeFin = LocalDate.of(2026, 12, 31),
        totalCertificats = 40,
        garcons = 22,
        filles = 18,
        actesEtablis = 30,
        enAttenteActe = 10,
        poidsMoyen = 3.125,
        faiblePoids = 4,
        evolutionMensuelle = (1..12).map { CertificatsMois("2026-%02d".format(it), it.toLong(), 0, 0) },
        derniersCertificats = listOf(
            DernierCertificat(2, "KAHINDO MASIKA", Sexe.FEMININ, LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 11), false),
            DernierCertificat(1, "KAMBALE MUHINDO", Sexe.MASCULIN, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 2), true),
        ),
    )

    private fun etat(stats: StatistiqueCertificats? = this.stats, erreur: String? = null) =
        DashBoardUisState(userRole = Role.ETABLISSEMENT, statsCertificats = stats, certificatsErreur = erreur)

    @Test
    fun `nom de l'etablissement, periode et indicateurs`() = runComposeUiTest {
        setContent { MaterialTheme { TableauDeBordEtablissement(etat(), {}, {}) } }

        onNodeWithTag(DashBoardEtablissementTags.NOM).assertTextContains("Hôpital Général de Goma")
        onNodeWithText("Du 01/01/2026 au 31/12/2026").assertExists()
        onNodeWithTag(DashBoardEtablissementTags.indicateur("total")).assertIsDisplayed()
        onNodeWithText("22 garçons · 18 filles").assertExists()
        onNodeWithText("75 % des certificats").assertExists() // 30 actes sur 40
        onNodeWithText("3,13 kg").assertExists()
        onNodeWithText("10 % des naissances").assertExists() // 4 faibles poids sur 40
    }

    @Test
    fun `derniers certificats avec leur statut`() = runComposeUiTest {
        setContent { MaterialTheme { TableauDeBordEtablissement(etat(), {}, {}) } }

        onNodeWithTag(DashBoardEtablissementTags.DERNIERS).assertExists()
        onNodeWithText("KAHINDO MASIKA").assertExists()
        onNodeWithText("Acte établi").assertExists()
        onNodeWithText("En attente").assertExists()
        onNodeWithText("11/11/2026").assertExists()
    }

    @Test
    fun `changement de periode et actualisation transmis`() = runComposeUiTest {
        val periodes = mutableListOf<PeriodFilter>()
        var actualisations = 0
        setContent {
            MaterialTheme { TableauDeBordEtablissement(etat(), { periodes += it }, { actualisations++ }) }
        }

        onNodeWithText("MOIS").performClick()
        onNodeWithText("SEMAINE").performClick()
        assertEquals(listOf(PeriodFilter.MOIS, PeriodFilter.SEMAINE), periodes)
        onNode(hasContentDescription("Actualiser")).performClick()
        assertEquals(1, actualisations)
    }

    @Test
    fun `erreur sans donnees - message et bouton reessayer`() = runComposeUiTest {
        var actualisations = 0
        setContent {
            MaterialTheme { TableauDeBordEtablissement(etat(stats = null, erreur = "Accès refusé"), {}, { actualisations++ }) }
        }

        onNodeWithTag(DashBoardEtablissementTags.ERREUR).assertTextContains("Accès refusé")
        onNodeWithText("Réessayer").performClick()
        assertEquals(1, actualisations)
    }

    @Test
    fun `aucun certificat - etat vide et poids non renseigne`() = runComposeUiTest {
        val vide = stats.copy(
            totalCertificats = 0, garcons = 0, filles = 0, actesEtablis = 0, enAttenteActe = 0,
            poidsMoyen = null, faiblePoids = 0, derniersCertificats = emptyList()
        )
        setContent { MaterialTheme { TableauDeBordEtablissement(etat(stats = vide), {}, {}) } }

        onNodeWithText("Aucun poids renseigné").assertExists()
        onNodeWithText("Aucun certificat délivré pour le moment.").assertExists()
    }

    @Test
    fun `libelles des mois`() {
        assertEquals("Mar", libelleMois("2026-03"))
        assertEquals("Déc", libelleMois("2025-12"))
        assertEquals("inconnu", libelleMois("inconnu"))
    }
}
