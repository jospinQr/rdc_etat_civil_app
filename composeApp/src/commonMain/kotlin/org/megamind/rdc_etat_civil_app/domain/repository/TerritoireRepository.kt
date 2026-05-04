package org.megamind.rdc_etat_civil_app.domain.repository

import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.utilis.Result

interface TerritoireRepository {

    suspend fun getAllProvinceFromServer (): Result<List<Province>>

    fun getProvinceByIdFormLocal(id: Long): Flow<Province>


}