package org.megamind.rdc_etat_civil_app.domain.use_case.certificat

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository

class GetCertificatsPagingUseCase(private val repository: CertificatNaissanceRepository) {
    operator fun invoke(pageSize: Int = 20): Flow<PagingData<CertificatNaissance>> {
        return repository.getCertificatsPaging(pageSize)
    }
}
