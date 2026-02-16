package com.bedirhandroid.feature.favorites

import com.bedirhandroid.core.common.UiText
import com.bedirhandroid.core.domain.model.Article

/**
 * Favoriler ekrani icin MVI Contract.
 */
object FavoritesContract {

    /**
     * UI State - Ekran durumu.
     */
    data class UiState(
        val isLoading: Boolean = true,
        val favorites: List<Article> = emptyList(),
        val error: UiText? = null
    )

    /**
     * Intent - Kullanici aksiyonlari.
     */
    sealed interface Intent {
        data class NavigateToDetail(val articleId: Int) : Intent
        data class RemoveFavorite(val article: Article) : Intent
        data object Retry : Intent
    }

    /**
     * Effect - Tek seferlik olaylar.
     */
    sealed interface Effect {
        data class NavigateToDetail(val articleId: Int) : Effect
        data class ShowSnackbar(val message: UiText) : Effect
    }
}
