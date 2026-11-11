package org.megamind.rdc_etat_civil_app.data.remote.dto.certificat

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.EnfantRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.ParentRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.toEnfantRequest
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.toParentRequest
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import java.time.LocalDate

@Serializable
data class CertificatNaissanceCompletRequest(
    val naissanceDomicile: Boolean = false,
    val etablissementSanteId: Long? = null,
    // Commune de naissance (domicile) : facultative, déduite par l'API de l'établissement ou du compte
    val communeId: Long? = null,
    val lieuNaissanceDomicile: String? = null,
    val sageFemme: String? = null,
    val nomMedecin: String? = null,
    val poids: Double? = null,
    @Serializable(LocalDateSerializer::class)
    val dateDelivrance: LocalDate = LocalDate.now(),
    val enfant: EnfantRequest,
    val pere: ParentRequest? = null,
    val mere: ParentRequest? = null
)

@Serializable
data class CertificatNaissanceRequest(
    val enfantId: Long,
    val naissanceDomicile: Boolean = false,
    val etablissementSanteId: Long? = null,
    val communeId: Long? = null,
    val sageFemme: String? = null,
    val nomMedecin: String? = null,
    val poids: Double? = null,
    @Serializable(LocalDateSerializer::class)
    val dateDelivrance: LocalDate
)


fun CertificatNaissance.toCompletRequest(): CertificatNaissanceCompletRequest = CertificatNaissanceCompletRequest(
    naissanceDomicile = naissanceDomicile,
    etablissementSanteId = etablissementSante?.id,
    lieuNaissanceDomicile = lieuNaissanceDomicile,
    sageFemme = sageFemme,
    nomMedecin = nomMedecin,
    poids = poids,
    dateDelivrance = dateDelivrance,
    enfant = enfant.toEnfantRequest(),
    pere = pere?.toParentRequest(),
    mere = mere?.toParentRequest()
)

fun CertificatNaissance.toRequest(): CertificatNaissanceRequest = CertificatNaissanceRequest(
    enfantId = enfant.id,
    naissanceDomicile = naissanceDomicile,
    etablissementSanteId = etablissementSante?.id,
    sageFemme = sageFemme,
    nomMedecin = nomMedecin,
    poids = poids,
    dateDelivrance = dateDelivrance
)
