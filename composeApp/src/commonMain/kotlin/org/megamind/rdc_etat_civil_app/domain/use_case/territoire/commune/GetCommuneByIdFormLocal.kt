package org.megamind.rdc_etat_civil_app.domain.use_case.territoire.commune

import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.domain.model.Commune
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository

class GetCommuneByIdFormLocal(
    private val repository: TerritoireRepository
) {
    operator fun invoke(id: Long): Flow<Commune?> =
        repository.getCommuneByIdFromLocal(id)
}
