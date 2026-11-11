package org.megamind.rdc_etat_civil_app.data.remote.dto

import kotlinx.serialization.Serializable
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.model.TypeEtablissement


@Serializable
data class EtablissementSanteResponse(
    val id: Long = 0,
    val nom: String,
    val typeEtablissement: TypeEtablissement,
    val communeId: Long? = null,
    val adresse: String? = null
)


fun EtablissementSante.toResponse(): EtablissementSanteResponse = EtablissementSanteResponse(
    id = id,
    nom = nom,
    typeEtablissement = typeEtablissement,
    communeId = communeId,
    adresse = adresse
)

fun EtablissementSanteResponse.toDomain(communeIdFallback: Long? = null): EtablissementSante = EtablissementSante(
    id = id,
    nom = nom,
    typeEtablissement = typeEtablissement,
    communeId = communeId ?: communeIdFallback ?: 0L,
    adresse = adresse
)
