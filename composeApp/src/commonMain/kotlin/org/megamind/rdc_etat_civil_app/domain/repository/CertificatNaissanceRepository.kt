package org.megamind.rdc_etat_civil_app.domain.repository

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.utilis.Result

interface CertificatNaissanceRepository {

    suspend fun createCertificatNaissance(certificat: CertificatNaissance): Result<CertificatNaissance>

    suspend fun createSimple(certificat: CertificatNaissance): Result<CertificatNaissance>

    suspend fun update(id: Long, certificat: CertificatNaissance): Result<CertificatNaissance>

    suspend fun delete(id: Long): Result<Unit>

    suspend fun getById(id: Long): Result<CertificatNaissance?>

    suspend fun getByChildId(id: Long): Result<CertificatNaissance?>

    /**
     * Paging 3 source for all birth certificates
     */
    fun getCertificatsPaging(pageSize: Int = 20): Flow<PagingData<CertificatNaissance>>

    /**
     * Paging 3 source for searched birth certificates
     */
    fun searchCertificatsPaging(
        etablissementId: Long? = null,
        dateDebut: String? = null,
        dateFin: String? = null,
        naissanceDomicile: Boolean? = null,
        pageSize: Int = 20
    ): Flow<PagingData<CertificatNaissance>>

    /**
     * Une page de certificats (pagination à la page : premier, précédent, suivant, dernier).
     * Sans critère : tous les certificats du périmètre ; avec critères : recherche.
     */
    suspend fun getCertificatsPage(
        page: Int,
        taillePage: Int = 20,
        etablissementId: Long? = null,
        dateDebut: String? = null,
        dateFin: String? = null,
        naissanceDomicile: Boolean? = null
    ): Result<PageResultat<CertificatNaissance>>

    suspend fun downloadPdf(id: Long): Result<ByteArray>
}
