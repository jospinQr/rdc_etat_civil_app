package org.megamind.rdc_etat_civil_app.domain.model

import java.time.LocalDate


data class ActeMariage(

    val id: Long = 0L,
    val numeroActe: String,
    val epouxId: Long,
    val epouseId: Long,
    val communeId: Long,
    val lieuMariage: String,
    val regimeMatrimonial: RegimeMatrimonial,
    val officier: String,
    val temoin1: String? = null,
    val temoin2: String? = null,


    )


enum class RegimeMatrimonial {
    COMMUNAUTE_LEGALE,           // Communauté légale (régime par défaut)
    COMMUNAUTE_UNIVERSELLE,      // Communauté universelle
    SEPARATION_BIENS,            // Séparation de biens
    PARTICIPATION_AUX_ACQUETS,   // Participation aux acquêts
    COMMUNAUTE_REDUITE_AUX_ACQUETS, // Communauté réduite aux acquêts
    REGIME_MIXTE,                // Régime mixte
    CONVENTION_PARTICULIERE,     // Convention particulière
    INCONNU                      // Statut inconnu
}
