package com.bedirhandroid.core.domain.repository

import androidx.paging.PagingData
import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.domain.model.Article
import kotlinx.coroutines.flow.Flow

/**
 * Haber makaleleri repository interface'i.
 * Data katmaninda implement edilir.
 */
interface ArticleRepository {
    /**
     * Sayfalanmis haber listesini getirir.
     */
    fun getArticles(): Flow<PagingData<Article>>

    /**
     * Belirli bir haberin detayini getirir.
     */
    suspend fun getArticleById(id: Int): Result<Article>

    /**
     * Haber araması yapar.
     */
    fun searchArticles(query: String): Flow<PagingData<Article>>

    /**
     * Haberleri yeniler (remote'dan).
     */
    suspend fun refreshArticles(): Result<Unit>
}
