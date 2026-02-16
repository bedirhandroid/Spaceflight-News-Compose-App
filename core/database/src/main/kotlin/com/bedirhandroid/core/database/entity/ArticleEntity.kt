package com.bedirhandroid.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room database icin haber makalesi entity'si.
 * Cache ve offline erisim icin kullanilir.
 */
@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val url: String,
    val imageUrl: String,
    val newsSite: String,
    val summary: String,
    val publishedAt: String,
    val updatedAt: String,
    val cachedAt: Long = System.currentTimeMillis()
)
