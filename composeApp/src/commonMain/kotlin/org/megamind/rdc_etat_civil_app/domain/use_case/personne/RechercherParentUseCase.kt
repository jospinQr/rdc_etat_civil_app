package org.megamind.rdc_etat_civil_app.domain.use_case.personne

import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.repository.PersonneRepository
import org.megamind.rdc_etat_civil_app.utilis.Result

/**
 * Recherche d'un parent déjà enregistré (mère ou père), pour le désigner par son identifiant
 * plutôt que de le ressaisir et créer un doublon.
 */
class RechercherParentUseCase(private val repository: PersonneRepository) {

    suspend operator fun invoke(nom: String, postnom: String, sexe: Sexe): Result<List<Personne>> {
        val nomNettoye = nom.trim().ifBlank { null }
        val postnomNettoye = postnom.trim().ifBlank { null }
        if (nomNettoye == null && postnomNettoye == null) {
            return Result.Error(IllegalArgumentException("Saisissez au moins le nom ou le postnom"))
        }
        return repository.rechercher(nomNettoye, postnomNettoye, sexe)
    }
}
