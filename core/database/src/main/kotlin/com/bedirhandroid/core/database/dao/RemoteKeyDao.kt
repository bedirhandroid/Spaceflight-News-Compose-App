package com.bedirhandroid.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.bedirhandroid.core.database.entity.RemoteKeyEntity

/**
 * Paging remote key'leri icin Room DAO.
 */
@Dao
interface RemoteKeyDao {

    /**
     * Belirli bir haber icin remote key'i getirir.
     */
    @Query("SELECT * FROM remote_keys WHERE articleId = :articleId")
    suspend fun getRemoteKeyByArticleId(articleId: Int): RemoteKeyEntity?

    /**
     * Tum remote key'leri ekler.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(remoteKeys: List<RemoteKeyEntity>)

    /**
     * Tum remote key'leri siler.
     */
    @Query("DELETE FROM remote_keys")
    suspend fun clearAll()

    /**
     * Olusturulma tarihine gore en eski remote key'i getirir.
     */
    @Query("SELECT createdAt FROM remote_keys ORDER BY createdAt ASC LIMIT 1")
    suspend fun getCreationTime(): Long?
}
