package org.megamind.rdc_etat_civil_app.domain.use_case.etablissement

import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.repository.EtablissementSanteRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class GetEtablissementSanteByIdUseCase(
    private val repository: EtablissementSanteRepository
) {
    suspend operator fun invoke(id: Long): Result<EtablissementSante> = repository.getById(id)
}
