package com.bedirhandroid.core.domain.usecase

import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Favori haberleri getiren UseCase.
 */
class GetFavoritesUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    operator fun invoke(): Flow<List<Article>> {
        return favoriteRepository.getFavorites()
    }
}
