package org.megamind.rdc_etat_civil_app.domain.repository

import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.utilis.Result

interface EtablissementSanteRepository {
    suspend fun getById(id: Long): Result<EtablissementSante>
}
