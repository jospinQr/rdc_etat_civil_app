package org.megamind.rdc_etat_civil_app.domain.use_case.territoire.province

import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository

class GetProvinceByIdUseCase(
    private val repository: TerritoireRepository
) {
    operator  fun invoke(id: Long): Flow<Province?> = repository.getProvinceByIdFormLocal(id)
}
