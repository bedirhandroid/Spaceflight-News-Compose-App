package com.bedirhandroid.feature.search.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.bedirhandroid.feature.search.SearchScreen
import kotlinx.serialization.Serializable

/**
 * Arama route.
 */
@Serializable
object SearchRoute

/**
 * Arama ekranina git.
 */
fun NavController.navigateToSearch(navOptions: NavOptions? = null) {
    navigate(SearchRoute, navOptions)
}

/**
 * Arama ekranini NavGraph'a ekler.
 */
fun NavGraphBuilder.searchScreen(
    onBackClick: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    composable<SearchRoute> {
        SearchScreen(
            onBackClick = onBackClick,
            onNavigateToDetail = onNavigateToDetail
        )
    }
}
