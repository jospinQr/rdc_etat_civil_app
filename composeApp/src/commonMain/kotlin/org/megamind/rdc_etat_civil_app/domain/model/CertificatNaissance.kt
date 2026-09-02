package org.megamind.rdc_etat_civil_app.domain.model

import java.time.LocalDate

data class CertificatNaissance(
    val id: Long = 0L,
    val enfant: Personne,
    val pere: Personne? = null,
    val mere: Personne? = null,
    val naissanceDomicile: Boolean = false,
    val etablissementSante: EtablissementSante? = null,
    val lieuNaissanceDomicile: String? = null,
    val sageFemme: String? = null,
    val nomMedecin: String? = null,
    val poids: Double? = null, // en kg
    val dateDelivrance: LocalDate = LocalDate.now()
)
