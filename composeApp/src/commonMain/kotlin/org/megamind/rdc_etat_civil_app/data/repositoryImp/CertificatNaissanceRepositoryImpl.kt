package org.megamind.rdc_etat_civil_app.data.repositoryImp

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.data.remote.dto.certificat.toCompletRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.certificat.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.dto.certificat.toRequest
import org.megamind.rdc_etat_civil_app.data.remote.paging.GenericPagingSource
import org.megamind.rdc_etat_civil_app.data.remote.service.CertificatNaissanceService
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.model.utils.PageResultat
import org.megamind.rdc_etat_civil_app.domain.repository.CertificatNaissanceRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class CertificatNaissanceRepositoryImpl(
    private val service: CertificatNaissanceService
) : CertificatNaissanceRepository {

    override suspend fun createCertificatNaissance(certificat: CertificatNaissance): Result<CertificatNaissance> {
        return when (val result = service.createCertificatNaissance(certificat.toCompletRequest())) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(result.data.toDomain(certificat.etablissementSante))
        }
    }

    override suspend fun createSimple(certificat: CertificatNaissance): Result<CertificatNaissance> {
        return when (val result = service.createSimple(certificat.toRequest())) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(result.data.toDomain(certificat.etablissementSante))
        }
    }

    override suspend fun update(id: Long, certificat: CertificatNaissance): Result<CertificatNaissance> {
        return when (val result = service.update(id, certificat.toRequest())) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(result.data.toDomain(certificat.etablissementSante))
        }
    }

    override suspend fun delete(id: Long): Result<Unit> {
        return when (val result = service.delete(id)) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(Unit)
        }
    }

    override suspend fun getById(id: Long): Result<CertificatNaissance?> {
        return when (val result = service.getById(id)) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(result.data.toDomain())
        }
    }

    override suspend fun getByChildId(id: Long): Result<CertificatNaissance?> {
        return when (val result = service.getbyChildId(id)) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(result.data.toDomain())
        }
    }

    override suspend fun getCertificatsPage(
        page: Int,
        taillePage: Int,
        etablissementId: Long?,
        dateDebut: String?,
        dateFin: String?,
        naissanceDomicile: Boolean?
    ): Result<PageResultat<CertificatNaissance>> {
        val sansCritere = etablissementId == null && dateDebut == null && dateFin == null && naissanceDomicile == null
        val result = if (sansCritere) {
            service.getAll(page, taillePage)
        } else {
            service.search(etablissementId, dateDebut, dateFin, naissanceDomicile, page, taillePage)
        }
        return when (result) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(
                PageResultat(
                    elements = result.data.content.map { it.toDomain() },
                    page = result.data.pageNumber,
                    taillePage = result.data.pageSize,
                    totalElements = result.data.totalElements,
                    totalPages = result.data.totalPages
                )
            )
        }
    }

    override fun getCertificatsPaging(pageSize: Int): Flow<PagingData<CertificatNaissance>> {
        return Pager(
            config = PagingConfig(pageSize = pageSize, enablePlaceholders = false),
            pagingSourceFactory = {
                GenericPagingSource(
                    mapper = { it.toDomain() },
                    load = { page, size -> service.getAll(page, size) }
                )
            }
        ).flow
    }

    override fun searchCertificatsPaging(
        etablissementId: Long?,
        dateDebut: String?,
        dateFin: String?,
        naissanceDomicile: Boolean?,
        pageSize: Int
    ): Flow<PagingData<CertificatNaissance>> {
        return Pager(
            config = PagingConfig(pageSize = pageSize, enablePlaceholders = false),
            pagingSourceFactory = {
                GenericPagingSource(
                    mapper = { it.toDomain() },
                    load = { page, size ->
                        service.search(
                            etablissementId = etablissementId,
                            dateDebut = dateDebut,
                            dateFin = dateFin,
                            naissanceDomicile = naissanceDomicile,
                            page = page,
                            size = size
                        )
                    }
                )
            }
        ).flow
    }

    override suspend fun downloadPdf(id: Long): Result<ByteArray> {
        return when (val result = service.downloadPdf(id)) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(result.data)
        }
    }
}
