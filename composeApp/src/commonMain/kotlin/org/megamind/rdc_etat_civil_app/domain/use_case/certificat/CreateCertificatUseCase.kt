package org.megamind.rdc_etat_civil_app.domain.use_case.certificat

import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class CreateCertificatUseCase(private val repository: CertificatNaissanceRepository) {
    suspend operator fun invoke(certificat: CertificatNaissance, isComplet: Boolean = true): Result<CertificatNaissance> {
        return if (isComplet) {
            repository.createCertificatNaissance(certificat)
        } else {
            repository.createSimple(certificat)
        }
    }
}
