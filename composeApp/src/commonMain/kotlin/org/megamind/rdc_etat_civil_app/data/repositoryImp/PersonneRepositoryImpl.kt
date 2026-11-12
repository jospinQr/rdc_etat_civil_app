package org.megamind.rdc_etat_civil_app.data.repositoryImp

import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.service.PersonneService
import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.repository.PersonneRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

class PersonneRepositoryImpl(private val service: PersonneService) : PersonneRepository {

    override suspend fun rechercher(nom: String?, postnom: String?, sexe: Sexe?, limite: Int): Result<List<Personne>> {
        return when (val result = service.rechercher(nom, postnom, sexe, page = 0, size = limite)) {
            is Result.Error -> Result.Error(result.e)
            is Result.Success -> Result.Success(result.data.content.map { it.toDomain() })
        }
    }
}
