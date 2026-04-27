package org.megamind.rdc_etat_civil_app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.window.core.layout.WindowSizeClass
import org.megamind.rdc_etat_civil_app.ui.screen.adbout.AboutScreen
import org.megamind.rdc_etat_civil_app.ui.screen.auth.LoginScreen
import org.megamind.rdc_etat_civil_app.ui.screen.dashBoard.DashBoardScreen
import org.megamind.rdc_etat_civil_app.ui.screen.deces.DecesScreen
import org.megamind.rdc_etat_civil_app.ui.screen.mariage.MariageScreen
import org.megamind.rdc_etat_civil_app.ui.screen.naissance.NaissanceScreen
import org.megamind.rdc_etat_civil_app.ui.screen.settings.SettingsScreen

private const val TRANSITION_DURATION = 400

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    startDestination: String = Destination.LOGIN.name,
    windowSizeClass: WindowSizeClass
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        // ✅ Transition par défaut pour TOUTES les destinations
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(TRANSITION_DURATION, easing = EaseInOut)
            ) + fadeIn(tween(TRANSITION_DURATION))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(TRANSITION_DURATION, easing = EaseInOut)
            ) + fadeOut(tween(TRANSITION_DURATION))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(TRANSITION_DURATION, easing = EaseInOut)
            ) + fadeIn(tween(TRANSITION_DURATION))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(TRANSITION_DURATION, easing = EaseInOut)
            ) + fadeOut(tween(TRANSITION_DURATION))
        }
    ) {
        // ✅ LOGIN — transition spéciale : scale + fade (effet "zoom out" moderne)
        composable(
            route = Destination.LOGIN.name,
            exitTransition = {
                scaleOut(
                    targetScale = 0.9f,
                    animationSpec = tween(TRANSITION_DURATION, easing = EaseInOut)
                ) + fadeOut(tween(TRANSITION_DURATION))
            },
            popEnterTransition = {
                scaleIn(
                    initialScale = 0.9f,
                    animationSpec = tween(TRANSITION_DURATION, easing = EaseInOut)
                ) + fadeIn(tween(TRANSITION_DURATION))
            }
        ) {
            LoginScreen(
                windowSizeClass = windowSizeClass,
                onNavigateToMain = {
                    navController.navigate(Destination.DASHBOARD.name) {
                        popUpTo(Destination.LOGIN.name) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Destination.DASHBOARD.name) {
            DashBoardScreen(windowSizeClass = windowSizeClass)
        }

        composable(route = Destination.NAISSANCE.name) {
            NaissanceScreen(windowSizeClass = windowSizeClass)
        }

        composable(route = Destination.MARIAGE.name) {
            MariageScreen(windowSizeClass = windowSizeClass)
        }

        composable(route = Destination.DECES.name) {
            DecesScreen(windowSizeClass = windowSizeClass)
        }

        composable(route = Destination.SETTINGS.name) {
            SettingsScreen(windowSizeClass = windowSizeClass)
        }

        composable(route = Destination.ABOUT.name) {
            AboutScreen()
        }
    }
}