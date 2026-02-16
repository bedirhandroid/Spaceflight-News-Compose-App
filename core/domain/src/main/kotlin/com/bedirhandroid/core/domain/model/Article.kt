package com.bedirhandroid.core.domain.model

/**
 * Haber makalesi domain modeli.
 * UI ve business logic tarafindan kullanilir.
 */
data class Article(
    val id: Int,
    val title: String,
    val url: String,
    val imageUrl: String,
    val newsSite: String,
    val summary: String,
    val publishedAt: String,
    val updatedAt: String,
    val isFavorite: Boolean = false
)
