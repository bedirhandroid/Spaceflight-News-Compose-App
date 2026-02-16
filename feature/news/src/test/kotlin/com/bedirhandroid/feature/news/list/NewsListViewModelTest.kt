package com.bedirhandroid.feature.news.list

import app.cash.turbine.test
import com.bedirhandroid.core.common.result.Result
import com.bedirhandroid.core.domain.model.Article
import com.bedirhandroid.core.domain.usecase.GetArticlesUseCase
import com.bedirhandroid.core.domain.usecase.ToggleFavoriteUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.emptyFlow

/**
 * NewsListViewModel unit testleri.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class NewsListViewModelTest {

    private lateinit var getArticlesUseCase: GetArticlesUseCase
    private lateinit var toggleFavoriteUseCase: ToggleFavoriteUseCase
    private lateinit var viewModel: NewsListViewModel

    private val testDispatcher = StandardTestDispatcher()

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
        Dispatchers.setMain(testDispatcher)
        getArticlesUseCase = mockk()
        toggleFavoriteUseCase = mockk()
        every { getArticlesUseCase() } returns emptyFlow()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has isRefreshing false`() = runTest {
        // Given
        viewModel = NewsListViewModel(getArticlesUseCase, toggleFavoriteUseCase)

        // Then
        assertThat(viewModel.uiState.value.isRefreshing).isFalse()
    }

    @Test
    fun `toggleFavorite intent emits success snackbar when added`() = runTest {
        // Given
        coEvery { toggleFavoriteUseCase(testArticle) } returns Result.Success(true)
        viewModel = NewsListViewModel(getArticlesUseCase, toggleFavoriteUseCase)

        // When & Then
        viewModel.effect.test {
            viewModel.onIntent(NewsListContract.Intent.ToggleFavorite(testArticle))
            testDispatcher.scheduler.advanceUntilIdle()

            val effect = awaitItem()
            assertThat(effect).isInstanceOf(NewsListContract.Effect.ShowSnackbar::class.java)
            assertThat((effect as NewsListContract.Effect.ShowSnackbar).message)
                .isEqualTo("Favorilere eklendi")
        }
    }

    @Test
    fun `toggleFavorite intent emits removed snackbar when removed`() = runTest {
        // Given
        coEvery { toggleFavoriteUseCase(testArticle) } returns Result.Success(false)
        viewModel = NewsListViewModel(getArticlesUseCase, toggleFavoriteUseCase)

        // When & Then
        viewModel.effect.test {
            viewModel.onIntent(NewsListContract.Intent.ToggleFavorite(testArticle))
            testDispatcher.scheduler.advanceUntilIdle()

            val effect = awaitItem()
            assertThat(effect).isInstanceOf(NewsListContract.Effect.ShowSnackbar::class.java)
            assertThat((effect as NewsListContract.Effect.ShowSnackbar).message)
                .isEqualTo("Favorilerden cikarildi")
        }
    }

    @Test
    fun `navigateToDetail intent emits navigation effect`() = runTest {
        // Given
        viewModel = NewsListViewModel(getArticlesUseCase, toggleFavoriteUseCase)

        // When & Then
        viewModel.effect.test {
            viewModel.onIntent(NewsListContract.Intent.NavigateToDetail(1))
            testDispatcher.scheduler.advanceUntilIdle()

            val effect = awaitItem()
            assertThat(effect).isInstanceOf(NewsListContract.Effect.NavigateToDetail::class.java)
            assertThat((effect as NewsListContract.Effect.NavigateToDetail).articleId).isEqualTo(1)
        }
    }
}
