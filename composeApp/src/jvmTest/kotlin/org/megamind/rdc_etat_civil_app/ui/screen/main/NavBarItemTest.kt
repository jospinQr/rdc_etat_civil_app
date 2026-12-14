package org.megamind.rdc_etat_civil_app.ui.screen.main

import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.ui.navigation.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavBarItemTest {

    private fun routesPour(role: Role?) = navBarItemsPour(role).map { it.route }

    @Test
    fun `un etablissement ne voit ni les mariages ni les deces`() {
        val routes = routesPour(Role.ETABLISSEMENT)
        assertFalse(Destination.MARIAGE.name in routes)
        assertFalse(Destination.DECES.name in routes)
        assertTrue(Destination.NAISSANCE.name in routes)
        assertTrue(Destination.DASHBOARD.name in routes)
    }

    @Test
    fun `l'administrateur voit tous les menus`() {
        assertEquals(navBarItems.map { it.route }, routesPour(Role.ADMIN))
    }

    @Test
    fun `les autres roles voient tous les menus sauf la gestion des comptes`() {
        (Role.entries - Role.ETABLISSEMENT - Role.ADMIN).forEach { role ->
            assertEquals(
                navBarItems.map { it.route } - Destination.UTILISATEURS.name,
                routesPour(role),
                "rôle $role",
            )
        }
    }

    @Test
    fun `seul l'administrateur accede a la gestion des comptes`() {
        assertTrue(routeAutorisee(Destination.UTILISATEURS.name, Role.ADMIN))
        (Role.entries - Role.ADMIN).forEach { role ->
            assertFalse(routeAutorisee(Destination.UTILISATEURS.name, role), "rôle $role")
        }
        assertFalse(Destination.UTILISATEURS.name in routesPour(null))
    }

    @Test
    fun `sans role connu seuls les menus communs sont proposes`() {
        val routes = routesPour(null)
        assertFalse(Destination.MARIAGE.name in routes)
        assertFalse(Destination.DECES.name in routes)
        assertTrue(Destination.NAISSANCE.name in routes)
    }

    @Test
    fun `la garde refuse un ecran masque et accepte les routes hors menu`() {
        assertFalse(routeAutorisee(Destination.MARIAGE.name, Role.ETABLISSEMENT))
        assertTrue(routeAutorisee(Destination.MARIAGE.name, Role.OEC))
        assertTrue(routeAutorisee(Destination.LOGIN.name, Role.ETABLISSEMENT))
        assertTrue(routeAutorisee(null, Role.ETABLISSEMENT))
    }

    @Test
    fun `initiales du nom utilisateur`() {
        assertEquals("JM", initiales("jean.mukendi"))
        assertEquals("A", initiales("admin"))
        assertEquals("?", initiales(""))
    }
}
