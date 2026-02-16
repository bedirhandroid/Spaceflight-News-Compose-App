package com.bedirhandroid.core.domain.usecase

import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.ArticleRepository
import com.bedirhandroid.core.domain.repository.FavoriteRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import com.google.common.truth.Truth.assertThat

/**
 * GetArticleDetailUseCase unit testleri.
 */
class GetArticleDetailUseCaseTest {

    private lateinit var articleRepository: ArticleRepository
    private lateinit var favoriteRepository: FavoriteRepository
    private lateinit var useCase: GetArticleDetailUseCase

    private val testArticle = Article(
        id = 1,
        title = "Test Article",
        url = "https://test.com",
        imageUrl = "https://test.com/image.jpg",
        newsSite = "Test Site",
        summary = "Test summary",
        publishedAt = "2024-01-01T00:00:00Z",
        updatedAt = "2024-01-01T00:00:00Z",
        isFavorite = false
    )

    @BeforeEach
    fun setup() {
        articleRepository = mockk()
        favoriteRepository = mockk()
        useCase = GetArticleDetailUseCase(articleRepository, favoriteRepository)
    }

    @Test
    fun `invoke returns article with favorite status true when favorite`() = runTest {
        // Given
        coEvery { articleRepository.getArticleById(1) } returns Result.Success(testArticle)
        coEvery { favoriteRepository.isFavorite(1) } returns flowOf(true)

        // When
        val result = useCase(1)

        // Then
        assertThat(result).isInstanceOf(Result.Success::class.java)
        val article = (result as Result.Success).data
        assertThat(article.isFavorite).isTrue()
    }

    @Test
    fun `invoke returns article with favorite status false when not favorite`() = runTest {
        // Given
        coEvery { articleRepository.getArticleById(1) } returns Result.Success(testArticle)
        coEvery { favoriteRepository.isFavorite(1) } returns flowOf(false)

        // When
        val result = useCase(1)

        // Then
        assertThat(result).isInstanceOf(Result.Success::class.java)
        val article = (result as Result.Success).data
        assertThat(article.isFavorite).isFalse()
    }

    @Test
    fun `invoke returns error when repository fails`() = runTest {
        // Given
        val exception = RuntimeException("Network error")
        coEvery { articleRepository.getArticleById(1) } returns Result.Error(exception, "Network error")

        // When
        val result = useCase(1)

        // Then
        assertThat(result).isInstanceOf(Result.Error::class.java)
        assertThat((result as Result.Error).message).isEqualTo("Network error")
    }
}
