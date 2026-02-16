package com.bedirhandroid.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bedirhandroid.core.database.entity.ArticleEntity

/**
 * Haber makaleleri icin Room DAO.
 */
@Dao
interface ArticleDao {

    /**
     * Sayfalanmis haber listesini getirir.
     */
    @Query("SELECT * FROM articles ORDER BY publishedAt DESC")
    fun getArticlesPaged(): PagingSource<Int, ArticleEntity>

    /**
     * Tum haberleri getirir.
     */
    @Query("SELECT * FROM articles ORDER BY publishedAt DESC")
    suspend fun getAllArticles(): List<ArticleEntity>

    /**
     * Belirli bir haberi getirir.
     */
    @Query("SELECT * FROM articles WHERE id = :id")
    suspend fun getArticleById(id: Int): ArticleEntity?

    /**
     * Haberleri ekler veya gunceller.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    /**
     * Tek bir haber ekler veya gunceller.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: ArticleEntity)

    /**
     * Tum haberleri siler.
     */
    @Query("DELETE FROM articles")
    suspend fun clearAll()

    /**
     * Belirli bir haberi siler.
     */
    @Query("DELETE FROM articles WHERE id = :id")
    suspend fun deleteArticleById(id: Int)

    /**
     * Cache'deki haber sayisini dondurur.
     */
    @Query("SELECT COUNT(*) FROM articles")
    suspend fun getArticleCount(): Int
}
