package org.megamind.rdc_etat_civil_app.ui.screen.utilisateur

import org.megamind.rdc_etat_civil_app.domain.model.Commune
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.domain.model.Entite
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.domain.model.RattachementCompte
import org.megamind.rdc_etat_civil_app.domain.model.ReferenceTerritoriale
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ReferentielTerritorial
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormulaireCompteTest {

    private val referentiel = ReferentielTerritorial(
        provinces = listOf(Province(1, "Nord-Kivu"), Province(2, "Kinshasa")),
        entites = listOf(Entite(10, "Butembo", true, 1), Entite(20, "Gombe-ville", true, 2)),
        communes = listOf(Commune(100, "Bulengera", 10), Commune(200, "Gombe", 20)),
    )

    private val valide = FormulaireCompte(username = "jean.muhindo", motDePasse = "secret1")

    @Test
    fun `le niveau de rattachement suit RattachementResolver`() {
        assertEquals(NiveauRattachement.AUCUN, Role.ADMIN.niveauRattachement)
        assertEquals(NiveauRattachement.PROVINCE, Role.CD.niveauRattachement)
        assertEquals(NiveauRattachement.ENTITE, Role.CB.niveauRattachement)
        assertEquals(NiveauRattachement.COMMUNE, Role.OEC.niveauRattachement)
        assertEquals(NiveauRattachement.COMMUNE, Role.AGENT_RECUPERATION.niveauRattachement)
        assertEquals(NiveauRattachement.ETABLISSEMENT, Role.ETABLISSEMENT.niveauRattachement)
    }

    @Test
    fun `tous les roles sont proposes une seule fois`() {
        assertEquals(Role.entries.toSet(), rolesOrdonnes.toSet())
        assertEquals(Role.entries.size, rolesOrdonnes.size)
    }

    @Test
    fun `seul l'identifiant du niveau du role est envoye`() {
        val f = valide.copy(provinceId = 1, entiteId = 10, communeId = 100, etablissementId = 5)
        assertEquals(RattachementCompte(), f.copy(role = Role.ADMIN).rattachement())
        assertEquals(RattachementCompte(provinceId = 1), f.copy(role = Role.CD).rattachement())
        assertEquals(RattachementCompte(entiteId = 10), f.copy(role = Role.CB).rattachement())
        assertEquals(RattachementCompte(communeId = 100), f.copy(role = Role.OEC).rattachement())
        assertEquals(RattachementCompte(etablissementSanteId = 5), f.copy(role = Role.ETABLISSEMENT).rattachement())
    }

    @Test
    fun `validation des identifiants`() {
        assertTrue(valide.copy(role = Role.ADMIN).erreurs().valide)
        assertNotEquals(null, valide.copy(username = "  ab ").erreurs().username)
        assertNotEquals(null, valide.copy(username = "a".repeat(101)).erreurs().username)
        assertNotEquals(null, valide.copy(motDePasse = "12345").erreurs().motDePasse)
        assertNotEquals(null, valide.erreurs().role)
    }

    @Test
    fun `en modification le mot de passe n'est pas demande`() {
        val modification = FormulaireCompte(idCompte = 3, username = "jean.muhindo", role = Role.ADMIN)
        assertNull(modification.erreurs().motDePasse)
        assertTrue(modification.erreurs().valide)
    }

    @Test
    fun `le rattachement exige l'echelon du role`() {
        assertNotEquals(null, valide.copy(role = Role.OEC, provinceId = 1, entiteId = 10).erreurs().rattachement)
        assertNull(valide.copy(role = Role.OEC, communeId = 100).erreurs().rattachement)
        assertNotEquals(null, valide.copy(role = Role.ETABLISSEMENT, communeId = 100).erreurs().rattachement)
        assertNull(valide.copy(role = Role.CD, provinceId = 2).erreurs().rattachement)
    }

    @Test
    fun `choisir une commune complete l'entite et la province`() {
        val f = valide.copy(role = Role.OEC).avecCommune(200, referentiel)
        assertEquals(Triple(2L, 20L, 200L), Triple(f.provinceId, f.entiteId, f.communeId))
    }

    @Test
    fun `changer de province efface les echelons inferieurs`() {
        val f = valide.copy(provinceId = 1, entiteId = 10, communeId = 100, etablissementId = 5).avecProvince(2)
        assertEquals(2L, f.provinceId)
        assertNull(f.entiteId)
        assertNull(f.communeId)
        assertNull(f.etablissementId)
    }

    @Test
    fun `reprendre le meme choix ne perd rien`() {
        val f = valide.copy(provinceId = 1, entiteId = 10, communeId = 100, etablissementId = 5)
        assertEquals(f, f.avecProvince(1))
        assertEquals(f, f.avecEntite(10, referentiel))
        assertEquals(f, f.avecCommune(100, referentiel))
    }

    @Test
    fun `echelons visibles jusqu'au niveau du role`() {
        assertEquals(emptyList(), valide.copy(role = Role.ADMIN).echelonsVisibles)
        assertEquals(listOf(NiveauRattachement.PROVINCE), valide.copy(role = Role.CD).echelonsVisibles)
        assertEquals(echelonsRattachement, valide.copy(role = Role.ETABLISSEMENT).echelonsVisibles)
    }

    @Test
    fun `formulaire de modification pre-rempli depuis le compte`() {
        val compte = CompteUtilisateur(
            id = 7, username = "masika", role = Role.CB, actif = true,
            province = ReferenceTerritoriale(1, "Nord-Kivu"), entite = ReferenceTerritoriale(10, "Butembo"),
        )
        val f = FormulaireCompte.depuis(compte, estSoiMeme = false)
        assertEquals(7L, f.idCompte)
        assertFalse(f.estCreation)
        assertEquals(RattachementCompte(entiteId = 10), f.rattachement())
    }

    @Test
    fun `mot de passe genere lisible et assez long`() {
        repeat(50) {
            val mdp = genererMotDePasse()
            assertTrue(mdp.length >= LONGUEUR_MIN_MOT_DE_PASSE)
            assertTrue(Regex("[A-Za-z2-9]{4}-[A-Za-z2-9]{4}").matches(mdp), mdp)
            assertFalse(mdp.any { it in "0O1lI" }, mdp)
        }
    }

    @Test
    fun `chemin territorial du plus large au plus fin`() {
        val compte = CompteUtilisateur(
            1, "jean", Role.OEC, true,
            ReferenceTerritoriale(1, "Nord-Kivu"), ReferenceTerritoriale(10, "Butembo"), ReferenceTerritoriale(100, "Bulengera"),
        )
        assertEquals("Nord-Kivu › Butembo › Bulengera", compte.cheminTerritorial())
        assertEquals("Tout le territoire", compte.copy(role = Role.ADMIN).cheminTerritorial())
    }
}
