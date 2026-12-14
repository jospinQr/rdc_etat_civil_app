package org.megamind.rdc_etat_civil_app.ui.screen.utilisateur

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.domain.model.RattachementCompte
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ReferentielTerritorial
import java.security.SecureRandom

// ------------------------------------------------------------------------------- Rôles

/**
 * Niveau territorial auquel un compte est rattaché, du plus large au plus fin.
 * Reflète `RattachementResolver` côté backend : seul le niveau du rôle est exigé,
 * les niveaux supérieurs sont déduits par le serveur.
 */
enum class NiveauRattachement(val libelle: String) {
    AUCUN("Aucun"),
    PROVINCE("Province"),
    ENTITE("Entité"),
    COMMUNE("Commune"),
    ETABLISSEMENT("Établissement"),
}

/** Les quatre échelons affichés dans l'échelle de rattachement. */
val echelonsRattachement = NiveauRattachement.entries - NiveauRattachement.AUCUN

val Role.niveauRattachement: NiveauRattachement
    get() = when (this) {
        Role.ADMIN -> NiveauRattachement.AUCUN
        Role.CD -> NiveauRattachement.PROVINCE
        Role.CB -> NiveauRattachement.ENTITE
        Role.OEC, Role.AGENT_RECUPERATION -> NiveauRattachement.COMMUNE
        Role.ETABLISSEMENT -> NiveauRattachement.ETABLISSEMENT
    }

/** Ce que fait la personne, en une phrase, pour aider l'administrateur à choisir le rôle. */
val Role.mission: String
    get() = when (this) {
        Role.ADMIN -> "Gère les comptes et la configuration. Voit les données de tout le pays."
        Role.OEC -> "Établit les actes de naissance à partir des certificats, et les actes de mariage et de décès."
        Role.CB -> "Supervise les bureaux et les agents de son entité."
        Role.CD -> "Suit l'activité et les statistiques de toute sa province."
        Role.ETABLISSEMENT -> "Enregistre les naissances survenues dans l'établissement et délivre les certificats."
        Role.AGENT_RECUPERATION -> "Recense sur le terrain les enfants sans acte de naissance après le délai légal."
    }

/** Ressort exigé, formulé pour la carte du rôle. */
val Role.ressort: String
    get() = when (niveauRattachement) {
        NiveauRattachement.AUCUN -> "Tout le territoire national"
        NiveauRattachement.PROVINCE -> "Rattaché à une province"
        NiveauRattachement.ENTITE -> "Rattaché à une entité"
        NiveauRattachement.COMMUNE -> "Rattaché à une commune"
        NiveauRattachement.ETABLISSEMENT -> "Rattaché à un établissement de santé"
    }

val Role.icone: ImageVector
    get() = when (this) {
        Role.ADMIN -> Icons.Rounded.AdminPanelSettings
        Role.OEC -> Icons.Rounded.HistoryEdu
        Role.CB -> Icons.Rounded.BusinessCenter
        Role.CD -> Icons.Rounded.AccountTree
        Role.ETABLISSEMENT -> Icons.Rounded.LocalHospital
        Role.AGENT_RECUPERATION -> Icons.Rounded.TravelExplore
    }

/**
 * Teinte d'un rôle (badges, avatar, carte sélectionnée). Tons sourds et lisibles sur fond clair
 * (contraste ≥ 4,5:1 sur blanc) : la couleur aide à repérer un rôle, le libellé reste la référence.
 */
val Role.teinte: Color
    get() = when (this) {
        Role.ADMIN -> Color(0xFF133C84)
        Role.OEC -> Color(0xFF0B6B66)
        Role.CB -> Color(0xFF5B3F98)
        Role.CD -> Color(0xFF8A2E55)
        Role.ETABLISSEMENT -> Color(0xFF2C6E2F)
        Role.AGENT_RECUPERATION -> Color(0xFF94500A)
    }

/** Ordre de présentation des rôles : du terrain vers la supervision, l'administrateur en dernier. */
val rolesOrdonnes = listOf(
    Role.ETABLISSEMENT,
    Role.OEC,
    Role.AGENT_RECUPERATION,
    Role.CB,
    Role.CD,
    Role.ADMIN,
)

// ------------------------------------------------------------------------------- Rattachement lisible

/** Chemin territorial du plus large au plus fin : « Nord-Kivu › Butembo › Bulengera ». */
fun CompteUtilisateur.cheminTerritorial(): String =
    if (role == Role.ADMIN) "Tout le territoire"
    else listOfNotNull(province, entite, commune)
        .joinToString(" › ") { it.designation }
        .ifEmpty { "Non rattaché" }

// ------------------------------------------------------------------------------- Formulaire

const val LONGUEUR_MIN_NOM = 3
const val LONGUEUR_MAX_NOM = 100
const val LONGUEUR_MIN_MOT_DE_PASSE = 6

/** Saisie d'un compte, en création ([idCompte] nul) ou en modification. */
data class FormulaireCompte(
    val idCompte: Long? = null,
    val username: String = "",
    val motDePasse: String = "",
    val role: Role? = null,
    val provinceId: Long? = null,
    val entiteId: Long? = null,
    val communeId: Long? = null,
    val etablissementId: Long? = null,
    /** Le compte modifié est celui de l'administrateur connecté : son rôle est figé (règle du backend). */
    val estSoiMeme: Boolean = false,
    /** Les erreurs ne s'affichent qu'après une première tentative d'enregistrement. */
    val afficherErreurs: Boolean = false,
    val enCours: Boolean = false,
    val erreurServeur: String? = null,
) {
    val estCreation: Boolean get() = idCompte == null
    val niveau: NiveauRattachement get() = role?.niveauRattachement ?: NiveauRattachement.AUCUN

    /** Échelons à saisir : de la province jusqu'au niveau du rôle (les échelons supérieurs servent de filtre). */
    val echelonsVisibles: List<NiveauRattachement>
        get() = echelonsRattachement.filter { it.ordinal <= niveau.ordinal }

    companion object {
        fun depuis(compte: CompteUtilisateur, estSoiMeme: Boolean) = FormulaireCompte(
            idCompte = compte.id,
            username = compte.username,
            role = compte.role,
            provinceId = compte.province?.id,
            entiteId = compte.entite?.id,
            communeId = compte.commune?.id,
            etablissementId = compte.etablissementSante?.id,
            estSoiMeme = estSoiMeme,
        )
    }
}

data class ErreursFormulaire(
    val username: String? = null,
    val motDePasse: String? = null,
    val role: String? = null,
    val rattachement: String? = null,
) {
    val valide: Boolean get() = listOf(username, motDePasse, role, rattachement).all { it == null }
}

fun FormulaireCompte.erreurs(): ErreursFormulaire {
    val nom = username.trim()
    return ErreursFormulaire(
        username = when {
            nom.isEmpty() -> "Saisissez un nom d'utilisateur"
            nom.length < LONGUEUR_MIN_NOM -> "Au moins $LONGUEUR_MIN_NOM caractères"
            nom.length > LONGUEUR_MAX_NOM -> "$LONGUEUR_MAX_NOM caractères au maximum"
            else -> null
        },
        motDePasse = when {
            !estCreation -> null
            motDePasse.isEmpty() -> "Saisissez un mot de passe"
            motDePasse.length < LONGUEUR_MIN_MOT_DE_PASSE -> "Au moins $LONGUEUR_MIN_MOT_DE_PASSE caractères"
            else -> null
        },
        role = if (role == null) "Choisissez le rôle de la personne" else null,
        rattachement = when (niveau) {
            NiveauRattachement.AUCUN -> null
            NiveauRattachement.PROVINCE -> if (provinceId == null) "Choisissez la province" else null
            NiveauRattachement.ENTITE -> if (entiteId == null) "Choisissez l'entité" else null
            NiveauRattachement.COMMUNE -> if (communeId == null) "Choisissez la commune" else null
            NiveauRattachement.ETABLISSEMENT -> if (etablissementId == null) "Choisissez l'établissement de santé" else null
        },
    )
}

/** Identifiant envoyé à l'API : uniquement celui du niveau du rôle, le serveur déduit et vérifie le reste. */
fun FormulaireCompte.rattachement(): RattachementCompte = when (niveau) {
    NiveauRattachement.AUCUN -> RattachementCompte()
    NiveauRattachement.PROVINCE -> RattachementCompte(provinceId = provinceId)
    NiveauRattachement.ENTITE -> RattachementCompte(entiteId = entiteId)
    NiveauRattachement.COMMUNE -> RattachementCompte(communeId = communeId)
    NiveauRattachement.ETABLISSEMENT -> RattachementCompte(etablissementSanteId = etablissementId)
}

// Sélections en cascade : choisir un échelon fin complète les échelons supérieurs,
// changer un échelon supérieur efface les choix devenus incohérents.

fun FormulaireCompte.avecProvince(id: Long?): FormulaireCompte =
    if (id == provinceId) this
    else copy(provinceId = id, entiteId = null, communeId = null, etablissementId = null)

fun FormulaireCompte.avecEntite(id: Long?, referentiel: ReferentielTerritorial): FormulaireCompte {
    if (id == entiteId) return this
    val entite = referentiel.entites.firstOrNull { it.id == id }
    return copy(
        provinceId = entite?.provinceId ?: provinceId,
        entiteId = id,
        communeId = null,
        etablissementId = null,
    )
}

fun FormulaireCompte.avecCommune(id: Long?, referentiel: ReferentielTerritorial): FormulaireCompte {
    if (id == communeId) return this
    val commune = referentiel.communes.firstOrNull { it.id == id }
    val entite = commune?.let { c -> referentiel.entites.firstOrNull { it.id == c.entiteId } }
    return copy(
        provinceId = entite?.provinceId ?: provinceId,
        entiteId = entite?.id ?: entiteId,
        communeId = id,
        etablissementId = null,
    )
}

// ------------------------------------------------------------------------------- Mot de passe

/** Alphabet sans caractères ambigus à l'écrit ou à l'oral (0/O, 1/l/I). */
private const val ALPHABET_MOT_DE_PASSE = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789"

private val aleatoire = SecureRandom()

/** Mot de passe provisoire facile à dicter : deux blocs de quatre caractères (« kHt4-7xQp »). */
fun genererMotDePasse(): String {
    fun bloc() = (1..4).map { ALPHABET_MOT_DE_PASSE[aleatoire.nextInt(ALPHABET_MOT_DE_PASSE.length)] }.joinToString("")
    return "${bloc()}-${bloc()}"
}
