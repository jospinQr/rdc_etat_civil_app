package org.megamind.rdc_etat_civil_app.data.repositoryImp

import org.megamind.rdc_etat_civil_app.data.local.dao.EtablissementSanteDao
import org.megamind.rdc_etat_civil_app.data.local.entity.toDomain
import org.megamind.rdc_etat_civil_app.data.local.entity.toEntity
import org.megamind.rdc_etat_civil_app.data.remote.dto.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.service.EtablissementSanteService
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.repository.EtablissementSanteRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class EtablissementSanteRepositoryImpl(
    private val dao: EtablissementSanteDao,
    private val service: EtablissementSanteService
) : EtablissementSanteRepository {

    override suspend fun getById(id: Long): Result<EtablissementSante> {
        dao.getEtablissementById(id)?.let { return Result.Success(it.toDomain()) }

        return when (val result = service.getById(id)) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> {
                val etablissement = result.data.toDomain()
                if (etablissement.communeId <= 0L) {
                    return Result.Error(
                        IllegalStateException("La commune de l'etablissement de sante est absente")
                    )
                }
                dao.upsertEtablissement(etablissement.toEntity(isSynced = true))
                Result.Success(etablissement)
            }
        }
    }

    // L'API renvoie la commune sous forme d'objet : l'identifiant connu sert de valeur de repli.
    override suspend fun listerParCommune(communeId: Long): Result<List<EtablissementSante>> =
        when (val result = service.listerParCommune(communeId)) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(result.data.map { it.toDomain(communeIdFallback = communeId) })
        }
}
