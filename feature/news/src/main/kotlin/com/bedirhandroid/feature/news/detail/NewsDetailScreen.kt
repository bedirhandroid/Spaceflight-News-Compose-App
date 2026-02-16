package com.bedirhandroid.feature.news.detail

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.bedirhandroid.feature.news.R
import com.bedirhandroid.core.designsystem.R as DesignSystemR
import com.bedirhandroid.core.common.extensions.toFormattedDate
import com.bedirhandroid.core.designsystem.component.FavoriteButton
import com.bedirhandroid.core.designsystem.component.FullScreenError
import com.bedirhandroid.core.designsystem.component.FullScreenLoading
import com.bedirhandroid.core.designsystem.component.SpaceNewsDetailTopAppBar
import com.bedirhandroid.core.designsystem.icon.SpaceNewsIcons
import com.bedirhandroid.core.domain.model.Article

/**
 * Haber detay ekrani.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsDetailScreen(
    articleId: Int,
    onBackClick: () -> Unit,
    viewModel: NewsDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Effect'leri dinle
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is NewsDetailContract.Effect.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(effect.message.asString(context))
                }
                is NewsDetailContract.Effect.OpenUrl -> {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(effect.url))
                    context.startActivity(intent)
                }
                is NewsDetailContract.Effect.ShareArticle -> {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "${effect.title}\n\n${effect.url}")
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, context.getString(R.string.share_article))
                    context.startActivity(shareIntent)
                }
            }
        }
    }

    Scaffold(
        topBar = {
            SpaceNewsDetailTopAppBar(
                title = stringResource(R.string.news_detail_title),
                onBackClick = onBackClick,
                actions = {
                    uiState.article?.let { article ->
                        FavoriteButton(
                            isFavorite = article.isFavorite,
                            onClick = { viewModel.onIntent(NewsDetailContract.Intent.ToggleFavorite) }
                        )
                        IconButton(
                            onClick = { viewModel.onIntent(NewsDetailContract.Intent.Share) }
                        ) {
                            Icon(
                                imageVector = SpaceNewsIcons.Share,
                                contentDescription = stringResource(DesignSystemR.string.share)
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        val error = uiState.error
        val article = uiState.article

        when {
            uiState.isLoading -> {
                FullScreenLoading(modifier = Modifier.padding(paddingValues))
            }
            error != null -> {
                FullScreenError(
                    message = error.asString(),
                    onRetry = { viewModel.onIntent(NewsDetailContract.Intent.Retry) },
                    modifier = Modifier.padding(paddingValues)
                )
            }
            article != null -> {
                NewsDetailContent(
                    article = article,
                    onOpenInBrowser = { viewModel.onIntent(NewsDetailContract.Intent.OpenInBrowser) },
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@Composable
private fun NewsDetailContent(
    article: Article,
    onOpenInBrowser: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Gorsel
        AsyncImage(
            model = article.imageUrl,
            contentDescription = article.title,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(DesignSystemR.drawable.ic_image_placeholder),
            error = painterResource(DesignSystemR.drawable.ic_image_error),
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Baslik
            Text(
                text = article.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Meta bilgileri
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = article.newsSite,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = article.publishedAt.toFormattedDate(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ozet
            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tarayicida ac butonu
            Button(
                onClick = onOpenInBrowser,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.read_full_article))
            }
        }
    }
}
