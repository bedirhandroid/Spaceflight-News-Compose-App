package com.bedirhandroid.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.bedirhandroid.core.common.Constants
import com.bedirhandroid.core.common.extensions.safeApiCall
import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.data.paging.ArticleRemoteMediator
import com.bedirhandroid.core.data.paging.SearchPagingSource
import com.bedirhandroid.core.database.SpaceNewsDatabase
import com.bedirhandroid.core.database.dao.ArticleDao
import com.bedirhandroid.core.database.dao.FavoriteDao
import com.bedirhandroid.core.database.mapper.toDomain
import com.bedirhandroid.core.database.mapper.toEntity
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.ArticleRepository
import com.bedirhandroid.core.network.api.SpaceNewsApi
import com.bedirhandroid.core.network.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ArticleRepository implementasyonu.
 * Cache-first stratejisi kullanir.
 */
@Singleton
class ArticleRepositoryImpl @Inject constructor(
    private val api: SpaceNewsApi,
    private val database: SpaceNewsDatabase,
    private val articleDao: ArticleDao,
    private val favoriteDao: FavoriteDao
) : ArticleRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun getArticles(): Flow<PagingData<Article>> {
        val pagingSourceFactory = { articleDao.getArticlesPaged() }

        return Pager(
            config = PagingConfig(
                pageSize = Constants.DEFAULT_PAGE_SIZE,
                initialLoadSize = Constants.INITIAL_LOAD_SIZE,
                prefetchDistance = Constants.PREFETCH_DISTANCE,
                enablePlaceholders = false
            ),
            remoteMediator = ArticleRemoteMediator(api, database),
            pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map { entity ->
                val isFavorite = favoriteDao.isFavoriteSync(entity.id)
                entity.toDomain().copy(isFavorite = isFavorite)
            }
        }
    }

    override suspend fun getArticleById(id: Int): Result<Article> {
        // Once cache bak
        val cachedArticle = articleDao.getArticleById(id)
        if (cachedArticle != null) {
            val isFavorite = favoriteDao.isFavorite(id).first()
            return Result.Success(cachedArticle.toDomain().copy(isFavorite = isFavorite))
        }

        // Cache'de yoksa API'den cek
        return safeApiCall {
            val dto = api.getArticleById(id)
            val article = dto.toDomain()
            // Cache'e kaydet
            articleDao.insertArticle(article.toEntity())
            val isFavorite = favoriteDao.isFavorite(id).first()
            article.copy(isFavorite = isFavorite)
        }
    }

    override fun searchArticles(query: String): Flow<PagingData<Article>> {
        return Pager(
            config = PagingConfig(
                pageSize = Constants.DEFAULT_PAGE_SIZE,
                initialLoadSize = Constants.INITIAL_LOAD_SIZE,
                prefetchDistance = Constants.PREFETCH_DISTANCE,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { SearchPagingSource(api, query) }
        ).flow.map { pagingData ->
            pagingData.map { article ->
                val isFavorite = favoriteDao.isFavoriteSync(article.id)
                article.copy(isFavorite = isFavorite)
            }
        }
    }

    override suspend fun refreshArticles(): Result<Unit> {
        return safeApiCall {
            val response = api.getArticles(
                limit = Constants.INITIAL_LOAD_SIZE,
                offset = 0
            )
            val entities = response.results.map { dto ->
                dto.toDomain().toEntity()
            }
            articleDao.clearAll()
            articleDao.insertArticles(entities)
        }
    }
}
