package com.bedirhandroid.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Favori haberleri saklayan entity.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val id: Int,
    val title: String,
    val url: String,
    val imageUrl: String,
    val newsSite: String,
    val summary: String,
    val publishedAt: String,
    val updatedAt: String,
    val addedAt: Long = System.currentTimeMillis()
)
