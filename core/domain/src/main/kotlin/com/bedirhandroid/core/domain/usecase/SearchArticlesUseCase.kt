package com.bedirhandroid.core.domain.usecase

import androidx.paging.PagingData
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Haber arayan UseCase.
 */
class SearchArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    operator fun invoke(query: String): Flow<PagingData<Article>> {
        return articleRepository.searchArticles(query)
    }
}
