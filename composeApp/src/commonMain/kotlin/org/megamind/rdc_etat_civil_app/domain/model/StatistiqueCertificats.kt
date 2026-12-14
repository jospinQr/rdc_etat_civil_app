package org.megamind.rdc_etat_civil_app.domain.model

import java.time.LocalDate

/** Activité « certificats de naissance » du périmètre de l'utilisateur (tableau de bord de l'établissement). */
data class StatistiqueCertificats(
    val nomEtablissement: String?,
    val periodeDebut: LocalDate,
    val periodeFin: LocalDate,
    val totalCertificats: Long = 0,
    val garcons: Long = 0,
    val filles: Long = 0,
    /** Certificats déjà transformés en acte de naissance par l'officier de l'état civil. */
    val actesEtablis: Long = 0,
    val enAttenteActe: Long = 0,
    /** Poids moyen à la naissance en kg (null si aucun poids saisi). */
    val poidsMoyen: Double? = null,
    /** Naissances de moins de 2,5 kg. */
    val faiblePoids: Long = 0,
    /** Les 12 mois se terminant au mois de fin de période. */
    val evolutionMensuelle: List<CertificatsMois> = emptyList(),
    val derniersCertificats: List<DernierCertificat> = emptyList(),
)

data class CertificatsMois(
    val periode: String, // YYYY-MM
    val total: Long,
    val garcons: Long,
    val filles: Long,
)

data class DernierCertificat(
    val id: Long,
    val nomEnfant: String,
    val sexe: Sexe,
    val dateNaissance: LocalDate?,
    val dateDelivrance: LocalDate,
    val acteEtabli: Boolean,
)
