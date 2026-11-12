package org.megamind.rdc_etat_civil_app.ui.screen.naissance

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.test.runDesktopComposeUiTest
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.ui.component.TableauTags
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Tests de NaissanceScreenContent : écran sans état, construit avec un uiState et des actions de test,
 * sans ViewModel ni appel réseau.
 */
@OptIn(ExperimentalTestApi::class)
class NaissanceScreenContentTest {

    private val exemple = naissanceUiStateExemple() // page 2 sur 3, 43 certificats

    @Test
    fun `tableau avec entetes et lignes du certificat`() = runComposeUiTest {
        setContent { MaterialTheme { NaissanceScreenContent(uiState = exemple, actions = NaissanceActions()) } }

        onNodeWithTag(NaissanceTags.TABLEAU).assertIsDisplayed()
        listOf("Enfant", "Sexe", "Mère", "Lieu de naissance", "Délivré le").forEach { onNodeWithText(it).assertExists() }
        onNodeWithText("KAMBALE MUHINDO").assertExists()
        // Numérotation continue d'une page à l'autre : page 2 de 20 lignes -> première ligne n° 21
        onNodeWithText("21").assertExists()
    }

    @Test
    fun `page du milieu - les quatre boutons actifs et appellent leur action`() = runComposeUiTest {
        val appels = mutableListOf<String>()
        val actions = NaissanceActions(
            onPremierePage = { appels += "premier" },
            onPagePrecedente = { appels += "precedent" },
            onPageSuivante = { appels += "suivant" },
            onDernierePage = { appels += "dernier" },
        )
        setContent { MaterialTheme { NaissanceScreenContent(uiState = exemple, actions = actions) } }

        onNodeWithTag(NaissanceTags.INFO_PAGE, useUnmergedTree = true).assertExists()
        onNodeWithText("Page 2 sur 3").assertExists()
        onNodeWithText("Lignes 21 – 23 sur 43").assertExists()

        onNodeWithTag(NaissanceTags.PREMIERE).assertIsEnabled().performClick()
        onNodeWithTag(NaissanceTags.PRECEDENTE).assertIsEnabled().performClick()
        onNodeWithTag(NaissanceTags.SUIVANTE).assertIsEnabled().performClick()
        onNodeWithTag(NaissanceTags.DERNIERE).assertIsEnabled().performClick()
        assertEquals(listOf("premier", "precedent", "suivant", "dernier"), appels)
    }

    @Test
    fun `premiere page - Premier et Precedent desactives`() = runComposeUiTest {
        val premiere = exemple.copy(tableau = exemple.tableau.copy(page = 0))
        setContent { MaterialTheme { NaissanceScreenContent(uiState = premiere, actions = NaissanceActions()) } }

        onNodeWithTag(NaissanceTags.PREMIERE).assertIsNotEnabled()
        onNodeWithTag(NaissanceTags.PRECEDENTE).assertIsNotEnabled()
        onNodeWithTag(NaissanceTags.SUIVANTE).assertIsEnabled()
        onNodeWithTag(NaissanceTags.DERNIERE).assertIsEnabled()
    }

    @Test
    fun `derniere page - Suivant et Dernier desactives`() = runComposeUiTest {
        val derniere = exemple.copy(tableau = exemple.tableau.copy(page = 2))
        setContent { MaterialTheme { NaissanceScreenContent(uiState = derniere, actions = NaissanceActions()) } }

        onNodeWithTag(NaissanceTags.SUIVANTE).assertIsNotEnabled()
        onNodeWithTag(NaissanceTags.DERNIERE).assertIsNotEnabled()
        onNodeWithTag(NaissanceTags.PREMIERE).assertIsEnabled()
    }

    @Test
    fun `aucun certificat - etat vide et pagination inactive`() = runComposeUiTest {
        val vide = exemple.copy(tableau = PageResultat())
        setContent { MaterialTheme { NaissanceScreenContent(uiState = vide, actions = NaissanceActions()) } }

        onNodeWithTag(NaissanceTags.ETAT_VIDE).assertExists()
        onNodeWithText("Aucun certificat de naissance").assertExists()
        onNodeWithText("Page 0 sur 0").assertExists()
        onNodeWithTag(NaissanceTags.SUIVANTE).assertIsNotEnabled()
        onNodeWithTag(NaissanceTags.PREMIERE).assertIsNotEnabled()
    }

    @Test
    fun `erreur de chargement - Reessayer relance le chargement`() = runComposeUiTest {
        var actualisations = 0
        val erreur = exemple.copy(tableau = PageResultat(), tableauErreur = "Vérifiez votre connexion Internet")
        setContent {
            MaterialTheme {
                NaissanceScreenContent(uiState = erreur, actions = NaissanceActions(onActualiser = { actualisations++ }))
            }
        }

        onNodeWithText("Vérifiez votre connexion Internet").assertExists()
        onNodeWithText("Réessayer").performClick()
        assertEquals(1, actualisations)
    }

    @Test
    fun `bouton Nouvelle naissance selon le role`() = runComposeUiTest {
        var ouvertures = 0
        var etat by mutableStateOf(exemple)
        setContent {
            MaterialTheme {
                NaissanceScreenContent(uiState = etat, actions = NaissanceActions(onNouvelleNaissance = { ouvertures++ }))
            }
        }

        onNodeWithTag(NaissanceTags.NOUVELLE_NAISSANCE).assertTextContains("Nouvelle naissance").performClick()
        assertEquals(1, ouvertures)

        // Un OEC ne crée pas de certificat : pas de bouton
        etat = exemple.copy(creationInfo = exemple.creationInfo.copy(userRole = Role.OEC, etablissementSanteId = null))
        onNodeWithTag(NaissanceTags.NOUVELLE_NAISSANCE).assertDoesNotExist()
    }

    @Test
    fun `clic sur une ligne - ouvre le detail de ce certificat`() = runComposeUiTest {
        val ouverts = mutableListOf<CertificatNaissance>()
        setContent {
            MaterialTheme { NaissanceScreenContent(uiState = exemple, actions = NaissanceActions(onOuvrirDetail = { ouverts += it })) }
        }

        onNodeWithTag(TableauTags.ligne(1)).performClick()
        assertEquals(listOf("KAHINDO"), ouverts.map { it.enfant.nom })
    }

    @Test
    fun `icone PDF d'une ligne - telecharge sans ouvrir le detail`() = runComposeUiTest {
        val pdf = mutableListOf<Long>()
        var detailsOuverts = 0
        val certificat = exemple.tableau.elements.first()
        setContent {
            MaterialTheme {
                NaissanceScreenContent(
                    uiState = exemple,
                    actions = NaissanceActions(onTelechargerPdf = { pdf += it }, onOuvrirDetail = { detailsOuverts++ })
                )
            }
        }

        onNodeWithTag(NaissanceTags.pdfLigne(certificat.id)).performClick()
        assertEquals(listOf(certificat.id), pdf)
        assertEquals(0, detailsOuverts)
    }

    @Test
    fun `fiche de detail - informations du certificat et PDF`() = runComposeUiTest {
        val pdf = mutableListOf<Long>()
        var fermetures = 0
        val certificat = exemple.tableau.elements.first()
        setContent {
            MaterialTheme {
                NaissanceScreenContent(
                    uiState = exemple.copy(selectedCertificat = certificat),
                    actions = NaissanceActions(onTelechargerPdf = { pdf += it }, onFermerDetail = { fermetures++ })
                )
            }
        }

        onNodeWithTag(NaissanceTags.DETAIL).assertExists()
        // Textes cherchés dans la fiche uniquement (le tableau, derrière, affiche aussi certains noms)
        fun dansLaFiche(texte: String) = onNode(hasText(texte) and hasAnyAncestor(hasTestTag(NaissanceTags.DETAIL)))
        dansLaFiche("Certificat de naissance n° ${certificat.id}").assertExists()
        dansLaFiche("KAVIRA MASIKA Esther").assertExists()   // mère
        dansLaFiche("MUHINDO KASEREKA Jean").assertExists()  // père
        dansLaFiche("Dr Paluku").assertExists()
        dansLaFiche("3,20 kg").assertExists()

        onNodeWithTag(NaissanceTags.DETAIL_PDF).performClick()
        assertEquals(listOf(certificat.id), pdf)
        onNodeWithText("Fermer").performClick()
        assertEquals(1, fermetures)
    }

    @Test
    fun `ecran etroit - pagination en icones, toujours utilisable`() = runDesktopComposeUiTest(width = 600, height = 700) {
        var suivantes = 0
        setContent {
            MaterialTheme { NaissanceScreenContent(uiState = exemple, actions = NaissanceActions(onPageSuivante = { suivantes++ })) }
        }

        onNodeWithText("Mère").assertDoesNotExist() // colonnes secondaires masquées
        onNodeWithText("Page 2 sur 3").assertExists()
        onNodeWithTag(NaissanceTags.SUIVANTE).assertIsEnabled().performClick()
        assertEquals(1, suivantes)
    }

    // ------------------------------------------------------------------ Largeur des dialogues

    @Test
    fun `grand ecran - fiche de detail limitee a 560 dp`() = runDesktopComposeUiTest(width = 1600, height = 1000) {
        val etat = exemple.copy(selectedCertificat = exemple.tableau.elements.first())
        setContent { MaterialTheme { NaissanceScreenContent(uiState = etat, actions = NaissanceActions()) } }

        onNodeWithTag(NaissanceTags.DETAIL).assertWidthIsEqualTo(560.dp)
    }

    @Test
    fun `grand ecran - assistant limite a 680 dp et de hauteur stable`() = runDesktopComposeUiTest(width = 1600, height = 1000) {
        var etat by mutableStateOf(exemple.copy(isCreateDialogVisible = true))
        setContent { MaterialTheme { NaissanceScreenContent(uiState = etat, actions = NaissanceActions()) } }

        onNodeWithTag(NaissanceTags.ASSISTANT).assertWidthIsEqualTo(680.dp).assertHeightIsEqualTo(640.dp)
        // Même taille à une autre étape : la fenêtre ne « saute » pas
        etat = etat.copy(formState = etat.formState.copy(etape = EtapeNaissance.RECAPITULATIF))
        onNodeWithTag(NaissanceTags.ASSISTANT).assertWidthIsEqualTo(680.dp).assertHeightIsEqualTo(640.dp)
    }

    @Test
    fun `petit ecran - dialogue avec une marge de 16 dp de chaque cote`() = runDesktopComposeUiTest(width = 420, height = 800) {
        val etat = exemple.copy(selectedCertificat = exemple.tableau.elements.first())
        setContent { MaterialTheme { NaissanceScreenContent(uiState = etat, actions = NaissanceActions()) } }

        onNodeWithTag(NaissanceTags.DETAIL).assertWidthIsEqualTo(388.dp)
    }
}
