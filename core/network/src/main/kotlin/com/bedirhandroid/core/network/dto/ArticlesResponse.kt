package com.bedirhandroid.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * API'den gelen sayfalanmis haber listesi response'u.
 */
@Serializable
data class ArticlesResponse(
    @SerialName("count")
    val count: Int,

    @SerialName("next")
    val next: String?,

    @SerialName("previous")
    val previous: String?,

    @SerialName("results")
    val results: List<ArticleDto>
)
