package com.bedirhandroid.core.domain.usecase

import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.repository.FavoriteRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import com.google.common.truth.Truth.assertThat

/**
 * ToggleFavoriteUseCase unit testleri.
 */
class ToggleFavoriteUseCaseTest {

    private lateinit var favoriteRepository: FavoriteRepository
    private lateinit var useCase: ToggleFavoriteUseCase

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
        favoriteRepository = mockk()
        useCase = ToggleFavoriteUseCase(favoriteRepository)
    }

    @Test
    fun `invoke returns true when article added to favorites`() = runTest {
        // Given
        coEvery { favoriteRepository.toggleFavorite(testArticle) } returns Result.Success(true)

        // When
        val result = useCase(testArticle)

        // Then
        assertThat(result).isInstanceOf(Result.Success::class.java)
        assertThat((result as Result.Success).data).isTrue()
    }

    @Test
    fun `invoke returns false when article removed from favorites`() = runTest {
        // Given
        val favoriteArticle = testArticle.copy(isFavorite = true)
        coEvery { favoriteRepository.toggleFavorite(favoriteArticle) } returns Result.Success(false)

        // When
        val result = useCase(favoriteArticle)

        // Then
        assertThat(result).isInstanceOf(Result.Success::class.java)
        assertThat((result as Result.Success).data).isFalse()
    }

    @Test
    fun `invoke returns error when repository fails`() = runTest {
        // Given
        val exception = RuntimeException("Database error")
        coEvery { favoriteRepository.toggleFavorite(testArticle) } returns Result.Error(exception, "Database error")

        // When
        val result = useCase(testArticle)

        // Then
        assertThat(result).isInstanceOf(Result.Error::class.java)
    }
}
