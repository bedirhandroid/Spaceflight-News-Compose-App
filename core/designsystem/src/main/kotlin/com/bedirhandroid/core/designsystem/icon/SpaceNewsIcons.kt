package com.bedirhandroid.core.designsystem.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Uygulamada kullanilan iconlar.
 * Merkezi icon yonetimi.
 */
object SpaceNewsIcons {
    // Navigation
    val Home: ImageVector = Icons.Filled.Home
    val HomeOutlined: ImageVector = Icons.Outlined.Home
    val Search: ImageVector = Icons.Filled.Search
    val SearchOutlined: ImageVector = Icons.Outlined.Search
    val Favorites: ImageVector = Icons.Filled.Favorite
    val FavoritesOutlined: ImageVector = Icons.Outlined.Favorite
    val Back: ImageVector = Icons.AutoMirrored.Filled.ArrowBack

    // Actions
    val FavoriteSelected: ImageVector = Icons.Filled.Favorite
    val FavoriteUnselected: ImageVector = Icons.Filled.FavoriteBorder
    val BookmarkSelected: ImageVector = Icons.Filled.Bookmark
    val BookmarkUnselected: ImageVector = Icons.Filled.BookmarkBorder
    val Share: ImageVector = Icons.Filled.Share
    val Refresh: ImageVector = Icons.Filled.Refresh

    // Content
    val Article: ImageVector = Icons.AutoMirrored.Filled.Article
}
