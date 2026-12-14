package org.megamind.rdc_etat_civil_app.ui.screen.naissance

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runDesktopComposeUiTest
import androidx.compose.ui.unit.dp
import org.megamind.rdc_etat_civil_app.ui.component.dateAffichee
import org.megamind.rdc_etat_civil_app.ui.screen.dashBoard.colonnesIndicateurs
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Écrans de l'établissement de santé aux tailles de fenêtre courantes :
 * bureau (≥ 1280 dp), tablette en paysage (1280 × 800), tablette en portrait (800 × 1280), téléphone.
 */
@OptIn(ExperimentalTestApi::class)
class AdaptationTabletteTest {

    private val exemple = naissanceUiStateExemple()

    @Test
    fun `disposition du tableau selon la largeur`() {
        assertEquals(DispositionTableau.ETROITE, DispositionTableau.pour(400.dp))
        assertEquals(DispositionTableau.MOYENNE, DispositionTableau.pour(720.dp)) // tablette en portrait
        assertEquals(DispositionTableau.LARGE, DispositionTableau.pour(1200.dp))  // tablette en paysage, bureau
    }

    @Test
    fun `colonnes des indicateurs sans carte etiree`() {
        assertEquals(2, colonnesIndicateurs(380.dp))
        assertEquals(3, colonnesIndicateurs(720.dp))
        assertEquals(5, colonnesIndicateurs(1100.dp))
    }

    @Test
    fun `date affichee au format francais`() {
        assertEquals("10/11/2026", "2026-11-10".dateAffichee())
        assertEquals("", "".dateAffichee())
        assertEquals("10-11", "10-11".dateAffichee())
    }

    @Test
    fun `tablette en portrait - la mere reste visible, colonnes secondaires masquees`() =
        runDesktopComposeUiTest(width = 800, height = 1280) {
            setContent { MaterialTheme { NaissanceScreenContent(uiState = exemple, actions = NaissanceActions()) } }

            onNodeWithText("Mère").assertExists()
            onAllNodesWithText("KAVIRA MASIKA Esther").assertCountEquals(3)
            onNodeWithText("Lieu de naissance").assertDoesNotExist()
        }

    @Test
    fun `tablette en paysage - toutes les colonnes`() = runDesktopComposeUiTest(width = 1280, height = 800) {
        setContent { MaterialTheme { NaissanceScreenContent(uiState = exemple, actions = NaissanceActions()) } }

        listOf("Mère", "Lieu de naissance", "Délivré le").forEach { onNodeWithText(it).assertExists() }
    }

    @Test
    fun `telephone - sexe et mere sous le nom de l'enfant`() = runDesktopComposeUiTest(width = 420, height = 800) {
        setContent { MaterialTheme { NaissanceScreenContent(uiState = exemple, actions = NaissanceActions()) } }

        onAllNodesWithText("Garçon, né de KAVIRA MASIKA Esther").assertCountEquals(2)
        onAllNodesWithText("Fille, née de KAVIRA MASIKA Esther").assertCountEquals(1)
    }

    @Test
    fun `clavier ouvert sur tablette en paysage - assistant en plein ecran`() =
        runDesktopComposeUiTest(width = 1280, height = 480) {
            val etat = exemple.copy(isCreateDialogVisible = true)
            setContent { MaterialTheme { NaissanceScreenContent(uiState = etat, actions = NaissanceActions()) } }

            onNodeWithTag(NaissanceTags.ASSISTANT).assertWidthIsEqualTo(1280.dp)
        }

    @Test
    fun `tablette en portrait - assistant en fenetre de 680 dp`() = runDesktopComposeUiTest(width = 800, height = 1280) {
        val etat = exemple.copy(isCreateDialogVisible = true)
        setContent { MaterialTheme { NaissanceScreenContent(uiState = etat, actions = NaissanceActions()) } }

        onNodeWithTag(NaissanceTags.ASSISTANT).assertWidthIsEqualTo(680.dp)
    }
}
