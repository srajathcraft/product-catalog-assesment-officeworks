package com.example.productcatalogue.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.productcatalogue.presentation.CatalogueViewModel
import com.example.productcatalogue.presentation.HomeScreen
import com.example.productcatalogue.presentation.CategoryScreen
import com.example.productcatalogue.presentation.ProductScreen

@Composable
fun CatalogueNavHost(
    viewModel: CatalogueViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.HOME,
        enterTransition = {
            fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300))
        }
    ) {

        composable(Screen.HOME) {
            HomeScreen(
                vm = viewModel,
                onCategory = { category ->
                    navController.navigate(Screen.category(category))
                },
                onProduct = { id ->
                    navController.navigate(Screen.product(id))
                }
            )
        }

        composable(
            route = Screen.CATEGORY,
            arguments = listOf(
                navArgument("category") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val category = entry.arguments
                ?.getString("category")
                .orEmpty()

            CategoryScreen(
                vm = viewModel,
                category = category,
                onBack = {
                    navController.popBackStack()
                },
                onProduct = { id ->
                    navController.navigate(Screen.product(id))
                }
            )
        }

        composable(
            route = Screen.PRODUCT,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            ProductScreen(
                vm = viewModel,
                id = entry.arguments?.getInt("id") ?: 0,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}