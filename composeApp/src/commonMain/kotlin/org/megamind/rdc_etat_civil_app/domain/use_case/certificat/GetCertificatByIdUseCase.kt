package org.megamind.rdc_etat_civil_app.domain.use_case.certificat

import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class GetCertificatByIdUseCase(private val repository: CertificatNaissanceRepository) {
    suspend operator fun invoke(id: Long): Result<CertificatNaissance?> {
        return repository.getById(id)
    }
}
