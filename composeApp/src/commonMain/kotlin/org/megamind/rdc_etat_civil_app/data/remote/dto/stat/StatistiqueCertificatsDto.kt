package org.megamind.rdc_etat_civil_app.data.remote.dto.stat

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.data.remote.kserializer.LocalDateSerializer
import org.megamind.rdc_etat_civil_app.domain.model.CertificatsMois
import org.megamind.rdc_etat_civil_app.domain.model.DernierCertificat
import org.megamind.rdc_etat_civil_app.domain.model.Sexe
import org.megamind.rdc_etat_civil_app.domain.model.StatistiqueCertificats
import java.time.LocalDate

/** Réponse de `GET statistiques/certificats`. */
@Serializable
data class StatistiqueCertificatsDto(
    val nomEtablissement: String? = null,
    @Serializable(with = LocalDateSerializer::class)
    val periodeDebut: LocalDate,
    @Serializable(with = LocalDateSerializer::class)
    val periodeFin: LocalDate,
    val totalCertificats: Long = 0,
    val garcons: Long = 0,
    val filles: Long = 0,
    val actesEtablis: Long = 0,
    val enAttenteActe: Long = 0,
    val poidsMoyen: Double? = null,
    val faiblePoids: Long = 0,
    val evolutionMensuelle: List<CertificatsMoisDto> = emptyList(),
    val derniersCertificats: List<DernierCertificatDto> = emptyList(),
)

@Serializable
data class CertificatsMoisDto(
    val periode: String,
    val total: Long = 0,
    val garcons: Long = 0,
    val filles: Long = 0,
)

@Serializable
data class DernierCertificatDto(
    val id: Long,
    val nomEnfant: String,
    val sexe: String,
    @Serializable(with = LocalDateSerializer::class)
    val dateNaissance: LocalDate? = null,
    @Serializable(with = LocalDateSerializer::class)
    val dateDelivrance: LocalDate,
    val acteEtabli: Boolean = false,
)

fun StatistiqueCertificatsDto.toDomain() = StatistiqueCertificats(
    nomEtablissement = nomEtablissement,
    periodeDebut = periodeDebut,
    periodeFin = periodeFin,
    totalCertificats = totalCertificats,
    garcons = garcons,
    filles = filles,
    actesEtablis = actesEtablis,
    enAttenteActe = enAttenteActe,
    poidsMoyen = poidsMoyen,
    faiblePoids = faiblePoids,
    evolutionMensuelle = evolutionMensuelle.map { CertificatsMois(it.periode, it.total, it.garcons, it.filles) },
    derniersCertificats = derniersCertificats.map { it.toDomain() },
)

fun DernierCertificatDto.toDomain() = DernierCertificat(
    id = id,
    nomEnfant = nomEnfant,
    sexe = if (sexe.equals("FEMININ", ignoreCase = true)) Sexe.FEMININ else Sexe.MASCULIN,
    dateNaissance = dateNaissance,
    dateDelivrance = dateDelivrance,
    acteEtabli = acteEtabli,
)
