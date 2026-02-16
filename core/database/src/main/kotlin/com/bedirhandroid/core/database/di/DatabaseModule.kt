package com.bedirhandroid.core.database.di

import android.content.Context
import androidx.room.Room
import com.bedirhandroid.core.common.Constants
import com.bedirhandroid.core.database.SpaceNewsDatabase
import com.bedirhandroid.core.database.dao.ArticleDao
import com.bedirhandroid.core.database.dao.FavoriteDao
import com.bedirhandroid.core.database.dao.RemoteKeyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Database bagimliliklarini saglayan Hilt modulu.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSpaceNewsDatabase(
        @ApplicationContext context: Context
    ): SpaceNewsDatabase {
        return Room.databaseBuilder(
            context,
            SpaceNewsDatabase::class.java,
            Constants.DATABASE_NAME
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideArticleDao(database: SpaceNewsDatabase): ArticleDao {
        return database.articleDao()
    }

    @Provides
    @Singleton
    fun provideFavoriteDao(database: SpaceNewsDatabase): FavoriteDao {
        return database.favoriteDao()
    }

    @Provides
    @Singleton
    fun provideRemoteKeyDao(database: SpaceNewsDatabase): RemoteKeyDao {
        return database.remoteKeyDao()
    }
}
