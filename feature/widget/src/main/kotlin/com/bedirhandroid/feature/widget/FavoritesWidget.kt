package com.bedirhandroid.feature.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.SizeMode
import androidx.glance.layout.fillMaxSize
import com.bedirhandroid.core.database.mapper.toDomainFromFavorites
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.feature.widget.di.WidgetEntryPoint
import dagger.hilt.android.EntryPointAccessors

/**
 * Ana ekran favoriler widget'i.
 * Glance API kullanilarak olusturulmustur.
 */
class FavoritesWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Favorileri veritabanindan al
        val favorites = getFavoritesFromDatabase(context)

        provideContent {
            GlanceTheme {
                FavoritesWidgetContent(
                    context = context,
                    favorites = favorites,
                    modifier = GlanceModifier.fillMaxSize()
                )
            }
        }
    }

    private suspend fun getFavoritesFromDatabase(context: Context): List<Article> {
        return try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                WidgetEntryPoint::class.java
            )
            val database = entryPoint.spaceNewsDatabase()
            database.favoriteDao().getFavoritesList().toDomainFromFavorites()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
