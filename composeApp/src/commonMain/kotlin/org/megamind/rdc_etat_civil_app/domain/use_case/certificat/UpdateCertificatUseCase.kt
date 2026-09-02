package org.megamind.rdc_etat_civil_app.domain.use_case.certificat

import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class UpdateCertificatUseCase(private val repository: CertificatNaissanceRepository) {
    suspend operator fun invoke(id: Long, certificat: CertificatNaissance): Result<CertificatNaissance> {
        return repository.update(id, certificat)
    }
}
