package com.interview.baseapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.interview.baseapp.presentation.screens.details.DetailsScreen
import com.interview.baseapp.presentation.screens.home.HomeScreen

/**
 * Central navigation graph.
 * TODO: Add new composable() entries for additional screens.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Route.Home,
        modifier = modifier
    ) {
        composable<Route.Home> {
            HomeScreen(
                onItemClick = { itemId ->
                    navController.navigate(Route.Details(itemId))
                }
            )
        }

        composable<Route.Details> { backStackEntry ->
            val route = backStackEntry.toRoute<Route.Details>()
            DetailsScreen(
                itemId = route.itemId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
