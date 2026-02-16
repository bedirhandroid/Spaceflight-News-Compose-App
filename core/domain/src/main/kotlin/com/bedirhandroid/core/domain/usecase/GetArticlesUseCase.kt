package com.bedirhandroid.core.domain.usecase

import androidx.paging.PagingData
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Sayfalanmis haber listesini getiren UseCase.
 */
class GetArticlesUseCase @Inject constructor(
    private val articleRepository: ArticleRepository
) {
    operator fun invoke(): Flow<PagingData<Article>> {
        return articleRepository.getArticles()
    }
}
