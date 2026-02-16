package com.bedirhandroid.core.data.repository

import com.bedirhandroid.core.common.extensions.safeDbCall
import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.database.dao.FavoriteDao
import com.bedirhandroid.core.database.mapper.toDomainFromFavorites
import com.bedirhandroid.core.database.mapper.toFavoriteEntity
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * FavoriteRepository implementasyonu.
 * Local database kullanir.
 */
@Singleton
class FavoriteRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao
) : FavoriteRepository {

    override fun getFavorites(): Flow<List<Article>> {
        return favoriteDao.getFavorites().map { entities ->
            entities.toDomainFromFavorites()
        }
    }

    override fun isFavorite(articleId: Int): Flow<Boolean> {
        return favoriteDao.isFavorite(articleId)
    }

    override suspend fun addToFavorites(article: Article): Result<Unit> {
        return safeDbCall {
            favoriteDao.insertFavorite(article.toFavoriteEntity())
        }
    }

    override suspend fun removeFromFavorites(articleId: Int): Result<Unit> {
        return safeDbCall {
            favoriteDao.deleteFavorite(articleId)
        }
    }

    override suspend fun toggleFavorite(article: Article): Result<Boolean> {
        return safeDbCall {
            val isFavorite = favoriteDao.isFavorite(article.id).first()
            if (isFavorite) {
                favoriteDao.deleteFavorite(article.id)
                false // Favorilerden cikarildi
            } else {
                favoriteDao.insertFavorite(article.toFavoriteEntity())
                true // Favorilere eklendi
            }
        }
    }
}
