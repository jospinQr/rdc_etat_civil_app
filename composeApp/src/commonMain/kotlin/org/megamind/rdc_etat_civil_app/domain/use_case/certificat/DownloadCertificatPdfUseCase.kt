package org.megamind.rdc_etat_civil_app.domain.use_case.certificat

import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class DownloadCertificatPdfUseCase(private val repository: CertificatNaissanceRepository) {
    suspend operator fun invoke(id: Long): Result<ByteArray> {
        return repository.downloadPdf(id)
    }
}
