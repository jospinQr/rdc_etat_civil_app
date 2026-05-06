package org.megamind.rdc_etat_civil_app.ui.screen.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import org.koin.compose.viewmodel.koinViewModel
import org.megamind.rdc_etat_civil_app.domain.model.Role
import org.megamind.rdc_etat_civil_app.ui.component.DrawerHeader
import org.megamind.rdc_etat_civil_app.ui.component.NavigationDrawerItems
import org.megamind.rdc_etat_civil_app.ui.navigation.AppNavHost
import org.megamind.rdc_etat_civil_app.ui.navigation.Destination

@Composable
fun MainScreen(
    windowSizeClass: WindowSizeClass,
    onLoginScreenVisibilityChange: (Boolean) -> Unit = {},
    viewModel: MainViewModel = koinViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MainScreenContent(
        windowSizeClass = windowSizeClass,
        onLoginScreenVisibilityChange = onLoginScreenVisibilityChange,
        uiState = uiState,
        cleanToken = viewModel::clearToken
    )

}

@Composable
fun MainScreenContent(
    windowSizeClass: WindowSizeClass,
    onLoginScreenVisibilityChange: (Boolean) -> Unit,
    uiState: AdminMainUiState,
    cleanToken: () -> Unit
) {


    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isLoginVisible = currentDestination?.hierarchy?.any {
        it.route == Destination.LOGIN.name
    } == true
    LaunchedEffect(isLoginVisible) {
        onLoginScreenVisibilityChange(isLoginVisible)
    }


    // Déterminer si on doit afficher le BottomBar
    val showBottomBar = currentDestination?.hierarchy?.any {
        it.route in listOf(
            Destination.NAISSANCE.name,
            Destination.MARIAGE.name,
            Destination.DECES.name,
            Destination.DASHBOARD.name,
            Destination.SETTINGS.name,
            Destination.ABOUT.name,

            )
    } == true

    val isCompact =
        windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.COMPACT || windowSizeClass.windowWidthSizeClass == WindowWidthSizeClass.MEDIUM



    AdminExpendedMainScreen(
        windowSizeClass = windowSizeClass,
        navBarItems = navBarItems,
        showBottomBar = showBottomBar,
        currentDestination = currentDestination,
        navController = navController,
        uiState = uiState,
        cleanToken = cleanToken

    )


}


@Composable
private fun AdminExpendedMainScreen(
    windowSizeClass: WindowSizeClass,
    navBarItems: List<NavBarItem>,
    showBottomBar: Boolean,
    currentDestination: NavDestination?,
    navController: NavHostController,
    uiState: AdminMainUiState,
    cleanToken:()-> Unit
) {


    Scaffold(bottomBar = {
        if (showBottomBar) AppStatusBar(
            userName = uiState.userName ?: "",
            userRole = uiState.userRole?.name ?: "",
            territoryBadge = uiState.territoryBadge,
        )
    }) { innerPadding ->

        PermanentNavigationDrawer(
            modifier = Modifier.padding(innerPadding),
            drawerContent = {

                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = fadeIn(),
                )
                {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(240.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = .09f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            DrawerHeader(
                                modifier = Modifier.padding(16.dp),

                                )
                            Divider(modifier = Modifier.padding(vertical = 8.dp))

                            // Les premiers items de navigation (sans les 2 derniers)
                            navBarItems.dropLast(2).forEachIndexed { index, item ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == item.route
                                }
                                NavigationDrawerItems(
                                    modifier = Modifier,
                                    selected = selected == true,
                                    index = index,
                                    label = item.label,
                                    icon = item.icon,
                                    onItemClick = {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }

                            // Spacer qui pousse les 2 derniers items vers le bas
                            Spacer(modifier = Modifier.weight(1f))

                            // Optionnel : Divider avant les items du bas
                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )

                            // Les 2 derniers items (Paramètres et Déconnexion) en bas
                            navBarItems.takeLast(2).forEachIndexed { relativeIndex, item ->
                                val index =
                                    navBarItems.size - 2 + relativeIndex // Index réel dans la liste complète
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == item.route
                                }
                                val isLogout =
                                    index == navBarItems.lastIndex // Vérifie si c'est l'item de déconnexion


                                NavigationDrawerItems(
                                    modifier = Modifier,
                                    selected = selected == true,
                                    index = index,
                                    label = item.label,
                                    icon = item.icon,
                                    onItemClick = {

                                        if (isLogout) {

                                            cleanToken()
                                            navController.navigate(Destination.LOGIN.name) {
                                                popUpTo(0) {
                                                    inclusive = true
                                                }
                                            }

                                        } else {


                                            navController.navigate(item.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }

                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        ) {

            AppNavHost(
                modifier = Modifier.padding(innerPadding),
                navController = navController,
                windowSizeClass = windowSizeClass
            )


        }
    }
}
