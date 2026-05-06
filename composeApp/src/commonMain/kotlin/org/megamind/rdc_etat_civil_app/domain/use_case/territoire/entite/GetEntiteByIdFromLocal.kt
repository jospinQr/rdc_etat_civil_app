package org.megamind.rdc_etat_civil_app.domain.use_case.territoire.entite

import kotlinx.coroutines.flow.Flow
import org.megamind.rdc_etat_civil_app.domain.model.Entite
import org.megamind.rdc_etat_civil_app.domain.repository.TerritoireRepository

class GetEntiteByIdFromLocal(
    private val repository: TerritoireRepository
) {
    operator fun invoke(id: Long): Flow<Entite?> =
        repository.getEntiteByIdFromLocal(id)
}
