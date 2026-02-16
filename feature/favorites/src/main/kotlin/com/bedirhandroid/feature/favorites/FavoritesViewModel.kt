package com.bedirhandroid.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bedirhandroid.core.common.UiText
import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.designsystem.R as DesignSystemR
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.usecase.GetFavoritesUseCase
import com.bedirhandroid.core.domain.usecase.ToggleFavoriteUseCase
import com.bedirhandroid.feature.favorites.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Favoriler ViewModel - MVI Pattern.
 */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesContract.UiState())
    val uiState: StateFlow<FavoritesContract.UiState> = _uiState.asStateFlow()

    private val _effect = Channel<FavoritesContract.Effect>()
    val effect: Flow<FavoritesContract.Effect> = _effect.receiveAsFlow()

    init {
        loadFavorites()
    }

    /**
     * Intent'leri isler.
     */
    fun onIntent(intent: FavoritesContract.Intent) {
        when (intent) {
            is FavoritesContract.Intent.NavigateToDetail -> navigateToDetail(intent.articleId)
            is FavoritesContract.Intent.RemoveFavorite -> removeFavorite(intent.article)
            is FavoritesContract.Intent.Retry -> retry()
        }
    }

    private fun retry() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        loadFavorites()
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            getFavoritesUseCase()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.message?.let { msg -> UiText.DynamicString(msg) }
                                ?: UiText.StringResource(R.string.favorites_load_error)
                        )
                    }
                }
                .collect { favorites ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            favorites = favorites,
                            error = null
                        )
                    }
                }
        }
    }

    private fun navigateToDetail(articleId: Int) {
        viewModelScope.launch {
            _effect.send(FavoritesContract.Effect.NavigateToDetail(articleId))
        }
    }

    private fun removeFavorite(article: Article) {
        viewModelScope.launch {
            when (val result = toggleFavoriteUseCase(article)) {
                is Result.Success -> {
                    _effect.send(
                        FavoritesContract.Effect.ShowSnackbar(
                            UiText.StringResource(DesignSystemR.string.removed_from_favorites)
                        )
                    )
                }
                is Result.Error -> {
                    val errorMessage = result.message?.let { UiText.DynamicString(it) }
                        ?: UiText.StringResource(DesignSystemR.string.an_error_occurred)
                    _effect.send(FavoritesContract.Effect.ShowSnackbar(errorMessage))
                }
                is Result.Loading -> { /* Ignore */ }
            }
        }
    }
}
