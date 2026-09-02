package org.megamind.rdc_etat_civil_app.domain.use_case.certificat

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository

class SearchCertificatsPagingUseCase(private val repository: CertificatNaissanceRepository) {
    operator fun invoke(
        etablissementId: Long? = null,
        dateDebut: String? = null,
        dateFin: String? = null,
        naissanceDomicile: Boolean? = null,
        pageSize: Int = 20
    ): Flow<PagingData<CertificatNaissance>> {
        return repository.searchCertificatsPaging(
            etablissementId = etablissementId,
            dateDebut = dateDebut,
            dateFin = dateFin,
            naissanceDomicile = naissanceDomicile,
            pageSize = pageSize
        )
    }
}
