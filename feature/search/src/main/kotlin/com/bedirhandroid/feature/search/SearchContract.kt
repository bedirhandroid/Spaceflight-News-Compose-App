package com.bedirhandroid.feature.search

import com.bedirhandroid.core.common.UiText
import com.bedirhandroid.core.domain.model.Article

/**
 * Arama ekrani icin MVI Contract.
 */
object SearchContract {

    /**
     * UI State - Ekran durumu.
     */
    data class UiState(
        val query: String = "",
        val isSearching: Boolean = false,
        val error: UiText? = null
    )

    /**
     * Intent - Kullanici aksiyonlari.
     */
    sealed interface Intent {
        data class UpdateQuery(val query: String) : Intent
        data object Search : Intent
        data object ClearQuery : Intent
        data object Retry : Intent
        data class NavigateToDetail(val articleId: Int) : Intent
        data class ToggleFavorite(val article: Article) : Intent
    }

    /**
     * Effect - Tek seferlik olaylar.
     */
    sealed interface Effect {
        data class NavigateToDetail(val articleId: Int) : Effect
        data class ShowSnackbar(val message: UiText) : Effect
    }
}
