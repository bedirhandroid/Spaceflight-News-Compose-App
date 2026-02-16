package com.bedirhandroid.core.data.di

import com.bedirhandroid.core.data.repository.ArticleRepositoryImpl
import com.bedirhandroid.core.data.repository.FavoriteRepositoryImpl
import com.bedirhandroid.core.domain.repository.ArticleRepository
import com.bedirhandroid.core.domain.repository.FavoriteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository implementasyonlarini baglayan Hilt modulu.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindArticleRepository(
        impl: ArticleRepositoryImpl
    ): ArticleRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(
        impl: FavoriteRepositoryImpl
    ): FavoriteRepository
}
