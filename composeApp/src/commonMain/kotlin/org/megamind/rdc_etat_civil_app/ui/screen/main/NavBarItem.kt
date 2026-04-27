package org.megamind.rdc_etat_civil_app.ui.screen.main

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BabyChangingStation
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import org.jetbrains.compose.resources.DrawableResource
import org.megamind.rdc_etat_civil_app.ui.navigation.Destination
import rdc_etat_civil_app.composeapp.generated.resources.Res
import rdc_etat_civil_app.composeapp.generated.resources.baby_fill
import rdc_etat_civil_app.composeapp.generated.resources.background
import rdc_etat_civil_app.composeapp.generated.resources.rings_wedding_fill
import rdc_etat_civil_app.composeapp.generated.resources.tombo_fill


data class NavBarItem(

    val label: String,
    val icon: ImageVector,
    val route: String
)


val navBarItems = listOf(
    NavBarItem("Tableau de bord", Icons.Rounded.Dashboard, Destination.DASHBOARD.name),
    NavBarItem("Naissances", Icons.Rounded.BabyChangingStation, Destination.NAISSANCE.name),
    NavBarItem("Mariages", Icons.Rounded.Grade, Destination.MARIAGE.name),
    NavBarItem("Decès", Icons.Rounded.People, Destination.DECES.name),
    NavBarItem("Paramètres", Icons.Rounded.Settings, Destination.SETTINGS.name),
    NavBarItem("A propos", Icons.Rounded.Info, Destination.ABOUT.name),

    )