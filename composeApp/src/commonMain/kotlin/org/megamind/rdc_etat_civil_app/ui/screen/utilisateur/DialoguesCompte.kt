package org.megamind.rdc_etat_civil_app.ui.screen.utilisateur

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.megamind.rdc_etat_civil_app.domain.model.CompteUtilisateur
import org.megamind.rdc_etat_civil_app.ui.component.AppDialog
import org.megamind.rdc_etat_civil_app.ui.component.TailleDialogue
import org.megamind.rdc_etat_civil_app.ui.screen.main.libelle

/**
 * Identifiants à remettre à la personne, après création du compte ou réinitialisation du mot de passe.
 * Le mot de passe n'est plus consultable ensuite : la fenêtre ne se ferme pas d'un clic extérieur.
 */
@Composable
fun IdentifiantsDialog(identifiants: IdentifiantsATransmettre, onFermer: () -> Unit) {
    val compte = identifiants.compte
    @Suppress("DEPRECATION")
    val pressePapiers = LocalClipboardManager.current
    var copie by remember { mutableStateOf(false) }

    AppDialog(
        onDismissRequest = onFermer,
        titre = if (identifiants.nouveauCompte) "Compte créé" else "Mot de passe réinitialisé",
        sousTitre = "Remettez ces identifiants à la personne. Le mot de passe ne sera plus affiché.",
        taille = TailleDialogue.STANDARD,
        fermerEnCliquantDehors = false,
        modifier = Modifier.testTag(UtilisateursTags.IDENTIFIANTS),
        actions = {
            OutlinedButton(onClick = {
                pressePapiers.setText(AnnotatedString(texteIdentifiants(compte, identifiants.motDePasse)))
                copie = true
            }) {
                Icon(
                    if (copie) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(if (copie) "Identifiants copiés" else "Copier les identifiants")
            }
            Button(onClick = onFermer) { Text("Terminé") }
        },
    ) {
        Surface(
            color = FondCarte,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, compte.role.teinte.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarCompte(compte.username, compte.role)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(compte.username, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            compte.ressortComplet(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    BadgeRole(compte.role)
                }
                HorizontalDivider(color = compte.role.teinte.copy(alpha = 0.15f))
                LigneIdentifiant("Nom d'utilisateur", compte.username)
                LigneIdentifiant("Mot de passe", identifiants.motDePasse)
            }
        }
    }
}

/** Valeur en chasse fixe : on distingue sans hésiter chaque caractère au moment de la dicter. */
@Composable
private fun LigneIdentifiant(libelle: String, valeur: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            libelle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(150.dp),
        )
        Text(
            valeur,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace, letterSpacing = 1.sp),
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun CompteUtilisateur.ressortComplet(): String =
    listOfNotNull(cheminTerritorial(), etablissementSante?.designation).joinToString(" › ")

/** Texte copié : lisible tel quel dans un message. */
internal fun texteIdentifiants(compte: CompteUtilisateur, motDePasse: String): String = buildString {
    appendLine("RDC État civil : vos identifiants")
    appendLine("Nom d'utilisateur : ${compte.username}")
    appendLine("Mot de passe : $motDePasse")
    append("Rôle : ${compte.role.libelle}")
}

@Composable
fun ReinitialisationDialog(
    saisie: Reinitialisation,
    onMotDePasse: (String) -> Unit,
    onGenerer: () -> Unit,
    onConfirmer: () -> Unit,
    onFermer: () -> Unit,
) {
    AppDialog(
        onDismissRequest = onFermer,
        titre = "Réinitialiser le mot de passe",
        sousTitre = saisie.compte.username,
        taille = TailleDialogue.STANDARD,
        fermable = !saisie.enCours,
        actions = {
            TextButton(onClick = onFermer, enabled = !saisie.enCours) { Text("Annuler") }
            Button(onClick = onConfirmer, enabled = !saisie.enCours) {
                if (saisie.enCours) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text("Réinitialiser")
            }
        },
    ) {
        Text(
            "L'ancien mot de passe ne fonctionnera plus. Un nouveau mot de passe est proposé : vous pouvez le remplacer.",
            style = MaterialTheme.typography.bodyMedium,
        )
        ChampMotDePasse(
            valeur = saisie.motDePasse,
            onValeur = onMotDePasse,
            onGenerer = onGenerer,
            erreur = saisie.erreur.takeIf { saisie.afficherErreur },
            libelle = "Nouveau mot de passe",
            actif = !saisie.enCours,
        )
        saisie.erreurServeur?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun DesactivationDialog(compte: CompteUtilisateur, onConfirmer: () -> Unit, onAnnuler: () -> Unit) {
    AppDialog(
        onDismissRequest = onAnnuler,
        titre = "Désactiver le compte de ${compte.username} ?",
        taille = TailleDialogue.COMPACTE,
        actions = {
            TextButton(onClick = onAnnuler) { Text("Annuler") }
            Button(
                onClick = onConfirmer,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) { Text("Désactiver") }
        },
    ) {
        Text(
            "La personne ne pourra plus se connecter et ses sessions en cours seront refusées. " +
                "Les actes qu'elle a enregistrés restent à son nom.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            "Vous pourrez réactiver le compte à tout moment.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
