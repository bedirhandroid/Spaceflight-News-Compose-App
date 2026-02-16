package com.bedirhandroid.core.database.mapper

import com.bedirhandroid.core.database.entity.ArticleEntity
import com.bedirhandroid.core.database.entity.FavoriteEntity
import com.bedirhandroid.core.domain.model.Article

/**
 * ArticleEntity'den domain modele donusum.
 */
fun ArticleEntity.toDomain(): Article {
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
 * Domain modelden ArticleEntity'ye donusum.
 */
fun Article.toEntity(): ArticleEntity {
    return ArticleEntity(
        id = id,
        title = title,
        url = url,
        imageUrl = imageUrl,
        newsSite = newsSite,
        summary = summary,
        publishedAt = publishedAt,
        updatedAt = updatedAt
    )
}

/**
 * FavoriteEntity'den domain modele donusum.
 */
fun FavoriteEntity.toDomain(): Article {
    return Article(
        id = id,
        title = title,
        url = url,
        imageUrl = imageUrl,
        newsSite = newsSite,
        summary = summary,
        publishedAt = publishedAt,
        updatedAt = updatedAt,
        isFavorite = true
    )
}

/**
 * Domain modelden FavoriteEntity'ye donusum.
 */
fun Article.toFavoriteEntity(): FavoriteEntity {
    return FavoriteEntity(
        id = id,
        title = title,
        url = url,
        imageUrl = imageUrl,
        newsSite = newsSite,
        summary = summary,
        publishedAt = publishedAt,
        updatedAt = updatedAt
    )
}

/**
 * Entity listesini domain model listesine donusturur.
 */
fun List<ArticleEntity>.toDomain(): List<Article> = map { it.toDomain() }

/**
 * Favorite entity listesini domain model listesine donusturur.
 */
fun List<FavoriteEntity>.toDomainFromFavorites(): List<Article> = map { it.toDomain() }
