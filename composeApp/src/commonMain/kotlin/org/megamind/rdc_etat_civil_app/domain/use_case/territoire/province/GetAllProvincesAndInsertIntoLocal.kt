package org.megamind.rdc_etat_civil_app.domain.use_case.territoire.province

import org.megamind.rdc_etat_civil_app.domain.model.Province
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class GetAllProvincesAndInsertIntoLocal(
    private val repository: TerritoireRepository
) {
    suspend operator fun invoke(): Result<List<Province>> {
        if (repository.hasProvincesInLocal()) return Result.Success(emptyList())
        return repository.getAllProvinceFromServer()
    }
}
