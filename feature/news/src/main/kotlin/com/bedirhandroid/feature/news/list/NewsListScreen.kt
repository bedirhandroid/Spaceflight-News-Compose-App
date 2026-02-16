package com.bedirhandroid.feature.news.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.bedirhandroid.core.common.extensions.toRelativeTime
import com.bedirhandroid.core.designsystem.R as DesignSystemR
import com.bedirhandroid.feature.news.R
import com.bedirhandroid.core.designsystem.component.ArticleCard
import com.bedirhandroid.core.designsystem.component.EmptyContent
import com.bedirhandroid.core.designsystem.component.ErrorItem
import com.bedirhandroid.core.designsystem.component.FullScreenError
import com.bedirhandroid.core.designsystem.component.FullScreenLoading
import com.bedirhandroid.core.designsystem.component.LoadingItem
import com.bedirhandroid.core.designsystem.component.SpaceNewsTopAppBar
import com.bedirhandroid.core.designsystem.icon.SpaceNewsIcons
import com.bedirhandroid.core.domain.model.Article

/**
 * Haber listesi ekrani.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsListScreen(
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToSearch: () -> Unit,
    viewModel: NewsListViewModel = hiltViewModel()
) {
    val articles = viewModel.articles.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Callback'leri stabil tut
    val currentOnNavigateToDetail by rememberUpdatedState(onNavigateToDetail)

    // Refresh durumunu Paging loadState'den al
    val isRefreshing by remember {
        derivedStateOf { articles.loadState.refresh is LoadState.Loading }
    }

    // Stabil callback referanslari
    val onArticleClick = remember<(Article) -> Unit> {
        { article -> viewModel.onIntent(NewsListContract.Intent.NavigateToDetail(article.id)) }
    }
    val onFavoriteClick = remember<(Article) -> Unit> {
        { article -> viewModel.onIntent(NewsListContract.Intent.ToggleFavorite(article)) }
    }

    // Effect'leri dinle
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is NewsListContract.Effect.NavigateToDetail -> {
                    currentOnNavigateToDetail(effect.articleId)
                }
                is NewsListContract.Effect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.asString(context))
                }
            }
        }
    }

    Scaffold(
        topBar = {
            SpaceNewsTopAppBar(
                title = stringResource(R.string.news_list_title),
                actions = {
                    IconButton(onClick = onNavigateToSearch) {
                        Icon(
                            imageVector = SpaceNewsIcons.Search,
                            contentDescription = stringResource(DesignSystemR.string.search)
                        )
                    }
                    IconButton(onClick = onNavigateToFavorites) {
                        Icon(
                            imageVector = SpaceNewsIcons.Favorites,
                            contentDescription = stringResource(DesignSystemR.string.favorites)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { articles.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NewsListContent(
                articles = articles,
                onArticleClick = onArticleClick,
                onFavoriteClick = onFavoriteClick
            )
        }
    }
}

@Composable
private fun NewsListContent(
    articles: LazyPagingItems<Article>,
    onArticleClick: (Article) -> Unit,
    onFavoriteClick: (Article) -> Unit,
    modifier: Modifier = Modifier
) {
    val unknownError = stringResource(DesignSystemR.string.unknown_error)

    Box(modifier = modifier.fillMaxSize()) {
        when (val loadState = articles.loadState.refresh) {
            is LoadState.Loading -> {
                FullScreenLoading()
            }
            is LoadState.Error -> {
                FullScreenError(
                    message = loadState.error.message ?: unknownError,
                    onRetry = { articles.retry() }
                )
            }
            is LoadState.NotLoading -> {
                if (articles.itemCount == 0) {
                    EmptyContent(
                        title = stringResource(R.string.news_not_found_title),
                        description = stringResource(R.string.news_not_found_description)
                    )
                } else {
                    ArticleList(
                        articles = articles,
                        onArticleClick = onArticleClick,
                        onFavoriteClick = onFavoriteClick
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleList(
    articles: LazyPagingItems<Article>,
    onArticleClick: (Article) -> Unit,
    onFavoriteClick: (Article) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            count = articles.itemCount,
            key = articles.itemKey { it.id }
        ) { index ->
            articles[index]?.let { article ->
                ArticleCard(
                    title = article.title,
                    summary = article.summary,
                    imageUrl = article.imageUrl,
                    newsSite = article.newsSite,
                    publishedAt = article.publishedAt.toRelativeTime(),
                    isFavorite = article.isFavorite,
                    onClick = { onArticleClick(article) },
                    onFavoriteClick = { onFavoriteClick(article) }
                )
            }
        }

        // Append load state
        when (val appendState = articles.loadState.append) {
            is LoadState.Loading -> {
                item { LoadingItem() }
            }
            is LoadState.Error -> {
                item {
                    val loadingError = stringResource(DesignSystemR.string.loading_error)
                    ErrorItem(
                        message = appendState.error.message ?: loadingError,
                        onRetry = { articles.retry() }
                    )
                }
            }
            is LoadState.NotLoading -> { /* Ignore */ }
        }
    }
}
