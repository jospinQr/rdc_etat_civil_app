package org.megamind.rdc_etat_civil_app.ui.screen.utilisateur

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.megamind.rdc_etat_civil_app.domain.model.EtablissementSante
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.domain.model.TypeEtablissement
import org.megamind.rdc_etat_civil_app.domain.use_case.utilisateur.ReferentielTerritorial
import org.megamind.rdc_etat_civil_app.ui.component.AppDialog
import org.megamind.rdc_etat_civil_app.ui.component.TailleDialogue
import org.megamind.rdc_etat_civil_app.ui.screen.main.libelle
import androidx.compose.ui.semantics.Role as RoleSemantique

/** Fond des cartes et échelons, opaque quel que soit le fond du dialogue. */
internal val FondCarte = Color.White

/** Actions du formulaire de compte ; valeurs par défaut inertes pour les previews et les tests. */
data class FormulaireActions(
    val onFermer: () -> Unit = {},
    val onUsername: (String) -> Unit = {},
    val onMotDePasse: (String) -> Unit = {},
    val onGenererMotDePasse: () -> Unit = {},
    val onRole: (Role) -> Unit = {},
    val onProvince: (Long?) -> Unit = {},
    val onEntite: (Long?) -> Unit = {},
    val onCommune: (Long?) -> Unit = {},
    val onEtablissement: (Long?) -> Unit = {},
    val onRechargerReferentiel: () -> Unit = {},
    val onEnregistrer: () -> Unit = {},
)

/**
 * Création ou modification d'un compte, en trois temps qui se suivent :
 * identifiants, rôle, puis ressort territorial (dont la forme dépend du rôle choisi).
 */
@Composable
fun FormulaireCompteDialog(
    formulaire: FormulaireCompte,
    referentiel: ReferentielTerritorial,
    referentielChargement: Boolean,
    referentielErreur: String?,
    etablissements: List<EtablissementSante>,
    etablissementsChargement: Boolean,
    actions: FormulaireActions,
) {
    val erreurs = formulaire.erreurs().takeIf { formulaire.afficherErreurs } ?: ErreursFormulaire()

    AppDialog(
        onDismissRequest = actions.onFermer,
        titre = if (formulaire.estCreation) "Nouveau compte" else "Modifier le compte",
        sousTitre = if (formulaire.estCreation) {
            "La personne se connectera avec les identifiants saisis ici."
        } else {
            formulaire.username
        },
        taille = TailleDialogue.LARGE,
        hauteur = 760.dp,
        fermable = !formulaire.enCours,
        fermerEnCliquantDehors = false,
        modifier = Modifier.testTag(UtilisateursTags.FORMULAIRE),
        actions = {
            TextButton(onClick = actions.onFermer, enabled = !formulaire.enCours) { Text("Annuler") }
            Button(
                onClick = actions.onEnregistrer,
                enabled = !formulaire.enCours,
                modifier = Modifier.testTag(UtilisateursTags.ENREGISTRER),
            ) {
                if (formulaire.enCours) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (formulaire.estCreation) "Créer le compte" else "Enregistrer les modifications")
            }
        },
    ) {
        formulaire.erreurServeur?.let { BandeauErreur(it) }

        // 1. Identifiants
        EnTeteEtape(numero = 1, titre = "Identifiants")
        DeuxChamps(
            premier = {
                OutlinedTextField(
                    value = formulaire.username,
                    onValueChange = actions.onUsername,
                    label = { Text("Nom d'utilisateur") },
                    placeholder = { Text("prenom.nom") },
                    singleLine = true,
                    isError = erreurs.username != null,
                    supportingText = { Text(erreurs.username ?: "Utilisé pour se connecter. Sans espace de préférence.") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            second = {
                if (formulaire.estCreation) {
                    ChampMotDePasse(
                        valeur = formulaire.motDePasse,
                        onValeur = actions.onMotDePasse,
                        onGenerer = actions.onGenererMotDePasse,
                        erreur = erreurs.motDePasse,
                    )
                } else {
                    NoteMotDePasse()
                }
            },
        )

        // 2. Rôle
        EnTeteEtape(
            numero = 2,
            titre = "Rôle",
            detail = if (formulaire.estSoiMeme) "Vous ne pouvez pas modifier votre propre rôle." else null,
        )
        GrilleRoles(
            selection = formulaire.role,
            actif = !formulaire.estSoiMeme && !formulaire.enCours,
            onRole = actions.onRole,
        )
        erreurs.role?.let { MessageChamp(it) }

        // 3. Ressort
        EnTeteEtape(numero = 3, titre = "Ressort")
        SectionRessort(
            formulaire = formulaire,
            referentiel = referentiel,
            referentielChargement = referentielChargement,
            referentielErreur = referentielErreur,
            etablissements = etablissements,
            etablissementsChargement = etablissementsChargement,
            erreur = erreurs.rattachement,
            actions = actions,
        )
    }
}

// ---------------------------------------------------------------------------------- Mise en page

/** En-tête d'une des trois étapes du formulaire, numérotée parce que le rôle conditionne le ressort. */
@Composable
private fun EnTeteEtape(numero: Int, titre: String, detail: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "$numero",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(titre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        detail?.let {
            Spacer(Modifier.width(12.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Deux champs côte à côte, empilés sous 520 dp. */
@Composable
private fun DeuxChamps(premier: @Composable () -> Unit, second: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= 520.dp) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) { premier() }
                Box(Modifier.weight(1f)) { second() }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                premier()
                second()
            }
        }
    }
}

@Composable
private fun BandeauErreur(message: String) {
    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(10.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(10.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

@Composable
private fun MessageChamp(message: String) {
    Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
}

// ---------------------------------------------------------------------------------- Mot de passe

/** Mot de passe visible par défaut : l'administrateur doit pouvoir le relire avant de le transmettre. */
@Composable
internal fun ChampMotDePasse(
    valeur: String,
    onValeur: (String) -> Unit,
    onGenerer: () -> Unit,
    erreur: String?,
    libelle: String = "Mot de passe provisoire",
    actif: Boolean = true,
) {
    var visible by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valeur,
            onValueChange = onValeur,
            label = { Text(libelle) },
            singleLine = true,
            enabled = actif,
            isError = erreur != null,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions.Default,
            trailingIcon = {
                IconButton(onClick = { visible = !visible }) {
                    Icon(
                        if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (visible) "Masquer le mot de passe" else "Afficher le mot de passe",
                    )
                }
            },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                erreur ?: "$LONGUEUR_MIN_MOT_DE_PASSE caractères minimum.",
                style = MaterialTheme.typography.bodySmall,
                color = if (erreur != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f).padding(start = 16.dp),
            )
            TextButton(onClick = onGenerer, enabled = actif) {
                Icon(Icons.Rounded.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Générer")
            }
        }
    }
}

@Composable
private fun NoteMotDePasse() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            Icons.Rounded.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp).padding(top = 2.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "Le mot de passe se change depuis la liste, avec « Réinitialiser le mot de passe ».",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// ---------------------------------------------------------------------------------- Rôles

@Composable
private fun GrilleRoles(selection: Role?, actif: Boolean, onRole: (Role) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val colonnes = if (maxWidth >= 520.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rolesOrdonnes.chunked(colonnes).forEach { ligne ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ligne.forEach { role ->
                        CarteRole(
                            role = role,
                            selectionne = role == selection,
                            actif = actif,
                            onClick = { onRole(role) },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                    }
                    repeat(colonnes - ligne.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun CarteRole(
    role: Role,
    selectionne: Boolean,
    actif: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val teinte = role.teinte
    val attenue = !actif && !selectionne
    Surface(
        selected = selectionne,
        onClick = onClick,
        enabled = actif,
        shape = RoundedCornerShape(12.dp),
        // Couleurs opaques : le fond teinté du dialogue ne doit pas transparaître dans les cartes
        color = if (selectionne) teinte.copy(alpha = 0.07f).compositeOver(FondCarte) else FondCarte,
        border = BorderStroke(
            width = if (selectionne) 2.dp else 1.dp,
            color = if (selectionne) teinte else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = modifier
            .semantics { this.selected = selectionne; this.role = RoleSemantique.RadioButton }
            .testTag(UtilisateursTags.carteRole(role)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(teinte.copy(alpha = if (attenue) 0.05f else 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    role.icone,
                    contentDescription = null,
                    tint = teinte.copy(alpha = if (attenue) 0.4f else 1f),
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    role.libelle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (attenue) 0.45f else 1f),
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    role.mission,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (attenue) 0.45f else 1f),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    role.ressort,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = teinte.copy(alpha = if (attenue) 0.45f else 1f),
                )
            }
            if (selectionne) {
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = teinte, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------------- Ressort

@Composable
private fun SectionRessort(
    formulaire: FormulaireCompte,
    referentiel: ReferentielTerritorial,
    referentielChargement: Boolean,
    referentielErreur: String?,
    etablissements: List<EtablissementSante>,
    etablissementsChargement: Boolean,
    erreur: String?,
    actions: FormulaireActions,
) {
    val role = formulaire.role
    when {
        role == null -> Text(
            "Choisissez d'abord un rôle : il détermine le niveau de territoire auquel rattacher le compte.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        role.niveauRattachement == NiveauRattachement.AUCUN -> EncadreNational()

        else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            EchelleRattachement(formulaire, role, referentiel, etablissements)
            Text(
                explicationRessort(role.niveauRattachement),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when {
                referentielErreur != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        referentielErreur,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(onClick = actions.onRechargerReferentiel) { Text("Réessayer") }
                }

                else -> ChampsRessort(
                    formulaire = formulaire,
                    referentiel = referentiel,
                    referentielChargement = referentielChargement,
                    etablissements = etablissements,
                    etablissementsChargement = etablissementsChargement,
                    erreur = erreur,
                    actions = actions,
                )
            }
        }
    }
}

private fun explicationRessort(niveau: NiveauRattachement): String = when (niveau) {
    NiveauRattachement.AUCUN -> ""
    NiveauRattachement.PROVINCE -> "Le compte voit les données de toute la province choisie."
    NiveauRattachement.ENTITE -> "Choisissez l'entité. La province en est déduite automatiquement."
    NiveauRattachement.COMMUNE ->
        "Choisissez la commune : l'entité et la province en sont déduites. Elles servent ici à filtrer la liste."
    NiveauRattachement.ETABLISSEMENT ->
        "Choisissez l'établissement de santé : sa commune, son entité et sa province en sont déduites."
}

@Composable
private fun EncadreNational() {
    Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Text(
                "Un administrateur n'a pas de ressort territorial : il voit les données de tout le pays.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Place d'un échelon par rapport au niveau du rôle. */
private enum class EtatEchelon { DEDUIT, EXIGE, HORS_PORTEE }

/**
 * Échelle Province › Entité › Commune › Établissement : l'échelon exigé par le rôle est plein,
 * les échelons supérieurs (déduits par le serveur) sont teintés, les inférieurs sont estompés.
 * Chaque échelon affiche la valeur choisie : l'échelle sert aussi de récapitulatif.
 */
@Composable
private fun EchelleRattachement(
    formulaire: FormulaireCompte,
    role: Role,
    referentiel: ReferentielTerritorial,
    etablissements: List<EtablissementSante>,
) {
    val niveau = role.niveauRattachement
    val valeurs = mapOf(
        NiveauRattachement.PROVINCE to referentiel.provinces.firstOrNull { it.id == formulaire.provinceId }?.designation,
        NiveauRattachement.ENTITE to referentiel.entites.firstOrNull { it.id == formulaire.entiteId }?.designation,
        NiveauRattachement.COMMUNE to referentiel.communes.firstOrNull { it.id == formulaire.communeId }?.designation,
        NiveauRattachement.ETABLISSEMENT to etablissements.firstOrNull { it.id == formulaire.etablissementId }?.nom,
    )
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        echelonsRattachement.forEachIndexed { index, echelon ->
            if (index > 0) {
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(18.dp),
                )
            }
            val etat = when {
                echelon == niveau -> EtatEchelon.EXIGE
                echelon.ordinal < niveau.ordinal -> EtatEchelon.DEDUIT
                else -> EtatEchelon.HORS_PORTEE
            }
            Echelon(
                libelle = echelon.libelle,
                valeur = valeurs[echelon],
                etat = etat,
                teinte = role.teinte,
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun Echelon(libelle: String, valeur: String?, etat: EtatEchelon, teinte: Color, modifier: Modifier) {
    val forme = RoundedCornerShape(10.dp)
    val (fond, contenu, bordure) = when (etat) {
        EtatEchelon.EXIGE -> Triple(teinte, Color.White, teinte)
        EtatEchelon.DEDUIT -> Triple(teinte.copy(alpha = 0.08f).compositeOver(FondCarte), teinte, teinte.copy(alpha = 0.25f))
        EtatEchelon.HORS_PORTEE -> Triple(
            Color.Transparent,
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            MaterialTheme.colorScheme.outlineVariant,
        )
    }
    val detail = when (etat) {
        EtatEchelon.HORS_PORTEE -> "Non concerné"
        EtatEchelon.DEDUIT -> valeur ?: "Déduit"
        EtatEchelon.EXIGE -> valeur ?: "À choisir"
    }
    Column(
        modifier = modifier
            .clip(forme)
            .background(fond)
            .border(1.dp, bordure, forme)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = "$libelle : $detail"
            },
    ) {
        Text(
            libelle,
            style = MaterialTheme.typography.labelSmall,
            color = contenu.copy(alpha = if (etat == EtatEchelon.EXIGE) 0.85f else contenu.alpha),
            maxLines = 1,
        )
        Text(
            detail,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (valeur != null && etat != EtatEchelon.HORS_PORTEE) FontWeight.SemiBold else FontWeight.Normal,
            color = contenu,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ChampsRessort(
    formulaire: FormulaireCompte,
    referentiel: ReferentielTerritorial,
    referentielChargement: Boolean,
    etablissements: List<EtablissementSante>,
    etablissementsChargement: Boolean,
    erreur: String?,
    actions: FormulaireActions,
) {
    val niveau = formulaire.niveau
    val provinces = referentiel.provinces
    val nomProvince = provinces.associate { it.id to it.designation }
    val entites = referentiel.entites.filter { formulaire.provinceId == null || it.provinceId == formulaire.provinceId }
    val idsEntites = entites.map { it.id }.toSet()
    val nomEntite = referentiel.entites.associate { it.id to it.designation }
    val communes = referentiel.communes.filter { c ->
        when {
            formulaire.entiteId != null -> c.entiteId == formulaire.entiteId
            formulaire.provinceId != null -> c.entiteId in idsEntites
            else -> true
        }
    }

    // L'erreur s'affiche sous le champ de l'échelon exigé
    fun erreurSi(echelon: NiveauRattachement) = erreur.takeIf { niveau == echelon }

    val champProvince: @Composable () -> Unit = {
        ChampSelection(
            libelle = "Province",
            options = provinces,
            selectionId = formulaire.provinceId,
            id = { it.id },
            designation = { it.designation },
            onSelection = actions.onProvince,
            chargement = referentielChargement,
            erreur = erreurSi(NiveauRattachement.PROVINCE),
            aide = if (niveau != NiveauRattachement.PROVINCE) "Facultatif : filtre la liste suivante" else null,
        )
    }
    val champEntite: @Composable () -> Unit = {
        ChampSelection(
            libelle = "Entité",
            options = entites,
            selectionId = formulaire.entiteId,
            id = { it.id },
            designation = { it.designation },
            detail = { e -> nomProvince[e.provinceId].takeIf { formulaire.provinceId == null } },
            onSelection = actions.onEntite,
            chargement = referentielChargement,
            erreur = erreurSi(NiveauRattachement.ENTITE),
            aide = if (niveau != NiveauRattachement.ENTITE) "Facultatif : filtre la liste suivante" else null,
        )
    }
    val champCommune: @Composable () -> Unit = {
        ChampSelection(
            libelle = "Commune",
            options = communes,
            selectionId = formulaire.communeId,
            id = { it.id },
            designation = { it.designation },
            detail = { c -> nomEntite[c.entiteId].takeIf { formulaire.entiteId == null } },
            onSelection = actions.onCommune,
            chargement = referentielChargement,
            erreur = erreurSi(NiveauRattachement.COMMUNE),
        )
    }
    val champEtablissement: @Composable () -> Unit = {
        ChampSelection(
            libelle = "Établissement de santé",
            options = etablissements,
            selectionId = formulaire.etablissementId,
            id = { it.id },
            designation = { it.nom },
            detail = { it.typeEtablissement.libelle },
            onSelection = actions.onEtablissement,
            actif = formulaire.communeId != null,
            chargement = etablissementsChargement,
            erreur = erreurSi(NiveauRattachement.ETABLISSEMENT),
            aide = when {
                formulaire.communeId == null -> "Choisissez d'abord la commune"
                !etablissementsChargement && etablissements.isEmpty() -> "Aucun établissement enregistré dans cette commune"
                else -> null
            },
        )
    }

    val champs = formulaire.echelonsVisibles.map { echelon ->
        when (echelon) {
            NiveauRattachement.PROVINCE -> champProvince
            NiveauRattachement.ENTITE -> champEntite
            NiveauRattachement.COMMUNE -> champCommune
            else -> champEtablissement
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        champs.chunked(2).forEach { paire ->
            DeuxChamps(premier = paire[0], second = paire.getOrNull(1) ?: {})
        }
    }
}

private val TypeEtablissement.libelle: String
    get() = when (this) {
        TypeEtablissement.HOPITAL -> "Hôpital"
        TypeEtablissement.MATERNITE -> "Maternité"
        TypeEtablissement.CENTRE_SANTE -> "Centre de santé"
        TypeEtablissement.CLINIQUE -> "Clinique"
    }

// ---------------------------------------------------------------------------------- Sélecteur

/** Au-delà, la liste propose un champ de recherche. */
private const val SEUIL_RECHERCHE = 8

/** Nombre maximal d'options affichées à la fois : la recherche affine les longues listes (communes). */
private const val OPTIONS_MAX = 80

/**
 * Liste déroulante avec recherche, pour choisir parmi des centaines de communes ou d'entités.
 * Le champ s'ouvre au clic comme au clavier (Entrée, Espace).
 */
@Composable
private fun <T> ChampSelection(
    libelle: String,
    options: List<T>,
    selectionId: Long?,
    id: (T) -> Long,
    designation: (T) -> String,
    onSelection: (Long?) -> Unit,
    detail: (T) -> String? = { null },
    actif: Boolean = true,
    chargement: Boolean = false,
    erreur: String? = null,
    aide: String? = null,
) {
    var ouvert by remember { mutableStateOf(false) }
    var filtre by remember { mutableStateOf("") }
    var largeur by remember { mutableStateOf(0.dp) }
    val densite = LocalDensity.current
    val selection = options.firstOrNull { id(it) == selectionId }
    val utilisable = actif && !chargement

    Column(Modifier.fillMaxWidth()) {
        Box(
            Modifier.fillMaxWidth().onGloballyPositioned { largeur = with(densite) { it.size.width.toDp() } }
        ) {
            OutlinedTextField(
                value = selection?.let(designation) ?: "",
                onValueChange = {},
                readOnly = true,
                enabled = actif,
                singleLine = true,
                label = { Text(libelle) },
                placeholder = { Text(if (chargement) "Chargement…" else "Choisir") },
                isError = erreur != null,
                trailingIcon = {
                    if (chargement) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                    }
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            )
            // Le champ en lecture seule ne transmet pas le clic : une surface transparente ouvre la liste.
            Box(
                Modifier
                    .matchParentSize()
                    .padding(top = 8.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(enabled = utilisable, role = RoleSemantique.DropdownList, onClickLabel = "Choisir : $libelle") {
                        filtre = ""
                        ouvert = true
                    }
            )

            DropdownMenu(
                expanded = ouvert,
                onDismissRequest = { ouvert = false },
                modifier = Modifier.width(largeur).heightIn(max = 380.dp),
            ) {
                ContenuListe(
                    options = options,
                    filtre = filtre,
                    onFiltre = { filtre = it },
                    selectionId = selectionId,
                    id = id,
                    designation = designation,
                    detail = detail,
                    onChoix = {
                        onSelection(it)
                        ouvert = false
                    },
                )
            }
        }
        val message = erreur ?: aide
        Text(
            message ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = if (erreur != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp).heightIn(min = 16.dp),
        )
    }
}

@Composable
private fun <T> ContenuListe(
    options: List<T>,
    filtre: String,
    onFiltre: (String) -> Unit,
    selectionId: Long?,
    id: (T) -> Long,
    designation: (T) -> String,
    detail: (T) -> String?,
    onChoix: (Long?) -> Unit,
) {
    val avecRecherche = options.size > SEUIL_RECHERCHE
    val focus = remember { FocusRequester() }
    if (avecRecherche) {
        LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
        OutlinedTextField(
            value = filtre,
            onValueChange = onFiltre,
            placeholder = { Text("Rechercher") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp).focusRequester(focus),
        )
    }
    val terme = filtre.trim()
    val trouvees = if (terme.isEmpty()) options else options.filter { designation(it).contains(terme, ignoreCase = true) }

    if (selectionId != null) {
        DropdownMenuItem(
            text = { Text("Effacer le choix", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            onClick = { onChoix(null) },
        )
    }
    if (trouvees.isEmpty()) {
        Text(
            if (options.isEmpty()) "Aucun élément disponible" else "Aucun résultat pour « $terme »",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
    trouvees.take(OPTIONS_MAX).forEach { option ->
        val choisi = id(option) == selectionId
        DropdownMenuItem(
            text = {
                Column {
                    Text(
                        designation(option),
                        fontWeight = if (choisi) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    detail(option)?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            },
            trailingIcon = if (choisi) {
                { Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
            } else null,
            onClick = { onChoix(id(option)) },
        )
    }
    if (trouvees.size > OPTIONS_MAX) {
        Text(
            "${trouvees.size - OPTIONS_MAX} autres résultats : précisez la recherche.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}
