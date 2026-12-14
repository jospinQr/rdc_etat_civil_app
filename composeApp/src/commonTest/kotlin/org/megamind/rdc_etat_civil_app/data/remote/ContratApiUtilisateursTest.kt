package org.megamind.rdc_etat_civil_app.data.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.UtilisateurResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.creerUtilisateurRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.utilisateur.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.paging.PaginatedResponse
import org.megamind.rdc_etat_civil_app.domain.model.RattachementCompte
import org.megamind.rdc_etat_civil_app.domain.model.Role
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Contrat de `/utilisateurs` (UtilisateurDtos.kt côté API). */
class ContratApiUtilisateursTest {

    private val json = Json {
        isLenient = true
        ignoreUnknownKeys = true
    }

    @Test
    fun `page de comptes decodee et mappee`() {
        val page = json.decodeFromString<PaginatedResponse<UtilisateurResponse>>(PAGE)
        assertEquals(2L, page.totalElements)

        val oec = page.content.first().toDomain()
        assertEquals(Role.OEC, oec.role)
        assertTrue(oec.actif)
        assertEquals("Bulengera", oec.commune?.designation)
        assertEquals("Nord-Kivu", oec.province?.designation)
        assertNull(oec.etablissementSante)

        val admin = page.content.last().toDomain()
        assertEquals(Role.ADMIN, admin.role)
        assertFalse(admin.actif)
        assertNull(admin.province)
    }

    @Test
    fun `creation - seuls les champs renseignes sont envoyes`() {
        val corps = json.encodeToString(
            creerUtilisateurRequest("jean", "secret1", Role.OEC, RattachementCompte(communeId = 12))
        )
        val objet = json.parseToJsonElement(corps).jsonObject
        assertEquals("OEC", objet["role"]?.jsonPrimitive?.content)
        assertEquals("secret1", objet["password"]?.jsonPrimitive?.content)
        assertEquals("12", objet["communeId"]?.jsonPrimitive?.content)
        assertFalse("provinceId" in objet)
        assertFalse("etablissementSanteId" in objet)
    }

    private companion object {
        val PAGE = """
            {
              "content": [
                {
                  "id": 3, "username": "jean.muhindo", "role": "OEC", "actif": true,
                  "province": {"id": 1, "designation": "Nord-Kivu"},
                  "entite": {"id": 4, "designation": "Butembo"},
                  "commune": {"id": 12, "designation": "Bulengera"},
                  "etablissementSante": null
                },
                {
                  "id": 1, "username": "admin", "role": "ADMIN", "actif": false,
                  "province": null, "entite": null, "commune": null, "etablissementSante": null
                }
              ],
              "totalElements": 2, "totalPages": 1, "pageNumber": 0, "pageSize": 20,
              "hasNext": false, "hasPrevious": false, "isFirst": true, "isLast": true
            }
        """.trimIndent()
    }
}
