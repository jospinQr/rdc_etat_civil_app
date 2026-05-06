package org.megamind.rdc_etat_civil_app.data.repositoryImp

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.megamind.rdc_etat_civil_app.data.local.dao.TerritoireDao
import org.megamind.rdc_etat_civil_app.data.local.entity.toDomain
import org.megamind.rdc_etat_civil_app.data.local.entity.toEntity
import org.megamind.rdc_etat_civil_app.data.remote.dto.territoire.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.service.TerritoireService
import org.megamind.rdc_etat_civil_app.domain.model.Commune
import org.megamind.rdc_etat_civil_app.domain.model.Entite
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository
import org.megamind.rdc_etat_civil_app.utilis.Result
import kotlin.collections.map

class TerritoireRepositoryImpl(
    private val dao: TerritoireDao, private val service: TerritoireService
) : TerritoireRepository {

    override suspend fun getAllProvinceFromServer(): Result<List<Province>> {

        return when (val result = service.getAllProvince()) {

            is Result.Error -> {
                Result.Error(result.e)
            }

            is Result.Success -> {
                val provinces = result.data.map { it.toDomain() }
                dao.saveProvinces(provinces.map { it.toEntity() })
                Result.Success(provinces)
            }
        }

    }

    override fun getProvinceByIdFormLocal(id: Long): Flow<Province?> =
        dao.getProvinceById(id).map { it?.toDomain() }

    override suspend fun getAllEntiteFromServer(): Result<List<Entite>> {

        return when (val result = service.getAllEntite()) {

            is Result.Error -> {
                Result.Error(result.e)
            }

            is Result.Success -> {
                val entites = result.data.map { it.toDomain() }
                dao.saveEntite(entites.map { it.toEntity() })
                Result.Success(entites)
            }
        }
    }

    override fun getEntiteByIdFromLocal(id: Long): Flow<Entite?> =
        dao.getEntiteById(id).map { it?.toDomain() }


    override suspend fun getAllCommuneFromServer(): Result<List<Commune>> {


        return when (val result = service.getAllCommune()) {

            is Result.Error -> {
                Result.Error(result.e)
            }

            is Result.Success -> {
                val communes = result.data.map { it.toDomain() }
                dao.saveCommune(communes.map { it.toEntity() })
                Result.Success(communes)
            }
        }
    }

    override fun getCommuneByIdFromLocal(id: Long): Flow<Commune?> =
        dao.getCommuneByid(id).map { it?.toDomain() }

    override suspend fun hasProvincesInLocal(): Boolean = dao.countProvinces() > 0

    override suspend fun hasEntitesInLocal(): Boolean = dao.countEntites() > 0

    override suspend fun hasCommunesInLocal(): Boolean = dao.countCommunes() > 0

}
