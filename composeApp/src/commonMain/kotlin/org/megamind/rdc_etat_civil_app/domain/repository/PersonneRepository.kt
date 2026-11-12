package org.megamind.rdc_etat_civil_app.domain.repository

import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.utilis.Result

interface PersonneRepository {
    suspend fun rechercher(nom: String?, postnom: String?, sexe: Sexe?, limite: Int = 10): Result<List<Personne>>
}
