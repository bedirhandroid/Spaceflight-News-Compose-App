package com.bedirhandroid.feature.favorites.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.bedirhandroid.feature.favorites.FavoritesScreen
import kotlinx.serialization.Serializable

/**
 * Favoriler route.
 */
@Serializable
object FavoritesRoute

/**
 * Favorilere git.
 */
fun NavController.navigateToFavorites(navOptions: NavOptions? = null) {
    navigate(FavoritesRoute, navOptions)
}

/**
 * Favoriler ekranini NavGraph'a ekler.
 */
fun NavGraphBuilder.favoritesScreen(
    onBackClick: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    composable<FavoritesRoute> {
        FavoritesScreen(
            onBackClick = onBackClick,
            onNavigateToDetail = onNavigateToDetail
        )
    }
}
