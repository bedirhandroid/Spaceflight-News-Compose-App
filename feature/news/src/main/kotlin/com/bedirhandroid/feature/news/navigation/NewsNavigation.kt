package com.bedirhandroid.feature.news.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.bedirhandroid.feature.news.detail.NewsDetailScreen
import com.bedirhandroid.feature.news.list.NewsListScreen
import kotlinx.serialization.Serializable

/**
 * Haber listesi route.
 */
@Serializable
object NewsListRoute

/**
 * Haber detay route.
 */
@Serializable
data class NewsDetailRoute(val articleId: Int)

/**
 * Haber listesine git.
 */
fun NavController.navigateToNewsList(navOptions: NavOptions? = null) {
    navigate(NewsListRoute, navOptions)
}

/**
 * Haber detayina git.
 */
fun NavController.navigateToNewsDetail(articleId: Int, navOptions: NavOptions? = null) {
    navigate(NewsDetailRoute(articleId), navOptions)
}

/**
 * Haber listesi ekranini NavGraph'a ekler.
 */
fun NavGraphBuilder.newsListScreen(
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToSearch: () -> Unit
) {
    composable<NewsListRoute> {
        NewsListScreen(
            onNavigateToDetail = onNavigateToDetail,
            onNavigateToFavorites = onNavigateToFavorites,
            onNavigateToSearch = onNavigateToSearch
        )
    }
}

/**
 * Haber detay ekranini NavGraph'a ekler.
 */
fun NavGraphBuilder.newsDetailScreen(
    onBackClick: () -> Unit
) {
    composable<NewsDetailRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<NewsDetailRoute>()
        NewsDetailScreen(
            articleId = route.articleId,
            onBackClick = onBackClick
        )
    }
}
