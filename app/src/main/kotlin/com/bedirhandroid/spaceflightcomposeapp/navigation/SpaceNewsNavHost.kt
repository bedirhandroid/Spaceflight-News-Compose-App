package com.bedirhandroid.spaceflightcomposeapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.bedirhandroid.feature.favorites.navigation.favoritesScreen
import com.bedirhandroid.feature.favorites.navigation.navigateToFavorites
import com.bedirhandroid.feature.news.navigation.NewsListRoute
import com.bedirhandroid.feature.news.navigation.navigateToNewsDetail
import com.bedirhandroid.feature.news.navigation.newsDetailScreen
import com.bedirhandroid.feature.news.navigation.newsListScreen
import com.bedirhandroid.feature.search.navigation.navigateToSearch
import com.bedirhandroid.feature.search.navigation.searchScreen

/**
 * Ana navigation host.
 * Tum ekranlari icerir.
 */
@Composable
fun SpaceNewsNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NewsListRoute,
        modifier = modifier
    ) {
        // Haber listesi
        newsListScreen(
            onNavigateToDetail = { articleId ->
                navController.navigateToNewsDetail(articleId)
            },
            onNavigateToFavorites = {
                navController.navigateToFavorites()
            },
            onNavigateToSearch = {
                navController.navigateToSearch()
            }
        )

        // Haber detayi
        newsDetailScreen(
            onBackClick = {
                navController.popBackStack()
            }
        )

        // Favoriler
        favoritesScreen(
            onBackClick = {
                navController.popBackStack()
            },
            onNavigateToDetail = { articleId ->
                navController.navigateToNewsDetail(articleId)
            }
        )

        // Arama
        searchScreen(
            onBackClick = {
                navController.popBackStack()
            },
            onNavigateToDetail = { articleId ->
                navController.navigateToNewsDetail(articleId)
            }
        )
    }
}
