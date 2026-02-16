package com.bedirhandroid.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.bedirhandroid.core.common.UiText
import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.designsystem.R as DesignSystemR
import com.bedirhandroid.core.domain.manager.FavoriteManager
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.usecase.SearchArticlesUseCase
import com.bedirhandroid.core.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Arama ViewModel - MVI Pattern.
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchArticlesUseCase: SearchArticlesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    favoriteManager: FavoriteManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchContract.UiState())
    val uiState: StateFlow<SearchContract.UiState> = _uiState.asStateFlow()

    private val _effect = Channel<SearchContract.Effect>()
    val effect: Flow<SearchContract.Effect> = _effect.receiveAsFlow()

    private val searchQuery = MutableStateFlow("")

    // Lokal favori degisikliklerini takip eder (articleId -> isFavorite)
    private val _favoriteUpdates = MutableStateFlow<Map<Int, Boolean>>(emptyMap())

    init {
        // Diger ekranlardan gelen favori degisikliklerini dinle
        viewModelScope.launch {
            favoriteManager.favoriteChanges.collect { change ->
                _favoriteUpdates.update { current ->
                    current + (change.articleId to change.isFavorite)
                }
            }
        }
    }

    // Arama sonuclarini once cache'le
    private val cachedSearchResults: Flow<PagingData<Article>> = searchQuery
        .debounce(500)
        .distinctUntilChanged()
        .filter { it.isNotBlank() }
        .flatMapLatest { query ->
            _uiState.update { it.copy(isSearching = true) }
            // Yeni arama yapildiginda favori guncellemelerini temizle
            _favoriteUpdates.value = emptyMap()
            searchArticlesUseCase(query)
        }
        .cachedIn(viewModelScope)

    /**
     * Arama sonuclari.
     * Query degistikce otomatik olarak yenilenir.
     * Favori degisiklikleri aninda UI'a yansir.
     */
    val searchResults: Flow<PagingData<Article>> = combine(
        cachedSearchResults,
        _favoriteUpdates
    ) { pagingData, favoriteUpdates ->
        pagingData.map { article ->
            // Lokal guncelleme varsa onu kullan, yoksa mevcut durumu koru
            val updatedFavorite = favoriteUpdates[article.id] ?: article.isFavorite
            article.copy(isFavorite = updatedFavorite)
        }
    }

    /**
     * Intent'leri isler.
     */
    fun onIntent(intent: SearchContract.Intent) {
        when (intent) {
            is SearchContract.Intent.UpdateQuery -> updateQuery(intent.query)
            is SearchContract.Intent.Search -> search()
            is SearchContract.Intent.ClearQuery -> clearQuery()
            is SearchContract.Intent.Retry -> retry()
            is SearchContract.Intent.NavigateToDetail -> navigateToDetail(intent.articleId)
            is SearchContract.Intent.ToggleFavorite -> toggleFavorite(intent.article)
        }
    }

    private fun updateQuery(query: String) {
        _uiState.update { it.copy(query = query, error = null) }
        searchQuery.value = query
    }

    private fun search() {
        val query = _uiState.value.query
        if (query.isNotBlank()) {
            searchQuery.value = query
        }
    }

    private fun clearQuery() {
        _uiState.update { it.copy(query = "", isSearching = false, error = null) }
        searchQuery.value = ""
    }

    private fun retry() {
        _uiState.update { it.copy(error = null) }
        val query = _uiState.value.query
        if (query.isNotBlank()) {
            searchQuery.value = query
        }
    }

    private fun navigateToDetail(articleId: Int) {
        viewModelScope.launch {
            _effect.send(SearchContract.Effect.NavigateToDetail(articleId))
        }
    }

    private fun toggleFavorite(article: Article) {
        // Oncelikle UI'i aninda guncelle (optimistic update)
        val newFavoriteState = !article.isFavorite
        _favoriteUpdates.update { current ->
            current + (article.id to newFavoriteState)
        }

        viewModelScope.launch {
            when (val result = toggleFavoriteUseCase(article)) {
                is Result.Success -> {
                    val message = if (result.data) {
                        UiText.StringResource(DesignSystemR.string.added_to_favorites)
                    } else {
                        UiText.StringResource(DesignSystemR.string.removed_from_favorites)
                    }
                    _effect.send(SearchContract.Effect.ShowSnackbar(message))
                }
                is Result.Error -> {
                    // Hata durumunda onceki duruma geri don
                    _favoriteUpdates.update { current ->
                        current + (article.id to article.isFavorite)
                    }
                    val errorMessage = result.message?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(DesignSystemR.string.an_error_occurred)
                    _effect.send(SearchContract.Effect.ShowSnackbar(errorMessage))
                }
                is Result.Loading -> { /* Ignore */ }
            }
        }
    }
}
