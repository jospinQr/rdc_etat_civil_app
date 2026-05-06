package org.megamind.rdc_etat_civil_app.domain.use_case.territoire.commune

import org.megamind.rdc_etat_civil_app.domain.model.Commune
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class GetAllCommuneAndInsertLocallyUseCase(
    private val repository: TerritoireRepository
) {
    suspend operator fun invoke(): Result<List<Commune>> {
        if (repository.hasCommunesInLocal()) return Result.Success(emptyList())
        return repository.getAllCommuneFromServer()
    }
}
