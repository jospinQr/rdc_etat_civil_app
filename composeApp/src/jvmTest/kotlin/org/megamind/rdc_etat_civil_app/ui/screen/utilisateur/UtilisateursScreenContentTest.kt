package org.megamind.rdc_etat_civil_app.ui.screen.utilisateur

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import kotlin.test.Test
import kotlin.test.assertEquals

/** Tests de UtilisateursScreenContent : écran sans état, sans ViewModel ni appel réseau. */
@OptIn(ExperimentalTestApi::class)
class UtilisateursScreenContentTest {

    private val exemple = utilisateursUiStateExemple()

    @Test
    fun `tableau des comptes avec role ressort et statut`() = runComposeUiTest {
        setContent { MaterialTheme { UtilisateursScreenContent(uiState = exemple, actions = UtilisateursActions()) } }

        onNodeWithTag(UtilisateursTags.TABLEAU).assertIsDisplayed()
        onNodeWithText("jean.muhindo").assertExists()
        onNodeWithText("Votre compte").assertExists()
        onNodeWithText("Désactivé").assertExists()
        onNodeWithText("HGR Butembo").assertExists()
    }

    @Test
    fun `le bouton de creation ouvre le formulaire`() = runComposeUiTest {
        var appels = 0
        setContent {
            MaterialTheme { UtilisateursScreenContent(uiState = exemple, actions = UtilisateursActions(onCreer = { appels++ })) }
        }
        onNodeWithTag(UtilisateursTags.CREER).performClick()
        assertEquals(1, appels)
    }

    @Test
    fun `cliquer une ligne ouvre la modification du compte`() = runComposeUiTest {
        var ouvert: CompteUtilisateur? = null
        setContent {
            MaterialTheme {
                UtilisateursScreenContent(uiState = exemple, actions = UtilisateursActions(onModifier = { ouvert = it }))
            }
        }
        onNodeWithText("jean.muhindo").performClick()
        assertEquals(3L, ouvert?.id)
    }

    @Test
    fun `formulaire - six roles proposes et choix transmis`() = runComposeUiTest {
        var choisi: Role? = null
        val etat = exemple.copy(formulaire = FormulaireCompte(role = Role.OEC))
        setContent {
            MaterialTheme {
                UtilisateursScreenContent(
                    uiState = etat,
                    actions = UtilisateursActions(formulaire = FormulaireActions(onRole = { choisi = it })),
                )
            }
        }
        onNodeWithTag(UtilisateursTags.FORMULAIRE).assertExists()
        Role.entries.forEach { onNodeWithTag(UtilisateursTags.carteRole(it)).assertExists() }
        onNodeWithTag(UtilisateursTags.carteRole(Role.OEC)).assertIsSelected()
        onNodeWithTag(UtilisateursTags.carteRole(Role.CD)).performClick()
        assertEquals(Role.CD, choisi)
    }

    @Test
    fun `formulaire - un administrateur ne change pas son propre role`() = runComposeUiTest {
        val etat = exemple.copy(
            formulaire = FormulaireCompte(idCompte = 1, username = "admin", role = Role.ADMIN, estSoiMeme = true)
        )
        setContent { MaterialTheme { UtilisateursScreenContent(uiState = etat, actions = UtilisateursActions()) } }
        onNodeWithTag(UtilisateursTags.carteRole(Role.OEC)).assertIsNotEnabled()
        onNodeWithText("Vous ne pouvez pas modifier votre propre rôle.").assertExists()
    }

    @Test
    fun `identifiants affiches apres la creation`() = runComposeUiTest {
        val compte = exemple.tableau.elements[2]
        val etat = exemple.copy(identifiants = IdentifiantsATransmettre(compte, "kHt4-7xQp", nouveauCompte = true))
        setContent { MaterialTheme { UtilisateursScreenContent(uiState = etat, actions = UtilisateursActions()) } }
        onNodeWithTag(UtilisateursTags.IDENTIFIANTS).assertExists()
        onNodeWithText("Compte créé").assertExists()
        onNodeWithText("kHt4-7xQp").assertExists()
    }
}
