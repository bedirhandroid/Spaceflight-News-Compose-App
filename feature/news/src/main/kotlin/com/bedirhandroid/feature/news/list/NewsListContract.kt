package com.bedirhandroid.feature.news.list

import com.bedirhandroid.core.common.UiText
import com.bedirhandroid.core.domain.model.Article

/**
 * Haber listesi ekrani icin MVI Contract.
 */
object NewsListContract {

    /**
     * UI State - Ekran durumu.
     */
    data class UiState(
        val isRefreshing: Boolean = false
    )

    /**
     * Intent - Kullanici aksiyonlari.
     */
    sealed interface Intent {
        data class NavigateToDetail(val articleId: Int) : Intent
        data class ToggleFavorite(val article: Article) : Intent
        data object Refresh : Intent
    }

    /**
     * Effect - Tek seferlik olaylar.
     */
    sealed interface Effect {
        data class NavigateToDetail(val articleId: Int) : Effect
        data class ShowSnackbar(val message: UiText) : Effect
    }
}
