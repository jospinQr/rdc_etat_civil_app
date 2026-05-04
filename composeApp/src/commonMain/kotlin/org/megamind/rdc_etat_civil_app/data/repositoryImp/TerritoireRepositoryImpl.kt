package org.megamind.rdc_etat_civil_app.data.repositoryImp

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.megamind.rdc_etat_civil_app.data.local.dao.ProvinceDao
import org.megamind.rdc_etat_civil_app.data.local.entity.toDomain
import org.megamind.rdc_etat_civil_app.data.local.entity.toEntity
import org.megamind.rdc_etat_civil_app.data.remote.dto.territoire.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.service.TerritoireService
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class TerritoireRepositoryImpl(
    private val dao: ProvinceDao,
    private val service: TerritoireService
) : TerritoireRepository {

    override suspend fun getAllProvinceFromServer(): Result<List<Province>> {

        println("Commentcement")
        return when (val result = service.getAllProvince()) {

            is Result.Error -> {
                println("Error : ${result.e}")
                Result.Error(result.e)
            }
            is Result.Success -> {

                val provinces = result.data.map { it.toDomain() }
                println(provinces)
                dao.save(provinces.map { it.toEntity() })
                Result.Success(provinces)

            }
        }

    }

    override fun getProvinceByIdFormLocal(id: Long): Flow<Province> {

        println("Getting Province $id")
        return dao.getById(id).map { it.toDomain() }
    }


}