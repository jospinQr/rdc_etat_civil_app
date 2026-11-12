package org.megamind.rdc_etat_civil_app.domain.model.utils

/**
 * Une page de résultats, pour une pagination à la page (Premier / Précédent / Suivant / Dernier).
 * [page] commence à 0, comme côté Spring.
 */
data class PageResultat<T>(
    val elements: List<T> = emptyList(),
    val page: Int = 0,
    val taillePage: Int = 20,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
) {
    val estPremiere: Boolean get() = page <= 0
    val estDerniere: Boolean get() = totalPages == 0 || page >= totalPages - 1
    val dernierePage: Int get() = (totalPages - 1).coerceAtLeast(0)

    /** Rang (à partir de 1) du premier et du dernier élément affichés, pour « 21 – 40 sur 57 ». */
    val premierRang: Long get() = if (elements.isEmpty()) 0 else page.toLong() * taillePage + 1
    val dernierRang: Long get() = if (elements.isEmpty()) 0 else page.toLong() * taillePage + elements.size
}
