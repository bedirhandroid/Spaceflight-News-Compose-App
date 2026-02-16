package com.bedirhandroid.core.domain.repository

import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.domain.model.Article
import kotlinx.coroutines.flow.Flow

/**
 * Favori haberleri yoneten repository interface'i.
 * Data katmaninda implement edilir.
 */
interface FavoriteRepository {
    /**
     * Tum favorileri getirir.
     */
    fun getFavorites(): Flow<List<Article>>

    /**
     * Haberin favori durumunu kontrol eder.
     */
    fun isFavorite(articleId: Int): Flow<Boolean>

    /**
     * Haberi favorilere ekler.
     */
    suspend fun addToFavorites(article: Article): Result<Unit>

    /**
     * Haberi favorilerden cikarir.
     */
    suspend fun removeFromFavorites(articleId: Int): Result<Unit>

    /**
     * Haberin favori durumunu degistirir.
     */
    suspend fun toggleFavorite(article: Article): Result<Boolean>
}
