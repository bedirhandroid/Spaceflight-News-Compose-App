package com.bedirhandroid.feature.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.bedirhandroid.core.domain.model.Article

/**
 * Widget icerik composable.
 */
@Composable
fun FavoritesWidgetContent(
    context: Context,
    favorites: List<Article>,
    modifier: GlanceModifier = GlanceModifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GlanceTheme.colors.background)
            .padding(8.dp)
    ) {
        // Baslik
        Text(
            text = context.getString(R.string.widget_title),
            style = TextStyle(
                color = GlanceTheme.colors.onBackground,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = GlanceModifier.padding(8.dp)
        )

        if (favorites.isEmpty()) {
            EmptyWidgetContent(context = context)
        } else {
            FavoritesListContent(favorites = favorites.take(5))
        }
    }
}

@Composable
private fun EmptyWidgetContent(context: Context) {
    Box(
        modifier = GlanceModifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = context.getString(R.string.widget_no_favorites),
            style = TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 14.sp
            )
        )
    }
}

@Composable
private fun FavoritesListContent(favorites: List<Article>) {
    Column(
        modifier = GlanceModifier.fillMaxSize()
    ) {
        favorites.forEach { article ->
            FavoriteWidgetItem(article = article)
            Spacer(modifier = GlanceModifier.height(4.dp))
        }
    }
}

@Composable
private fun FavoriteWidgetItem(article: Article) {
    Row(
        modifier = GlanceModifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
            .background(GlanceTheme.colors.surface)
            .clickable(actionStartActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
            )),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = GlanceModifier.defaultWeight()
        ) {
            Text(
                text = article.title,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                ),
                maxLines = 2
            )

            Spacer(modifier = GlanceModifier.height(2.dp))

            Text(
                text = article.newsSite,
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 10.sp
                )
            )
        }
    }
}
