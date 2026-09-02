package org.megamind.rdc_etat_civil_app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import org.megamind.rdc_etat_civil_app.domain.model.CertificatNaissance

@Entity(
    tableName = "certificats_naissance",
    foreignKeys = [
        ForeignKey(
            entity = PersonneEntity::class,
            parentColumns = ["id"],
            childColumns = ["enfantId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PersonneEntity::class,
            parentColumns = ["id"],
            childColumns = ["pereId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = PersonneEntity::class,
            parentColumns = ["id"],
            childColumns = ["mereId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = EtablissementSanteEntity::class,
            parentColumns = ["id"],
            childColumns = ["etablissementSanteId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("enfantId"),
        Index("pereId"),
        Index("mereId"),
        Index("etablissementSanteId")
    ]
)
data class CertificatNaissanceEntity(
    @PrimaryKey val id: Long,
    val enfantId: Long,
    val pereId: Long?,
    val mereId: Long?,
    val naissanceDomicile: Boolean,
    val etablissementSanteId: Long?,
    val lieuNaissanceDomicile: String?,
    val sageFemme: String?,
    val nomMedecin: String?,
    val poids: Double?,
    val dateDelivrance: LocalDate,
    val isSynced: Boolean = false
)

fun CertificatNaissance.toEntity(isSynced: Boolean = false): CertificatNaissanceEntity = CertificatNaissanceEntity(
    id = id,
    enfantId = enfant.id,
    pereId = pere?.id,
    mereId = mere?.id,
    naissanceDomicile = naissanceDomicile,
    etablissementSanteId = etablissementSante?.id,
    lieuNaissanceDomicile = lieuNaissanceDomicile,
    sageFemme = sageFemme,
    nomMedecin = nomMedecin,
    poids = poids,
    dateDelivrance = dateDelivrance,
    isSynced = isSynced
)
