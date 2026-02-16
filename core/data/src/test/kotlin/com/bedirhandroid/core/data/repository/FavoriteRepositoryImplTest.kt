package com.bedirhandroid.core.data.repository

import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.database.dao.FavoriteDao
import com.bedirhandroid.core.database.entity.FavoriteEntity
import com.bedirhandroid.core.domain.model.Article
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import com.google.common.truth.Truth.assertThat

/**
 * FavoriteRepositoryImpl unit testleri.
 */
class FavoriteRepositoryImplTest {

    private lateinit var favoriteDao: FavoriteDao
    private lateinit var repository: FavoriteRepositoryImpl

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

    private val testFavoriteEntity = FavoriteEntity(
        id = 1,
        title = "Test Article",
        url = "https://test.com",
        imageUrl = "https://test.com/image.jpg",
        newsSite = "Test Site",
        summary = "Test summary",
        publishedAt = "2024-01-01T00:00:00Z",
        updatedAt = "2024-01-01T00:00:00Z"
    )

    @BeforeEach
    fun setup() {
        favoriteDao = mockk(relaxed = true)
        repository = FavoriteRepositoryImpl(favoriteDao)
    }

    @Test
    fun `getFavorites returns favorites from dao`() = runTest {
        // Given
        every { favoriteDao.getFavorites() } returns flowOf(listOf(testFavoriteEntity))

        // When
        val result = repository.getFavorites().first()

        // Then
        assertThat(result).hasSize(1)
        assertThat(result.first().id).isEqualTo(1)
        assertThat(result.first().isFavorite).isTrue()
    }

    @Test
    fun `isFavorite returns true when article is favorite`() = runTest {
        // Given
        every { favoriteDao.isFavorite(1) } returns flowOf(true)

        // When
        val result = repository.isFavorite(1).first()

        // Then
        assertThat(result).isTrue()
    }

    @Test
    fun `isFavorite returns false when article is not favorite`() = runTest {
        // Given
        every { favoriteDao.isFavorite(1) } returns flowOf(false)

        // When
        val result = repository.isFavorite(1).first()

        // Then
        assertThat(result).isFalse()
    }

    @Test
    fun `toggleFavorite adds to favorites when not favorite`() = runTest {
        // Given
        every { favoriteDao.isFavorite(1) } returns flowOf(false)
        coEvery { favoriteDao.insertFavorite(any()) } returns Unit

        // When
        val result = repository.toggleFavorite(testArticle)

        // Then
        assertThat(result).isInstanceOf(Result.Success::class.java)
        assertThat((result as Result.Success).data).isTrue()
        coVerify { favoriteDao.insertFavorite(any()) }
    }

    @Test
    fun `toggleFavorite removes from favorites when already favorite`() = runTest {
        // Given
        every { favoriteDao.isFavorite(1) } returns flowOf(true)
        coEvery { favoriteDao.deleteFavorite(1) } returns Unit

        // When
        val result = repository.toggleFavorite(testArticle)

        // Then
        assertThat(result).isInstanceOf(Result.Success::class.java)
        assertThat((result as Result.Success).data).isFalse()
        coVerify { favoriteDao.deleteFavorite(1) }
    }
}
