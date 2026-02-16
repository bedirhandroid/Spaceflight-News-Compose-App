package com.bedirhandroid.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Paging 3 RemoteMediator icin remote key entity'si.
 * Sayfalama durumunu saklar.
 */
@Entity(tableName = "remote_keys")
data class RemoteKeyEntity(
    @PrimaryKey
    val articleId: Int,
    val prevOffset: Int?,
    val nextOffset: Int?,
    val createdAt: Long = System.currentTimeMillis()
)
