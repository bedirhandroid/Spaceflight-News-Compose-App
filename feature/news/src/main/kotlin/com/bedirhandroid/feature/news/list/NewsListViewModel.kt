package com.bedirhandroid.feature.news.list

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
import com.bedirhandroid.core.domain.usecase.GetArticlesUseCase
import com.bedirhandroid.core.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Haber listesi ViewModel - MVI Pattern.
 */
@HiltViewModel
class NewsListViewModel @Inject constructor(
    getArticlesUseCase: GetArticlesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    favoriteManager: FavoriteManager
) : ViewModel() {

    private val _effect = Channel<NewsListContract.Effect>()
    val effect: Flow<NewsListContract.Effect> = _effect.receiveAsFlow()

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

    // PagingData'yi once cache'le
    private val cachedArticles = getArticlesUseCase().cachedIn(viewModelScope)

    /**
     * Sayfalanmis haber listesi.
     * Favori degisiklikleri aninda UI'a yansir.
     */
    val articles: Flow<PagingData<Article>> = combine(
        cachedArticles,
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
    fun onIntent(intent: NewsListContract.Intent) {
        when (intent) {
            is NewsListContract.Intent.NavigateToDetail -> navigateToDetail(intent.articleId)
            is NewsListContract.Intent.ToggleFavorite -> toggleFavorite(intent.article)
            is NewsListContract.Intent.Refresh -> { /* Handled by PullToRefreshBox directly */ }
        }
    }

    private fun navigateToDetail(articleId: Int) {
        viewModelScope.launch {
            _effect.send(NewsListContract.Effect.NavigateToDetail(articleId))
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
                    _effect.send(NewsListContract.Effect.ShowSnackbar(message))
                }
                is Result.Error -> {
                    // Hata durumunda onceki duruma geri don
                    _favoriteUpdates.update { current ->
                        current + (article.id to article.isFavorite)
                    }
                    val errorMessage = result.message?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(DesignSystemR.string.an_error_occurred)
                    _effect.send(NewsListContract.Effect.ShowSnackbar(errorMessage))
                }
                is Result.Loading -> { /* Ignore */ }
            }
        }
    }
}
