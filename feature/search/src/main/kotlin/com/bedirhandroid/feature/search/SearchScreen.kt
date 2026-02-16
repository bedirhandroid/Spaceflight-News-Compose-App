package com.bedirhandroid.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.bedirhandroid.core.common.UiText
import com.bedirhandroid.core.common.extensions.toRelativeTime
import com.bedirhandroid.core.designsystem.component.ArticleCard
import com.bedirhandroid.core.designsystem.component.EmptyContent
import com.bedirhandroid.core.designsystem.component.ErrorItem
import com.bedirhandroid.core.designsystem.component.FullScreenError
import com.bedirhandroid.core.designsystem.component.FullScreenLoading
import com.bedirhandroid.core.designsystem.component.LoadingItem
import com.bedirhandroid.core.designsystem.component.SpaceNewsDetailTopAppBar
import com.bedirhandroid.core.designsystem.icon.SpaceNewsIcons
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.designsystem.R as DesignSystemR

/**
 * Arama ekrani.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchResults = viewModel.searchResults.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current

    // Callback'leri stabil tut
    val currentOnNavigateToDetail by rememberUpdatedState(onNavigateToDetail)

    // Stabil callback referanslari
    val onArticleClick = remember<(Article) -> Unit> {
        { article -> viewModel.onIntent(SearchContract.Intent.NavigateToDetail(article.id)) }
    }
    val onFavoriteClick = remember<(Article) -> Unit> {
        { article -> viewModel.onIntent(SearchContract.Intent.ToggleFavorite(article)) }
    }

    // Effect'leri dinle
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is SearchContract.Effect.NavigateToDetail -> {
                    currentOnNavigateToDetail(effect.articleId)
                }
                is SearchContract.Effect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.asString(context))
                }
            }
        }
    }

    // Focus'u arama alanina ver
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            SpaceNewsDetailTopAppBar(
                title = stringResource(R.string.search_title),
                onBackClick = onBackClick
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Arama alani
            SearchBar(
                query = uiState.query,
                onQueryChange = { viewModel.onIntent(SearchContract.Intent.UpdateQuery(it)) },
                onSearch = {
                    viewModel.onIntent(SearchContract.Intent.Search)
                    keyboardController?.hide()
                },
                onClear = { viewModel.onIntent(SearchContract.Intent.ClearQuery) },
                focusRequester = focusRequester,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Sonuclar
            SearchResultsContent(
                query = uiState.query,
                error = uiState.error,
                searchResults = searchResults,
                onArticleClick = onArticleClick,
                onFavoriteClick = onFavoriteClick,
                onRetry = { viewModel.onIntent(SearchContract.Intent.Retry) }
            )
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onClear: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.focusRequester(focusRequester),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = {
            Icon(
                imageVector = SpaceNewsIcons.Search,
                contentDescription = null
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = stringResource(DesignSystemR.string.clear)
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        shape = MaterialTheme.shapes.medium
    )
}

@Composable
private fun SearchResultsContent(
    query: String,
    error: UiText?,
    searchResults: LazyPagingItems<Article>,
    onArticleClick: (Article) -> Unit,
    onFavoriteClick: (Article) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val searchError = stringResource(R.string.search_error)
    val loadingError = stringResource(DesignSystemR.string.loading_error)

    Box(modifier = modifier.fillMaxSize()) {
        when {
            error != null -> {
                FullScreenError(
                    message = error.asString(),
                    onRetry = onRetry
                )
            }
            query.isBlank() -> {
                // Arama yapilmadi
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            searchResults.loadState.refresh is LoadState.Loading -> {
                FullScreenLoading()
            }
            searchResults.loadState.refresh is LoadState.Error -> {
                val pagingError = (searchResults.loadState.refresh as LoadState.Error).error
                FullScreenError(
                    message = pagingError.message ?: searchError,
                    onRetry = { searchResults.retry() }
                )
            }
            searchResults.itemCount == 0 && searchResults.loadState.refresh is LoadState.NotLoading -> {
                EmptyContent(
                    title = stringResource(R.string.no_results_title),
                    description = stringResource(R.string.no_results_description),
                    icon = SpaceNewsIcons.Search
                )
            }
            else -> {
                SearchResultsList(
                    searchResults = searchResults,
                    onArticleClick = onArticleClick,
                    onFavoriteClick = onFavoriteClick,
                    loadingError = loadingError
                )
            }
        }
    }
}

@Composable
private fun SearchResultsList(
    searchResults: LazyPagingItems<Article>,
    onArticleClick: (Article) -> Unit,
    onFavoriteClick: (Article) -> Unit,
    loadingError: String,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            count = searchResults.itemCount,
            key = searchResults.itemKey { it.id }
        ) { index ->
            searchResults[index]?.let { article ->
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
        when (val appendState = searchResults.loadState.append) {
            is LoadState.Loading -> {
                item { LoadingItem() }
            }
            is LoadState.Error -> {
                item {
                    ErrorItem(
                        message = appendState.error.message ?: loadingError,
                        onRetry = { searchResults.retry() }
                    )
                }
            }
            is LoadState.NotLoading -> { /* Ignore */ }
        }
    }
}
