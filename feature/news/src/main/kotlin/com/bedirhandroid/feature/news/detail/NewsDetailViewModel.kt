package com.bedirhandroid.feature.news.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.bedirhandroid.core.common.UiText
import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.designsystem.R as DesignSystemR
import com.bedirhandroid.core.domain.usecase.GetArticleDetailUseCase
import com.bedirhandroid.core.domain.usecase.ToggleFavoriteUseCase
import com.bedirhandroid.feature.news.R
import com.bedirhandroid.feature.news.navigation.NewsDetailRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Haber detay ViewModel - MVI Pattern.
 */
@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getArticleDetailUseCase: GetArticleDetailUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val route = savedStateHandle.toRoute<NewsDetailRoute>()
    private val articleId = route.articleId

    private val _uiState = MutableStateFlow(NewsDetailContract.UiState())
    val uiState: StateFlow<NewsDetailContract.UiState> = _uiState.asStateFlow()

    private val _effect = Channel<NewsDetailContract.Effect>()
    val effect: Flow<NewsDetailContract.Effect> = _effect.receiveAsFlow()

    init {
        loadArticle()
    }

    /**
     * Intent'leri isler.
     */
    fun onIntent(intent: NewsDetailContract.Intent) {
        when (intent) {
            is NewsDetailContract.Intent.Retry -> loadArticle()
            is NewsDetailContract.Intent.ToggleFavorite -> toggleFavorite()
            is NewsDetailContract.Intent.Share -> shareArticle()
            is NewsDetailContract.Intent.OpenInBrowser -> openInBrowser()
        }
    }

    private fun loadArticle() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = getArticleDetailUseCase(articleId)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            article = result.data,
                            error = null
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message?.let { msg -> UiText.DynamicString(msg) }
                                ?: UiText.StringResource(R.string.news_load_error)
                        )
                    }
                }
                is Result.Loading -> { /* Ignore */ }
            }
        }
    }

    private fun toggleFavorite() {
        val article = _uiState.value.article ?: return

        viewModelScope.launch {
            when (val result = toggleFavoriteUseCase(article)) {
                is Result.Success -> {
                    val newFavoriteStatus = result.data
                    _uiState.update {
                        it.copy(article = article.copy(isFavorite = newFavoriteStatus))
                    }
                    val message = if (newFavoriteStatus) {
                        UiText.StringResource(DesignSystemR.string.added_to_favorites)
                    } else {
                        UiText.StringResource(DesignSystemR.string.removed_from_favorites)
                    }
                    _effect.send(NewsDetailContract.Effect.ShowSnackbar(message))
                }
                is Result.Error -> {
                    val errorMessage = result.message?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(DesignSystemR.string.an_error_occurred)
                    _effect.send(NewsDetailContract.Effect.ShowSnackbar(errorMessage))
                }
                is Result.Loading -> { /* Ignore */ }
            }
        }
    }

    private fun shareArticle() {
        val article = _uiState.value.article ?: return
        viewModelScope.launch {
            _effect.send(NewsDetailContract.Effect.ShareArticle(article.title, article.url))
        }
    }

    private fun openInBrowser() {
        val article = _uiState.value.article ?: return
        viewModelScope.launch {
            _effect.send(NewsDetailContract.Effect.OpenUrl(article.url))
        }
    }
}
