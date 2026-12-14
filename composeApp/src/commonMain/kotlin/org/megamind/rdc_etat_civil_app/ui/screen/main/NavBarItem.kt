package org.megamind.rdc_etat_civil_app.ui.screen.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.ui.navigation.Destination
import rdc_etat_civil_app.composeapp.generated.resources.Res
import rdc_etat_civil_app.composeapp.generated.resources.baby_fill
import rdc_etat_civil_app.composeapp.generated.resources.baby_out
import rdc_etat_civil_app.composeapp.generated.resources.rings_wedding_fill
import rdc_etat_civil_app.composeapp.generated.resources.rings_wedding_out
import rdc_etat_civil_app.composeapp.generated.resources.tombo_fill
import rdc_etat_civil_app.composeapp.generated.resources.tombo_out

/** Icône de menu : vecteur Material ou ressource de l'application. */
sealed interface NavIcone {
    data class Vecteur(val image: ImageVector) : NavIcone
    data class Ressource(val drawable: DrawableResource) : NavIcone
}

@Composable
fun NavIcone.painter(): Painter = when (this) {
    is NavIcone.Vecteur -> rememberVectorPainter(image)
    is NavIcone.Ressource -> painterResource(drawable)
}

/** Groupes du panneau latéral, dans l'ordre d'affichage. */
enum class SectionMenu(val titre: String?) {
    PRINCIPAL(null),
    ETAT_CIVIL("État civil"),
    ADMINISTRATION("Administration"),
    SYSTEME("Système"),
}

/**
 * Entrée du panneau latéral.
 *
 * @param roles rôles autorisés à voir l'entrée. Doit refléter les autorisations du backend
 *              (`ControleAcces`, filtre `porteeAcces`) : masquer un menu n'accorde ni ne retire
 *              aucun droit, le backend reste l'autorité.
 */
data class NavBarItem(
    val label: String,
    val iconeInactive: NavIcone,
    val iconeActive: NavIcone,
    val route: String,
    val section: SectionMenu,
    val roles: Set<Role> = Role.entries.toSet(),
)

/**
 * Rôles pouvant consulter et enregistrer les actes de mariage et de décès.
 * ETABLISSEMENT en est exclu : le backend lui refuse l'écriture
 * (`ControleAcces.peutEcrireDansCommune` → false) et ne lui renvoie aucun acte en lecture.
 */
private val rolesActesCommune: Set<Role> = Role.entries.toSet() - Role.ETABLISSEMENT

val navBarItems = listOf(
    NavBarItem(
        label = "Tableau de bord",
        iconeInactive = NavIcone.Vecteur(Icons.Outlined.Dashboard),
        iconeActive = NavIcone.Vecteur(Icons.Filled.Dashboard),
        route = Destination.DASHBOARD.name,
        section = SectionMenu.PRINCIPAL,
    ),
    NavBarItem(
        label = "Naissances",
        iconeInactive = NavIcone.Ressource(Res.drawable.baby_out),
        iconeActive = NavIcone.Ressource(Res.drawable.baby_fill),
        route = Destination.NAISSANCE.name,
        section = SectionMenu.ETAT_CIVIL,
    ),
    NavBarItem(
        label = "Mariages",
        iconeInactive = NavIcone.Ressource(Res.drawable.rings_wedding_out),
        iconeActive = NavIcone.Ressource(Res.drawable.rings_wedding_fill),
        route = Destination.MARIAGE.name,
        section = SectionMenu.ETAT_CIVIL,
        roles = rolesActesCommune,
    ),
    NavBarItem(
        label = "Décès",
        iconeInactive = NavIcone.Ressource(Res.drawable.tombo_out),
        iconeActive = NavIcone.Ressource(Res.drawable.tombo_fill),
        route = Destination.DECES.name,
        section = SectionMenu.ETAT_CIVIL,
        roles = rolesActesCommune,
    ),
    // Gestion des comptes : `/utilisateurs/**` est réservé à l'ADMIN (SecurityConfig, UtilisateurService).
    NavBarItem(
        label = "Utilisateurs",
        iconeInactive = NavIcone.Vecteur(Icons.Outlined.ManageAccounts),
        iconeActive = NavIcone.Vecteur(Icons.Filled.ManageAccounts),
        route = Destination.UTILISATEURS.name,
        section = SectionMenu.ADMINISTRATION,
        roles = setOf(Role.ADMIN),
    ),
    NavBarItem(
        label = "Paramètres",
        iconeInactive = NavIcone.Vecteur(Icons.Outlined.Settings),
        iconeActive = NavIcone.Vecteur(Icons.Filled.Settings),
        route = Destination.SETTINGS.name,
        section = SectionMenu.SYSTEME,
    ),
    NavBarItem(
        label = "À propos",
        iconeInactive = NavIcone.Vecteur(Icons.Outlined.Info),
        iconeActive = NavIcone.Vecteur(Icons.Filled.Info),
        route = Destination.ABOUT.name,
        section = SectionMenu.SYSTEME,
    ),
)

/**
 * Entrées visibles pour un rôle. Tant que le rôle n'est pas connu (chargement),
 * seules les entrées communes à tous les rôles sont proposées, pour éviter
 * d'afficher brièvement un menu interdit.
 */
fun navBarItemsPour(role: Role?): List<NavBarItem> =
    navBarItems.filter { item ->
        if (role == null) item.roles.containsAll(Role.entries) else role in item.roles
    }

/** Vrai si la route n'appartient pas au menu ou si le rôle y a accès. */
fun routeAutorisee(route: String?, role: Role?): Boolean {
    val item = navBarItems.firstOrNull { it.route == route } ?: return true
    return role == null || role in item.roles
}

/** Intitulé lisible d'un rôle. */
val Role.libelle: String
    get() = when (this) {
        Role.ADMIN -> "Administrateur"
        Role.OEC -> "Officier de l'état civil"
        Role.CB -> "Chef de bureau"
        Role.CD -> "Chef de division"
        Role.ETABLISSEMENT -> "Établissement de santé"
        Role.AGENT_RECUPERATION -> "Agent de récupération"
    }
