package org.megamind.rdc_etat_civil_app.ui.screen.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import org.koin.compose.viewmodel.koinViewModel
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

/** Routes affichées avec le panneau latéral et la barre d'état (toutes sauf la connexion). */
private val routesApplication = navBarItems.map { it.route }.toSet()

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

    val afficherChrome = currentDestination?.hierarchy?.any { it.route in routesApplication } == true

    // Sur une fenêtre étroite, le panneau se replie en rail d'icônes ; l'utilisateur peut basculer.
    val isCompact = windowSizeClass.windowWidthSizeClass != WindowWidthSizeClass.EXPANDED
    var replie by rememberSaveable { mutableStateOf(isCompact) }
    LaunchedEffect(isCompact) { replie = isCompact }

    // Garde : un rôle ne reste jamais sur un écran dont l'entrée lui est masquée.
    val routeCourante = currentDestination?.route
    LaunchedEffect(routeCourante, uiState.userRole) {
        if (!routeAutorisee(routeCourante, uiState.userRole)) {
            navController.naviguerVers(Destination.DASHBOARD.name)
        }
    }

    val items = remember(uiState.userRole) { navBarItemsPour(uiState.userRole) }

    // Android (bord à bord) : barres système et encoche d'une tablette en paysage
    Scaffold(contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout), bottomBar = {
        if (afficherChrome) AppStatusBar(
            userName = uiState.userName ?: "",
            userRole = uiState.userRole?.name ?: "",
            territoryBadge = uiState.territoryBadge,
        )
    }) { innerPadding ->

        // Marges consommées : les Scaffold des écrans ne les ajoutent pas une seconde fois
        Row(Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)) {

            AnimatedVisibility(visible = afficherChrome, enter = fadeIn(), exit = fadeOut()) {
                PanneauLateral(
                    items = items,
                    currentDestination = currentDestination,
                    replie = replie,
                    onBasculerReplie = { replie = !replie },
                    onNaviguer = { item -> navController.naviguerVers(item.route) },
                    userName = uiState.userName,
                    userRole = uiState.userRole,
                    territoryBadge = uiState.territoryBadge,
                    onDeconnexion = {
                        cleanToken()
                        navController.navigate(Destination.LOGIN.name) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }

            AppNavHost(
                modifier = Modifier.weight(1f),
                navController = navController,
                windowSizeClass = windowSizeClass
            )
        }
    }
}

/** Navigation entre écrans de premier niveau : une seule instance, état conservé. */
private fun NavHostController.naviguerVers(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
