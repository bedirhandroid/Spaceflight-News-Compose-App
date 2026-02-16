package com.bedirhandroid.core.network.api

import com.bedirhandroid.core.network.dto.ArticleDto
import com.bedirhandroid.core.network.dto.ArticlesResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Spaceflight News API interface'i.
 * https://api.spaceflightnewsapi.net/v4/
 */
interface SpaceNewsApi {

    /**
     * Haberleri sayfalanmis olarak getirir.
     * @param limit Sayfa basina haber sayisi
     * @param offset Atlanacak haber sayisi (pagination)
     */
    @GET("articles/")
    suspend fun getArticles(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): ArticlesResponse

    /**
     * Belirli bir haberin detayini getirir.
     */
    @GET("articles/{id}/")
    suspend fun getArticleById(
        @Path("id") id: Int
    ): ArticleDto

    /**
     * Haber araması yapar.
     * @param query Arama sorgusu
     * @param limit Sayfa basina haber sayisi
     * @param offset Atlanacak haber sayisi
     */
    @GET("articles/")
    suspend fun searchArticles(
        @Query("search") query: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): ArticlesResponse
}
