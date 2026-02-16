package com.bedirhandroid.core.domain.usecase

import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.ArticleRepository
import com.bedirhandroid.core.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Haber detayini getiren UseCase.
 * Favori durumunu da icerir.
 */
class GetArticleDetailUseCase @Inject constructor(
    private val articleRepository: ArticleRepository,
    private val favoriteRepository: FavoriteRepository
) {
    suspend operator fun invoke(articleId: Int): Result<Article> {
        return when (val result = articleRepository.getArticleById(articleId)) {
            is Result.Success -> {
                val isFavorite = favoriteRepository.isFavorite(articleId).first()
                Result.Success(result.data.copy(isFavorite = isFavorite))
            }
            is Result.Error -> result
            is Result.Loading -> Result.Loading
        }
    }
}
