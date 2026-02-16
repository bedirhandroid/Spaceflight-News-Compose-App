package com.bedirhandroid.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bedirhandroid.core.database.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

/**
 * Favori haberler icin Room DAO.
 */
@Dao
interface FavoriteDao {

    /**
     * Tum favorileri getirir (ekleme tarihine gore sirali).
     */
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun getFavorites(): Flow<List<FavoriteEntity>>

    /**
     * Tum favorileri getirir (widget icin).
     */
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    suspend fun getFavoritesList(): List<FavoriteEntity>

    /**
     * Belirli bir haberin favori olup olmadigini kontrol eder.
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :articleId)")
    fun isFavorite(articleId: Int): Flow<Boolean>

    /**
     * Belirli bir haberin favori olup olmadigini kontrol eder (suspend).
     */
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :articleId)")
    suspend fun isFavoriteSync(articleId: Int): Boolean

    /**
     * Favorilere ekler.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    /**
     * Favorilerden cikarir.
     */
    @Query("DELETE FROM favorites WHERE id = :articleId")
    suspend fun deleteFavorite(articleId: Int)

    /**
     * Tum favorileri siler.
     */
    @Query("DELETE FROM favorites")
    suspend fun clearAll()

    /**
     * Favori sayisini dondurur.
     */
    @Query("SELECT COUNT(*) FROM favorites")
    suspend fun getFavoriteCount(): Int

    /**
     * Tum favori ID'lerini Flow olarak dondurur.
     * Favori degisikliklerini dinlemek icin kullanilir.
     */
    @Query("SELECT id FROM favorites")
    fun getFavoriteIds(): Flow<List<Int>>
}
