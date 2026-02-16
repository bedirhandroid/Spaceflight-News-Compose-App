package com.bedirhandroid.core.domain.manager

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Favori degisikliklerini uygulama genelinde yayinlar.
 * ViewModels bu event'leri dinleyerek UI'i gunceller.
 */
@Singleton
class FavoriteManager @Inject constructor() {

    private val _favoriteChanges = MutableSharedFlow<FavoriteChange>(extraBufferCapacity = 10)
    val favoriteChanges: SharedFlow<FavoriteChange> = _favoriteChanges.asSharedFlow()

    /**
     * Favori degisikligini yayinlar.
     */
    suspend fun notifyFavoriteChanged(articleId: Int, isFavorite: Boolean) {
        _favoriteChanges.emit(FavoriteChange(articleId, isFavorite))
    }
}

/**
 * Favori degisikligi event'i.
 */
data class FavoriteChange(
    val articleId: Int,
    val isFavorite: Boolean
)
