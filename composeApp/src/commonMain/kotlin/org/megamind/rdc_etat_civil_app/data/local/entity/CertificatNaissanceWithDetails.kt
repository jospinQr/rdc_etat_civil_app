package org.megamind.rdc_etat_civil_app.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance

data class CertificatNaissanceWithDetails(
    @Embedded val certificat: CertificatNaissanceEntity,

    @Relation(
        parentColumn = "enfantId",
        entityColumn = "id"
    )
    val enfant: PersonneEntity,

    @Relation(
        parentColumn = "pereId",
        entityColumn = "id"
    )
    val pere: PersonneEntity?,

    @Relation(
        parentColumn = "mereId",
        entityColumn = "id"
    )
    val mere: PersonneEntity?,

    @Relation(
        parentColumn = "etablissementSanteId",
        entityColumn = "id"
    )
    val etablissementSante: EtablissementSanteEntity?
)

fun CertificatNaissanceWithDetails.toDomain(): CertificatNaissance = CertificatNaissance(
    id = certificat.id,
    enfant = enfant.toDomain(),
    pere = pere?.toDomain(),
    mere = mere?.toDomain(),
    naissanceDomicile = certificat.naissanceDomicile,
    etablissementSante = etablissementSante?.toDomain(),
    lieuNaissanceDomicile = certificat.lieuNaissanceDomicile,
    sageFemme = certificat.sageFemme,
    nomMedecin = certificat.nomMedecin,
    poids = certificat.poids,
    dateDelivrance = certificat.dateDelivrance
)
