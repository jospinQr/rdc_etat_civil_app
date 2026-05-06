package org.megamind.rdc_etat_civil_app.domain.use_case.territoire.entite

import org.megamind.rdc_etat_civil_app.domain.model.Entite
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class GetAllEntiteAndInsertLocallyUseCase(
    private val repository: TerritoireRepository
) {
    suspend operator fun invoke(): Result<List<Entite>> {
        if (repository.hasEntitesInLocal()) return Result.Success(emptyList())
        return repository.getAllEntiteFromServer()
    }
}
