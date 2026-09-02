package org.megamind.rdc_etat_civil_app.domain.model

data class EtablissementSante(

    val id: Long = 0,
    val nom: String,
    val typeEtablissement: TypeEtablissement = TypeEtablissement.HOPITAL,
    val communeId: Long,
    val adresse: String? = null


)

enum class TypeEtablissement {
    HOPITAL,
    MATERNITE,
    CENTRE_SANTE,
    CLINIQUE
}
