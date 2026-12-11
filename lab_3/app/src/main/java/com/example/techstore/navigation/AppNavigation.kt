package com.example.techstore.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.techstore.data.ProductCatalog
import com.example.techstore.ui.screens.FavoritesScreen
import com.example.techstore.ui.screens.HomeScreen
import com.example.techstore.ui.screens.product.ProductRoute

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(
                products = ProductCatalog.products,
                onProductClick = { productId ->
                    navController.navigate(ProductDetails(productId = productId))
                },
                onFavoritesClick = {
                    navController.navigate(Favorites)
                }
            )
        }

        composable<Favorites> {
            FavoritesScreen(onBack = { navController.popBackStack() })
        }

        composable<ProductDetails> {
            ProductRoute(onBack = { navController.popBackStack() })
        }
    }
}