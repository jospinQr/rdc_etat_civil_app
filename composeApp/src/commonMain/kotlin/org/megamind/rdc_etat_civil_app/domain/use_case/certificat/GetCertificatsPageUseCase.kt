package org.megamind.rdc_etat_civil_app.domain.use_case.certificat

import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

/** Une page de certificats, pour le tableau paginé (Premier / Précédent / Suivant / Dernier). */
class GetCertificatsPageUseCase(private val repository: CertificatNaissanceRepository) {
    suspend operator fun invoke(
        page: Int,
        taillePage: Int = 20,
        etablissementId: Long? = null,
        dateDebut: String? = null,
        dateFin: String? = null,
        naissanceDomicile: Boolean? = null
    ): Result<PageResultat<CertificatNaissance>> = repository.getCertificatsPage(
        page.coerceAtLeast(0), taillePage, etablissementId, dateDebut, dateFin, naissanceDomicile
    )
}
