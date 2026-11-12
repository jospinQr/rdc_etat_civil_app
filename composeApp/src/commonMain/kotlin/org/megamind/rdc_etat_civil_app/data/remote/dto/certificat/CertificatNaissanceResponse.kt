package org.megamind.rdc_etat_civil_app.data.remote.dto.certificat

import java.time.LocalDate
import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.dto.EtablissementSanteResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.PersonneResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.dto.personne.toResponse
import org.megamind.rdc_etat_civil_app.data.remote.dto.toDomain
import org.megamind.rdc_etat_civil_app.data.remote.dto.toResponse
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante

@Serializable
data class CertificatNaissanceResponse(
    val id: Long = 0L,
    val enfant: PersonneResponse,
    val naissanceDomicile: Boolean = false,
    val etablissementSante: EtablissementSanteResponse? = null,
    val lieuNaissanceDomicile: String? = null,
    val sageFemme: String? = null,
    val nomMedecin: String? = null,
    val poids: Double? = null,
    @Serializable(LocalDateSerializer::class)
    val dateDelivrance: LocalDate
)

fun CertificatNaissance.toResponse(): CertificatNaissanceResponse = CertificatNaissanceResponse(
    id = id,
    enfant = enfant.toResponse(),
    naissanceDomicile = naissanceDomicile,
    etablissementSante = etablissementSante?.toResponse(),
    lieuNaissanceDomicile = lieuNaissanceDomicile,
    sageFemme = sageFemme,
    nomMedecin = nomMedecin,
    poids = poids,
    dateDelivrance = dateDelivrance
)

fun CertificatNaissanceResponse.toDomain(
    etablissementSanteFallback: EtablissementSante? = null
): CertificatNaissance = CertificatNaissance(
    id = id,
    enfant = enfant.toDomain(),
    pere = enfant.pere?.toDomain(),
    mere = enfant.mere?.toDomain(),
    naissanceDomicile = naissanceDomicile,
    etablissementSante = etablissementSante?.toDomain(etablissementSanteFallback?.communeId)
        ?: etablissementSanteFallback?.takeIf { !naissanceDomicile },
    lieuNaissanceDomicile = lieuNaissanceDomicile,
    sageFemme = sageFemme,
    nomMedecin = nomMedecin,
    poids = poids,
    dateDelivrance = dateDelivrance
)
