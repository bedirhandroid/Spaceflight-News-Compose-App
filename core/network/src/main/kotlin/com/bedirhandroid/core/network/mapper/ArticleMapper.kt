package com.bedirhandroid.core.network.mapper

import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.network.dto.ArticleDto

/**
 * DTO'dan domain modele donusum.
 */
fun ArticleDto.toDomain(): Article {
    return Article(
        id = id,
        title = title,
        url = url,
        imageUrl = imageUrl,
        newsSite = newsSite,
        summary = summary,
        publishedAt = publishedAt,
        updatedAt = updatedAt,
        isFavorite = false
    )
}

/**
 * DTO listesini domain model listesine donusturur.
 */
fun List<ArticleDto>.toDomain(): List<Article> {
    return map { it.toDomain() }
}
