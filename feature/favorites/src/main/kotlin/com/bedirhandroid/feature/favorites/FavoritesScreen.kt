package com.bedirhandroid.feature.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bedirhandroid.core.common.extensions.toRelativeTime
import com.bedirhandroid.core.designsystem.component.ArticleCard
import com.bedirhandroid.core.designsystem.component.EmptyContent
import com.bedirhandroid.core.designsystem.component.FullScreenError
import com.bedirhandroid.core.designsystem.component.FullScreenLoading
import com.bedirhandroid.core.designsystem.component.SpaceNewsDetailTopAppBar
import com.bedirhandroid.core.designsystem.icon.SpaceNewsIcons
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.feature.favorites.R

/**
 * Favoriler ekrani.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBackClick: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Effect'leri dinle
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is FavoritesContract.Effect.NavigateToDetail -> {
                    onNavigateToDetail(effect.articleId)
                }
                is FavoritesContract.Effect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.asString(context))
                }
            }
        }
    }

    Scaffold(
        topBar = {
            SpaceNewsDetailTopAppBar(
                title = stringResource(R.string.favorites_title),
                onBackClick = onBackClick
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        FavoritesContent(
            uiState = uiState,
            onArticleClick = { article ->
                viewModel.onIntent(FavoritesContract.Intent.NavigateToDetail(article.id))
            },
            onRemoveFavorite = { article ->
                viewModel.onIntent(FavoritesContract.Intent.RemoveFavorite(article))
            },
            onRetry = { viewModel.onIntent(FavoritesContract.Intent.Retry) },
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
private fun FavoritesContent(
    uiState: FavoritesContract.UiState,
    onArticleClick: (Article) -> Unit,
    onRemoveFavorite: (Article) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val error = uiState.error

    when {
        uiState.isLoading -> {
            FullScreenLoading(modifier = modifier)
        }
        error != null -> {
            FullScreenError(
                message = error.asString(),
                onRetry = onRetry,
                modifier = modifier
            )
        }
        uiState.favorites.isEmpty() -> {
            EmptyContent(
                title = stringResource(R.string.no_favorites_title),
                description = stringResource(R.string.no_favorites_description),
                icon = SpaceNewsIcons.FavoritesOutlined,
                modifier = modifier
            )
        }
        else -> {
            FavoritesList(
                favorites = uiState.favorites,
                onArticleClick = onArticleClick,
                onRemoveFavorite = onRemoveFavorite,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun FavoritesList(
    favorites: List<Article>,
    onArticleClick: (Article) -> Unit,
    onRemoveFavorite: (Article) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = favorites,
            key = { it.id }
        ) { article ->
            ArticleCard(
                title = article.title,
                summary = article.summary,
                imageUrl = article.imageUrl,
                newsSite = article.newsSite,
                publishedAt = article.publishedAt.toRelativeTime(),
                isFavorite = true,
                onClick = { onArticleClick(article) },
                onFavoriteClick = { onRemoveFavorite(article) }
            )
        }
    }
}
