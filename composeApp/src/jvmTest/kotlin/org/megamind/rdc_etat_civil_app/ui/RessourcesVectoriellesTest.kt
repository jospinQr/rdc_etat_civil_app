package org.megamind.rdc_etat_civil_app.ui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Les vecteurs de `composeResources` sont lus par le parseur Compose Multiplatform, qui ne connaît
 * pas les références Android (`@android:color/…`, `?attr/…`) : sur desktop, elles font planter
 * l'écran qui affiche l'icône (« Invalid color value »). Couleurs littérales uniquement.
 */
class RessourcesVectoriellesTest {

    private val referenceAndroid = Regex("""="[@?][^"]*"""")

    @Test
    fun `les vecteurs n utilisent aucune reference propre a Android`() {
        val dossier = File("src/commonMain/composeResources/drawable")
        assertTrue(dossier.isDirectory, "Dossier introuvable : ${dossier.absolutePath}")

        val fautifs = dossier.listFiles { f -> f.extension == "xml" }.orEmpty()
            .flatMap { fichier ->
                referenceAndroid.findAll(fichier.readText()).map { "${fichier.name} : ${it.value}" }
            }

        assertTrue(fautifs.isEmpty(), "Références Android non supportées :\n" + fautifs.joinToString("\n"))
    }
}
