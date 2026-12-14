package org.megamind.rdc_etat_civil_app.domain.repository

import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.utilis.Result

interface EtablissementSanteRepository {
    suspend fun getById(id: Long): Result<EtablissementSante>

    /** Établissements d'une commune, lus sur le serveur (choix du rattachement d'un compte). */
    suspend fun listerParCommune(communeId: Long): Result<List<EtablissementSante>>
}
