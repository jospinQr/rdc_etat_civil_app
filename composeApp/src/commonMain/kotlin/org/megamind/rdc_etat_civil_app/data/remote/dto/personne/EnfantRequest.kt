package org.megamind.rdc_etat_civil_app.data.remote.dto.personne

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalTimeSerializer
import org.megamind.rdc_etat_civil_app.domain.model.Personne
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import java.time.LocalDate
import java.time.LocalTime

@Serializable
data class EnfantRequest(
    val nom: String,
    val postnom: String,
    val prenom: String? = null,
    val sexe: Sexe,
    @Serializable(LocalDateSerializer::class)
    val dateNaissance: LocalDate,
    @Serializable(LocalTimeSerializer::class)
    val heureNaissance: LocalTime? = null,
    val lieuNaissance: String? = null
)


fun Personne.toEnfantRequest(): EnfantRequest = EnfantRequest(
    nom = nom,
    postnom = postnom,
    prenom = prenom,
    sexe = sexe,
    dateNaissance = dateNaissance ?: LocalDate.now(), // Fallback if null, though backend says NotNull
    heureNaissance = heureNaissance,
    lieuNaissance = lieuNaiss
)

