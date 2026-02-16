package com.bedirhandroid.core.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.network.api.SpaceNewsApi
import com.bedirhandroid.core.network.mapper.toDomain
import retrofit2.HttpException
import java.io.IOException

/**
 * Arama sonuclari icin PagingSource.
 * Network'ten arama yapar.
 */
class SearchPagingSource(
    private val api: SpaceNewsApi,
    private val query: String
) : PagingSource<Int, Article>() {

    override fun getRefreshKey(state: PagingState<Int, Article>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Article> {
        val page = params.key ?: 0
        val offset = page * params.loadSize

        return try {
            val response = api.searchArticles(
                query = query,
                limit = params.loadSize,
                offset = offset
            )

            val articles = response.results.toDomain()

            LoadResult.Page(
                data = articles,
                prevKey = if (page == 0) null else page - 1,
                nextKey = if (response.next == null) null else page + 1
            )
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
    }
}
