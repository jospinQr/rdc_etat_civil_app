package org.megamind.rdc_etat_civil_app.domain.model

import java.time.LocalDate
import java.time.LocalTime

data class Personne(
    val id: Long,
    val nom: String,
    val postnom: String,
    val prenom: String?,
    val sexe: Sexe,
    val lieuNaiss: String?,
    val dateNaissance: LocalDate?,
    val heureNaissance: LocalTime?,
    val profession: String?,
    val nationalite: String?,
    val communeChefferie: String?,
    val quartierGroup: String?,
    val avenueVillage: String?,
    val celluleLocalite: String?,
    val telephone: String?,
    val email: String?,
    val pereId: Long?,
    val mereId: Long?,
    val statut: StatutPersonne,
    val situationMatrimoniale: SituationMatrimoniale,
    val age: Int? = null // Calculé automatiquement
)


enum class Sexe {
    MASCULIN, FEMININ
}

enum class StatutPersonne {
    VIVANT, DECEDE, INCONNU
}

enum class SituationMatrimoniale {
    CELIBATAIRE, MARIE, VEUF, DIVORCE, SEPARE
}
