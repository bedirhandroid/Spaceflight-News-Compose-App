package com.bedirhandroid.core.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.bedirhandroid.core.common.Constants
import com.bedirhandroid.core.database.SpaceNewsDatabase
import com.bedirhandroid.core.database.entity.ArticleEntity
import com.bedirhandroid.core.database.entity.RemoteKeyEntity
import com.bedirhandroid.core.network.api.SpaceNewsApi
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Paging 3 RemoteMediator implementasyonu.
 * Network'ten veri cekip local database'e kaydeder.
 */
@OptIn(ExperimentalPagingApi::class)
class ArticleRemoteMediator(
    private val api: SpaceNewsApi,
    private val database: SpaceNewsDatabase
) : RemoteMediator<Int, ArticleEntity>() {

    private val articleDao = database.articleDao()
    private val remoteKeyDao = database.remoteKeyDao()

    override suspend fun initialize(): InitializeAction {
        val cacheTimeout = TimeUnit.MILLISECONDS.convert(1, TimeUnit.HOURS)
        val creationTime = remoteKeyDao.getCreationTime() ?: 0
        return if (System.currentTimeMillis() - creationTime < cacheTimeout) {
            InitializeAction.SKIP_INITIAL_REFRESH
        } else {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        }
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ArticleEntity>
    ): MediatorResult {
        return try {
            val offset = when (loadType) {
                LoadType.REFRESH -> 0
                LoadType.PREPEND -> {
                    return MediatorResult.Success(endOfPaginationReached = true)
                }
                LoadType.APPEND -> {
                    val lastItem = state.lastItemOrNull()
                    if (lastItem == null) {
                        return MediatorResult.Success(endOfPaginationReached = true)
                    }
                    val remoteKey = remoteKeyDao.getRemoteKeyByArticleId(lastItem.id)
                    remoteKey?.nextOffset ?: return MediatorResult.Success(
                        endOfPaginationReached = true
                    )
                }
            }

            val response = api.getArticles(
                limit = state.config.pageSize,
                offset = offset
            )

            val articles = response.results.map { dto ->
                ArticleEntity(
                    id = dto.id,
                    title = dto.title,
                    url = dto.url,
                    imageUrl = dto.imageUrl,
                    newsSite = dto.newsSite,
                    summary = dto.summary,
                    publishedAt = dto.publishedAt,
                    updatedAt = dto.updatedAt
                )
            }

            val endOfPaginationReached = response.next == null

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    articleDao.clearAll()
                    remoteKeyDao.clearAll()
                }

                val nextOffset = if (endOfPaginationReached) null else offset + state.config.pageSize
                val prevOffset = if (offset == 0) null else offset - state.config.pageSize

                val remoteKeys = articles.map { article ->
                    RemoteKeyEntity(
                        articleId = article.id,
                        prevOffset = prevOffset,
                        nextOffset = nextOffset
                    )
                }

                remoteKeyDao.insertAll(remoteKeys)
                articleDao.insertArticles(articles)
            }

            MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: IOException) {
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            MediatorResult.Error(e)
        }
    }
}
