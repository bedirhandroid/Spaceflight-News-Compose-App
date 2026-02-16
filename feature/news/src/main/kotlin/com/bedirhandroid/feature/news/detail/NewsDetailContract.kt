package com.bedirhandroid.feature.news.detail

import com.bedirhandroid.core.common.UiText
import com.bedirhandroid.core.domain.model.Article

/**
 * Haber detay ekrani icin MVI Contract.
 */
object NewsDetailContract {

    /**
     * UI State - Ekran durumu.
     */
    data class UiState(
        val isLoading: Boolean = true,
        val article: Article? = null,
        val error: UiText? = null
    )

    /**
     * Intent - Kullanici aksiyonlari.
     */
    sealed interface Intent {
        data object Retry : Intent
        data object ToggleFavorite : Intent
        data object Share : Intent
        data object OpenInBrowser : Intent
    }

    /**
     * Effect - Tek seferlik olaylar.
     */
    sealed interface Effect {
        data class ShowSnackbar(val message: UiText) : Effect
        data class OpenUrl(val url: String) : Effect
        data class ShareArticle(val title: String, val url: String) : Effect
    }
}
