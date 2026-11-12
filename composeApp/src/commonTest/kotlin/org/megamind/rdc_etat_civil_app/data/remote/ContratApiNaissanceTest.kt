package org.megamind.rdc_etat_civil_app.data.remote

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.megamind.rdc_etat_civil_app.data.remote.dto.certificat.CertificatNaissanceResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.certificat.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.PersonneResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.toParentRequest
import org.megamind.rdc_etat_civil_app.data.remote.paging.PaginatedResponse
import org.megamind.rdc_etat_civil_app.data.service.extractMessageFromErrorBody
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Contrat client ↔ API sur des réponses RÉELLES de l'API (capturées sur MySQL le 2026-11-12),
 * décodées avec la même configuration JSON que l'application (ktorModule).
 */
class ContratApiNaissanceTest {

    private val json = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true
    }

    @Test
    fun `liste des certificats - enfant, mere et etablissement lisibles`() {
        val page = json.decodeFromString<PaginatedResponse<CertificatNaissanceResponse>>(LISTE_CERTIFICATS)
        assertEquals(3, page.content.size)

        val premier = page.content.first { it.enfant.nom == "KAMBALE" }.toDomain()
        assertEquals("MUHINDO", premier.enfant.postnom)
        assertEquals(Sexe.MASCULIN, premier.enfant.sexe)
        assertEquals(LocalDate.of(2026, 11, 10), premier.enfant.dateNaissance)
        assertEquals(LocalTime.of(10, 30), premier.enfant.heureNaissance)
        assertEquals("KAVIRA", premier.mere?.nom)
        assertEquals(premier.mere?.id, premier.enfant.mereId)
        assertNull(premier.pere)
        assertEquals("HGR Butembo", premier.etablissementSante?.nom)
        assertEquals(3.2, premier.poids)

        // Les trois enfants ont la même mère (réutilisée par l'API, pas de doublon)
        assertEquals(1, page.content.mapNotNull { it.enfant.mere?.id }.toSet().size)
    }

    @Test
    fun `recherche de parent - personnes decodees`() {
        val page = json.decodeFromString<PaginatedResponse<PersonneResponse>>(RECHERCHE_PERSONNES)
        val mere = page.content.single().toDomain()
        assertEquals("KAVIRA", mere.nom)
        assertEquals(Sexe.FEMININ, mere.sexe)
        assertEquals(LocalDate.of(1995, 3, 2), mere.dateNaissance)
    }

    @Test
    fun `message d'erreur de l'API affiche tel quel`() {
        assertEquals("La commune « Bulengera » est hors de votre périmètre", extractMessageFromErrorBody(ERREUR_403))
        // Sans champ message, repli sur le libellé
        assertEquals("Forbidden", extractMessageFromErrorBody("""{"status":403,"error":"Forbidden"}"""))
    }

    @Test
    fun `nouveau parent envoye sans id, parent existant par son id`() {
        val mere = json.decodeFromString<PaginatedResponse<PersonneResponse>>(RECHERCHE_PERSONNES).content.single().toDomain()

        val nouvelle = mere.copy(id = 0L).toParentRequest()
        assertNull(nouvelle.id)
        assertFalse(json.encodeToString(nouvelle).contains("\"id\""), "un nouveau parent ne doit pas envoyer d'id (sinon 404)")

        assertEquals(mere.id, mere.toParentRequest().id)
        assertTrue(mere.id > 0)
    }

    private companion object {
        const val LISTE_CERTIFICATS = """{"content": [{"id": 1, "enfantId": 2, "nomEnfant": "KAMBALE MUHINDO", "enfant": {"id": 2, "nom": "KAMBALE", "postnom": "MUHINDO", "prenom": null, "sexe": "MASCULIN", "lieuNaiss": "HGR Butembo", "dateNaissance": "2026-11-10", "heureNaissance": "10:30:00", "profession": null, "nationalite": null, "communeChefferie": null, "quartierGroup": null, "avenueVillage": null, "celluleLocalite": null, "telephone": null, "email": null, "pere": null, "mere": {"id": 1, "nom": "KAVIRA", "postnom": "MASIKA", "prenom": null, "sexe": "FEMININ", "dateNaissance": "1995-03-02", "statut": "VIVANT"}, "statut": "VIVANT", "situationMatrimoniale": "CELIBATAIRE", "age": 0}, "naissanceDomicile": false, "etablissementSante": {"id": 1, "nom": "HGR Butembo", "typeEtablissement": "HOPITAL", "adresse": null, "commune": {"id": 1, "nom": "Bulengera"}, "entite": {"id": 50, "nom": "Butembo", "estVille": false}, "province": {"id": 15, "nom": "Nord-Kivu"}}, "lieuNaissanceDomicile": null, "sageFemme": null, "nomMedecin": "Dr Paluku", "poids": 3.2, "dateDelivrance": "2026-11-12"}, {"id": 2, "enfantId": 3, "nomEnfant": "KAHINDO MUHINDO", "enfant": {"id": 3, "nom": "KAHINDO", "postnom": "MUHINDO", "prenom": null, "sexe": "FEMININ", "lieuNaiss": "HGR Butembo", "dateNaissance": "2026-11-11", "heureNaissance": null, "profession": null, "nationalite": null, "communeChefferie": null, "quartierGroup": null, "avenueVillage": null, "celluleLocalite": null, "telephone": null, "email": null, "pere": null, "mere": {"id": 1, "nom": "KAVIRA", "postnom": "MASIKA", "prenom": null, "sexe": "FEMININ", "dateNaissance": "1995-03-02", "statut": "VIVANT"}, "statut": "VIVANT", "situationMatrimoniale": "CELIBATAIRE", "age": 0}, "naissanceDomicile": false, "etablissementSante": {"id": 1, "nom": "HGR Butembo", "typeEtablissement": "HOPITAL", "adresse": null, "commune": {"id": 1, "nom": "Bulengera"}, "entite": {"id": 50, "nom": "Butembo", "estVille": false}, "province": {"id": 15, "nom": "Nord-Kivu"}}, "lieuNaissanceDomicile": null, "sageFemme": null, "nomMedecin": null, "poids": null, "dateDelivrance": "2026-11-12"}, {"id": 3, "enfantId": 4, "nomEnfant": "MASIKA MUHINDO", "enfant": {"id": 4, "nom": "MASIKA", "postnom": "MUHINDO", "prenom": null, "sexe": "FEMININ", "lieuNaiss": "HGR Butembo", "dateNaissance": "2026-11-11", "heureNaissance": null, "profession": null, "nationalite": null, "communeChefferie": null, "quartierGroup": null, "avenueVillage": null, "celluleLocalite": null, "telephone": null, "email": null, "pere": null, "mere": {"id": 1, "nom": "KAVIRA", "postnom": "MASIKA", "prenom": null, "sexe": "FEMININ", "dateNaissance": "1995-03-02", "statut": "VIVANT"}, "statut": "VIVANT", "situationMatrimoniale": "CELIBATAIRE", "age": 0}, "naissanceDomicile": false, "etablissementSante": {"id": 1, "nom": "HGR Butembo", "typeEtablissement": "HOPITAL", "adresse": null, "commune": {"id": 1, "nom": "Bulengera"}, "entite": {"id": 50, "nom": "Butembo", "estVille": false}, "province": {"id": 15, "nom": "Nord-Kivu"}}, "lieuNaissanceDomicile": null, "sageFemme": null, "nomMedecin": null, "poids": null, "dateDelivrance": "2026-11-12"}], "totalElements": 3, "totalPages": 1, "pageNumber": 0, "pageSize": 20, "hasNext": false, "hasPrevious": false, "isFirst": true, "isLast": true}"""
        const val RECHERCHE_PERSONNES = """{"content": [{"id": 1, "nom": "KAVIRA", "postnom": "MASIKA", "prenom": null, "sexe": "FEMININ", "lieuNaiss": null, "dateNaissance": "1995-03-02", "heureNaissance": null, "profession": null, "nationalite": "Congolaise", "communeChefferie": null, "quartierGroup": null, "avenueVillage": null, "celluleLocalite": null, "telephone": "+243990000000", "email": null, "pere": null, "mere": null, "statut": "VIVANT", "situationMatrimoniale": "CELIBATAIRE", "age": 31}], "totalElements": 1, "totalPages": 1, "pageNumber": 0, "pageSize": 10, "hasNext": false, "hasPrevious": false, "isFirst": true, "isLast": true}"""
        const val ERREUR_403 = """{"status": 403, "error": "Forbidden", "message": "La commune « Bulengera » est hors de votre périmètre", "timestamp": "2026-11-12T08:22:44.708159"}"""
    }
}
