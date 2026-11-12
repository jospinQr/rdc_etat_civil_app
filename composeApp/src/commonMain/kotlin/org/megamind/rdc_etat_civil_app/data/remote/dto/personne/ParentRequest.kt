package org.megamind.rdc_etat_civil_app.data.remote.dto.personne

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import java.time.LocalDate

@Serializable
data class ParentRequest(
    val id: Long? = null,
    val nom: String? = null,
    val postnom: String? = null,
    val prenom: String? = null,
    val sexe: Sexe? = null,
    @Serializable(LocalDateSerializer::class)
    val dateNaissance: LocalDate? = null,
    val profession: String? = null,
    val nationalite: String? = null,
    val telephone: String? = null
)


fun Personne.toParentRequest(): ParentRequest = ParentRequest(
    id = id.takeIf { it > 0L },
    nom = nom,
    postnom = postnom,
    prenom = prenom,
    sexe = sexe,
    dateNaissance = dateNaissance,
    profession = profession,
    nationalite = nationalite,
    telephone = telephone
)