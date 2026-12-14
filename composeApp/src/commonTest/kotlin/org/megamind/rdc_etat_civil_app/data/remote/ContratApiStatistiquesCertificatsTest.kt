package org.megamind.rdc_etat_civil_app.data.remote

import kotlinx.serialization.json.Json
import org.megamind.rdc_etat_civil_app.data.remote.dto.stat.StatistiqueCertificatsDto
import org.megamind.rdc_etat_civil_app.data.remote.dto.stat.toDomain
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.ui.screen.dashBoard.PeriodFilter
import org.megamind.rdc_etat_civil_app.ui.screen.dashBoard.intervalle
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Contrat de `GET statistiques/certificats` (forme produite par StatistiqueCertificatsDto côté API). */
class ContratApiStatistiquesCertificatsTest {

    private val json = Json {
        isLenient = true
        ignoreUnknownKeys = true
    }

    @Test
    fun `reponse complete decodee et mappee`() {
        val stats = json.decodeFromString<StatistiqueCertificatsDto>(REPONSE).toDomain()

        assertEquals("Hôpital Général", stats.nomEtablissement)
        assertEquals(LocalDate.of(2026, 1, 1), stats.periodeDebut)
        assertEquals(3L, stats.totalCertificats)
        assertEquals(1L, stats.actesEtablis)
        assertEquals(2L, stats.enAttenteActe)
        assertEquals(2.65, stats.poidsMoyen)
        assertEquals(2, stats.evolutionMensuelle.size)

        val dernier = stats.derniersCertificats.first()
        assertEquals("BETA P1", dernier.nomEnfant)
        assertEquals(Sexe.FEMININ, dernier.sexe)
        assertEquals(LocalDate.of(2026, 3, 19), dernier.dateNaissance)
        assertTrue(stats.derniersCertificats.last().acteEtabli)
        assertNull(stats.derniersCertificats.last().dateNaissance)
    }

    @Test
    fun `reponse reelle de l'API sur MySQL`() {
        val stats = json.decodeFromString<StatistiqueCertificatsDto>(REPONSE_REELLE).toDomain()

        assertEquals("HGR Butembo", stats.nomEtablissement)
        assertEquals(Triple(3L, 1L, 2L), Triple(stats.totalCertificats, stats.actesEtablis, stats.enAttenteActe))
        assertEquals(12, stats.evolutionMensuelle.size)
        assertEquals(2L, stats.evolutionMensuelle.first { it.periode == "2026-03" }.total)
        assertEquals(listOf(false, false, true, false), stats.derniersCertificats.map { it.acteEtabli })
        assertEquals(Sexe.FEMININ, stats.derniersCertificats[1].sexe)
    }

    @Test
    fun `aucun certificat ni poids - valeurs nulles acceptees`() {
        val stats = json.decodeFromString<StatistiqueCertificatsDto>(REPONSE_VIDE).toDomain()
        assertNull(stats.nomEtablissement)
        assertNull(stats.poidsMoyen)
        assertEquals(0L, stats.totalCertificats)
        assertTrue(stats.derniersCertificats.isEmpty())
    }

    @Test
    fun `intervalles du filtre de periode`() {
        val jour = LocalDate.of(2026, 2, 12)
        assertEquals(LocalDate.of(2026, 2, 6) to jour, PeriodFilter.SEMAINE.intervalle(jour))
        assertEquals(LocalDate.of(2026, 2, 1) to LocalDate.of(2026, 2, 28), PeriodFilter.MOIS.intervalle(jour))
        assertEquals(LocalDate.of(2026, 1, 1) to LocalDate.of(2026, 12, 31), PeriodFilter.ANNEE.intervalle(jour))
    }

    private companion object {
        const val REPONSE = """
        {
          "nomEtablissement": "Hôpital Général",
          "periodeDebut": "2026-01-01",
          "periodeFin": "2026-12-31",
          "totalCertificats": 3,
          "garcons": 2,
          "filles": 1,
          "actesEtablis": 1,
          "enAttenteActe": 2,
          "poidsMoyen": 2.65,
          "faiblePoids": 1,
          "evolutionMensuelle": [
            { "periode": "2026-02", "total": 0, "garcons": 0, "filles": 0 },
            { "periode": "2026-03", "total": 2, "garcons": 1, "filles": 1 }
          ],
          "derniersCertificats": [
            { "id": 12, "nomEnfant": "BETA P1", "sexe": "FEMININ", "dateNaissance": "2026-03-19",
              "dateDelivrance": "2026-03-20", "acteEtabli": false },
            { "id": 11, "nomEnfant": "ALPHA P0", "sexe": "MASCULIN", "dateNaissance": null,
              "dateDelivrance": "2026-03-10", "acteEtabli": true }
          ]
        }
        """

        /** Réponse réelle de l'API (MySQL 8, compte ETABLISSEMENT), capturée le 2026-11-12. */
        const val REPONSE_REELLE = """{"nomEtablissement":"HGR Butembo","periodeDebut":"2026-01-01","periodeFin":"2026-12-31","totalCertificats":3,"garcons":2,"filles":1,"actesEtablis":1,"enAttenteActe":2,"poidsMoyen":2.8,"faiblePoids":1,"evolutionMensuelle":[{"periode":"2026-01","total":0,"garcons":0,"filles":0},{"periode":"2026-02","total":0,"garcons":0,"filles":0},{"periode":"2026-03","total":2,"garcons":1,"filles":1},{"periode":"2026-04","total":0,"garcons":0,"filles":0},{"periode":"2026-05","total":1,"garcons":1,"filles":0},{"periode":"2026-06","total":0,"garcons":0,"filles":0},{"periode":"2026-07","total":0,"garcons":0,"filles":0},{"periode":"2026-08","total":0,"garcons":0,"filles":0},{"periode":"2026-09","total":0,"garcons":0,"filles":0},{"periode":"2026-10","total":0,"garcons":0,"filles":0},{"periode":"2026-11","total":0,"garcons":0,"filles":0},{"periode":"2026-12","total":0,"garcons":0,"filles":0}],"derniersCertificats":[{"id":3,"nomEnfant":"PALUKU MUHINDO","sexe":"MASCULIN","dateNaissance":"2026-05-02","dateDelivrance":"2026-05-02","acteEtabli":false},{"id":2,"nomEnfant":"KAHINDO MUHINDO","sexe":"FEMININ","dateNaissance":"2026-03-20","dateDelivrance":"2026-03-20","acteEtabli":false},{"id":1,"nomEnfant":"KAMBALE MUHINDO","sexe":"MASCULIN","dateNaissance":"2026-03-10","dateDelivrance":"2026-03-10","acteEtabli":true},{"id":4,"nomEnfant":"ANCIEN MUHINDO","sexe":"FEMININ","dateNaissance":"2025-12-28","dateDelivrance":"2025-12-28","acteEtabli":false}]}"""

        const val REPONSE_VIDE = """
        {
          "nomEtablissement": null,
          "periodeDebut": "2026-11-06",
          "periodeFin": "2026-11-12",
          "totalCertificats": 0, "garcons": 0, "filles": 0, "actesEtablis": 0, "enAttenteActe": 0,
          "poidsMoyen": null, "faiblePoids": 0,
          "evolutionMensuelle": [], "derniersCertificats": []
        }
        """
    }
}
