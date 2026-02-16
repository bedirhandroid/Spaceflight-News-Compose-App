package com.bedirhandroid.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.bedirhandroid.core.database.dao.ArticleDao
import com.bedirhandroid.core.database.dao.FavoriteDao
import com.bedirhandroid.core.database.dao.RemoteKeyDao
import com.bedirhandroid.core.database.entity.ArticleEntity
import com.bedirhandroid.core.database.entity.FavoriteEntity
import com.bedirhandroid.core.database.entity.RemoteKeyEntity

/**
 * Room database.
 * Haberler, favoriler ve paging key'lerini saklar.
 */
@Database(
    entities = [
        ArticleEntity::class,
        FavoriteEntity::class,
        RemoteKeyEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SpaceNewsDatabase : RoomDatabase() {
    abstract fun articleDao(): ArticleDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun remoteKeyDao(): RemoteKeyDao
}
