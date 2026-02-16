package com.bedirhandroid.core.domain.usecase

import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.domain.manager.FavoriteManager
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.FavoriteRepository
import javax.inject.Inject

/**
 * Haberin favori durumunu degistiren UseCase.
 * true donerse favorilere eklendi, false ise cikarildi demektir.
 * Degisikligi FavoriteManager uzerinden tum ekranlara yayinlar.
 */
class ToggleFavoriteUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
    private val favoriteManager: FavoriteManager
) {
    suspend operator fun invoke(article: Article): Result<Boolean> {
        val result = favoriteRepository.toggleFavorite(article)
        // Basarili ise degisikligi yayinla
        if (result is Result.Success) {
            favoriteManager.notifyFavoriteChanged(article.id, result.data)
        }
        return result
    }
}
